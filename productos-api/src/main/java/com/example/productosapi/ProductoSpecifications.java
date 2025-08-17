package com.example.productosapi;

import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;

public class ProductoSpecifications {
    public static Specification<Producto> nombreContains(String nombre) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("nombre")), "%" + nombre.toLowerCase() + "%");
    }
    public static Specification<Producto> categoriaEquals(String categoria) {
        return (root, query, cb) -> cb.equal(cb.lower(root.get("categoria")), categoria.toLowerCase());
    }
    public static Specification<Producto> precioBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            if (min != null && max != null) return cb.between(root.get("precio"), min, max);
            if (min != null) return cb.greaterThanOrEqualTo(root.get("precio"), min);
            if (max != null) return cb.lessThanOrEqualTo(root.get("precio"), max);
            return cb.conjunction();
        };
    }
}
