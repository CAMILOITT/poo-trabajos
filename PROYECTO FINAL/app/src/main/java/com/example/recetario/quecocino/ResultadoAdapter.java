package com.example.recetario.quecocino;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recetario.R;
import com.example.recetario.inicio.MainActivity;

import java.util.ArrayList;

public class ResultadoAdapter extends RecyclerView.Adapter<ResultadoAdapter.ResultadoViewHolder> {
    private ArrayList<RecetaCoincidencia> recetas;
    private MainActivity pantalla;

    public ResultadoAdapter(ArrayList<RecetaCoincidencia> recetas, MainActivity pantalla) {
        this.recetas = recetas;
        this.pantalla = pantalla;
    }

    @NonNull
    @Override
    public ResultadoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_receta_cocino, parent, false);
        return new ResultadoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultadoViewHolder holder, int position) {
        RecetaCoincidencia receta = recetas.get(position);

        holder.lblNombre.setText(receta.getNombre());
        holder.lblCoincidencia.setText(pantalla.getString(R.string.qc_coincidencia,
                receta.getCoincidencias(), receta.getTotalIngredientes()));
        holder.lblTiempoDificultad.setText(pantalla.getString(R.string.qc_tiempo_dificultad,
                receta.getTiempoEstimado(), receta.getDificultad()));

        if(receta.getImagen() != null) {
            holder.imgReceta.setImageBitmap(receta.getImagen());
        } else if(receta.getImgRecurso() !=null) {
            int idImagen = pantalla.getResources().getIdentifier(
                    receta.getImgRecurso(), "drawable", pantalla.getPackageName());
            holder.imgReceta.setImageResource(idImagen);
        } else {
            holder.imgReceta.setImageResource(R.drawable.ic_sin_foto);
        }

        if(receta.getEsFavorita()) {
            holder.imgFavorito.setImageResource(R.drawable.ic_favorito);
        } else {
            holder.imgFavorito.setImageResource(R.drawable.ic_no_favorito);
        }

        holder.itemView.setOnClickListener(v -> pantalla.abrirDetalle(receta.getIdReceta()));
        holder.imgFavorito.setOnClickListener(v -> pantalla.cambiarFavoritaQc(receta));
    }

    @Override
    public int getItemCount() {
        return recetas.size();
    }

    public void actualizarRecetas(ArrayList<RecetaCoincidencia> nuevasRecetas) {
        recetas = nuevasRecetas;
        notifyDataSetChanged();
    }

    public static class ResultadoViewHolder extends RecyclerView.ViewHolder {
        ImageView imgReceta, imgFavorito;
        TextView lblNombre, lblCoincidencia, lblTiempoDificultad;

        public ResultadoViewHolder(@NonNull View vista) {
            super(vista);
            imgReceta = vista.findViewById(R.id.imgRecetaQc);
            lblNombre = vista.findViewById(R.id.lblNombreQc);
            lblCoincidencia = vista.findViewById(R.id.lblCoincidencia);
            lblTiempoDificultad = vista.findViewById(R.id.lblTiempoDificultad);
            imgFavorito = vista.findViewById(R.id.imgFavoritoQc);
        }
    }
}
