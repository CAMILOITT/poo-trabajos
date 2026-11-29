package com.example.recetario.modelo;

public class EquipoPaso {

    private EquipoCocina Equipo;
    private int Cantidad;
    private String UmTiempo;

    public EquipoPaso(EquipoCocina equipo, int cantidad, String umTiempo) {
        this.Equipo = equipo;
        this.Cantidad = cantidad;
        this.UmTiempo = umTiempo;
    }

    public EquipoCocina getEquipo() {
        return Equipo;
    }

    public int getCantidad() {
        return Cantidad;
    }

    public String getUmTiempo() {
        return UmTiempo;
    }

    public void setEquipo(EquipoCocina equipo) {
        this.Equipo = equipo;
    }

    public void setCantidad(int cantidad) {
        this.Cantidad = cantidad;
    }

    public void setUmTiempo(String umTiempo) {
        this.UmTiempo = umTiempo;
    }
}
