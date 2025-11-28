package com.fincascafe.dto;

import java.math.BigDecimal;

public class EmailDto {
    private String destinatario;
    private String asunto;
    private String nombreUsuario;
    private String clienteNombre;
    private String productoNombre;
    private String fincaNombre;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal total;
    private String contactoCampesino;
    private String clienteContacto;

    public EmailDto() {}

    // Constructor builder-style
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private EmailDto dto = new EmailDto();

        public Builder destinatario(String destinatario) {
            dto.destinatario = destinatario;
            return this;
        }

        public Builder asunto(String asunto) {
            dto.asunto = asunto;
            return this;
        }

        public Builder nombreUsuario(String nombreUsuario) {
            dto.nombreUsuario = nombreUsuario;
            return this;
        }

        public Builder clienteNombre(String clienteNombre) {
            dto.clienteNombre = clienteNombre;
            return this;
        }

        public Builder productoNombre(String productoNombre) {
            dto.productoNombre = productoNombre;
            return this;
        }

        public Builder fincaNombre(String fincaNombre) {
            dto.fincaNombre = fincaNombre;
            return this;
        }

        public Builder cantidad(BigDecimal cantidad) {
            dto.cantidad = cantidad;
            return this;
        }

        public Builder precioUnitario(BigDecimal precioUnitario) {
            dto.precioUnitario = precioUnitario;
            return this;
        }

        public Builder total(BigDecimal total) {
            dto.total = total;
            return this;
        }

        public Builder contactoCampesino(String contactoCampesino) {
            dto.contactoCampesino = contactoCampesino;
            return this;
        }

        public Builder clienteContacto(String clienteContacto) {
            dto.clienteContacto = clienteContacto;
            return this;
        }

        public EmailDto build() {
            return dto;
        }
    }

    public String getDestinatario() { return destinatario; }
    public void setDestinatario(String destinatario) { this.destinatario = destinatario; }

    public String getAsunto() { return asunto; }
    public void setAsunto(String asunto) { this.asunto = asunto; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public String getFincaNombre() { return fincaNombre; }
    public void setFincaNombre(String fincaNombre) { this.fincaNombre = fincaNombre; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getContactoCampesino() { return contactoCampesino; }
    public void setContactoCampesino(String contactoCampesino) { this.contactoCampesino = contactoCampesino; }

    public String getClienteContacto() { return clienteContacto; }
    public void setClienteContacto(String clienteContacto) { this.clienteContacto = clienteContacto; }
}
