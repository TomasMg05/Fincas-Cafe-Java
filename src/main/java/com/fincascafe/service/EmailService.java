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
            helper.setSubject("¡Bienvenido a Fincas de Café!");
            
            String contenidoHtml = String.format("""
                <html>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                        <h2 style="color: #4a7c59;">¡Hola %s!</h2>
                        <p>Gracias por registrarte en nuestro <strong>Sistema de Gestión de Fincas de Café</strong>.</p>
                        
                        <div style="background-color: #f4f4f4; padding: 15px; border-radius: 5px; margin: 20px 0;">
                            <h3 style="color: #4a7c59; margin-top: 0;">Ahora puedes:</h3>
                            <ul>
                                <li>Explorar fincas cafeteras de tu región</li>
                                <li>Ver productos disponibles</li>
                                <li>Realizar compras directamente a productores</li>
                                <li>Gestionar tus transacciones</li>
                            </ul>
                        </div>
                        
                        <p>¡Esperamos que disfrutes de nuestra plataforma!</p>
                        
                        <p style="margin-top: 30px;">
                            Saludos cordiales,<br>
                            <strong>Equipo Fincas de Café</strong>
                        </p>
                    </div>
                </body>
                </html>
                """, nombreUsuario);
            
            helper.setText(contenidoHtml, true);
            mailSender.send(message);
            
            System.out.println("✓ Email de bienvenida enviado a: " + destinatario);
            
        } catch (Exception e) {
            System.err.println("Error al enviar email de bienvenida: " + e.getMessage());
            e.printStackTrace();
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
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                        <h2 style="color: #4a7c59;">¡Hola %s!</h2>
                        <p>Tu compra ha sido registrada exitosamente. A continuación los detalles:</p>
                        
                        <div style="background-color: #f4f4f4; padding: 15px; border-radius: 5px; margin: 20px 0;">
                            <h3 style="color: #4a7c59; margin-top: 0;">Detalles de la Compra</h3>
                            <table style="width: 100%%; border-collapse: collapse;">
                                <tr>
                                    <td style="padding: 8px 0;"><strong>Producto:</strong></td>
                                    <td style="padding: 8px 0;">%s</td>
                                </tr>
                                <tr>
                                    <td style="padding: 8px 0;"><strong>Finca:</strong></td>
                                    <td style="padding: 8px 0;">%s</td>
                                </tr>
                                <tr>
                                    <td style="padding: 8px 0;"><strong>Cantidad:</strong></td>
                                    <td style="padding: 8px 0;">%s kg</td>
                                </tr>
                                <tr>
                                    <td style="padding: 8px 0;"><strong>Precio unitario:</strong></td>
                                    <td style="padding: 8px 0;">%s</td>
                                </tr>
                                <tr style="border-top: 2px solid #4a7c59;">
                                    <td style="padding: 8px 0;"><strong>TOTAL:</strong></td>
                                    <td style="padding: 8px 0;"><strong>%s</strong></td>
                                </tr>
                            </table>
                        </div>
                        
                        <div style="background-color: #e8f5e9; padding: 15px; border-radius: 5px; margin: 20px 0;">
                            <h3 style="color: #4a7c59; margin-top: 0;">Contacto del Productor</h3>
                            <p style="margin: 5px 0;">El campesino se pondrá en contacto contigo para coordinar la entrega:</p>
                            <p style="margin: 5px 0;"><strong>Contacto:</strong> %s</p>
                        </div>
                        
                        <p>Si tienes alguna pregunta, no dudes en comunicarte directamente.</p>
                        <p><strong>¡Gracias por apoyar a los productores locales!</strong></p>
                        
                        <p style="margin-top: 30px;">
                            Saludos cordiales,<br>
                            <strong>Equipo Fincas de Café</strong>
                        </p>
                    </div>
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
            
            System.out.println("✓ Email de confirmación enviado a: " + emailDto.getDestinatario());
            
        } catch (Exception e) {
            System.err.println("Error al enviar email de confirmación: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Async
    public void enviarNotificacionVenta(EmailDto emailDto) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(emailFrom);
            helper.setTo(emailDto.getDestinatario());
            helper.setSubject("¡Nueva Venta Realizada! - Fincas de Café");
            
            String contenidoHtml = String.format("""
                <html>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                        <h2 style="color: #4a7c59;">¡Felicitaciones! Has realizado una venta</h2>
                        <p>Se ha realizado una compra de tu producto. A continuación los detalles:</p>
                        
                        <div style="background-color: #f4f4f4; padding: 15px; border-radius: 5px; margin: 20px 0;">
                            <h3 style="color: #4a7c59; margin-top: 0;">Detalles de la Venta</h3>
                            <table style="width: 100%%; border-collapse: collapse;">
                                <tr>
                                    <td style="padding: 8px 0;"><strong>Producto:</strong></td>
                                    <td style="padding: 8px 0;">%s</td>
                                </tr>
                                <tr>
                                    <td style="padding: 8px 0;"><strong>Finca:</strong></td>
                                    <td style="padding: 8px 0;">%s</td>
                                </tr>
                                <tr>
                                    <td style="padding: 8px 0;"><strong>Cantidad:</strong></td>
                                    <td style="padding: 8px 0;">%s kg</td>
                                </tr>
                                <tr style="border-top: 2px solid #4a7c59;">
                                    <td style="padding: 8px 0;"><strong>TOTAL:</strong></td>
                                    <td style="padding: 8px 0;"><strong>%s</strong></td>
                                </tr>
                            </table>
                        </div>
                        
                        <div style="background-color: #fff3cd; padding: 15px; border-radius: 5px; margin: 20px 0; border-left: 4px solid #ffc107;">
                            <h3 style="color: #856404; margin-top: 0;">Datos del Comprador</h3>
                            <p style="margin: 5px 0;"><strong>Nombre:</strong> %s</p>
                            <p style="margin: 5px 0;"><strong>Contacto:</strong> %s</p>
                        </div>
                        
                        <p><strong>Por favor contacta al comprador para coordinar la entrega del producto.</strong></p>
                        
                        <p style="margin-top: 30px;">
                            Saludos cordiales,<br>
                            <strong>Equipo Fincas de Café</strong>
                        </p>
                    </div>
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
            
            System.out.println("✓ Email de notificación de venta enviado a: " + emailDto.getDestinatario());
            
        } catch (Exception e) {
            System.err.println("Error al enviar email de notificación: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
