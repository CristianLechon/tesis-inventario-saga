package com.programacion.tesis.service;

import com.programacion.tesis.model.Producto;
import com.programacion.tesis.repository.ProductoRepository;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.jboss.logging.Logger;

import java.util.NoSuchElementException;
import java.util.Optional;

@ApplicationScoped
@RequiredArgsConstructor
public class InventarioService {

    private static final Logger LOG = Logger.getLogger(InventarioService.class);
    private static final int MAX_INTENTOS = 5;

    private final ProductoRepository repository;

    public Optional<Producto> consultarStock(String sku) {
        return repository.buscarPorSku(sku);
    }

    /**
     * Descuenta stock con control optimista. Si otra transacción modificó
     * el producto entre la lectura y la escritura, reintenta con una lectura nueva.
     */
    public Producto descontarStock(String sku, int cantidad) {
        for (int intento = 1; ; intento++) {
            try {
                return QuarkusTransaction.requiringNew()
                        .call(() -> descontarUnaVez(sku, cantidad));
            } catch (RuntimeException e) {
                if (!esConflictoDeVersion(e) || intento >= MAX_INTENTOS) {
                    throw e;
                }
                LOG.debugf("Conflicto de versión en %s (intento %d), reintentando", sku, intento);
            }
        }
    }

    private Producto descontarUnaVez(String sku, int cantidad) {
        Producto producto = repository.buscarPorSku(sku)
                .orElseThrow(() -> new NoSuchElementException("Producto no encontrado: " + sku));
        producto.descontar(cantidad);
        return producto;
    }

    /**
     * Hibernate puede envolver la excepción en otra al hacer commit,
     * así que revisamos toda la cadena de causas.
     */
    private boolean esConflictoDeVersion(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof OptimisticLockException) {
                return true;
            }
        }
        return false;
    }
}
