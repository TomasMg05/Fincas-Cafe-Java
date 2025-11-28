package com.fincascafe.repository;

import com.fincascafe.model.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Long> {
    List<Compra> findByUsuarioId(Long usuarioId);
    
    @Query("SELECT COUNT(c) FROM Compra c")
    Long countAllCompras();
    
    @Query("SELECT SUM(c.total) FROM Compra c")
    BigDecimal sumTotalVentas();
}
