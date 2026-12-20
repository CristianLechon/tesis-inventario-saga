package com.programacion.tesis.repository;

import com.programacion.tesis.model.Producto;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class ProductoRepository implements PanacheRepositoryBase<Producto,Long> {

    public Optional<Producto> buscarPorSku(String sku) {
        return find("sku", sku).firstResultOptional();
    }
}
