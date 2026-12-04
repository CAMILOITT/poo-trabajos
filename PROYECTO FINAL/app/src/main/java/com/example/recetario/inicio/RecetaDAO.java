package com.example.recetario.inicio;

import com.example.recetario.datos.BaseDatos;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.example.recetario.modelo.Ingrediente;
import com.example.recetario.modelo.IngredienteReceta;
import com.example.recetario.modelo.Pais;
import com.example.recetario.modelo.Receta;
import com.example.recetario.modelo.UnidadMedida;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class RecetaDAO {
    private BaseDatos baseDatos;

    public RecetaDAO(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    public ArrayList<Receta> listarRecetas() {
        String sql = "SELECT r.*, p.GEN_PaisDeOrigen, p.GEN_RegionDeOrigen "
                + "FROM RECETAS r JOIN PAISES p ON r.GEN_Id = p.GEN_Id "
                + "ORDER BY r.REC_Nombre";
        return buscarRecetas(sql, null);
    }

    public ArrayList<Receta> buscarPorTexto(String texto){
        String sql = "SELECT r.*, p.GEN_PaisDeOrigen, p.GEN_RegionDeOrigen "
                + "FROM RECETAS r JOIN PAISES p ON r.GEN_Id = p.GEN_Id "
                + "WHERE r.REC_Nombre LIKE ? OR p.GEN_PaisDeOrigen LIKE ? "
                + "ORDER BY r.REC_Nombre";
        String patron = "%" + texto + "%";
        return buscarRecetas(sql, new String[] {patron,patron});
    }

    public ArrayList<Receta> listarMisRecetas() {
        String sql = "SELECT r.*, p.GEN_PaisDeOrigen, p.GEN_RegionDeOrigen "
                + "FROM RECETAS r JOIN PAISES p ON r.GEN_Id = p.GEN_Id "
                + "WHERE r.REC_EsDelUsuario = 1 "
                + "ORDER BY r.REC_Nombre";
        return buscarRecetas(sql, null);
    }

    public ArrayList<Receta> listarPorFecha() {
        String sql = "SELECT r.*, p.GEN_PaisDeOrigen, p.GEN_RegionDeOrigen "
                + "FROM RECETAS r JOIN PAISES p ON r.GEN_Id = p.GEN_Id "
                + "ORDER BY r.REC_Fecha DESC, r.REC_Nombre";
        return buscarRecetas(sql, null);
    }

    public ArrayList<Receta> listarPorPais() {
        String sql = "SELECT r.*, p.GEN_PaisDeOrigen, p.GEN_RegionDeOrigen "
                + "FROM RECETAS r JOIN PAISES p ON r.GEN_Id = p.GEN_Id "
                + "ORDER BY p.GEN_PaisDeOrigen, r.REC_Nombre";
        return buscarRecetas(sql, null);
    }

    // agregado al unir: pestaña Favoritos (mismo estilo que los de arriba)
    public ArrayList<Receta> listarFavoritas() {
        String sql = "SELECT r.*, p.GEN_PaisDeOrigen, p.GEN_RegionDeOrigen "
                + "FROM RECETAS r JOIN PAISES p ON r.GEN_Id = p.GEN_Id "
                + "WHERE r.REC_EsFavorita = 1 "
                + "ORDER BY r.REC_Nombre";
        return buscarRecetas(sql, null);
    }

    // agregado al unir: guarda el corazon de la tarjeta
    public void cambiarFavorita(int idReceta, boolean esFavorita) {
        SQLiteDatabase db = baseDatos.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("REC_EsFavorita", esFavorita ? 1 : 0);
        // cuando se marco, para mostrarla primero en Favoritos
        if (esFavorita) {
            valores.put("REC_FechaFavorita", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        } else {
            valores.putNull("REC_FechaFavorita");
        }
        db.update("RECETAS", valores, "REC_Id = ?", new String[]{String.valueOf(idReceta)});
    }

    private ArrayList<Receta> buscarRecetas(String sql, String[] parametros) {
        ArrayList<Receta> recetas = new ArrayList<>();
        SQLiteDatabase db = baseDatos.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, parametros);
        while(cursor.moveToNext()) {
            Receta receta = crearReceta(cursor);
            receta.setListaDeIngredientes(buscarIngredientes(receta.getId()));
            recetas.add(receta);
        }
        cursor.close();
        return recetas;
    }

    private ArrayList<IngredienteReceta> buscarIngredientes(int idReceta){
        ArrayList<IngredienteReceta> ingredientes = new ArrayList<>();
        String sql = "SELECT i.*, u.*, x.ixr_Cantidad "
                + "FROM INGREDIENTES_X_RECETAS x "
                + "JOIN INGREDIENTES i ON x.ING_Id = i.ING_Id "
                + "JOIN UNIDADES_MEDIDA u ON x.UME_Id = u.UME_Id "
                + "WHERE x.REC_Id = ?";
        SQLiteDatabase db = baseDatos.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(idReceta)});
        while (cursor.moveToNext()) {
            ingredientes.add(crearIngredienteReceta(cursor));
        }
        cursor.close();
        return ingredientes;
    }

    private Receta crearReceta(Cursor cursor) {
        Pais pais = new Pais(
            cursor.getInt(cursor.getColumnIndexOrThrow("GEN_Id")),
            cursor.getString(cursor.getColumnIndexOrThrow("GEN_PaisDeOrigen")),
            cursor.getString(cursor.getColumnIndexOrThrow("GEN_RegionDeOrigen")),
            new ArrayList<>());
        return new Receta(
                cursor.getInt(cursor.getColumnIndexOrThrow("REC_Id")),
                cursor.getString(cursor.getColumnIndexOrThrow("REC_Nombre")),
                cursor.getString(cursor.getColumnIndexOrThrow("REC_Descripcion")),
                cursor.getString(cursor.getColumnIndexOrThrow("REC_Dificultad")),
                convertirFecha(cursor.getString(cursor.getColumnIndexOrThrow("REC_Fecha"))),
                cursor.getInt(cursor.getColumnIndexOrThrow("REC_TiempoEstimado")),
                convertirImagen(cursor.getBlob(cursor.getColumnIndexOrThrow("REC_Img"))),
                cursor.getString(cursor.getColumnIndexOrThrow("REC_ImgRecurso")),
                cursor.getInt(cursor.getColumnIndexOrThrow("REC_NumeroPorciones")),
                cursor.getInt(cursor.getColumnIndexOrThrow("REC_EsDelUsuario")) == 1,
                cursor.getInt(cursor.getColumnIndexOrThrow("REC_Valoracion")),
                cursor.getInt(cursor.getColumnIndexOrThrow("REC_EsFavorita")) == 1,
                pais,
                new ArrayList<>(),
                new ArrayList<>());

        }

    private IngredienteReceta crearIngredienteReceta(Cursor cursor) {
        Ingrediente ingrediente = new Ingrediente(
                cursor.getInt(cursor.getColumnIndexOrThrow("ING_Id")),
                cursor.getString(cursor.getColumnIndexOrThrow("ING_Nombre")),
                cursor.getString(cursor.getColumnIndexOrThrow("ING_Tipo")),
                cursor.getFloat(cursor.getColumnIndexOrThrow("ING_GramosProteinas")),
                cursor.getFloat(cursor.getColumnIndexOrThrow("ING_GramosGrasas")),
                cursor.getFloat(cursor.getColumnIndexOrThrow("ING_GramosCarbohidratos")),
                cursor.getString(cursor.getColumnIndexOrThrow("ING_UnidadMedida")));
        UnidadMedida unidad = new UnidadMedida(
                cursor.getInt(cursor.getColumnIndexOrThrow("UME_Id")),
                cursor.getString(cursor.getColumnIndexOrThrow("UME_Codigo")),
                cursor.getString(cursor.getColumnIndexOrThrow("UME_Nombre")),
                cursor.getFloat(cursor.getColumnIndexOrThrow("UME_EquivalenciaGramos")));
        return new IngredienteReceta(ingrediente, unidad,
                cursor.getFloat(cursor.getColumnIndexOrThrow("ixr_Cantidad")));

    }
    private Date convertirFecha(String texto) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(texto);
        } catch (ParseException e) {
            return null;
        }
    }

    // la foto del usuario viene en REC_Img como bytes
    private Bitmap convertirImagen(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }
}
