package com.fincascafe.service;

import com.fincascafe.exception.ResourceNotFoundException;
import com.fincascafe.exception.UnauthorizedException;
import com.fincascafe.model.Finca;
import com.fincascafe.model.Producto;
import com.fincascafe.model.Usuario;
import com.fincascafe.repository.CampesinoFincaRepository;
import com.fincascafe.repository.FincaRepository;
import com.fincascafe.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private FincaRepository fincaRepository;

    @Autowired
    private CampesinoFincaRepository campesinoFincaRepository;

    @Autowired
    private AuthService authService;

    public List<Producto> obtenerTodosLosProductos() {
        return productoRepository.findAll();
    }

    public Producto obtenerProductoPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
    }

    public List<Producto> obtenerProductosPorFinca(Long fincaId) {
        return productoRepository.findByFincaId(fincaId);
    }

    public List<Producto> obtenerProductosDisponibles() {
        return productoRepository.findByDisponibilidadGreaterThan(0);
    }

    @Transactional
    public Producto crearProducto(Producto producto, Long fincaId) {
        Usuario usuario = authService.obtenerUsuarioActual();

        Finca finca = fincaRepository.findById(fincaId)
                .orElseThrow(() -> new ResourceNotFoundException("Finca no encontrada"));

        // Verificar que el usuario sea propietario de la finca o admin
        if (usuario.getTipoUsuario() != Usuario.TipoUsuario.ADMIN) {
            boolean esPropietario = campesinoFincaRepository
                    .existsByUsuarioIdAndFincaId(usuario.getId(), fincaId);
            
            if (!esPropietario) {
                throw new UnauthorizedException("No tienes permiso para agregar productos a esta finca");
            }
        }

        producto.setFinca(finca);
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizarProducto(Long id, Producto productoActualizado) {
        Usuario usuario = authService.obtenerUsuarioActual();
        Producto producto = obtenerProductoPorId(id);

        // Verificar permisos
        if (usuario.getTipoUsuario() != Usuario.TipoUsuario.ADMIN) {
            boolean esPropietario = campesinoFincaRepository
                    .existsByUsuarioIdAndFincaId(usuario.getId(), producto.getFinca().getId());
            
            if (!esPropietario) {
                throw new UnauthorizedException("No tienes permiso para editar este producto");
            }
        }

        producto.setNombre(productoActualizado.getNombre());
        producto.setVariedad(productoActualizado.getVariedad());
        producto.setPrecio(productoActualizado.getPrecio());
        producto.setDisponibilidad(productoActualizado.getDisponibilidad());
        producto.setDescripcion(productoActualizado.getDescripcion());

        return productoRepository.save(producto);
    }

    @Transactional
    public void eliminarProducto(Long id) {
        Usuario usuario = authService.obtenerUsuarioActual();
        Producto producto = obtenerProductoPorId(id);

        // Verificar permisos
        if (usuario.getTipoUsuario() != Usuario.TipoUsuario.ADMIN) {
            boolean esPropietario = campesinoFincaRepository
                    .existsByUsuarioIdAndFincaId(usuario.getId(), producto.getFinca().getId());
            
            if (!esPropietario) {
                throw new UnauthorizedException("No tienes permiso para eliminar este producto");
            }
        }

        productoRepository.delete(producto);
    }
}
