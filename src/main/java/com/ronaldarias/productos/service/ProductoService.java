package com.ronaldarias.productos.service;

import com.ronaldarias.productos.dto.ProductoRequest;
import com.ronaldarias.productos.dto.ProductoResponse;
import com.ronaldarias.productos.exception.ConflictoException;
import com.ronaldarias.productos.exception.RecursoNoEncontradoException;
import com.ronaldarias.productos.model.Producto;
import com.ronaldarias.productos.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository repositorio;

    public ProductoService(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public ProductoResponse crear(ProductoRequest req) {
        if (repositorio.existsBySku(req.sku())) {
            throw new ConflictoException("Ya existe un producto con SKU " + req.sku());
        }
        var producto = new Producto(req.sku(), req.nombre().trim(), req.categoria().trim(), req.precio(), req.stock());
        return ProductoResponse.de(repositorio.save(producto));
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String categoria) {
        var productos = (categoria == null || categoria.isBlank())
                ? repositorio.findAll()
                : repositorio.findByCategoriaIgnoreCaseOrderByNombre(categoria);
        return productos.stream().map(ProductoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.de(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> stockBajo(int umbral) {
        return repositorio.findByStockLessThanEqualOrderByStock(umbral).stream().map(ProductoResponse::de).toList();
    }

    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        var producto = buscar(id);
        if (!producto.getSku().equals(req.sku())) {
            throw new ConflictoException("El SKU no se puede modificar");
        }
        producto.actualizar(req.nombre().trim(), req.categoria().trim(), req.precio());
        return ProductoResponse.de(producto);
    }

    public ProductoResponse ajustarStock(Long id, int cantidad) {
        var producto = buscar(id);
        try {
            producto.ajustarStock(cantidad);
        } catch (IllegalStateException e) {
            throw new ConflictoException(e.getMessage());
        }
        return ProductoResponse.de(producto);
    }

    public void eliminar(Long id) {
        repositorio.delete(buscar(id));
    }

    private Producto buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no encontrado"));
    }
}
