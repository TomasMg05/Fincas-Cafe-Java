package com.fincascafe.service;

import com.fincascafe.exception.ResourceNotFoundException;
import com.fincascafe.model.Municipio;
import com.fincascafe.repository.MunicipioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MunicipioService {

    @Autowired
    private MunicipioRepository municipioRepository;

    public List<Municipio> obtenerTodosLosMunicipios() {
        return municipioRepository.findAll();
    }

    public Municipio obtenerMunicipioPorId(Long id) {
        return municipioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Municipio no encontrado con id: " + id));
    }

    public List<Municipio> obtenerMunicipiosPorDepartamento(String departamento) {
        return municipioRepository.findByDepartamento(departamento);
    }

    @Transactional
    public Municipio crearMunicipio(Municipio municipio) {
        return municipioRepository.save(municipio);
    }

    @Transactional
    public Municipio actualizarMunicipio(Long id, Municipio municipioActualizado) {
        Municipio municipio = obtenerMunicipioPorId(id);
        
        municipio.setNombre(municipioActualizado.getNombre());
        municipio.setDepartamento(municipioActualizado.getDepartamento());
        municipio.setDescripcion(municipioActualizado.getDescripcion());

        return municipioRepository.save(municipio);
    }

    @Transactional
    public void eliminarMunicipio(Long id) {
        Municipio municipio = obtenerMunicipioPorId(id);
        municipioRepository.delete(municipio);
    }
}
