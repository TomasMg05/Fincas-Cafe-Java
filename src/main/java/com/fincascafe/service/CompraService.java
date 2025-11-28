package com.fincascafe.service;

import com.fincascafe.dto.CompraRequest;
import com.fincascafe.dto.EmailDto;
import com.fincascafe.model.Compra;
import com.fincascafe.model.Producto;
import com.fincascafe.model.Usuario;
import com.fincascafe.repository.CompraRepository;
import com.fincascafe.repository.ProductoRepository;
import com.fincascafe.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmailService emailService;

    @Transactional
    public Compra realizarCompra(CompraRequest request) {
        System.out.println("=== INICIANDO COMPRA ===");
        System.out.println("Producto ID: " + request.getProductoId());
        System.out.println("Cantidad: " + request.getCantidad());

        // Obtener el producto
        Producto producto = productoRepository.findById(request.getProductoId())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        System.out.println("Producto encontrado: " + producto.getNombre());
        System.out.println("Disponibilidad actual: " + producto.getDisponibilidad());

        // Validar disponibilidad
        if (producto.getDisponibilidad() < request.getCantidad().intValue()) {
            throw new RuntimeException("No hay suficiente disponibilidad del producto");
        }

        // Obtener usuario autenticado (si existe)
        Usuario usuario = null;
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
                String email = auth.getName();
                usuario = usuarioRepository.findByEmail(email).orElse(null);
            }
        } catch (Exception e) {
            System.out.println("Usuario no autenticado, compra anónima");
        }

        // Crear la compra
        Compra compra = new Compra();
        compra.setProducto(producto);
        compra.setUsuario(usuario);
        compra.setCantidad(request.getCantidad());
        compra.setPrecioUnitario(request.getPrecioUnitario());  // CORREGIDO
        compra.setTotal(request.getCantidad().multiply(request.getPrecioUnitario()));
        compra.setClienteNombre(request.getClienteNombre());  // CORREGIDO
        compra.setClienteContacto(request.getClienteContacto());  // CORREGIDO
        compra.setEstado(Compra.EstadoCompra.CONFIRMADA);  // CORREGIDO - Usar ENUM

        // Reducir disponibilidad del producto
        producto.setDisponibilidad(producto.getDisponibilidad() - request.getCantidad().intValue());
        productoRepository.save(producto);

        System.out.println("Nueva disponibilidad: " + producto.getDisponibilidad());

        // Guardar la compra
        Compra compraSaved = compraRepository.save(compra);

        System.out.println("Compra guardada con ID: " + compraSaved.getId());

        // ENVÍO DE EMAILS (NO CRÍTICO)
        try {
            // Email de confirmación al cliente
            try {
                System.out.println("=== Intentando enviar email a cliente ===");
                EmailDto emailCliente = EmailDto.builder()
                        .destinatario(request.getClienteContacto())
                        .asunto("Confirmación de Compra - Sistema de Fincas de Café")
                        .clienteNombre(request.getClienteNombre())
                        .productoNombre(producto.getNombre())
                        .fincaNombre(producto.getFinca().getNombre())
                        .cantidad(request.getCantidad())
                        .precioUnitario(request.getPrecioUnitario())
                        .total(compra.getTotal())
                        .contactoCampesino(producto.getFinca().getContacto())
                        .build();

                emailService.enviarEmailConfirmacionCompra(emailCliente);  // CORREGIDO
                System.out.println("✓ Email de confirmación enviado a cliente");
            } catch (Exception e) {
                System.err.println("⚠ Email a cliente no enviado (no crítico): " + e.getMessage());
            }

            // Email de notificación al campesino
            try {
                System.out.println("=== Intentando enviar email a campesino ===");
                EmailDto emailCampesino = EmailDto.builder()
                        .destinatario(producto.getFinca().getContacto())
                        .asunto("¡Nueva venta! - Sistema de Fincas de Café")
                        .clienteNombre(request.getClienteNombre())
                        .clienteContacto(request.getClienteContacto())
                        .productoNombre(producto.getNombre())
                        .fincaNombre(producto.getFinca().getNombre())
                        .cantidad(request.getCantidad())
                        .total(compra.getTotal())
                        .build();

                emailService.enviarNotificacionVenta(emailCampesino);  
                System.out.println("✓ Email de notificación enviado a campesino");
            } catch (Exception e) {
                System.err.println("⚠ Email a campesino no enviado (no crítico): " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("⚠ Error general en envío de emails (no crítico): " + e.getMessage());
        }

        System.out.println("=== COMPRA FINALIZADA EXITOSAMENTE ===");
        return compraSaved;
    }

    public Compra obtenerCompraPorId(Long id) {
        return compraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compra no encontrada"));
    }

    public List<Compra> obtenerMisCompras(Long usuarioId) {
        return compraRepository.findByUsuarioId(usuarioId);
    }

    public List<Compra> obtenerComprasPorUsuario(Long usuarioId) {
        return compraRepository.findByUsuarioId(usuarioId);
    }

    public List<Compra> obtenerTodasLasCompras() {
        return compraRepository.findAll();
    }
}
