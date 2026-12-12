package com.ronaldarias.productos.repository;

import com.ronaldarias.productos.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    boolean existsBySku(String sku);

    List<Producto> findByCategoriaIgnoreCaseOrderByNombre(String categoria);

    List<Producto> findByStockLessThanEqualOrderByStock(int umbral);
}
