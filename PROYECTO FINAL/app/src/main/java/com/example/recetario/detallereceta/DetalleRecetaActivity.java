package com.example.recetario.detallereceta;

import com.example.recetario.R;
import com.example.recetario.crearreceta.CraerRecetasActivity;
import com.example.recetario.datos.BaseDatos;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.recetario.modelo.EquipoPaso;
import com.example.recetario.modelo.IngredienteReceta;
import com.example.recetario.modelo.Paso;
import com.example.recetario.modelo.Receta;

import java.text.SimpleDateFormat;

public class DetalleRecetaActivity extends AppCompatActivity {

    private static final int EDITAR = 1; // codigo para saber que se volvio del Editar

    private BaseDatos bd;
    private ImageButton btnVolver;
    private ImageView imgReceta;
    private TextView lblNombreReceta, lblInfo, lblKcal, lblProteinas, lblCarbohidratos, lblGrasas;
    private TextView btnMeGusta, btnNoMeGusta, btnFavorita;
    private Button btnEditar, btnDeshacer;
    private LinearLayout layIngredientes, layPasos;
    private GraficoPastel grfMacros;

    private int idReceta;
    private Receta receta; // la receta que se ve en pantalla
    private Receta recetaAntes; // copia de antes de editar, para deshacer cambios

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_detalle_receta);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bd = new BaseDatos(this);
        idReceta = getIntent().getIntExtra("idReceta", -1);

        btnVolver = findViewById(R.id.btnVolver);
        imgReceta = findViewById(R.id.imgReceta);
        lblNombreReceta = findViewById(R.id.lblNombreReceta);
        lblInfo = findViewById(R.id.lblInfo);
        lblKcal = findViewById(R.id.lblKcal);
        lblProteinas = findViewById(R.id.lblProteinas);
        lblCarbohidratos = findViewById(R.id.lblCarbohidratos);
        lblGrasas = findViewById(R.id.lblGrasas);
        btnMeGusta = findViewById(R.id.btnMeGusta);
        btnNoMeGusta = findViewById(R.id.btnNoMeGusta);
        btnFavorita = findViewById(R.id.btnFavorita);
        btnEditar = findViewById(R.id.btnEditar);
        btnDeshacer = findViewById(R.id.btnDeshacer);
        layIngredientes = findViewById(R.id.layIngredientes);
        layPasos = findViewById(R.id.layPasos);
        grfMacros = findViewById(R.id.grfMacros);

        // los botones solo llaman metodos
        btnVolver.setOnClickListener(v -> finish());
        btnMeGusta.setOnClickListener(v -> valorar(1));
        btnNoMeGusta.setOnClickListener(v -> valorar(-1));
        btnFavorita.setOnClickListener(v -> cambiarFavorita());
        btnEditar.setOnClickListener(v -> editarReceta());
        btnDeshacer.setOnClickListener(v -> deshacerCambios());

        cargarReceta();
    }

    // lee la receta de la base y la muestra
    private void cargarReceta() {
        receta = bd.obtenerReceta(idReceta);
        if (receta == null)
        {
            Toast.makeText(this, "No se encontro la receta", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        mostrarReceta();
    }

    private void mostrarReceta() {
        lblNombreReceta.setText(receta.getNombre());
        mostrarFoto();

        // Peru · 2 porciones · Creada 10/11/2026
        String info = receta.getPais().getPaisDeOrigen() + " · " + receta.getNumeroPorciones() + " porciones";
        if (receta.getFecha() != null)
        {
            SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
            info = info + " · Creada " + formatoFecha.format(receta.getFecha());
        }
        lblInfo.setText(info);

        mostrarCalorias();
        mostrarIngredientes();
        mostrarPasos();
        pintarBotones();
    }

    // la foto del usuario, la de la receta precargada o la de por defecto
    private void mostrarFoto() {
        if (receta.getImagen() != null)
        {
            imgReceta.setImageBitmap(receta.getImagen());
        }
        else if (receta.getImgRecurso() != null)
        {
            imgReceta.setImageResource(getResources().getIdentifier(receta.getImgRecurso(), "drawable", getPackageName()));
        }
        else
        {
            imgReceta.setImageResource(R.drawable.ic_sin_foto);
        }
    }

    // calorias y macros por porcion, y el grafico
    private void mostrarCalorias() {
        int porciones = receta.getNumeroPorciones();
        float proteinas = receta.calcularTotalProteinas() / porciones;
        float carbohidratos = receta.calcularTotalCarbohidratos() / porciones;
        float grasas = receta.calcularTotalGrasas() / porciones;

        lblKcal.setText(Math.round(receta.calcularCaloriasPorPorcion()) + " kcal");
        lblProteinas.setText("Proteínas " + Math.round(proteinas) + " g");
        lblCarbohidratos.setText("Carbohidratos " + Math.round(carbohidratos) + " g");
        lblGrasas.setText("Grasas " + Math.round(grasas) + " g");

        // el grafico va en kcal: 4 por gramo de proteina y carbohidrato, 9 por gramo de grasa
        grfMacros.setValores(proteinas * 4, carbohidratos * 4, grasas * 9);
    }

    // filas con item_detalle_ingrediente.xml
    private void mostrarIngredientes() {
        layIngredientes.removeAllViews();
        for (int i = 0; i < receta.getListaDeIngredientes().size(); i++)
        {
            IngredienteReceta item = receta.getListaDeIngredientes().get(i);

            View fila = getLayoutInflater().inflate(R.layout.item_detalle_ingrediente, layIngredientes, false);
            TextView lblNombreIngrediente = fila.findViewById(R.id.lblNombreIngrediente);
            TextView lblCantidadIngrediente = fila.findViewById(R.id.lblCantidadIngrediente);

            lblNombreIngrediente.setText(item.getIngrediente().getNombre());
            lblCantidadIngrediente.setText(formatearCantidad(item.getCantidad()) + " " + item.getUnidad().getCodigo());

            layIngredientes.addView(fila);
        }
    }

    // filas con item_detalle_paso.xml
    private void mostrarPasos() {
        layPasos.removeAllViews();
        for (int i = 0; i < receta.getListaDePasos().size(); i++)
        {
            Paso paso = receta.getListaDePasos().get(i);

            View fila = getLayoutInflater().inflate(R.layout.item_detalle_paso, layPasos, false);
            TextView lblNumeroPaso = fila.findViewById(R.id.lblNumeroPaso);
            TextView lblTextoPaso = fila.findViewById(R.id.lblTextoPaso);
            TextView lblEquiposPaso = fila.findViewById(R.id.lblEquiposPaso);

            lblNumeroPaso.setText(String.valueOf(paso.getNumeroDePaso()));
            lblTextoPaso.setText(paso.getDescripcion());

            // equipos de cocina del paso: "Olla 15 min  ·  Cuchillo 5 min" (los pasos nuevos no tienen)
            if (!paso.getListaDeEquipos().isEmpty())
            {
                String equipos = "";
                for (int j = 0; j < paso.getListaDeEquipos().size(); j++)
                {
                    EquipoPaso equipo = paso.getListaDeEquipos().get(j);
                    if (j > 0)
                    {
                        equipos += "  ·  ";
                    }
                    equipos += equipo.getEquipo().getNombre() + " " + equipo.getCantidad() + " " + equipo.getUmTiempo();
                }
                lblEquiposPaso.setText(equipos);
                lblEquiposPaso.setVisibility(View.VISIBLE);
            }

            layPasos.addView(fila);
        }
    }

    // 150.0 se muestra como 150 y 1.5 como 1.5
    private String formatearCantidad(float cantidad) {
        if (cantidad == (int) cantidad)
        {
            return String.valueOf((int) cantidad);
        }
        return String.valueOf(cantidad);
    }

    // ===== Me gusta, No me gusta, Favorita =====

    // si se toca la misma opcion otra vez se quita la valoracion
    private void valorar(int valor) {
        if (receta.getValoracion() == valor)
        {
            receta.valorar(0);
        }
        else
        {
            receta.valorar(valor);
        }
        bd.guardarValoracion(receta.getId(), receta.getValoracion());
        pintarBotones();
    }

    private void cambiarFavorita() {
        receta.cambiarFavorita();
        bd.cambiarFavorita(receta.getId(), receta.getEsFavorita());
        pintarBotones();
    }

    // el boton elegido se pinta verde
    private void pintarBotones() {
        pintarOpcion(btnMeGusta, receta.getValoracion() == 1);
        pintarOpcion(btnNoMeGusta, receta.getValoracion() == -1);
        pintarOpcion(btnFavorita, receta.getEsFavorita());
    }

    private void pintarOpcion(TextView boton, boolean elegido) {
        if (elegido)
        {
            boton.setBackgroundResource(R.drawable.bg_opcion_activa);
            boton.setTextColor(getColor(R.color.white));
        }
        else
        {
            boton.setBackgroundResource(R.drawable.bg_opcion);
            boton.setTextColor(getColor(R.color.texto));
        }
    }

    // ===== Editar y Deshacer cambios =====

    // abre Crear receta con esta receta cargada
    private void editarReceta() {
        recetaAntes = receta; // se guarda como estaba antes de editar
        Intent intent = new Intent(this, CraerRecetasActivity.class);
        intent.putExtra("idReceta", receta.getId());
        startActivityForResult(intent, EDITAR);
    }

    // se ejecuta al volver de Crear receta
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == EDITAR && resultCode == RESULT_OK)
        {
            // se guardaron cambios: se muestra la receta nueva y aparece Deshacer
            cargarReceta();
            btnDeshacer.setVisibility(View.VISIBLE);
        }
        else if (requestCode == EDITAR)
        {
            // salio sin guardar, no hay nada que deshacer
            recetaAntes = null;
        }
    }

    // vuelve a dejar la receta como estaba antes de editar
    private void deshacerCambios() {
        new AlertDialog.Builder(this)
                .setTitle("Deshacer cambios")
                .setMessage("¿Volver la receta a como estaba antes de editarla?")
                .setPositiveButton("Deshacer", (dialogo, boton) -> restaurarReceta())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void restaurarReceta() {
        if (recetaAntes == null)
        {
            return;
        }

        if (bd.actualizarReceta(recetaAntes))
        {
            Toast.makeText(this, "Se deshicieron los cambios", Toast.LENGTH_SHORT).show();
            recetaAntes = null;
            btnDeshacer.setVisibility(View.GONE);
            cargarReceta();
        }
        else
        {
            Toast.makeText(this, "No se pudieron deshacer los cambios", Toast.LENGTH_LONG).show();
        }
    }
}
