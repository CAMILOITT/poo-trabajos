package com.example.recetario.quecocino;

public class OpcionIngrediente {
    private int idIngrediente;
    private String nombre;

    public OpcionIngrediente(int idIngrediente, String nombre) {
        this.idIngrediente = idIngrediente;
        this.nombre = nombre;
    }

    public int getIdIngrediente() {
        return idIngrediente;
    }

    public String getNombre() {
        return nombre;
    }
}
