package com.fincascafe.service;

import com.fincascafe.dto.CompraRequest;
import com.fincascafe.dto.EmailDto;
import com.fincascafe.exception.ResourceNotFoundException;
import com.fincascafe.model.Compra;
import com.fincascafe.model.Producto;
import com.fincascafe.model.Usuario;
import com.fincascafe.repository.CompraRepository;
import com.fincascafe.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CompraService {

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AuthService authService;

    public List<Compra> obtenerTodasLasCompras() {
        return compraRepository.findAll();
    }

    public Compra obtenerCompraPorId(Long id) {
        return compraRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compra no encontrada con id: " + id));
    }

    public List<Compra> obtenerMisCompras() {
        Usuario usuario = authService.obtenerUsuarioActual();
        return compraRepository.findByUsuarioId(usuario.getId());
    }

    @Transactional
    public Compra crearCompra(CompraRequest request) {
        Usuario usuario = authService.obtenerUsuarioActual();

        Producto producto = productoRepository.findById(request.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));

        // Verificar disponibilidad
        if (producto.getDisponibilidad() < request.getCantidad().intValue()) {
            throw new IllegalArgumentException("Stock insuficiente. Disponible: " + producto.getDisponibilidad() + " kg");
        }

        // Crear la compra
        Compra compra = new Compra();
        compra.setProducto(producto);
        compra.setUsuario(usuario);
        compra.setCantidad(request.getCantidad());
        compra.setPrecioUnitario(request.getPrecioUnitario());
        compra.setTotal(request.getCantidad().multiply(request.getPrecioUnitario()));
        compra.setClienteNombre(request.getClienteNombre());
        compra.setClienteContacto(request.getClienteContacto());
        compra.setEstado(Compra.EstadoCompra.CONFIRMADA);

        Compra compraGuardada = compraRepository.save(compra);

        // Actualizar disponibilidad del producto
        producto.setDisponibilidad(producto.getDisponibilidad() - request.getCantidad().intValue());
        productoRepository.save(producto);

        // Enviar emails
        enviarEmailsCompra(compraGuardada);

        return compraGuardada;
    }

    private void enviarEmailsCompra(Compra compra) {
        Usuario usuario = compra.getUsuario();
        Producto producto = compra.getProducto();

        // Email al cliente
        if (usuario != null && usuario.getEmail() != null) {
            EmailDto emailCliente = EmailDto.builder()
                    .destinatario(usuario.getEmail())
                    .clienteNombre(compra.getClienteNombre())
                    .productoNombre(producto.getNombre())
                    .fincaNombre(producto.getFinca().getNombre())
                    .cantidad(compra.getCantidad())
                    .precioUnitario(compra.getPrecioUnitario())
                    .total(compra.getTotal())
                    .contactoCampesino(producto.getFinca().getContacto())
                    .build();

            emailService.enviarEmailConfirmacionCompra(emailCliente);
        }

        // Email al campesino (obtener el email del propietario de la finca)
        producto.getFinca().getCampesinos().stream()
                .findFirst()
                .ifPresent(cf -> {
                    Usuario campesino = cf.getUsuario();
                    if (campesino.getEmail() != null) {
                        EmailDto emailCampesino = EmailDto.builder()
                                .destinatario(campesino.getEmail())
                                .productoNombre(producto.getNombre())
                                .fincaNombre(producto.getFinca().getNombre())
                                .cantidad(compra.getCantidad())
                                .total(compra.getTotal())
                                .clienteNombre(compra.getClienteNombre())
                                .clienteContacto(compra.getClienteContacto())
                                .build();

                        emailService.enviarEmailNotificacionVenta(emailCampesino);
                    }
                });
    }
}
