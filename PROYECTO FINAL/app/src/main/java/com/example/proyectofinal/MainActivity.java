package com.example.proyectofinal;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvFavoritos;
    private RecetaAdapter adapter;
    private AppDatabase db;
    private TextView tvHint, tvEmpty;
    private View layoutFavoritos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getDatabase(this);

        layoutFavoritos = findViewById(R.id.layoutFavoritos);
        rvFavoritos = findViewById(R.id.rvFavoritos);
        tvHint = findViewById(R.id.tvHint);
        tvEmpty = findViewById(R.id.tvEmpty);
        
        rvFavoritos.setLayoutManager(new LinearLayoutManager(this));

        BottomNavigationView nav = findViewById(R.id.bottomNavigationView);
        nav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_favoritos) {
                showFavorites();
            } else {
                showEmpty();
            }
            return true;
        });

        // Default view
        nav.setSelectedItemId(R.id.nav_favoritos);
    }

    private void showFavorites() {
        layoutFavoritos.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        loadFavoritos();
    }

    private void showEmpty() {
        layoutFavoritos.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private void loadFavoritos() {
        List<RecetaConPais> favoritas = db.recetaDao().getFavoritasConPais();
        
        if (favoritas.isEmpty()) {
            rvFavoritos.setVisibility(View.GONE);
            tvHint.setVisibility(View.VISIBLE);
            tvHint.setText("Aun no existe recetas favoritas, agregalas dando al <3");
        } else {
            rvFavoritos.setVisibility(View.VISIBLE);
            tvHint.setVisibility(View.GONE);
            adapter = new RecetaAdapter(favoritas);
            rvFavoritos.setAdapter(adapter);
        }
    }
}
