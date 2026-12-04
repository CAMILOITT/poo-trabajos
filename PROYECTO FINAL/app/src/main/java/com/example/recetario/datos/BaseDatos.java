package com.example.recetario.datos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import com.example.recetario.modelo.EquipoCocina;
import com.example.recetario.modelo.EquipoPaso;
import com.example.recetario.modelo.Ingrediente;
import com.example.recetario.modelo.IngredienteReceta;
import com.example.recetario.modelo.Pais;
import com.example.recetario.modelo.Paso;
import com.example.recetario.modelo.Receta;
import com.example.recetario.modelo.UnidadMedida;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class BaseDatos extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "mi_cocina.db";
    private static final int VERSION_BD = 4; // 4 = scripts v1.2 + REC_FechaFavorita + REC_ImgRecurso, si cambian los scripts subir a 5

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
            // la foto que tomo o eligio el usuario
            if (receta.getImagen() != null)
            {
                valoresReceta.put("REC_Img", convertirABytes(receta.getImagen()));
            }
            valoresReceta.put("REC_ImgRecurso", receta.getImgRecurso());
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

    // ===== Detalle receta =====

    // una receta completa: pais, ingredientes y pasos (con sus equipos)
    public Receta obtenerReceta(int idReceta) {
        SQLiteDatabase conexion = getReadableDatabase();
        SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
        Receta receta = null;

        Cursor resultado = conexion.rawQuery("SELECT\n" +
        "    R.REC_Id,\n" +
        "    R.REC_Nombre,\n" +
        "    R.REC_Descripcion,\n" +
        "    R.REC_Dificultad,\n" +
        "    R.REC_Fecha,\n" +
        "    R.REC_TiempoEstimado,\n" +
        "    R.REC_NumeroPorciones,\n" +
        "    R.REC_EsDelUsuario,\n" +
        "    R.REC_Valoracion,\n" +
        "    R.REC_EsFavorita,\n" +
        "    P.GEN_Id,\n" +
        "    P.GEN_PaisDeOrigen,\n" +
        "    P.GEN_RegionDeOrigen,\n" +
        "    R.REC_Img,\n" +
        "    R.REC_ImgRecurso\n" +
        "FROM\n" +
        "    RECETAS R\n" +
        "    INNER JOIN PAISES P ON R.GEN_Id = P.GEN_Id\n" +
        "WHERE\n" +
        "    R.REC_Id = ?;", new String[]{String.valueOf(idReceta)});

        if (resultado.moveToNext())
        {
            Date fecha = null;
            try
            {
                fecha = formatoFecha.parse(resultado.getString(4));
            }
            catch (ParseException e)
            {
                Log.e("BaseDatos", "Fecha mal escrita en la receta " + idReceta);
            }

            Pais pais = new Pais(resultado.getInt(10), resultado.getString(11), resultado.getString(12), new ArrayList<>());

            receta = new Receta(resultado.getInt(0), resultado.getString(1), resultado.getString(2),
                    resultado.getString(3), fecha, resultado.getInt(5), convertirABitmap(resultado.getBlob(13)),
                    resultado.getString(14), resultado.getInt(6),
                    resultado.getInt(7) == 1, resultado.getInt(8), resultado.getInt(9) == 1, pais,
                    obtenerIngredientesDeReceta(conexion, idReceta), obtenerPasosDeReceta(conexion, idReceta));
        }

        resultado.close();
        return receta;
    }

    private ArrayList<IngredienteReceta> obtenerIngredientesDeReceta(SQLiteDatabase conexion, int idReceta) {
        ArrayList<IngredienteReceta> listaIngredientes = new ArrayList<>();

        Cursor resultado = conexion.rawQuery("SELECT\n" +
        "    I.ING_Id,\n" +
        "    I.ING_Nombre,\n" +
        "    I.ING_Tipo,\n" +
        "    I.ING_GramosProteinas,\n" +
        "    I.ING_GramosGrasas,\n" +
        "    I.ING_GramosCarbohidratos,\n" +
        "    I.ING_UnidadMedida,\n" +
        "    U.UME_Id,\n" +
        "    U.UME_Codigo,\n" +
        "    U.UME_Nombre,\n" +
        "    U.UME_EquivalenciaGramos,\n" +
        "    X.ixr_Cantidad\n" +
        "FROM\n" +
        "    INGREDIENTES_X_RECETAS X\n" +
        "    INNER JOIN INGREDIENTES I ON X.ING_Id = I.ING_Id\n" +
        "    INNER JOIN UNIDADES_MEDIDA U ON X.UME_Id = U.UME_Id\n" +
        "WHERE\n" +
        "    X.REC_Id = ?;", new String[]{String.valueOf(idReceta)});

        while (resultado.moveToNext())
        {
            Ingrediente ingrediente = new Ingrediente(resultado.getInt(0), resultado.getString(1), resultado.getString(2),
                    resultado.getFloat(3), resultado.getFloat(4), resultado.getFloat(5), resultado.getString(6));
            UnidadMedida unidad = new UnidadMedida(resultado.getInt(7), resultado.getString(8),
                    resultado.getString(9), resultado.getFloat(10));
            float cantidad = resultado.getFloat(11);

            listaIngredientes.add(new IngredienteReceta(ingrediente, unidad, cantidad));
        }

        resultado.close();
        return listaIngredientes;
    }

    private ArrayList<Paso> obtenerPasosDeReceta(SQLiteDatabase conexion, int idReceta) {
        ArrayList<Paso> listaPasos = new ArrayList<>();

        Cursor resultado = conexion.rawQuery("SELECT\n" +
        "    INS_Id,\n" +
        "    INS_Descripcion,\n" +
        "    INS_URL,\n" +
        "    INS_NumeroDePaso\n" +
        "FROM\n" +
        "    PASOS\n" +
        "WHERE\n" +
        "    REC_Id = ?\n" +
        "ORDER BY\n" +
        "    INS_NumeroDePaso;", new String[]{String.valueOf(idReceta)});

        while (resultado.moveToNext())
        {
            int id = resultado.getInt(0);
            Paso paso = new Paso(id, resultado.getString(1), resultado.getString(2), resultado.getInt(3),
                    obtenerEquiposDePaso(conexion, id));
            listaPasos.add(paso);
        }

        resultado.close();
        return listaPasos;
    }

    // los equipos de cocina de un paso, se guardan para no perderlos al editar
    private ArrayList<EquipoPaso> obtenerEquiposDePaso(SQLiteDatabase conexion, int idPaso) {
        ArrayList<EquipoPaso> listaEquipos = new ArrayList<>();

        Cursor resultado = conexion.rawQuery("SELECT\n" +
        "    E.IMP_Id,\n" +
        "    E.IMP_Nombre,\n" +
        "    E.IMP_Tipo,\n" +
        "    X.EOP_Cantidad,\n" +
        "    X.EOP_UM_Tiempo\n" +
        "FROM\n" +
        "    EQUIPOS_PASOS X\n" +
        "    INNER JOIN EQUIPOS_COCINA E ON X.IMP_Id = E.IMP_Id\n" +
        "WHERE\n" +
        "    X.INS_Id = ?;", new String[]{String.valueOf(idPaso)});

        while (resultado.moveToNext())
        {
            EquipoCocina equipo = new EquipoCocina(resultado.getInt(0), resultado.getString(1), resultado.getString(2));
            listaEquipos.add(new EquipoPaso(equipo, resultado.getInt(3), resultado.getString(4)));
        }

        resultado.close();
        return listaEquipos;
    }

    // me gusta = 1, no me gusta = -1, sin valorar = 0
    public void guardarValoracion(int idReceta, int valoracion) {
        SQLiteDatabase conexion = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("REC_Valoracion", valoracion);
        conexion.update("RECETAS", valores, "REC_Id = ?", new String[]{String.valueOf(idReceta)});
    }

    public void cambiarFavorita(int idReceta, boolean esFavorita) {
        SQLiteDatabase conexion = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("REC_EsFavorita", esFavorita ? 1 : 0);
        // se guarda cuando se marco para mostrarla primero en Favoritos
        if (esFavorita)
        {
            SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            valores.put("REC_FechaFavorita", formatoFecha.format(new Date()));
        }
        else
        {
            valores.putNull("REC_FechaFavorita");
        }
        conexion.update("RECETAS", valores, "REC_Id = ?", new String[]{String.valueOf(idReceta)});
    }

    // guarda los cambios de una receta que ya existe (editar y deshacer cambios)
    // la valoracion y la favorita no se tocan, esas cambian con sus botones
    public boolean actualizarReceta(Receta receta) {
        SQLiteDatabase conexion = getWritableDatabase();
        SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
        String[] id = new String[]{String.valueOf(receta.getId())};
        boolean exito = false;

        conexion.beginTransaction();
        try
        {
            // 1. los datos de la receta
            ContentValues valoresReceta = new ContentValues();
            valoresReceta.put("GEN_Id", receta.getPais().getId());
            valoresReceta.put("REC_Nombre", receta.getNombre());
            valoresReceta.put("REC_Descripcion", receta.getDescripcion());
            valoresReceta.put("REC_Dificultad", receta.getDificultad());
            valoresReceta.put("REC_Fecha", formatoFecha.format(receta.getFecha()));
            if (receta.getTiempoEstimado() > 0)
            {
                valoresReceta.put("REC_TiempoEstimado", receta.getTiempoEstimado());
            }
            else
            {
                valoresReceta.putNull("REC_TiempoEstimado");
            }
            valoresReceta.put("REC_NumeroPorciones", receta.getNumeroPorciones());
            // la foto tambien se puede cambiar o quitar al editar
            if (receta.getImagen() != null)
            {
                valoresReceta.put("REC_Img", convertirABytes(receta.getImagen()));
            }
            else
            {
                valoresReceta.putNull("REC_Img");
            }
            valoresReceta.put("REC_ImgRecurso", receta.getImgRecurso());
            conexion.update("RECETAS", valoresReceta, "REC_Id = ?", id);

            // 2. se borran los ingredientes y pasos viejos (EQUIPOS_PASOS se borra en cascada)
            conexion.delete("INGREDIENTES_X_RECETAS", "REC_Id = ?", id);
            conexion.delete("PASOS", "REC_Id = ?", id);

            // 3. se vuelven a guardar como estan ahora
            for (int i = 0; i < receta.getListaDeIngredientes().size(); i++)
            {
                IngredienteReceta item = receta.getListaDeIngredientes().get(i);
                ContentValues valoresIngrediente = new ContentValues();
                valoresIngrediente.put("REC_Id", receta.getId());
                valoresIngrediente.put("ING_Id", item.getIngrediente().getId());
                valoresIngrediente.put("UME_Id", item.getUnidad().getId());
                valoresIngrediente.put("ixr_Cantidad", item.getCantidad());
                conexion.insertOrThrow("INGREDIENTES_X_RECETAS", null, valoresIngrediente);
            }

            for (int i = 0; i < receta.getListaDePasos().size(); i++)
            {
                Paso paso = receta.getListaDePasos().get(i);
                ContentValues valoresPaso = new ContentValues();
                valoresPaso.put("REC_Id", receta.getId());
                valoresPaso.put("INS_Descripcion", paso.getDescripcion());
                valoresPaso.put("INS_URL", paso.getUrl());
                valoresPaso.put("INS_NumeroDePaso", paso.getNumeroDePaso());
                long idPaso = conexion.insertOrThrow("PASOS", null, valoresPaso);

                // los equipos que tenia el paso
                for (int j = 0; j < paso.getListaDeEquipos().size(); j++)
                {
                    EquipoPaso equipo = paso.getListaDeEquipos().get(j);
                    ContentValues valoresEquipo = new ContentValues();
                    valoresEquipo.put("INS_Id", idPaso);
                    valoresEquipo.put("IMP_Id", equipo.getEquipo().getId());
                    valoresEquipo.put("EOP_Cantidad", equipo.getCantidad());
                    valoresEquipo.put("EOP_UM_Tiempo", equipo.getUmTiempo());
                    conexion.insertOrThrow("EQUIPOS_PASOS", null, valoresEquipo);
                }
            }

            conexion.setTransactionSuccessful(); // todo bien, se confirma
            exito = true;
        }
        catch (SQLException e)
        {
            Log.e("BaseDatos", "No se pudo actualizar la receta " + e.getMessage());
        }
        finally
        {
            conexion.endTransaction();
        }

        return exito;
    }

    // ===== fotos =====

    // la foto se guarda en REC_Img como los bytes de un JPG
    private byte[] convertirABytes(Bitmap imagen) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        imagen.compress(Bitmap.CompressFormat.JPEG, 80, salida);
        return salida.toByteArray();
    }

    // si la receta no tiene foto el BLOB viene vacio (null)
    private Bitmap convertirABitmap(byte[] bytes) {
        if (bytes == null)
        {
            return null;
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }
}
