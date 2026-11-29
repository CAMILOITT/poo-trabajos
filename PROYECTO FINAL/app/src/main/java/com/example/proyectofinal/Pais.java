package com.example.proyectofinal;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "PAISES")
public class Pais {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "GEN_Id")
    private int id;

    @ColumnInfo(name = "GEN_PaisDeOrigen")
    private String nombre;

    @ColumnInfo(name = "GEN_RegionDeOrigen")
    private String region;

    public Pais(String nombre, String region) {
        this.nombre = nombre;
        this.region = region;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
}
