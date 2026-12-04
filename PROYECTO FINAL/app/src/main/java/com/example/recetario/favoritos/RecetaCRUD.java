package com.example.recetario.favoritos;

import com.example.recetario.datos.BaseDatos;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.BitmapFactory;

import java.util.ArrayList;
import java.util.List;

// Igual que en el proyecto de Favoritos. Antes era un @Dao de Room (interface),
// ahora es una clase que usa nuestra BaseDatos con la MISMA consulta.
public class RecetaCRUD {
    private BaseDatos baseDatos;

    public RecetaCRUD(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    // chip Recientes: la ultima que se puso favorita va primero
    public List<RecetaConPais> getFavoritasConPais() {
        return leerFavoritas("SELECT RECETAS.*, PAISES.GEN_PaisDeOrigen FROM RECETAS INNER JOIN PAISES ON RECETAS.GEN_Id = PAISES.GEN_Id WHERE REC_EsFavorita = 1 ORDER BY REC_FechaFavorita DESC, REC_Nombre", null);
    }

    // chip A-Z: por nombre
    public List<RecetaConPais> getFavoritasAlfabeto() {
        return leerFavoritas("SELECT RECETAS.*, PAISES.GEN_PaisDeOrigen FROM RECETAS INNER JOIN PAISES ON RECETAS.GEN_Id = PAISES.GEN_Id WHERE REC_EsFavorita = 1 ORDER BY REC_Nombre", null);
    }

    // buscador: por nombre o por pais, solo entre las favoritas
    public List<RecetaConPais> buscarFavoritas(String texto) {
        String patron = "%" + texto + "%";
        return leerFavoritas("SELECT RECETAS.*, PAISES.GEN_PaisDeOrigen FROM RECETAS INNER JOIN PAISES ON RECETAS.GEN_Id = PAISES.GEN_Id WHERE REC_EsFavorita = 1 AND (REC_Nombre LIKE ? OR GEN_PaisDeOrigen LIKE ?) ORDER BY REC_FechaFavorita DESC, REC_Nombre", new String[]{patron, patron});
    }

    // lo que antes estaba dentro de getFavoritasConPais, ahora lo usan las 3 consultas
    private List<RecetaConPais> leerFavoritas(String sql, String[] parametros) {
        List<RecetaConPais> lista = new ArrayList<>();
        SQLiteDatabase db = baseDatos.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, parametros);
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
            byte[] bytes = cursor.getBlob(cursor.getColumnIndexOrThrow("REC_Img"));
            if (bytes != null) {
                receta.imagen = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            }
            receta.imgRecurso = cursor.getString(cursor.getColumnIndexOrThrow("REC_ImgRecurso"));
            lista.add(receta);
        }
        cursor.close();
        return lista;
    }
}
