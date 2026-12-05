package com.example.recetario.quecocino;

public class RecetaCoincidencia {
    private int idReceta;
    private String nombre;
    private int tiempoEstimado;
    private String dificultad;
    private String imgRecurso;
    private boolean esFavorita;
    private int coincidencias;
    private int totalIngredientes;

    public RecetaCoincidencia(int idReceta, String nombre, int tiempoEstimado, String dificultad, String imgRecurso, boolean esFavorita, int coincidencias, int totalIngredientes) {
        this.idReceta = idReceta;
        this.nombre = nombre;
        this.tiempoEstimado = tiempoEstimado;
        this.dificultad = dificultad;
        this.imgRecurso = imgRecurso;
        this.esFavorita = esFavorita;
        this.coincidencias = coincidencias;
        this.totalIngredientes = totalIngredientes;
    }

    public int getIdReceta() {
        return idReceta;
    }

    public String getNombre() {
        return nombre;
    }

    public int getTiempoEstimado() {
        return tiempoEstimado;
    }

    public String getDificultad() {
        return dificultad;
    }

    public String getImgRecurso() {
        return imgRecurso;
    }

    public boolean getEsFavorita() {
        return esFavorita;
    }

    public int getCoincidencias() {
        return coincidencias;
    }

    public int getTotalIngredientes() {
        return totalIngredientes;
    }

    public void cambiarFavorita() {
        esFavorita = !esFavorita;
    }
}
