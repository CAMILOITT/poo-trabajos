package com.example.recetario.favoritos;

// Igual que en el proyecto de Favoritos. Antes Room llenaba estos campos con @ColumnInfo,
// ahora los llena RecetaCRUD leyendo el Cursor con el mismo nombre de columna.
public class RecetaConPais {
    // REC_Id
    public int id;

    // REC_Nombre
    public String nombre;

    // REC_Descripcion
    public String descripcion;

    // REC_Dificultad
    public String dificultad;

    // REC_TiempoEstimado
    public int tiempoEstimado;

    // REC_NumeroPorciones
    public int numeroPorciones;

    // REC_EsDelUsuario
    public boolean esDelUsuario;

    // REC_EsFavorita
    public boolean esFavorita;

    // GEN_PaisDeOrigen
    public String nombrePais;
}
