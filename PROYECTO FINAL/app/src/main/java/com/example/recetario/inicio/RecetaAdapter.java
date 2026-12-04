package com.example.recetario.inicio;

import com.example.recetario.R;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recetario.modelo.Receta;

import java.util.ArrayList;

// llena las tarjetas de la lista (sirve para Recetas y para Favoritos)
public class RecetaAdapter extends RecyclerView.Adapter<RecetaAdapter.RecetaViewHolder> {

    private ArrayList<Receta> recetas;
    private int layoutTarjeta; // item_receta o item_receta_favorita
    private MainActivity pantalla; // para avisar cuando se toca el corazon

    public RecetaAdapter(ArrayList<Receta> recetas, int layoutTarjeta, MainActivity pantalla) {
        this.recetas = recetas;
        this.layoutTarjeta = layoutTarjeta;
        this.pantalla = pantalla;
    }

    @NonNull
    @Override
    public RecetaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(layoutTarjeta, parent, false);
        return new RecetaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull RecetaViewHolder holder, int position) {
        Receta receta = recetas.get(position);

        holder.lblNombre.setText(receta.getNombre());

        // la foto del usuario, la de la receta precargada o la de por defecto
        if (receta.getImagen() != null)
        {
            holder.imgReceta.setImageBitmap(receta.getImagen());
        }
        else if (receta.getImgRecurso() != null)
        {
            int idImagen = pantalla.getResources().getIdentifier(receta.getImgRecurso(), "drawable", pantalla.getPackageName());
            holder.imgReceta.setImageResource(idImagen);
        }
        else
        {
            holder.imgReceta.setImageResource(R.drawable.ic_sin_foto);
        }

        int kcal = Math.round(receta.calcularCaloriasPorPorcion());
        holder.lblPaisKcal.setText(pantalla.getString(R.string.formato_pais_kcal,
                receta.getPais().getPaisDeOrigen(), kcal));

        if (receta.getEsDelUsuario())
        {
            holder.lblEtiqueta.setText(R.string.etiqueta_mia);
        }
        else
        {
            holder.lblEtiqueta.setText(R.string.etiqueta_precargada);
        }

        if (receta.getEsFavorita())
        {
            holder.imgFavorito.setImageResource(R.drawable.ic_favorito);
        }
        else
        {
            holder.imgFavorito.setImageResource(R.drawable.ic_no_favorito);
        }

        // el corazon solo llama al metodo de la pantalla
        holder.imgFavorito.setOnClickListener(v -> pantalla.cambiarFavorita(receta));

        // agregado: tocar la tarjeta abre el detalle
        holder.itemView.setOnClickListener(v -> pantalla.abrirDetalle(receta.getId()));
    }

    @Override
    public int getItemCount() {
        return recetas.size();
    }

    public void actualizarRecetas(ArrayList<Receta> nuevasRecetas) {
        recetas = nuevasRecetas;
        notifyDataSetChanged();
    }

    // guarda los componentes de una tarjeta
    public static class RecetaViewHolder extends RecyclerView.ViewHolder {
        TextView lblNombre, lblPaisKcal, lblEtiqueta;
        ImageView imgReceta, imgFavorito;

        public RecetaViewHolder(@NonNull View vista) {
            super(vista);
            lblNombre = vista.findViewById(R.id.lblNombre);
            lblPaisKcal = vista.findViewById(R.id.lblPaisKcal);
            lblEtiqueta = vista.findViewById(R.id.lblEtiqueta);
            imgFavorito = vista.findViewById(R.id.imgFavorito);
            imgReceta = vista.findViewById(R.id.imgReceta);
            imgReceta.setClipToOutline(true); // para que la foto tenga las esquinas redondas
        }
    }
}
