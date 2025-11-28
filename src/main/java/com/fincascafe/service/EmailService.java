package com.fincascafe.service;

import com.fincascafe.dto.EmailDto;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.Locale;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String emailFrom;

    private String formatearMoneda(java.math.BigDecimal valor) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
        return formatter.format(valor);
    }

    @Async
    public void enviarEmailBienvenida(String destinatario, String nombreUsuario) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(destinatario);
            helper.setSubject("Bienvenido a Fincas de Café");

            String contenidoHtml = String.format("""
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2 style="color: #2c5f2d;">¡Bienvenido %s!</h2>
                    <p>Gracias por registrarte en nuestro sistema de gestión de fincas de café.</p>
                    <p>Ahora puedes:</p>
                    <ul>
                        <li>Explorar fincas y productos de café</li>
                        <li>Realizar compras directamente a los productores</li>
                        <li>Conectar con campesinos de diferentes regiones</li>
                    </ul>
                    <p>¡Esperamos que disfrutes de nuestra plataforma!</p>
                    <br>
                    <p>Saludos,<br><strong>Equipo Fincas de Café</strong></p>
                </body>
                </html>
                """, nombreUsuario);

            helper.setText(contenidoHtml, true);
            mailSender.send(message);
            
            System.out.println("Email de bienvenida enviado a: " + destinatario);
        } catch (MessagingException e) {
            System.err.println("Error al enviar email de bienvenida: " + e.getMessage());
        }
    }

    @Async
    public void enviarEmailConfirmacionCompra(EmailDto emailDto) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(emailDto.getDestinatario());
            helper.setSubject("Confirmación de Compra - Fincas de Café");

            String contenidoHtml = String.format("""
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2 style="color: #2c5f2d;">¡Compra Confirmada!</h2>
                    <p>Hola <strong>%s</strong>,</p>
                    <p>Tu compra ha sido registrada exitosamente. A continuación los detalles:</p>
                    
                    <h3>Detalles de la Compra:</h3>
                    <ul>
                        <li><strong>Producto:</strong> %s</li>
                        <li><strong>Finca:</strong> %s</li>
                        <li><strong>Cantidad:</strong> %s kg</li>
                        <li><strong>Precio unitario:</strong> %s/kg</li>
                        <li><strong>Total:</strong> %s</li>
                    </ul>

                    <h3>Contacto del Productor:</h3>
                    <p>El campesino se pondrá en contacto contigo para coordinar la entrega:</p>
                    <p><strong>Contacto:</strong> %s</p>

                    <p>Si tienes alguna pregunta, no dudes en comunicarte directamente.</p>
                    <br>
                    <p>¡Gracias por apoyar a los productores locales!</p>
                    <p>Saludos,<br><strong>Equipo Fincas de Café</strong></p>
                </body>
                </html>
                """, 
                emailDto.getClienteNombre(),
                emailDto.getProductoNombre(),
                emailDto.getFincaNombre(),
                emailDto.getCantidad(),
                formatearMoneda(emailDto.getPrecioUnitario()),
                formatearMoneda(emailDto.getTotal()),
                emailDto.getContactoCampesino()
            );

            helper.setText(contenidoHtml, true);
            mailSender.send(message);
            
            System.out.println("Email de confirmación enviado a: " + emailDto.getDestinatario());
        } catch (MessagingException e) {
            System.err.println("Error al enviar email de confirmación: " + e.getMessage());
        }
    }

    @Async
    public void enviarEmailNotificacionVenta(EmailDto emailDto) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(emailDto.getDestinatario());
            helper.setSubject("Nueva Venta Realizada - Fincas de Café");

            String contenidoHtml = String.format("""
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2 style="color: #2c5f2d;">¡Nueva Venta Registrada!</h2>
                    <p>Se ha realizado una compra de tu producto:</p>
                    
                    <h3>Detalles de la Venta:</h3>
                    <ul>
                        <li><strong>Producto:</strong> %s</li>
                        <li><strong>Finca:</strong> %s</li>
                        <li><strong>Cantidad:</strong> %s kg</li>
                        <li><strong>Total de la venta:</strong> %s</li>
                    </ul>

                    <h3>Datos del Comprador:</h3>
                    <ul>
                        <li><strong>Nombre:</strong> %s</li>
                        <li><strong>Contacto:</strong> %s</li>
                    </ul>

                    <p><strong>Por favor contacta al comprador para coordinar la entrega del producto.</strong></p>
                    <br>
                    <p>Saludos,<br><strong>Equipo Fincas de Café</strong></p>
                </body>
                </html>
                """, 
                emailDto.getProductoNombre(),
                emailDto.getFincaNombre(),
                emailDto.getCantidad(),
                formatearMoneda(emailDto.getTotal()),
                emailDto.getClienteNombre(),
                emailDto.getClienteContacto()
            );

            helper.setText(contenidoHtml, true);
            mailSender.send(message);
            
            System.out.println("Email de notificación enviado al campesino: " + emailDto.getDestinatario());
        } catch (MessagingException e) {
            System.err.println("Error al enviar email al campesino: " + e.getMessage());
        }
    }
}
