package com.example.proyectofinal;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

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
        
        int color = getColorForReceta(receta.nombre);
        GradientDrawable drawable = (GradientDrawable) holder.viewColor.getBackground();
        drawable.setColor(color);
    }

    private int getColorForReceta(String nombre) {
        if (nombre == null) return Color.GRAY;
        if (nombre.contains("Locro")) return Color.parseColor("#F0B429");
        if (nombre.contains("Ensalada")) return Color.parseColor("#81B29A");
        return Color.parseColor("#E07A5F");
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
