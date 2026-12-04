package com.example.recetario.favoritos;

import com.example.recetario.inicio.MainActivity;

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
        
        // la foto del usuario, la de la receta precargada o la de por defecto
        if (receta.imagen != null) {
            holder.ivImagen.setImageBitmap(receta.imagen);
        } else if (receta.imgRecurso != null) {
            int idImagen = holder.itemView.getResources().getIdentifier(receta.imgRecurso, "drawable", holder.itemView.getContext().getPackageName());
            holder.ivImagen.setImageResource(idImagen);
        } else {
            holder.ivImagen.setImageResource(R.drawable.ic_sin_foto);
        }

        // agregado al unir: tocar el corazon la quita de favoritos
        holder.ivFavorito.setOnClickListener(v -> ((MainActivity) v.getContext()).quitarFavorita(receta.id));

        // agregado al unir: tocar la tarjeta abre el detalle
        holder.itemView.setOnClickListener(v -> ((MainActivity) v.getContext()).abrirDetalle(receta.id));
    }

    @Override
    public int getItemCount() {
        return recetas.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvInfo, tvBadge;
        ImageView ivImagen, ivFavorito;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreReceta);
            tvInfo = itemView.findViewById(R.id.tvInfoReceta);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            ivImagen = itemView.findViewById(R.id.ivImagen);
            ivImagen.setClipToOutline(true);
            ivFavorito = itemView.findViewById(R.id.ivFavorito);
        }
    }
}
