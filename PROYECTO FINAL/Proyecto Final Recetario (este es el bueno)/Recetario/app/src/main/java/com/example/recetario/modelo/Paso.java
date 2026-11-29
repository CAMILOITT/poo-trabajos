package com.example.recetario.modelo;

import java.util.ArrayList;

public class Paso {

    private int Id;
    private String Descripcion;
    private String Url;
    private int NumeroDePaso;
    private ArrayList<EquipoPaso> ListaDeEquipos;

    public Paso(int id, String descripcion, String url, int numeroDePaso, ArrayList<EquipoPaso> listaDeEquipos) {
        this.Id = id;
        this.Descripcion = descripcion;
        this.Url = url;
        this.NumeroDePaso = numeroDePaso;
        this.ListaDeEquipos = listaDeEquipos;
    }

    public int getId() {
        return Id;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public String getUrl() {
        return Url;
    }

    public int getNumeroDePaso() {
        return NumeroDePaso;
    }

    public ArrayList<EquipoPaso> getListaDeEquipos() {
        return ListaDeEquipos;
    }

    public void setId(int id) {
        this.Id = id;
    }

    public void setDescripcion(String descripcion) {
        this.Descripcion = descripcion;
    }

    public void setUrl(String url) {
        this.Url = url;
    }

    public void setNumeroDePaso(int numeroDePaso) {
        this.NumeroDePaso = numeroDePaso;
    }

    public void setListaDeEquipos(ArrayList<EquipoPaso> listaDeEquipos) {
        this.ListaDeEquipos = listaDeEquipos;
    }

    public void agregarEquipo(EquipoPaso equipo) {
        ListaDeEquipos.add(equipo);
    }
}
