package com.example.proyectofinal;

import androidx.room.ColumnInfo;

public class RecetaConPais {
    @ColumnInfo(name = "REC_Id")
    public int id;
    
    @ColumnInfo(name = "REC_Nombre")
    public String nombre;
    
    @ColumnInfo(name = "REC_Descripcion")
    public String descripcion;
    
    @ColumnInfo(name = "REC_Dificultad")
    public String dificultad;
    
    @ColumnInfo(name = "REC_TiempoEstimado")
    public int tiempoEstimado;
    
    @ColumnInfo(name = "REC_NumeroPorciones")
    public int numeroPorciones;
    
    @ColumnInfo(name = "REC_EsDelUsuario")
    public boolean esDelUsuario;
    
    @ColumnInfo(name = "REC_EsFavorita")
    public boolean esFavorita;

    @ColumnInfo(name = "GEN_PaisDeOrigen")
    public String nombrePais;
}
