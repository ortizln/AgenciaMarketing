package com.agencia.marketing.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "calendario_publicaciones")
public class CalendarioPublicacion {

    public enum Estado { PLANEADA, EN_PREPARACION, EN_REVISION, APROBADA, PUBLICADA, CANCELADA }
    public enum Canal { INSTAGRAM, FACEBOOK, TIKTOK, LINKEDIN, X, YOUTUBE, GOOGLE_ADS, NEWSLETTER, BLOG, OTRO }
    public enum TipoContenido { REEL, HISTORIA, POST, CARRUSEL, VIDEO, ARTICULO, NEWSLETTER, ANUNCIO, OTRO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "proyecto_id", nullable = false)
    private Proyecto proyecto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Canal canal;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_contenido", nullable = false, length = 30)
    private TipoContenido tipoContenido;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_publicacion", nullable = false)
    private LocalDate fechaPublicacion;

    @Column(name = "hora_publicacion", nullable = false)
    private LocalTime horaPublicacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.PLANEADA;

    @ManyToOne
    @JoinColumn(name = "asignado_a")
    private Usuario asignadoA;

    @Column(name = "valor_economico")
    private Double valorEconomico = 0.0;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(name = "fecha_publicacion_real")
    private LocalDateTime fechaPublicacionReal;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Proyecto getProyecto() { return proyecto; }
    public void setProyecto(Proyecto proyecto) { this.proyecto = proyecto; }
    public Canal getCanal() { return canal; }
    public void setCanal(Canal canal) { this.canal = canal; }
    public TipoContenido getTipoContenido() { return tipoContenido; }
    public void setTipoContenido(TipoContenido tipoContenido) { this.tipoContenido = tipoContenido; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDate getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public LocalTime getHoraPublicacion() { return horaPublicacion; }
    public void setHoraPublicacion(LocalTime horaPublicacion) { this.horaPublicacion = horaPublicacion; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Usuario getAsignadoA() { return asignadoA; }
    public void setAsignadoA(Usuario asignadoA) { this.asignadoA = asignadoA; }
    public Double getValorEconomico() { return valorEconomico; }
    public void setValorEconomico(Double valorEconomico) { this.valorEconomico = valorEconomico; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDateTime getFechaPublicacionReal() { return fechaPublicacionReal; }
    public void setFechaPublicacionReal(LocalDateTime fechaPublicacionReal) { this.fechaPublicacionReal = fechaPublicacionReal; }
}