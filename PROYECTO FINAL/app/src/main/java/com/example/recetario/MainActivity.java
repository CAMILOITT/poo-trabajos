package com.example.recetario;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recetario.modelo.Receta;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.Normalizer;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private BaseDatos bd;
    private View layRecetas, layQueCocino, layFavoritos; // los 3 paneles
    private EditText txtBuscar;
    private ChipGroup cgFiltros;
    private RecyclerView rvRecetas, rvFavoritos;
    private TextView lblSinResultados, lblHintFavoritos;
    private FloatingActionButton btnAgregar;
    private BottomNavigationView navInferior;

    private ArrayList<Receta> listaRecetas; // todas las recetas de la base
    private RecetaAdapter adaptadorRecetas, adaptadorFavoritos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bd = new BaseDatos(this);

        layRecetas = findViewById(R.id.layRecetas);
        layQueCocino = findViewById(R.id.layQueCocino);
        layFavoritos = findViewById(R.id.layFavoritos);
        txtBuscar = findViewById(R.id.txtBuscar);
        cgFiltros = findViewById(R.id.cgFiltros);
        rvRecetas = findViewById(R.id.rvRecetas);
        rvFavoritos = findViewById(R.id.rvFavoritos);
        lblSinResultados = findViewById(R.id.lblSinResultados);
        lblHintFavoritos = findViewById(R.id.lblHintFavoritos);
        btnAgregar = findViewById(R.id.btnAgregar);
        navInferior = findViewById(R.id.navInferior);

        // las dos listas empiezan vacias y se llenan en onResume
        listaRecetas = new ArrayList<>();
        adaptadorRecetas = new RecetaAdapter(new ArrayList<>(), R.layout.item_receta, this);
        adaptadorFavoritos = new RecetaAdapter(new ArrayList<>(), R.layout.item_receta_favorita, this);
        rvRecetas.setLayoutManager(new LinearLayoutManager(this));
        rvRecetas.setAdapter(adaptadorRecetas);
        rvFavoritos.setLayoutManager(new LinearLayoutManager(this));
        rvFavoritos.setAdapter(adaptadorFavoritos);

        // los botones y filtros solo llaman metodos
        btnAgregar.setOnClickListener(v -> abrirCrearReceta());
        cgFiltros.setOnCheckedStateChangeListener((grupo, ids) -> filtrarRecetas());
        txtBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarRecetas();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        navInferior.setOnItemSelectedListener(item -> {
            mostrarPanel(item.getItemId());
            return true;
        });

        navInferior.setSelectedItemId(R.id.nav_recetas);
    }

    // cada vez que se vuelve a esta pantalla (por ejemplo despues de crear una receta)
    @Override
    protected void onResume() {
        super.onResume();
        cargarRecetas();
    }

    // muestra solo el panel de la pestaña elegida
    private void mostrarPanel(int idPestana) {
        layRecetas.setVisibility(View.GONE);
        layQueCocino.setVisibility(View.GONE);
        layFavoritos.setVisibility(View.GONE);

        if (idPestana == R.id.nav_recetas)
        {
            layRecetas.setVisibility(View.VISIBLE);
        }
        else if (idPestana == R.id.nav_que_cocino)
        {
            layQueCocino.setVisibility(View.VISIBLE);
        }
        else if (idPestana == R.id.nav_favoritos)
        {
            layFavoritos.setVisibility(View.VISIBLE);
        }
    }

    private void abrirCrearReceta() {
        Intent intent = new Intent(this, CraerRecetasActivity.class);
        startActivity(intent);
    }

    // lee la base y refresca las dos listas
    private void cargarRecetas() {
        listaRecetas = bd.obtenerRecetas();
        filtrarRecetas();
        cargarFavoritos();
    }

    private void cargarFavoritos() {
        ArrayList<Receta> favoritas = new ArrayList<>();
        for (int i = 0; i < listaRecetas.size(); i++)
        {
            if (listaRecetas.get(i).getEsFavorita())
            {
                favoritas.add(listaRecetas.get(i));
            }
        }

        adaptadorFavoritos.actualizarRecetas(favoritas);

        if (favoritas.isEmpty())
        {
            rvFavoritos.setVisibility(View.GONE);
            lblHintFavoritos.setVisibility(View.VISIBLE);
        }
        else
        {
            rvFavoritos.setVisibility(View.VISIBLE);
            lblHintFavoritos.setVisibility(View.GONE);
        }
    }

    // aplica lo escrito en el buscador y el chip elegido
    private void filtrarRecetas() {
        String escrito = quitarTildes(txtBuscar.getText().toString().trim().toLowerCase());
        int chipElegido = cgFiltros.getCheckedChipId();
        ArrayList<Receta> filtradas = new ArrayList<>();

        for (int i = 0; i < listaRecetas.size(); i++)
        {
            Receta receta = listaRecetas.get(i);
            String nombre = quitarTildes(receta.getNombre().toLowerCase());
            String pais = quitarTildes(receta.getPais().getPaisDeOrigen().toLowerCase());

            // busca por nombre o por pais
            if (!nombre.contains(escrito) && !pais.contains(escrito))
            {
                continue;
            }
            // mis recetas = solo las creadas por el usuario
            if (chipElegido == R.id.chipMisRecetas && !receta.getEsDelUsuario())
            {
                continue;
            }
            filtradas.add(receta);
        }

        // orden segun el chip (Todas ya viene ordenada por nombre desde la base)
        if (chipElegido == R.id.chipPais)
        {
            filtradas.sort((a, b) -> a.getPais().getPaisDeOrigen().compareTo(b.getPais().getPaisDeOrigen()));
        }
        else if (chipElegido == R.id.chipCalorias)
        {
            filtradas.sort((a, b) -> Float.compare(a.calcularCaloriasPorPorcion(), b.calcularCaloriasPorPorcion()));
        }
        else if (chipElegido == R.id.chipFecha)
        {
            // las mas nuevas primero
            filtradas.sort((a, b) -> compararFechas(b, a));
        }

        adaptadorRecetas.actualizarRecetas(filtradas);

        if (filtradas.isEmpty())
        {
            lblSinResultados.setVisibility(View.VISIBLE);
        }
        else
        {
            lblSinResultados.setVisibility(View.GONE);
        }
    }

    private int compararFechas(Receta a, Receta b) {
        if (a.getFecha() == null || b.getFecha() == null)
        {
            return 0;
        }
        return a.getFecha().compareTo(b.getFecha());
    }

    // lo llama el corazon de cada tarjeta
    public void cambiarFavorita(Receta receta) {
        receta.cambiarFavorita();
        bd.cambiarFavorita(receta.getId(), receta.getEsFavorita());
        filtrarRecetas();
        cargarFavoritos();
    }

    // asi "peru" tambien encuentra "Perú"
    private String quitarTildes(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return sinTildes.replaceAll("\\p{M}", "");
    }
}
