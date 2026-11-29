package com.example.proyectofinal;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "RECETAS",
        foreignKeys = @ForeignKey(entity = Pais.class,
                parentColumns = "GEN_Id",
                childColumns = "GEN_Id",
                onDelete = ForeignKey.CASCADE))
public class Receta {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "REC_Id")
    private int id;

    @ColumnInfo(name = "GEN_Id")
    private int paisId;

    @ColumnInfo(name = "REC_Nombre")
    private String nombre;

    @ColumnInfo(name = "REC_Descripcion")
    private String descripcion;

    @ColumnInfo(name = "REC_Dificultad")
    private String dificultad;

    @ColumnInfo(name = "REC_Fecha")
    private String fecha;

    @ColumnInfo(name = "REC_TiempoEstimado")
    private int tiempoEstimado;

    @ColumnInfo(name = "REC_Img")
    private byte[] imagen;

    @ColumnInfo(name = "REC_NumeroPorciones")
    private int numeroPorciones;

    @ColumnInfo(name = "REC_EsDelUsuario")
    private boolean esDelUsuario;

    @ColumnInfo(name = "REC_Valoracion")
    private int valoracion;

    @ColumnInfo(name = "REC_EsFavorita")
    private boolean esFavorita;

    public Receta(int paisId, String nombre, String descripcion, String dificultad, String fecha, 
                  int tiempoEstimado, int numeroPorciones, boolean esDelUsuario, int valoracion, boolean esFavorita) {
        this.paisId = paisId;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.dificultad = dificultad;
        this.fecha = fecha;
        this.tiempoEstimado = tiempoEstimado;
        this.numeroPorciones = numeroPorciones;
        this.esDelUsuario = esDelUsuario;
        this.valoracion = valoracion;
        this.esFavorita = esFavorita;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPaisId() { return paisId; }
    public void setPaisId(int paisId) { this.paisId = paisId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getDificultad() { return dificultad; }
    public void setDificultad(String dificultad) { this.dificultad = dificultad; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public int getTiempoEstimado() { return tiempoEstimado; }
    public void setTiempoEstimado(int tiempoEstimado) { this.tiempoEstimado = tiempoEstimado; }
    public byte[] getImagen() { return imagen; }
    public void setImagen(byte[] imagen) { this.imagen = imagen; }
    public int getNumeroPorciones() { return numeroPorciones; }
    public void setNumeroPorciones(int numeroPorciones) { this.numeroPorciones = numeroPorciones; }
    public boolean isEsDelUsuario() { return esDelUsuario; }
    public void setEsDelUsuario(boolean esDelUsuario) { this.esDelUsuario = esDelUsuario; }
    public int getValoracion() { return valoracion; }
    public void setValoracion(int valoracion) { this.valoracion = valoracion; }
    public boolean isEsFavorita() { return esFavorita; }
    public void setEsFavorita(boolean esFavorita) { this.esFavorita = esFavorita; }
}
