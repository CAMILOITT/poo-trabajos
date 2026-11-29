package com.example.recetario.modelo;

public class Ingrediente {

    private int Id;
    private String Nombre;
    private String Tipo;
    private float GramosProteinas;
    private float GramosGrasas;
    private float GramosCarbohidratos;
    private String UnidadMedida;

    public Ingrediente(int id, String nombre, String tipo, float gramosProteinas, float gramosGrasas, float gramosCarbohidratos, String unidadMedida) {
        this.Id = id;
        this.Nombre = nombre;
        this.Tipo = tipo;
        this.GramosProteinas = gramosProteinas;
        this.GramosGrasas = gramosGrasas;
        this.GramosCarbohidratos = gramosCarbohidratos;
        this.UnidadMedida = unidadMedida;
    }

    public int getId() {
        return Id;
    }

    public String getNombre() {
        return Nombre;
    }

    public String getTipo() {
        return Tipo;
    }

    public float getGramosProteinas() {
        return GramosProteinas;
    }

    public float getGramosGrasas() {
        return GramosGrasas;
    }

    public float getGramosCarbohidratos() {
        return GramosCarbohidratos;
    }

    public String getUnidadMedida() {
        return UnidadMedida;
    }

    public void setId(int id) {
        this.Id = id;
    }

    public void setNombre(String nombre) {
        this.Nombre = nombre;
    }

    public void setTipo(String tipo) {
        this.Tipo = tipo;
    }

    public void setGramosProteinas(float gramosProteinas) {
        this.GramosProteinas = gramosProteinas;
    }

    public void setGramosGrasas(float gramosGrasas) {
        this.GramosGrasas = gramosGrasas;
    }

    public void setGramosCarbohidratos(float gramosCarbohidratos) {
        this.GramosCarbohidratos = gramosCarbohidratos;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.UnidadMedida = unidadMedida;
    }

    // proteinas y carbohidratos = 4 kcal/g, grasas = 9 kcal/g
    public float calcularCaloriasPor100g() {
        return GramosProteinas * 4 + GramosCarbohidratos * 4 + GramosGrasas * 9;
    }

    // lo que se muestra en el Spinner
    @Override
    public String toString() {
        return Nombre;
    }
}
