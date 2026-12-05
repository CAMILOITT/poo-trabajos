package com.example.recetario.quecocino;

import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.database.sqlite.SQLiteDatabase;

import com.example.recetario.datos.BaseDatos;

import java.util.ArrayList;

public class QueCocinoDAO {

    //lo que se supone que hay en toda cocina
    private static final String SIN_BASICOS =
            "i.ING_Tipo NOT IN ('Especia', 'Grasa') AND i.ING_Nombre NOT IN ('Sal', 'Agua', 'Hielo')";

    private BaseDatos baseDatos;

    public QueCocinoDAO(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    //12 ingredientes mas usados
    public ArrayList<OpcionIngrediente> buscarIngredientes(String texto) {
        ArrayList<OpcionIngrediente> ingredientes = new ArrayList<>();
        String sql = "SELECT i.ING_Id, i.ING_Nombre, COUNT(x.REC_Id) AS usos "
                + "FROM INGREDIENTES i JOIN INGREDIENTES_X_RECETAS x ON i.ING_Id = x.ING_Id "
                + "WHERE i.ING_Nombre LIKE ? AND " + SIN_BASICOS + " "
                + "GROUP BY i.ING_Id, i.ING_Nombre "
                + "ORDER BY usos DESC, i.ING_Nombre "
                + "LIMIT 12";

        SQLiteDatabase db = baseDatos.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, new String[]{"%" + texto + "%"});
        while (cursor.moveToNext()) {
            ingredientes.add(new OpcionIngrediente(cursor.getInt(0),cursor.getString(1)));
        }
        cursor.close();
        return ingredientes;
    }

    //recetas que usan al menos uno de los ingredintes marcados
    public ArrayList<RecetaCoincidencia> buscarRecetas(ArrayList<Integer> idsMarcados) {
        ArrayList<RecetaCoincidencia> recetas = new ArrayList<>();
        if(idsMarcados.isEmpty()) {
            return recetas;
        }

        //arma "?" segun cuantos ingredientes se marcaron
        String signos = "";
        String[] parametros = new String[idsMarcados.size()];
        for(int i = 0; i < idsMarcados.size(); i++) {
                if(i >0) {
                    signos += ", ";
                }
                signos += "?";
                parametros[i] = String.valueOf(idsMarcados.get(i));
        }

        String sql = "SELECT r.REC_Id, r.REC_Nombre, r.REC_TiempoEstimado, r.REC_Dificultad, "
                + "r.REC_ImgRecurso, r.REC_EsFavorita, "
                + "SUM(CASE WHEN x.ING_Id IN (" + signos + ") THEN 1 ELSE 0 END) AS coincidencias, "
                + "COUNT(x.ING_Id) AS total, r.REC_Img "
                + "FROM RECETAS r "
                + "JOIN INGREDIENTES_X_RECETAS x ON r.REC_Id = x.REC_Id "
                + "JOIN INGREDIENTES i ON x.ING_Id = i.ING_Id "
                + "WHERE " + SIN_BASICOS + " "
                + "GROUP BY r.REC_Id "
                + "HAVING coincidencias > 0 "
                + "ORDER BY  coincidencias DESC, total ASC, r.REC_Nombre";

        SQLiteDatabase db = baseDatos.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, parametros);
        while(cursor.moveToNext()) {
            //foto tomada por el usuario (si no tiene queda null)
            byte[] bytes = cursor.getBlob(8);
            Bitmap imagen = null;
            if(bytes != null) {
                imagen = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            }
            recetas.add(new RecetaCoincidencia(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    imagen,
                    cursor.getInt(5) == 1,
                    cursor.getInt(6),
                    cursor.getInt(7)));
        }
        cursor.close();
        return recetas;
    }
}
