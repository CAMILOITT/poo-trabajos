package com.example.recetario.crearreceta;

import com.example.recetario.datos.BaseDatos;

import com.example.recetario.R;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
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

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Date;

public class CraerRecetasActivity extends AppCompatActivity {

    private BaseDatos bd;
    private Spinner spnPais, spnUnidad;
    private AutoCompleteTextView txtIngrediente; // lista desplegable que tambien busca
    private ImageButton btnVolver;
    private Button btnMenos, btnMas, btnAgregarIngrediente, btnAgregarPaso, btnGuardar;
    private TextView lblPorciones, lblTotal;
    private EditText txtNombre, txtDescripcion, txtCantidad, txtPaso;
    private LinearLayout layIngredientes, layPasos;

    private int porciones = 1;
    private Receta receta; // la receta que se va armando en pantalla
    private ArrayList<Ingrediente> listaIngredientes; // todos los ingredientes de la base
    private Ingrediente ingredienteElegido; // el que se eligio en la lista

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_craer_recetas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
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

        // receta vacia, se llena con lo que agrega el usuario
        receta = crearRecetaVacia();

        cargarSpinners();

        btnVolver.setOnClickListener(v -> finish());
        btnMas.setOnClickListener(v -> cambiarPorciones(1));
        btnMenos.setOnClickListener(v -> cambiarPorciones(-1));
        btnAgregarIngrediente.setOnClickListener(v -> agregarIngrediente());
        btnAgregarPaso.setOnClickListener(v -> agregarPaso());
        btnGuardar.setOnClickListener(v -> guardarReceta());

        // al elegir de la lista se guarda cual fue
        txtIngrediente.setOnItemClickListener((parent, vista, posicion, id) -> {
            ingredienteElegido = (Ingrediente) parent.getItemAtPosition(posicion);
        });

        // al tocar el campo se despliega toda la lista para arrastrar
        txtIngrediente.setOnClickListener(v -> txtIngrediente.showDropDown());

        actualizarTotal();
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

        // fila en pantalla con item_ingrediente.xml
        View fila = getLayoutInflater().inflate(R.layout.item_ingrediente, layIngredientes, false);
        TextView lblNombreIngrediente = fila.findViewById(R.id.lblNombreIngrediente);
        TextView lblCantidadIngrediente = fila.findViewById(R.id.lblCantidadIngrediente);
        ImageButton btnQuitarIngrediente = fila.findViewById(R.id.btnQuitarIngrediente);

        lblNombreIngrediente.setText(ingrediente.getNombre());
        lblCantidadIngrediente.setText(formatearCantidad(cantidad) + " " + unidad.getCodigo());

        btnQuitarIngrediente.setOnClickListener(v -> {
            receta.getListaDeIngredientes().remove(item);
            layIngredientes.removeView(fila);
            actualizarTotal();
        });

        layIngredientes.addView(fila);
        txtCantidad.setText("");
        txtIngrediente.setText("", false);
        ingredienteElegido = null;
        actualizarTotal();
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

        // fila en pantalla con item_paso.xml
        View fila = getLayoutInflater().inflate(R.layout.item_paso, layPasos, false);
        TextView lblNumeroPaso = fila.findViewById(R.id.lblNumeroPaso);
        TextView lblTextoPaso = fila.findViewById(R.id.lblTextoPaso);
        ImageButton btnQuitarPaso = fila.findViewById(R.id.btnQuitarPaso);

        lblNumeroPaso.setText(String.valueOf(numero));
        lblTextoPaso.setText(texto);

        btnQuitarPaso.setOnClickListener(v -> {
            receta.getListaDePasos().remove(paso);
            layPasos.removeView(fila);
            renumerarPasos();
        });

        layPasos.addView(fila);
        txtPaso.setText("");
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
        return new Receta(0, "", "", "Fácil", new Date(), 0, null, porciones,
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
    }
}
