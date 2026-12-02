package com.example.recetario.modelo;

import java.util.ArrayList;

public class Pais {

    private int Id;
    private String PaisDeOrigen;
    private String RegionDeOrigen;
    private ArrayList<Receta> ListaDeRecetas;

    public Pais(int id, String paisDeOrigen, String regionDeOrigen, ArrayList<Receta> listaDeRecetas) {
        this.Id = id;
        this.PaisDeOrigen = paisDeOrigen;
        this.RegionDeOrigen = regionDeOrigen;
        this.ListaDeRecetas = listaDeRecetas;
    }

    public int getId() {
        return Id;
    }

    public String getPaisDeOrigen() {
        return PaisDeOrigen;
    }

    public String getRegionDeOrigen() {
        return RegionDeOrigen;
    }

    public ArrayList<Receta> getListaDeRecetas() {
        return ListaDeRecetas;
    }

    public void setId(int id) {
        this.Id = id;
    }

    public void setPaisDeOrigen(String paisDeOrigen) {
        this.PaisDeOrigen = paisDeOrigen;
    }

    public void setRegionDeOrigen(String regionDeOrigen) {
        this.RegionDeOrigen = regionDeOrigen;
    }

    public void setListaDeRecetas(ArrayList<Receta> listaDeRecetas) {
        this.ListaDeRecetas = listaDeRecetas;
    }

    public void agregarReceta(Receta receta) {
        ListaDeRecetas.add(receta);
    }

    public Receta buscarReceta(String nombre) {
        for (Receta r : ListaDeRecetas) {
            if (r.getNombre().equalsIgnoreCase(nombre)) {
                return r;
            }
        }
        return null;
    }

    // lo que se muestra en el Spinner
    @Override
    public String toString() {
        return PaisDeOrigen;
    }
}
