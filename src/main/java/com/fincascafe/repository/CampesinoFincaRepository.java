package com.fincascafe.repository;

import com.fincascafe.model.CampesinoFinca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampesinoFincaRepository extends JpaRepository<CampesinoFinca, Long> {
    
    List<CampesinoFinca> findByUsuarioId(Long usuarioId);
    
    List<CampesinoFinca> findByFincaId(Long fincaId);
    
    boolean existsByUsuarioIdAndFincaId(Long usuarioId, Long fincaId);
}
