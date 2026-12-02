package com.example.recetario.favoritos;

import com.example.recetario.inicio.MainActivity;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recetario.R;

import java.util.List;

public class RecetaAdapter extends RecyclerView.Adapter<RecetaAdapter.ViewHolder> {

    private List<RecetaConPais> recetas;

    public RecetaAdapter(List<RecetaConPais> recetas) {
        this.recetas = recetas;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_receta_favorita, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecetaConPais receta = recetas.get(position);
        holder.tvNombre.setText(receta.nombre);
        String info = receta.nombrePais + " · " + receta.tiempoEstimado + " min";
        holder.tvInfo.setText(info);
        
        holder.tvBadge.setText(receta.esDelUsuario ? "Mía" : "Precargada");
        
        int color = receta.id % 2 == 0 ? Color.parseColor("#E07A5F") : Color.parseColor("#81B29A");

        GradientDrawable drawable = (GradientDrawable) holder.viewColor.getBackground();
        drawable.setColor(color);

        // agregado al unir: tocar el corazon la quita de favoritos
        holder.ivFavorito.setOnClickListener(v -> ((MainActivity) v.getContext()).quitarFavorita(receta.id));
    }

    @Override
    public int getItemCount() {
        return recetas.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvInfo, tvBadge;
        View viewColor;
        ImageView ivFavorito;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreReceta);
            tvInfo = itemView.findViewById(R.id.tvInfoReceta);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            viewColor = itemView.findViewById(R.id.viewColorImg);
            ivFavorito = itemView.findViewById(R.id.ivFavorito);
        }
    }
}
