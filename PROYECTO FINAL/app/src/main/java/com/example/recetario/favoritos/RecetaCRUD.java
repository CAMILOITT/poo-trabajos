package com.example.recetario.favoritos;

import com.example.recetario.datos.BaseDatos;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

// Igual que en el proyecto de Favoritos. Antes era un @Dao de Room (interface),
// ahora es una clase que usa nuestra BaseDatos con la MISMA consulta.
public class RecetaCRUD {
    private BaseDatos baseDatos;

    public RecetaCRUD(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    public List<RecetaConPais> getFavoritasConPais() {
        List<RecetaConPais> lista = new ArrayList<>();
        SQLiteDatabase db = baseDatos.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT RECETAS.*, PAISES.GEN_PaisDeOrigen FROM RECETAS INNER JOIN PAISES ON RECETAS.GEN_Id = PAISES.GEN_Id WHERE REC_EsFavorita = 1", null);
        while (cursor.moveToNext()) {
            // lo que Room hacia solo con @ColumnInfo
            RecetaConPais receta = new RecetaConPais();
            receta.id = cursor.getInt(cursor.getColumnIndexOrThrow("REC_Id"));
            receta.nombre = cursor.getString(cursor.getColumnIndexOrThrow("REC_Nombre"));
            receta.descripcion = cursor.getString(cursor.getColumnIndexOrThrow("REC_Descripcion"));
            receta.dificultad = cursor.getString(cursor.getColumnIndexOrThrow("REC_Dificultad"));
            receta.tiempoEstimado = cursor.getInt(cursor.getColumnIndexOrThrow("REC_TiempoEstimado"));
            receta.numeroPorciones = cursor.getInt(cursor.getColumnIndexOrThrow("REC_NumeroPorciones"));
            receta.esDelUsuario = cursor.getInt(cursor.getColumnIndexOrThrow("REC_EsDelUsuario")) == 1;
            receta.esFavorita = cursor.getInt(cursor.getColumnIndexOrThrow("REC_EsFavorita")) == 1;
            receta.nombrePais = cursor.getString(cursor.getColumnIndexOrThrow("GEN_PaisDeOrigen"));
            lista.add(receta);
        }
        cursor.close();
        return lista;
    }
}
