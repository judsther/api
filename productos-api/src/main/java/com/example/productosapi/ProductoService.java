package com.example.productosapi;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class ProductoService {
    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public Page<Producto> buscar(String nombre, String categoria, BigDecimal minPrecio, BigDecimal maxPrecio, Pageable pageable) {
        Specification<Producto> spec = Specification.where(null);
        if (nombre != null && !nombre.isBlank()) spec = spec.and(ProductoSpecifications.nombreContains(nombre));
        if (categoria != null && !categoria.isBlank()) spec = spec.and(ProductoSpecifications.categoriaEquals(categoria));
        if (minPrecio != null || maxPrecio != null) spec = spec.and(ProductoSpecifications.precioBetween(minPrecio, maxPrecio));
        return repository.findAll(spec, pageable);
    }

    public Producto crear(Producto p) {
        p.setId(null);
        return repository.save(p);
    }

    public Producto obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Producto", id));
    }

    public Producto actualizar(Long id, Producto p) {
        Producto actual = obtener(id);
        actual.setNombre(p.getNombre());
        actual.setDescripcion(p.getDescripcion());
        actual.setPrecio(p.getPrecio());
        actual.setStock(p.getStock());
        actual.setCategoria(p.getCategoria());
        return repository.save(actual);
    }

    public void eliminar(Long id) {
        Producto actual = obtener(id);
        repository.delete(actual);
    }
}
