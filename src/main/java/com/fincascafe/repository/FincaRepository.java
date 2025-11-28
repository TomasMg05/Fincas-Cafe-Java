package com.fincascafe.repository;

import com.fincascafe.model.Finca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FincaRepository extends JpaRepository<Finca, Long> {
    List<Finca> findByMunicipioId(Long municipioId);
    
    @Query("SELECT DISTINCT f FROM Finca f " +
           "JOIN f.campesinos cf " +
           "WHERE cf.usuario.id = :usuarioId")
    List<Finca> findByUsuarioId(@Param("usuarioId") Long usuarioId);
}
