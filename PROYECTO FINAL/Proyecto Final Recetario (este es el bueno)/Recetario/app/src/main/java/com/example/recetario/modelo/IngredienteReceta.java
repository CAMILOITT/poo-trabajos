package com.example.recetario.modelo;

public class IngredienteReceta {

    private Ingrediente Ingrediente;
    private UnidadMedida Unidad;
    private float Cantidad;

    public IngredienteReceta(Ingrediente ingrediente, UnidadMedida unidad, float cantidad) {
        this.Ingrediente = ingrediente;
        this.Unidad = unidad;
        this.Cantidad = cantidad;
    }

    public Ingrediente getIngrediente() {
        return Ingrediente;
    }

    public UnidadMedida getUnidad() {
        return Unidad;
    }

    public float getCantidad() {
        return Cantidad;
    }

    public void setIngrediente(Ingrediente ingrediente) {
        this.Ingrediente = ingrediente;
    }

    public void setUnidad(UnidadMedida unidad) {
        this.Unidad = unidad;
    }

    public void setCantidad(float cantidad) {
        this.Cantidad = cantidad;
    }

    public float calcularGramos() {
        return Unidad.convertirAGramos(Cantidad);
    }

    // los macros del ingrediente estan por cada 100 g
    public float calcularProteinas() {
        return calcularGramos() * Ingrediente.getGramosProteinas() / 100;
    }

    public float calcularGrasas() {
        return calcularGramos() * Ingrediente.getGramosGrasas() / 100;
    }

    public float calcularCarbohidratos() {
        return calcularGramos() * Ingrediente.getGramosCarbohidratos() / 100;
    }

    public float calcularCalorias() {
        return calcularGramos() * Ingrediente.calcularCaloriasPor100g() / 100;
    }
}
