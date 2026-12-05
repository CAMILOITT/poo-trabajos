package com.example.recetario.inicio;

import com.example.recetario.crearreceta.CraerRecetasActivity;
import com.example.recetario.detallereceta.DetalleRecetaActivity;
import com.example.recetario.datos.BaseDatos;

import com.example.recetario.R;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.recetario.favoritos.RecetaCRUD;
import com.example.recetario.favoritos.RecetaConPais;
import com.example.recetario.modelo.Receta;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.recetario.quecocino.IngredienteAdapter;
import com.example.recetario.quecocino.QueCocinoDAO;
import com.example.recetario.quecocino.RecetaCoincidencia;
import com.example.recetario.quecocino.ResultadoAdapter;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BaseDatos baseDatos;
    private RecetaDAO recetaDAO;
    private RecyclerView rvRecetas;
    private RecetaAdapter adaptador;
    private EditText txtBuscar;
    private ChipGroup cgFiltros;
    private FloatingActionButton btnAgregar;
    private View layRecetas;

    // del proyecto de Favoritos (mismos nombres)
    private RecyclerView rvFavoritos;
    private com.example.recetario.favoritos.RecetaAdapter adapter;
    private RecetaCRUD recetaCRUD;
    private TextView tvHint, tvEmpty;
    private View layoutFavoritos;
    private EditText etBuscarFavoritos;
    private ChipGroup cgOrdenFavoritos;
    private QueCocinoDAO queCocinoDAO;
    private View layQueCocino;
    private IngredienteAdapter adaptadorIngredientes;
    private ResultadoAdapter adaptadorResultados;
    private TextView lblCantidadResultados, lblSinResultadosQc;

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

        abrirBaseDatos();
        configurarLista();
        configurarBuscador();
        configurarFiltros();
        configurarBuscadorFavoritos();
        configurarQueCocino();
        configurarNavegacion();

        // el boton + solo llama al metodo
        btnAgregar = findViewById(R.id.btnAgregar);
        btnAgregar.setOnClickListener(v -> abrirCrearReceta());
    }

    // cada vez que se vuelve a esta pantalla (por ejemplo despues de crear una receta)
    @Override
    protected void onResume() {
        super.onResume();
        actualizarListas();
    }

    private void abrirBaseDatos() {
        baseDatos = new BaseDatos(this);
        baseDatos.getReadableDatabase();
        recetaDAO = new RecetaDAO(baseDatos);
        recetaCRUD = new RecetaCRUD(baseDatos);
        queCocinoDAO = new QueCocinoDAO(baseDatos);
    }

    // ===== pantalla Recetas (logica de Liz) =====

    private void configurarLista() {
        rvRecetas = findViewById(R.id.rvRecetas);
        rvRecetas.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new RecetaAdapter(new ArrayList<>(), R.layout.item_receta, this);
        rvRecetas.setAdapter(adaptador);
    }

    private void cargarRecetas() {
        adaptador.actualizarRecetas(recetaDAO.listarRecetas());
    }

    private void configurarBuscador() {
        txtBuscar = findViewById(R.id.txtBuscar);
        txtBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarPorTexto(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void filtrarPorTexto(String texto) {
        adaptador.actualizarRecetas(recetaDAO.buscarPorTexto(texto));
    }

    private void configurarFiltros() {
        cgFiltros = findViewById(R.id.cgFiltros);
        cgFiltros.setOnCheckedStateChangeListener((grupo, idsMarcados) -> aplicarFiltro(idsMarcados.get(0)));
    }

    private void aplicarFiltro(int idChip) {
        ArrayList<Receta> recetas;
        if (idChip == R.id.chipMisRecetas)
        {
            recetas = recetaDAO.listarMisRecetas();
        }
        else if (idChip == R.id.chipFecha)
        {
            recetas = recetaDAO.listarPorFecha();
        }
        else if (idChip == R.id.chipPais)
        {
            recetas = recetaDAO.listarPorPais();
        }
        else if (idChip == R.id.chipCalorias)
        {
            recetas = recetaDAO.listarRecetas();
            ordenarPorCalorias(recetas);
        }
        else
        {
            recetas = recetaDAO.listarRecetas();
        }
        adaptador.actualizarRecetas(recetas);
    }

    // de menos a mas calorias por porcion
    private void ordenarPorCalorias(ArrayList<Receta> recetas) {
        recetas.sort((a, b) -> Float.compare(a.calcularCaloriasPorPorcion(), b.calcularCaloriasPorPorcion()));
    }

    private void abrirCrearReceta() {
        Intent intent = new Intent(this, CraerRecetasActivity.class);
        startActivity(intent);
    }

    // lo llama la tarjeta al tocarla (en Recetas y en Favoritos)
    public void abrirDetalle(int idReceta) {
        Intent intent = new Intent(this, DetalleRecetaActivity.class);
        intent.putExtra("idReceta", idReceta);
        startActivity(intent);
    }

    // ===== pantalla Favoritos (codigo del proyecto de Favoritos) =====

    private void verRecetas() {
        layRecetas.setVisibility(View.VISIBLE);
        layoutFavoritos.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);
        layQueCocino.setVisibility(View.GONE);
    }

    private void verFavoritos() {
        layRecetas.setVisibility(View.GONE);
        layoutFavoritos.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        cargarRecetasFavoritas();
        layQueCocino.setVisibility(View.GONE);
    }

    private void verVacio() {
        layRecetas.setVisibility(View.GONE);
        layoutFavoritos.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private void verQueCocino() {
        layRecetas.setVisibility(View.GONE);
        layoutFavoritos.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);
        layQueCocino.setVisibility(View.VISIBLE);
    }

    private void configurarQueCocino() {
        layQueCocino = findViewById(R.id.layQueCocino);
        lblCantidadResultados = findViewById(R.id.lblCantidadResultados);
        lblSinResultadosQc = findViewById(R.id.lblSinResultadosQc);

        //ingredientes en dos columnas
        RecyclerView rvIngredientes = findViewById(R.id.rvIngredientes);
        rvIngredientes.setLayoutManager(new GridLayoutManager(this, 2));
        adaptadorIngredientes = new IngredienteAdapter(queCocinoDAO.buscarIngredientes(""));
        rvIngredientes.setAdapter(adaptadorIngredientes);

        //resultados uno debajo del otro
        RecyclerView rvResultados = findViewById(R.id.rvResultados);
        rvResultados.setLayoutManager(new LinearLayoutManager(this));
        adaptadorResultados = new ResultadoAdapter(new ArrayList<>(), this);
        rvResultados.setAdapter(adaptadorResultados);

        //al escribir se buscan otros ingredientes, lo marcado se conserva
        EditText txtBuscarIngrediente = findViewById(R.id.txtBuscarIngrediente);
        txtBuscarIngrediente.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adaptadorIngredientes.actualizarIngredientes(
                        queCocinoDAO.buscarIngredientes(s.toString()));
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        Button btnBuscarRecetas = findViewById(R.id.btnBuscarRecetas);
        btnBuscarRecetas.setOnClickListener(v -> buscarRecetasQc());
    }

    private void buscarRecetasQc() {
        ArrayList<RecetaCoincidencia> resultados =
                queCocinoDAO.buscarRecetas(adaptadorIngredientes.getIdsMarcados());
        adaptadorResultados.actualizarRecetas(resultados);
        lblCantidadResultados.setText(getString(R.string.qc_cantidad, resultados.size()));

        if (resultados.isEmpty()) {
            lblSinResultadosQc.setVisibility(View.VISIBLE);
        } else {
            lblSinResultadosQc.setVisibility(View.GONE);
        }
    }
    public void cambiarFavoritaQc(RecetaCoincidencia receta) {
        receta.cambiarFavorita();
        recetaDAO.cambiarFavorita(receta.getIdReceta(), receta.getEsFavorita());
        adaptadorResultados.notifyDataSetChanged();
        actualizarListas();
    }



    private void cargarRecetasFavoritas() {
        List<RecetaConPais> favoritas;
        String texto = etBuscarFavoritos.getText().toString();

        // con texto se busca, si no se usa el orden del chip
        if (!texto.isEmpty()) {
            favoritas = recetaCRUD.buscarFavoritas(texto);
        } else if (cgOrdenFavoritos.getCheckedChipId() == R.id.chipAlfabeto) {
            favoritas = recetaCRUD.getFavoritasAlfabeto();
        } else {
            favoritas = recetaCRUD.getFavoritasConPais();
        }

        if (favoritas.isEmpty() && !texto.isEmpty()) {
            rvFavoritos.setVisibility(View.GONE);
            tvHint.setVisibility(View.VISIBLE);
            tvHint.setText("No hay favoritas que coincidan con la busqueda");
        } else if (favoritas.isEmpty()) {
            rvFavoritos.setVisibility(View.GONE);
            tvHint.setVisibility(View.VISIBLE);
            tvHint.setText("Aun no existe recetas favoritas, agregalas dando al <3");
        } else {
            rvFavoritos.setVisibility(View.VISIBLE);
            tvHint.setVisibility(View.GONE);
            adapter = new com.example.recetario.favoritos.RecetaAdapter(favoritas);
            rvFavoritos.setAdapter(adapter);
        }
    }

    //corazon de la lista de Recetas (marca o desmarca)
    public void cambiarFavorita(Receta receta) {
        receta.cambiarFavorita();
        recetaDAO.cambiarFavorita(receta.getId(), receta.getEsFavorita());
        actualizarListas();
    }

    // corazon de la lista de Favoritos (la quita)
    public void quitarFavorita(int idReceta) {
        recetaDAO.cambiarFavorita(idReceta, false);
        actualizarListas();
    }

    // vuelve a cargar las dos listas respetando lo que esta buscado o filtrado
    private void actualizarListas() {
        String texto = txtBuscar.getText().toString();
        if (texto.isEmpty())
        {
            aplicarFiltro(cgFiltros.getCheckedChipId());
        }
        else
        {
            filtrarPorTexto(texto);
        }
        cargarRecetasFavoritas();
    }

    // buscador y orden de Favoritos (igual que en la pantalla de Liz)
    private void configurarBuscadorFavoritos() {
        etBuscarFavoritos = findViewById(R.id.etBuscarFavoritos);
        cgOrdenFavoritos = findViewById(R.id.cgOrdenFavoritos);

        etBuscarFavoritos.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cargarRecetasFavoritas();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        cgOrdenFavoritos.setOnCheckedStateChangeListener((grupo, idsMarcados) -> cargarRecetasFavoritas());
    }

    private void configurarNavegacion() {
        layRecetas = findViewById(R.id.layRecetas);
        layoutFavoritos = findViewById(R.id.layoutFavoritos);
        rvFavoritos = findViewById(R.id.rvFavoritos);
        tvHint = findViewById(R.id.tvHint);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvFavoritos.setLayoutManager(new LinearLayoutManager(this));

        BottomNavigationView nav = findViewById(R.id.bottomNavigationView);
        nav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_recetas) {
                verRecetas();
            } else if (itemId == R.id.nav_favoritos) {
                verFavoritos();
            } else {
                verQueCocino();
            }
            return true;
        });
        nav.setSelectedItemId(R.id.nav_recetas);
    }
}
