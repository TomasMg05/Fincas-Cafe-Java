package com.fincascafe.service;

import com.fincascafe.model.CampesinoFinca;
import com.fincascafe.model.Finca;
import com.fincascafe.model.Municipio;
import com.fincascafe.repository.CampesinoFincaRepository;
import com.fincascafe.repository.FincaRepository;
import com.fincascafe.repository.MunicipioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FincaService {

    @Autowired
    private FincaRepository fincaRepository;

    @Autowired
    private MunicipioRepository municipioRepository;

    @Autowired
    private CampesinoFincaRepository campesinoFincaRepository;

    public List<Finca> obtenerTodas() {
        return fincaRepository.findAll();
    }

    public Finca obtenerPorId(Long id) {
        return fincaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Finca no encontrada con ID: " + id));
    }

    public List<Finca> obtenerPorMunicipio(Long municipioId) {
        return fincaRepository.findByMunicipioId(municipioId);
    }

    @Transactional
    public Finca crear(Finca finca, Long municipioId) {
        Municipio municipio = municipioRepository.findById(municipioId)
                .orElseThrow(() -> new RuntimeException("Municipio no encontrado con ID: " + municipioId));
        
        finca.setMunicipio(municipio);
        return fincaRepository.save(finca);
    }

    @Transactional
    public Finca actualizar(Long id, Finca fincaActualizada, Long municipioId, Long usuarioId, String tipoUsuario) {
        System.out.println("=== ACTUALIZANDO FINCA ===");
        System.out.println("Finca ID: " + id);
        System.out.println("Usuario ID: " + usuarioId);
        System.out.println("Tipo Usuario: " + tipoUsuario);
        
        Finca fincaExistente = fincaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Finca no encontrada con ID: " + id));
        
        // VALIDACIÓN: Si es campesino, verificar que la finca le pertenezca
        if ("CAMPESINO".equals(tipoUsuario)) {
            boolean tieneFinca = campesinoTieneFinca(usuarioId, id);
            System.out.println("¿Campesino tiene finca? " + tieneFinca);
            
            if (!tieneFinca) {
                throw new RuntimeException("No tienes permisos para editar esta finca");
            }
        }
        
        Municipio municipio = municipioRepository.findById(municipioId)
                .orElseThrow(() -> new RuntimeException("Municipio no encontrado con ID: " + municipioId));
        
        fincaExistente.setNombre(fincaActualizada.getNombre());
        fincaExistente.setUbicacion(fincaActualizada.getUbicacion());
        fincaExistente.setContacto(fincaActualizada.getContacto());
        fincaExistente.setCapacidadProductiva(fincaActualizada.getCapacidadProductiva());  // CORREGIDO
        fincaExistente.setMunicipio(municipio);
        
        System.out.println("Finca actualizada exitosamente");
        return fincaRepository.save(fincaExistente);
    }

    public boolean campesinoTieneFinca(Long usuarioId, Long fincaId) {
        return campesinoFincaRepository.existsByUsuarioIdAndFincaId(usuarioId, fincaId);
    }

    public List<Finca> obtenerFincasPorCampesino(Long usuarioId) {
        List<CampesinoFinca> relaciones = campesinoFincaRepository.findByUsuarioId(usuarioId);
        return relaciones.stream()
                .map(CampesinoFinca::getFinca)
                .collect(Collectors.toList());
    }

    @Transactional
    public void eliminar(Long id) {
        Finca finca = fincaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Finca no encontrada con ID: " + id));
        fincaRepository.delete(finca);
    }
}
