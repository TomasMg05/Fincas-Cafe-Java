package com.fincascafe.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "fincas")
public class Finca {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)  // <-- CAMBIAR A EAGER
    @JoinColumn(name = "municipioid", nullable = false)
    private Municipio municipio;
    
    @Column(nullable = false, length = 150)
    private String nombre;
    
    @Column(length = 255)
    private String ubicacion;
    
    @Column(length = 150)
    private String contacto;
    
    @Column(name = "capacidadproductiva", length = 100)
    private String capacidadProductiva;
    
    @CreationTimestamp
    @Column(name = "fechacreacion", updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    @Column(name = "fechaactualizacion")
    private LocalDateTime fechaActualizacion;
    
    @OneToMany(mappedBy = "finca", cascade = CascadeType.ALL)
    @JsonIgnore  
    private List<Producto> productos = new ArrayList<>();
    
    @OneToMany(mappedBy = "finca", cascade = CascadeType.ALL)
    @JsonIgnore  
    private Set<CampesinoFinca> campesinos = new HashSet<>();

    public Finca() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Municipio getMunicipio() { return municipio; }
    public void setMunicipio(Municipio municipio) { this.municipio = municipio; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    public String getCapacidadProductiva() { return capacidadProductiva; }
    public void setCapacidadProductiva(String capacidadProductiva) { this.capacidadProductiva = capacidadProductiva; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }

    public Set<CampesinoFinca> getCampesinos() { return campesinos; }
    public void setCampesinos(Set<CampesinoFinca> campesinos) { this.campesinos = campesinos; }
}
