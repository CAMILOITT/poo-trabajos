package com.example.recetario.modelo;

import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.Date;

public class Receta {

    private int Id;
    private String Nombre;
    private String Descripcion;
    private String Dificultad;
    private Date Fecha;
    private int TiempoEstimado;
    private Bitmap Imagen;
    private String ImgRecurso;
    private int NumeroPorciones;
    private boolean EsDelUsuario;
    private int Valoracion;
    private boolean EsFavorita;
    private Pais Pais;
    private ArrayList<IngredienteReceta> ListaDeIngredientes;
    private ArrayList<Paso> ListaDePasos;

    public Receta(int id, String nombre, String descripcion, String dificultad, Date fecha, int tiempoEstimado, Bitmap imagen, String imgRecurso, int numeroPorciones, boolean esDelUsuario, int valoracion, boolean esFavorita, Pais pais, ArrayList<IngredienteReceta> listaDeIngredientes, ArrayList<Paso> listaDePasos) {
        this.Id = id;
        this.Nombre = nombre;
        this.Descripcion = descripcion;
        this.Dificultad = dificultad;
        this.Fecha = fecha;
        this.TiempoEstimado = tiempoEstimado;
        this.Imagen = imagen;
        this.ImgRecurso = imgRecurso;
        this.NumeroPorciones = numeroPorciones;
        this.EsDelUsuario = esDelUsuario;
        this.Valoracion = valoracion;
        this.EsFavorita = esFavorita;
        this.Pais = pais;
        this.ListaDeIngredientes = listaDeIngredientes;
        this.ListaDePasos = listaDePasos;
    }

    public int getId() {
        return Id;
    }

    public String getNombre() {
        return Nombre;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public String getDificultad() {
        return Dificultad;
    }

    public Date getFecha() {
        return Fecha;
    }

    public int getTiempoEstimado() {
        return TiempoEstimado;
    }

    public Bitmap getImagen() {
        return Imagen;
    }

    public String getImgRecurso() {
        return ImgRecurso;
    }

    public int getNumeroPorciones() {
        return NumeroPorciones;
    }

    public boolean getEsDelUsuario() {
        return EsDelUsuario;
    }

    public int getValoracion() {
        return Valoracion;
    }

    public boolean getEsFavorita() {
        return EsFavorita;
    }

    public Pais getPais() {
        return Pais;
    }

    public ArrayList<IngredienteReceta> getListaDeIngredientes() {
        return ListaDeIngredientes;
    }

    public ArrayList<Paso> getListaDePasos() {
        return ListaDePasos;
    }

    public void setId(int id) {
        this.Id = id;
    }

    public void setNombre(String nombre) {
        this.Nombre = nombre;
    }

    public void setDescripcion(String descripcion) {
        this.Descripcion = descripcion;
    }

    public void setDificultad(String dificultad) {
        this.Dificultad = dificultad;
    }

    public void setFecha(Date fecha) {
        this.Fecha = fecha;
    }

    public void setTiempoEstimado(int tiempoEstimado) {
        this.TiempoEstimado = tiempoEstimado;
    }

    public void setImagen(Bitmap imagen) {
        this.Imagen = imagen;
    }

    public void setImgRecurso(String imgRecurso) {
        this.ImgRecurso = imgRecurso;
    }

    public void setNumeroPorciones(int numeroPorciones) {
        this.NumeroPorciones = numeroPorciones;
    }

    public void setEsDelUsuario(boolean esDelUsuario) {
        this.EsDelUsuario = esDelUsuario;
    }

    public void setValoracion(int valoracion) {
        this.Valoracion = valoracion;
    }

    public void setEsFavorita(boolean esFavorita) {
        this.EsFavorita = esFavorita;
    }

    public void setPais(Pais pais) {
        this.Pais = pais;
    }

    public void setListaDeIngredientes(ArrayList<IngredienteReceta> listaDeIngredientes) {
        this.ListaDeIngredientes = listaDeIngredientes;
    }

    public void setListaDePasos(ArrayList<Paso> listaDePasos) {
        this.ListaDePasos = listaDePasos;
    }

    public void agregarIngrediente(IngredienteReceta ingrediente) {
        ListaDeIngredientes.add(ingrediente);
    }

    public void agregarPaso(Paso paso) {
        ListaDePasos.add(paso);
    }

    // valoracion: -1 = no me gusta, 0 = sin valorar, 1 = me gusta
    public void valorar(int valoracion) {
        if (valoracion >= -1 && valoracion <= 1) {
            Valoracion = valoracion;
        }
    }

    public void cambiarFavorita() {
        EsFavorita = !EsFavorita;
    }

    public float calcularTotalProteinas() {
        float total = 0;
        for (IngredienteReceta i : ListaDeIngredientes) {
            total += i.calcularProteinas();
        }
        return total;
    }

    public float calcularTotalGrasas() {
        float total = 0;
        for (IngredienteReceta i : ListaDeIngredientes) {
            total += i.calcularGrasas();
        }
        return total;
    }

    public float calcularTotalCarbohidratos() {
        float total = 0;
        for (IngredienteReceta i : ListaDeIngredientes) {
            total += i.calcularCarbohidratos();
        }
        return total;
    }

    public float calcularCaloriasTotales() {
        float total = 0;
        for (IngredienteReceta i : ListaDeIngredientes) {
            total += i.calcularCalorias();
        }
        return total;
    }

    public float calcularCaloriasPorPorcion() {
        if (NumeroPorciones <= 0) {
            return 0;
        }
        return calcularCaloriasTotales() / NumeroPorciones;
    }
}
