package com.fincascafe.repository;

import com.fincascafe.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByFincaId(Long fincaId);
    List<Producto> findByVariedadContainingIgnoreCase(String variedad);
    List<Producto> findByDisponibilidadGreaterThan(Integer cantidad);
}
