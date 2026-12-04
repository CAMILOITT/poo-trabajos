package com.example.recetario.crearreceta;

import com.example.recetario.datos.BaseDatos;

import com.example.recetario.R;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.recetario.modelo.Ingrediente;
import com.example.recetario.modelo.IngredienteReceta;
import com.example.recetario.modelo.Pais;
import com.example.recetario.modelo.Paso;
import com.example.recetario.modelo.Receta;
import com.example.recetario.modelo.UnidadMedida;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Date;

public class CraerRecetasActivity extends AppCompatActivity {

    private static final int CAMARA = 1; // codigos para saber de donde se volvio
    private static final int GALERIA = 2;

    private BaseDatos bd;
    private Spinner spnPais, spnUnidad;
    private AutoCompleteTextView txtIngrediente; // lista desplegable que tambien busca
    private ImageButton btnVolver;
    private Button btnMenos, btnMas, btnAgregarIngrediente, btnAgregarPaso, btnGuardar;
    private TextView lblPorciones, lblTotal;
    private EditText txtNombre, txtDescripcion, txtCantidad, txtPaso;
    private LinearLayout layIngredientes, layPasos, laySinFoto;
    private FrameLayout layFoto;
    private ImageView imgFoto;
    private Button btnTomarFoto, btnGaleria, btnCambiarFoto;

    private int porciones = 1;
    private Receta receta; // la receta que se va armando en pantalla
    private ArrayList<Ingrediente> listaIngredientes; // todos los ingredientes de la base
    private Ingrediente ingredienteElegido; // el que se eligio en la lista
    private int idEditar = -1; // si viene desde Detalle receta es el id de la receta, si no -1
    private File archivoFoto; // donde la camara deja la foto

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_craer_recetas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // tambien el teclado, para que no tape lo que se escribe en los pasos
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bd = new BaseDatos(this);

        spnPais = findViewById(R.id.spnPais);
        txtIngrediente = findViewById(R.id.txtIngrediente);
        spnUnidad = findViewById(R.id.spnUnidad);
        btnVolver = findViewById(R.id.btnVolver);
        btnMenos = findViewById(R.id.btnMenos);
        btnMas = findViewById(R.id.btnMas);
        btnAgregarIngrediente = findViewById(R.id.btnAgregarIngrediente);
        btnAgregarPaso = findViewById(R.id.btnAgregarPaso);
        btnGuardar = findViewById(R.id.btnGuardar);
        lblPorciones = findViewById(R.id.lblPorciones);
        lblTotal = findViewById(R.id.lblTotal);
        txtNombre = findViewById(R.id.txtNombre);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        txtCantidad = findViewById(R.id.txtCantidad);
        txtPaso = findViewById(R.id.txtPaso);
        layIngredientes = findViewById(R.id.layIngredientes);
        layPasos = findViewById(R.id.layPasos);
        layFoto = findViewById(R.id.layFoto);
        laySinFoto = findViewById(R.id.laySinFoto);
        imgFoto = findViewById(R.id.imgFoto);
        btnTomarFoto = findViewById(R.id.btnTomarFoto);
        btnGaleria = findViewById(R.id.btnGaleria);
        btnCambiarFoto = findViewById(R.id.btnCambiarFoto);
        layFoto.setClipToOutline(true); // la foto con las esquinas redondas
        archivoFoto = new File(new File(getCacheDir(), "fotos"), "foto_receta.jpg");

        // receta vacia, se llena con lo que agrega el usuario
        receta = crearRecetaVacia();

        cargarSpinners();

        // si se abrio desde el boton Editar se carga la receta
        idEditar = getIntent().getIntExtra("idReceta", -1);
        if (idEditar != -1)
        {
            cargarRecetaParaEditar();
        }

        btnVolver.setOnClickListener(v -> finish());
        btnMas.setOnClickListener(v -> cambiarPorciones(1));
        btnMenos.setOnClickListener(v -> cambiarPorciones(-1));
        btnAgregarIngrediente.setOnClickListener(v -> agregarIngrediente());
        btnAgregarPaso.setOnClickListener(v -> agregarPaso());
        btnGuardar.setOnClickListener(v -> guardarReceta());
        btnTomarFoto.setOnClickListener(v -> tomarFoto());
        btnGaleria.setOnClickListener(v -> elegirDeGaleria());
        btnCambiarFoto.setOnClickListener(v -> cambiarFoto());

        // al elegir de la lista se guarda cual fue
        txtIngrediente.setOnItemClickListener((parent, vista, posicion, id) -> {
            ingredienteElegido = (Ingrediente) parent.getItemAtPosition(posicion);
        });

        // al tocar el campo se despliega toda la lista para arrastrar
        txtIngrediente.setOnClickListener(v -> txtIngrediente.showDropDown());

        actualizarTotal();
        mostrarFoto();
    }

    // llena los 3 Spinners con los catalogos de la base
    private void cargarSpinners() {
        ArrayAdapter<Pais> adPais = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, bd.obtenerPaises());
        adPais.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnPais.setAdapter(adPais);

        listaIngredientes = bd.obtenerIngredientes();
        ArrayAdapter<Ingrediente> adIngrediente = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, listaIngredientes);
        txtIngrediente.setAdapter(adIngrediente);

        ArrayAdapter<UnidadMedida> adUnidad = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, bd.obtenerUnidades());
        adUnidad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnUnidad.setAdapter(adUnidad);
    }

    // suma o resta porciones, nunca menos de 1
    private void cambiarPorciones(int cambio) {
        porciones = porciones + cambio;
        if (porciones < 1)
        {
            porciones = 1;
        }
        lblPorciones.setText(String.valueOf(porciones));
        receta.setNumeroPorciones(porciones);
        actualizarTotal();
    }

    private void agregarIngrediente() {
        String textoCantidad = txtCantidad.getText().toString().trim();

        // se valida antes de agregar
        if (textoCantidad.isEmpty())
        {
            Toast.makeText(this, "Escribe la cantidad", Toast.LENGTH_SHORT).show();
            return;
        }

        float cantidad;
        try
        {
            cantidad = Float.parseFloat(textoCantidad);
        }
        catch (NumberFormatException e)
        {
            Toast.makeText(this, "La cantidad no es un numero valido", Toast.LENGTH_SHORT).show();
            return;
        }

        if (cantidad <= 0)
        {
            Toast.makeText(this, "La cantidad debe ser mayor a 0", Toast.LENGTH_SHORT).show();
            return;
        }

        Ingrediente ingrediente = buscarIngrediente(txtIngrediente.getText().toString());
        if (ingrediente == null)
        {
            Toast.makeText(this, "Busca y elige un ingrediente de la lista", Toast.LENGTH_SHORT).show();
            return;
        }

        UnidadMedida unidad = (UnidadMedida) spnUnidad.getSelectedItem();

        // no se repite el mismo ingrediente en la receta
        for (int i = 0; i < receta.getListaDeIngredientes().size(); i++)
        {
            if (receta.getListaDeIngredientes().get(i).getIngrediente().getId() == ingrediente.getId())
            {
                Toast.makeText(this, ingrediente.getNombre() + " ya esta en la receta", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        IngredienteReceta item = new IngredienteReceta(ingrediente, unidad, cantidad);
        receta.agregarIngrediente(item);
        mostrarIngrediente(item);

        txtCantidad.setText("");
        txtIngrediente.setText("", false);
        ingredienteElegido = null;
        actualizarTotal();
    }

    // fila en pantalla con item_ingrediente.xml
    private void mostrarIngrediente(IngredienteReceta item) {
        View fila = getLayoutInflater().inflate(R.layout.item_ingrediente, layIngredientes, false);
        TextView lblNombreIngrediente = fila.findViewById(R.id.lblNombreIngrediente);
        TextView lblCantidadIngrediente = fila.findViewById(R.id.lblCantidadIngrediente);
        ImageButton btnQuitarIngrediente = fila.findViewById(R.id.btnQuitarIngrediente);

        lblNombreIngrediente.setText(item.getIngrediente().getNombre());
        lblCantidadIngrediente.setText(formatearCantidad(item.getCantidad()) + " " + item.getUnidad().getCodigo());

        btnQuitarIngrediente.setOnClickListener(v -> {
            receta.getListaDeIngredientes().remove(item);
            layIngredientes.removeView(fila);
            actualizarTotal();
        });

        layIngredientes.addView(fila);
    }

    private void agregarPaso() {
        String texto = txtPaso.getText().toString().trim();

        if (texto.isEmpty())
        {
            Toast.makeText(this, "Escribe el paso", Toast.LENGTH_SHORT).show();
            return;
        }

        int numero = receta.getListaDePasos().size() + 1;
        Paso paso = new Paso(0, texto, "", numero, new ArrayList<>());
        receta.agregarPaso(paso);
        mostrarPaso(paso);

        txtPaso.setText("");
    }

    // fila en pantalla con item_paso.xml
    private void mostrarPaso(Paso paso) {
        View fila = getLayoutInflater().inflate(R.layout.item_paso, layPasos, false);
        TextView lblNumeroPaso = fila.findViewById(R.id.lblNumeroPaso);
        TextView lblTextoPaso = fila.findViewById(R.id.lblTextoPaso);
        ImageButton btnQuitarPaso = fila.findViewById(R.id.btnQuitarPaso);

        lblNumeroPaso.setText(String.valueOf(paso.getNumeroDePaso()));
        lblTextoPaso.setText(paso.getDescripcion());

        btnQuitarPaso.setOnClickListener(v -> {
            receta.getListaDePasos().remove(paso);
            layPasos.removeView(fila);
            renumerarPasos();
        });

        layPasos.addView(fila);
    }

    // ===== modo editar (viene desde Detalle receta) =====

    // llena la pantalla con la receta que ya existe
    private void cargarRecetaParaEditar() {
        receta = bd.obtenerReceta(idEditar);
        if (receta == null)
        {
            Toast.makeText(this, "No se encontro la receta", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView lblTitulo = findViewById(R.id.lblTitulo);
        lblTitulo.setText("Editar receta");
        btnGuardar.setText("Guardar cambios");

        txtNombre.setText(receta.getNombre());
        txtDescripcion.setText(receta.getDescripcion());
        porciones = receta.getNumeroPorciones();
        lblPorciones.setText(String.valueOf(porciones));

        // se busca el pais de la receta en el Spinner
        for (int i = 0; i < spnPais.getCount(); i++)
        {
            Pais pais = (Pais) spnPais.getItemAtPosition(i);
            if (pais.getId() == receta.getPais().getId())
            {
                spnPais.setSelection(i);
            }
        }

        for (int i = 0; i < receta.getListaDeIngredientes().size(); i++)
        {
            mostrarIngrediente(receta.getListaDeIngredientes().get(i));
        }
        for (int i = 0; i < receta.getListaDePasos().size(); i++)
        {
            mostrarPaso(receta.getListaDePasos().get(i));
        }
        actualizarTotal();
        mostrarFoto();
    }

    // despues de quitar un paso los demas se vuelven a numerar 1, 2, 3...
    private void renumerarPasos() {
        for (int i = 0; i < layPasos.getChildCount(); i++)
        {
            View fila = layPasos.getChildAt(i);
            TextView lblNumeroPaso = fila.findViewById(R.id.lblNumeroPaso);
            lblNumeroPaso.setText(String.valueOf(i + 1));
            receta.getListaDePasos().get(i).setNumeroDePaso(i + 1);
        }
    }

    private void actualizarTotal() {
        int total = Math.round(receta.calcularCaloriasTotales());
        int porPorcion = Math.round(receta.calcularCaloriasPorPorcion());
        lblTotal.setText("Total " + total + " kcal · " + porPorcion + " kcal por porción");
    }

    // 200.0 se muestra como 200 y 1.5 como 1.5
    private String formatearCantidad(float cantidad) {
        if (cantidad == (int) cantidad)
        {
            return String.valueOf((int) cantidad);
        }
        return String.valueOf(cantidad);
    }

    private Receta crearRecetaVacia() {
        return new Receta(0, "", "", "Fácil", new Date(), 0, null, null, porciones,
                true, 0, false, null, new ArrayList<>(), new ArrayList<>());
    }

    // devuelve el ingrediente elegido, o el que tenga exactamente el nombre escrito
    private Ingrediente buscarIngrediente(String texto) {
        String escrito = quitarTildes(texto.trim().toLowerCase());

        if (ingredienteElegido != null
                && quitarTildes(ingredienteElegido.getNombre().toLowerCase()).equals(escrito))
        {
            return ingredienteElegido;
        }

        for (int i = 0; i < listaIngredientes.size(); i++)
        {
            String nombre = quitarTildes(listaIngredientes.get(i).getNombre().toLowerCase());
            if (nombre.equals(escrito))
            {
                return listaIngredientes.get(i);
            }
        }
        return null;
    }

    // asi "pure" tambien sirve para "Puré"
    private String quitarTildes(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return sinTildes.replaceAll("\\p{M}", "");
    }

    private void guardarReceta() {
        String nombre = txtNombre.getText().toString().trim();

        // se valida antes de guardar
        if (nombre.isEmpty())
        {
            txtNombre.setError("Escribe el nombre de la receta");
            txtNombre.requestFocus();
            return;
        }
        if (spnPais.getSelectedItem() == null)
        {
            Toast.makeText(this, "Selecciona un pais", Toast.LENGTH_SHORT).show();
            return;
        }
        if (receta.getListaDeIngredientes().isEmpty())
        {
            Toast.makeText(this, "Agrega al menos un ingrediente", Toast.LENGTH_SHORT).show();
            return;
        }
        if (receta.getListaDePasos().isEmpty())
        {
            Toast.makeText(this, "Agrega al menos un paso", Toast.LENGTH_SHORT).show();
            return;
        }

        receta.setNombre(nombre);
        receta.setDescripcion(txtDescripcion.getText().toString().trim());
        receta.setPais((Pais) spnPais.getSelectedItem());
        receta.setNumeroPorciones(porciones);

        // editando: se actualiza la misma receta y se vuelve al detalle
        if (idEditar != -1)
        {
            if (bd.actualizarReceta(receta))
            {
                Toast.makeText(this, "Cambios guardados", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }
            else
            {
                Toast.makeText(this, "No se pudieron guardar los cambios", Toast.LENGTH_LONG).show();
            }
            return;
        }

        receta.setFecha(new Date());

        long idReceta = bd.guardarReceta(receta);

        if (idReceta == -1)
        {
            Toast.makeText(this, "No se pudo guardar la receta", Toast.LENGTH_LONG).show();
            return;
        }

        // mensaje de exito
        new AlertDialog.Builder(this)
                .setTitle("¡Receta creada!")
                .setMessage("La receta \"" + nombre + "\" se guardó con éxito.")
                .setCancelable(false)
                .setPositiveButton("Crear otra", (dialogo, boton) -> limpiarFormulario())
                .setNegativeButton("Salir", (dialogo, boton) -> finish())
                .show();
    }

    // deja la pantalla en blanco para crear otra receta
    private void limpiarFormulario() {
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtCantidad.setText("");
        txtPaso.setText("");
        txtIngrediente.setText("", false);
        ingredienteElegido = null;
        porciones = 1;
        lblPorciones.setText("1");
        layIngredientes.removeAllViews();
        layPasos.removeAllViews();
        receta = crearRecetaVacia();
        actualizarTotal();
        mostrarFoto();
    }

    // ===== foto de la receta =====

    // abre la camara, la foto se guarda en archivoFoto
    private void tomarFoto() {
        archivoFoto.getParentFile().mkdirs();
        Uri ruta = FileProvider.getUriForFile(this, getPackageName() + ".fotos", archivoFoto);

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, ruta);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        try
        {
            startActivityForResult(intent, CAMARA);
        }
        catch (ActivityNotFoundException e)
        {
            Toast.makeText(this, "No se encontro la camara", Toast.LENGTH_SHORT).show();
        }
    }

    // abre la galeria para elegir una foto guardada
    private void elegirDeGaleria() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, GALERIA);
    }

    // si ya hay foto se puede cambiar o quitar
    private void cambiarFoto() {
        String[] opciones = {"Tomar foto", "Elegir de la galería", "Quitar foto"};
        new AlertDialog.Builder(this)
                .setTitle("Foto de la receta")
                .setItems(opciones, (dialogo, opcion) -> {
                    if (opcion == 0)
                    {
                        tomarFoto();
                    }
                    else if (opcion == 1)
                    {
                        elegirDeGaleria();
                    }
                    else
                    {
                        quitarFoto();
                    }
                })
                .show();
    }

    private void quitarFoto() {
        receta.setImagen(null);
        receta.setImgRecurso(null);
        mostrarFoto();
    }

    // se ejecuta al volver de la camara o de la galeria
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK)
        {
            return;
        }

        Bitmap foto = null;
        try
        {
            if (requestCode == CAMARA)
            {
                foto = leerFoto(archivoFoto);
            }
            else if (requestCode == GALERIA && data != null)
            {
                foto = leerFoto(data.getData());
            }
        }
        catch (IOException e)
        {
            Toast.makeText(this, "No se pudo leer la foto", Toast.LENGTH_SHORT).show();
        }

        if (foto != null)
        {
            receta.setImagen(foto);
            receta.setImgRecurso(null); // la foto del usuario reemplaza a la precargada
            mostrarFoto();
        }
    }

    // foto de la camara: se lee del archivo y se endereza si salio girada
    private Bitmap leerFoto(File archivo) throws IOException {
        // la foto de la camara puede ser muy grande, primero solo se lee el tamaño
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(archivo.getAbsolutePath(), opciones);
        opciones.inSampleSize = Math.max(1, Math.max(opciones.outWidth, opciones.outHeight) / 1600);
        opciones.inJustDecodeBounds = false;

        Bitmap foto = reducirFoto(BitmapFactory.decodeFile(archivo.getAbsolutePath(), opciones));
        if (foto == null)
        {
            return null;
        }

        ExifInterface exif = new ExifInterface(archivo.getAbsolutePath());
        int orientacion = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        int grados = 0;
        if (orientacion == ExifInterface.ORIENTATION_ROTATE_90)
        {
            grados = 90;
        }
        else if (orientacion == ExifInterface.ORIENTATION_ROTATE_180)
        {
            grados = 180;
        }
        else if (orientacion == ExifInterface.ORIENTATION_ROTATE_270)
        {
            grados = 270;
        }

        if (grados != 0)
        {
            Matrix giro = new Matrix();
            giro.postRotate(grados);
            foto = Bitmap.createBitmap(foto, 0, 0, foto.getWidth(), foto.getHeight(), giro, true);
        }
        return foto;
    }

    // foto de la galeria
    private Bitmap leerFoto(Uri ruta) throws IOException {
        // igual que con la camara, primero solo el tamaño
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inJustDecodeBounds = true;
        InputStream entrada = getContentResolver().openInputStream(ruta);
        BitmapFactory.decodeStream(entrada, null, opciones);
        entrada.close();
        opciones.inSampleSize = Math.max(1, Math.max(opciones.outWidth, opciones.outHeight) / 1600);
        opciones.inJustDecodeBounds = false;

        entrada = getContentResolver().openInputStream(ruta);
        Bitmap foto = BitmapFactory.decodeStream(entrada, null, opciones);
        entrada.close();
        return reducirFoto(foto);
    }

    // la foto se achica a maximo 800 px para que no pese mucho en la base
    private Bitmap reducirFoto(Bitmap foto) {
        if (foto == null)
        {
            return null;
        }
        int mayor = Math.max(foto.getWidth(), foto.getHeight());
        if (mayor <= 800)
        {
            return foto;
        }
        float escala = 800f / mayor;
        return Bitmap.createScaledBitmap(foto, Math.round(foto.getWidth() * escala), Math.round(foto.getHeight() * escala), true);
    }

    // muestra la foto si hay, si no el recuadro para agregarla
    private void mostrarFoto() {
        if (receta.getImagen() != null)
        {
            imgFoto.setImageBitmap(receta.getImagen());
        }
        else if (receta.getImgRecurso() != null)
        {
            imgFoto.setImageResource(getResources().getIdentifier(receta.getImgRecurso(), "drawable", getPackageName()));
        }
        else
        {
            imgFoto.setVisibility(View.GONE);
            btnCambiarFoto.setVisibility(View.GONE);
            laySinFoto.setVisibility(View.VISIBLE);
            return;
        }
        imgFoto.setVisibility(View.VISIBLE);
        btnCambiarFoto.setVisibility(View.VISIBLE);
        laySinFoto.setVisibility(View.GONE);
    }
}
