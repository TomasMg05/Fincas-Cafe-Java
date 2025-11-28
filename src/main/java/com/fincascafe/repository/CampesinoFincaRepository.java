package com.fincascafe.repository;

import com.fincascafe.model.CampesinoFinca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CampesinoFincaRepository extends JpaRepository<CampesinoFinca, Long> {
    Optional<CampesinoFinca> findByUsuarioIdAndFincaId(Long usuarioId, Long fincaId);
    Boolean existsByUsuarioIdAndFincaId(Long usuarioId, Long fincaId);
}
