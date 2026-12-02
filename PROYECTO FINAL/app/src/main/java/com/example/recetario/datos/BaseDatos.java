package com.example.recetario.datos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.recetario.modelo.Ingrediente;
import com.example.recetario.modelo.IngredienteReceta;
import com.example.recetario.modelo.Pais;
import com.example.recetario.modelo.Paso;
import com.example.recetario.modelo.Receta;
import com.example.recetario.modelo.UnidadMedida;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class BaseDatos extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "mi_cocina.db";
    private static final int VERSION_BD = 2; // 2 = scripts v1.2, si cambian los scripts subir a 3

    private Context context;

    public BaseDatos(Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
        this.context = context;
    }

    // se ejecuta cada vez que se abre la base
    @Override
    public void onConfigure(SQLiteDatabase conexion) {
        super.onConfigure(conexion);
        conexion.setForeignKeyConstraintsEnabled(true);
    }

    // se ejecuta una sola vez cuando la base no existe
    @Override
    public void onCreate(SQLiteDatabase conexion) {
        ejecutarScript(conexion, "mi_cocina_v1.2_tablas.sql");
        ejecutarScript(conexion, "mi_cocina_v1.2_datos.sql");
    }

    // se ejecuta cuando se sube la VERSION_BD
    @Override
    public void onUpgrade(SQLiteDatabase conexion, int versionVieja, int versionNueva) {
        // primero las hijas y luego las padres
        conexion.execSQL("DROP TABLE IF EXISTS EQUIPOS_PASOS");
        conexion.execSQL("DROP TABLE IF EXISTS INGREDIENTES_X_RECETAS");
        conexion.execSQL("DROP TABLE IF EXISTS PASOS");
        conexion.execSQL("DROP TABLE IF EXISTS RECETAS");
        conexion.execSQL("DROP TABLE IF EXISTS EQUIPOS_COCINA");
        conexion.execSQL("DROP TABLE IF EXISTS UNIDADES_MEDIDA");
        conexion.execSQL("DROP TABLE IF EXISTS INGREDIENTES");
        conexion.execSQL("DROP TABLE IF EXISTS PAISES");
        onCreate(conexion);
    }

    // lee el script de la carpeta assets y ejecuta sentencia por sentencia
    private void ejecutarScript(SQLiteDatabase conexion, String archivo) {
        try
        {
            BufferedReader lector = new BufferedReader(
                    new InputStreamReader(context.getAssets().open(archivo), "UTF-8"));
            StringBuilder texto = new StringBuilder();
            String linea;

            while ((linea = lector.readLine()) != null)
            {
                // las lineas de comentario no se copian
                if (linea.trim().startsWith("--"))
                {
                    continue;
                }
                texto.append(linea).append("\n");
            }
            lector.close();

            String[] sentencias = texto.toString().split(";");

            for (int i = 0; i < sentencias.length; i++)
            {
                String sentencia = sentencias[i].trim();
                String mayusculas = sentencia.toUpperCase();

                // onCreate ya tiene su propia transaccion por eso se saltan estas
                if (sentencia.isEmpty() || mayusculas.startsWith("PRAGMA")
                        || mayusculas.startsWith("BEGIN") || mayusculas.startsWith("COMMIT"))
                {
                    continue;
                }
                conexion.execSQL(sentencia);
            }
        }
        catch (IOException e)
        {
            Log.e("BaseDatos", "No se pudo leer el script " + archivo + " " + e.getMessage());
        }
    }

    public ArrayList<Pais> obtenerPaises() {
        ArrayList<Pais> listaPaises = new ArrayList<>();
        SQLiteDatabase conexion = getReadableDatabase();

        Cursor resultado = conexion.rawQuery("SELECT\n" +
        "    GEN_Id,\n" +
        "    GEN_PaisDeOrigen,\n" +
        "    GEN_RegionDeOrigen\n" +
        "FROM\n" +
        "    PAISES\n" +
        "ORDER BY\n" +
        "    GEN_PaisDeOrigen;", null);

        while (resultado.moveToNext())
        {
            int id = resultado.getInt(0);
            String paisDeOrigen = resultado.getString(1);
            String regionDeOrigen = resultado.getString(2);

            Pais pais = new Pais(id, paisDeOrigen, regionDeOrigen, new ArrayList<>());
            listaPaises.add(pais);
        }

        resultado.close();
        return listaPaises;
    }

    public ArrayList<Ingrediente> obtenerIngredientes() {
        ArrayList<Ingrediente> listaIngredientes = new ArrayList<>();
        SQLiteDatabase conexion = getReadableDatabase();

        Cursor resultado = conexion.rawQuery("SELECT\n" +
        "    ING_Id,\n" +
        "    ING_Nombre,\n" +
        "    ING_Tipo,\n" +
        "    ING_GramosProteinas,\n" +
        "    ING_GramosGrasas,\n" +
        "    ING_GramosCarbohidratos,\n" +
        "    ING_UnidadMedida\n" +
        "FROM\n" +
        "    INGREDIENTES\n" +
        "ORDER BY\n" +
        "    ING_Nombre;", null);

        while (resultado.moveToNext())
        {
            int id = resultado.getInt(0);
            String nombre = resultado.getString(1);
            String tipo = resultado.getString(2);
            float proteinas = resultado.getFloat(3);
            float grasas = resultado.getFloat(4);
            float carbohidratos = resultado.getFloat(5);
            String unidadMedida = resultado.getString(6);

            Ingrediente ingrediente = new Ingrediente(id, nombre, tipo, proteinas, grasas, carbohidratos, unidadMedida);
            listaIngredientes.add(ingrediente);
        }

        resultado.close();
        return listaIngredientes;
    }

    public ArrayList<UnidadMedida> obtenerUnidades() {
        ArrayList<UnidadMedida> listaUnidades = new ArrayList<>();
        SQLiteDatabase conexion = getReadableDatabase();

        Cursor resultado = conexion.rawQuery("SELECT\n" +
        "    UME_Id,\n" +
        "    UME_Codigo,\n" +
        "    UME_Nombre,\n" +
        "    UME_EquivalenciaGramos\n" +
        "FROM\n" +
        "    UNIDADES_MEDIDA\n" +
        "ORDER BY\n" +
        "    UME_Id;", null);

        while (resultado.moveToNext())
        {
            int id = resultado.getInt(0);
            String codigo = resultado.getString(1);
            String nombre = resultado.getString(2);
            float equivalenciaGramos = resultado.getFloat(3);

            UnidadMedida unidad = new UnidadMedida(id, codigo, nombre, equivalenciaGramos);
            listaUnidades.add(unidad);
        }

        resultado.close();
        return listaUnidades;
    }

    // guarda la receta con sus ingredientes y pasos
    // si algo falla no se guarda nada (transaccion), devuelve el id o -1
    public long guardarReceta(Receta receta) {
        SQLiteDatabase conexion = getWritableDatabase();
        SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd"); // v1.2 guarda asi para ordenar por fecha
        long idReceta = -1;

        conexion.beginTransaction();
        try
        {
            // 1. la receta
            ContentValues valoresReceta = new ContentValues();
            valoresReceta.put("GEN_Id", receta.getPais().getId());
            valoresReceta.put("REC_Nombre", receta.getNombre());
            valoresReceta.put("REC_Descripcion", receta.getDescripcion());
            valoresReceta.put("REC_Dificultad", receta.getDificultad());
            valoresReceta.put("REC_Fecha", formatoFecha.format(receta.getFecha()));
            // v1.2 solo acepta tiempos mayores a 0, si no se puso tiempo va vacio
            if (receta.getTiempoEstimado() > 0)
            {
                valoresReceta.put("REC_TiempoEstimado", receta.getTiempoEstimado());
            }
            else
            {
                valoresReceta.putNull("REC_TiempoEstimado");
            }
            valoresReceta.put("REC_NumeroPorciones", receta.getNumeroPorciones());
            valoresReceta.put("REC_EsDelUsuario", receta.getEsDelUsuario() ? 1 : 0);
            valoresReceta.put("REC_Valoracion", receta.getValoracion());
            valoresReceta.put("REC_EsFavorita", receta.getEsFavorita() ? 1 : 0);
            idReceta = conexion.insertOrThrow("RECETAS", null, valoresReceta);

            // 2. los ingredientes con el id de la receta nueva
            for (int i = 0; i < receta.getListaDeIngredientes().size(); i++)
            {
                IngredienteReceta item = receta.getListaDeIngredientes().get(i);
                ContentValues valoresIngrediente = new ContentValues();
                valoresIngrediente.put("REC_Id", idReceta);
                valoresIngrediente.put("ING_Id", item.getIngrediente().getId());
                valoresIngrediente.put("UME_Id", item.getUnidad().getId());
                valoresIngrediente.put("ixr_Cantidad", item.getCantidad());
                conexion.insertOrThrow("INGREDIENTES_X_RECETAS", null, valoresIngrediente);
            }

            // 3. los pasos
            for (int i = 0; i < receta.getListaDePasos().size(); i++)
            {
                Paso paso = receta.getListaDePasos().get(i);
                ContentValues valoresPaso = new ContentValues();
                valoresPaso.put("REC_Id", idReceta);
                valoresPaso.put("INS_Descripcion", paso.getDescripcion());
                valoresPaso.put("INS_URL", paso.getUrl());
                valoresPaso.put("INS_NumeroDePaso", paso.getNumeroDePaso());
                conexion.insertOrThrow("PASOS", null, valoresPaso);
            }

            conexion.setTransactionSuccessful(); // todo bien, se confirma
        }
        catch (SQLException e)
        {
            Log.e("BaseDatos", "No se pudo guardar la receta " + e.getMessage());
            idReceta = -1;
        }
        finally
        {
            conexion.endTransaction(); // sin setTransactionSuccessful se deshace todo
        }

        return idReceta;
    }
}
