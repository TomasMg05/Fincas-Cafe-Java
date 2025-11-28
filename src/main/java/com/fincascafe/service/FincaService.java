package com.fincascafe.service;

import com.fincascafe.exception.ResourceNotFoundException;
import com.fincascafe.exception.UnauthorizedException;
import com.fincascafe.model.CampesinoFinca;
import com.fincascafe.model.Finca;
import com.fincascafe.model.Municipio;
import com.fincascafe.model.Usuario;
import com.fincascafe.repository.CampesinoFincaRepository;
import com.fincascafe.repository.FincaRepository;
import com.fincascafe.repository.MunicipioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FincaService {

    @Autowired
    private FincaRepository fincaRepository;

    @Autowired
    private MunicipioRepository municipioRepository;

    @Autowired
    private CampesinoFincaRepository campesinoFincaRepository;

    @Autowired
    private AuthService authService;

    public List<Finca> obtenerTodasLasFincas() {
        return fincaRepository.findAll();
    }

    public Finca obtenerFincaPorId(Long id) {
        return fincaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Finca no encontrada con id: " + id));
    }

    public List<Finca> obtenerFincasPorMunicipio(Long municipioId) {
        return fincaRepository.findByMunicipioId(municipioId);
    }

    public List<Finca> obtenerMisFincas() {
        Usuario usuario = authService.obtenerUsuarioActual();
        return fincaRepository.findByUsuarioId(usuario.getId());
    }

    @Transactional
    public Finca crearFinca(Finca finca, Long municipioId) {
        Usuario usuario = authService.obtenerUsuarioActual();

        // Verificar que el usuario sea campesino o admin
        if (usuario.getTipoUsuario() != Usuario.TipoUsuario.CAMPESINO && 
            usuario.getTipoUsuario() != Usuario.TipoUsuario.ADMIN) {
            throw new UnauthorizedException("Solo campesinos o administradores pueden crear fincas");
        }

        Municipio municipio = municipioRepository.findById(municipioId)
                .orElseThrow(() -> new ResourceNotFoundException("Municipio no encontrado"));

        finca.setMunicipio(municipio);
        Finca fincaGuardada = fincaRepository.save(finca);

        // Vincular el campesino con la finca
        if (usuario.getTipoUsuario() == Usuario.TipoUsuario.CAMPESINO) {
            CampesinoFinca vinculacion = new CampesinoFinca();
            vinculacion.setUsuario(usuario);
            vinculacion.setFinca(fincaGuardada);
            campesinoFincaRepository.save(vinculacion);
        }

        return fincaGuardada;
    }

    @Transactional
    public Finca actualizarFinca(Long id, Finca fincaActualizada, Long municipioId) {
        Usuario usuario = authService.obtenerUsuarioActual();
        Finca finca = obtenerFincaPorId(id);

        // Verificar permisos: solo admin o propietario pueden editar
        if (usuario.getTipoUsuario() != Usuario.TipoUsuario.ADMIN) {
            boolean esPropietario = campesinoFincaRepository
                    .existsByUsuarioIdAndFincaId(usuario.getId(), id);
            
            if (!esPropietario) {
                throw new UnauthorizedException("No tienes permiso para editar esta finca");
            }
        }

        if (municipioId != null) {
            Municipio municipio = municipioRepository.findById(municipioId)
                    .orElseThrow(() -> new ResourceNotFoundException("Municipio no encontrado"));
            finca.setMunicipio(municipio);
        }

        finca.setNombre(fincaActualizada.getNombre());
        finca.setUbicacion(fincaActualizada.getUbicacion());
        finca.setContacto(fincaActualizada.getContacto());
        finca.setCapacidadProductiva(fincaActualizada.getCapacidadProductiva());

        return fincaRepository.save(finca);
    }

    @Transactional
    public void eliminarFinca(Long id) {
        Usuario usuario = authService.obtenerUsuarioActual();
        Finca finca = obtenerFincaPorId(id);

        // Verificar permisos: solo admin o propietario pueden eliminar
        if (usuario.getTipoUsuario() != Usuario.TipoUsuario.ADMIN) {
            boolean esPropietario = campesinoFincaRepository
                    .existsByUsuarioIdAndFincaId(usuario.getId(), id);
            
            if (!esPropietario) {
                throw new UnauthorizedException("No tienes permiso para eliminar esta finca");
            }
        }

        
        fincaRepository.delete(finca);
    }
}
