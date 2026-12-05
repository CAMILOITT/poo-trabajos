package com.example.recetario.quecocino;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recetario.R;

import java.util.ArrayList;
import java.util.HashSet;

public class IngredienteAdapter extends RecyclerView.Adapter<IngredienteAdapter.IngredienteViewHolder> {
    private ArrayList<OpcionIngrediente> ingredientes;

    private HashSet<Integer> idsMarcados = new HashSet<>();

    public IngredienteAdapter(ArrayList<OpcionIngrediente> ingredientes) {
        this.ingredientes = ingredientes;

    }

    @NonNull
    @Override

    public IngredienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_opcion_ingrediente, parent, false);
        return new IngredienteViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull IngredienteViewHolder holder, int position) {
        OpcionIngrediente ingrediente = ingredientes.get(position);
        int idIngrediente = ingrediente.getIdIngrediente();

        holder.chkIngrediente.setOnCheckedChangeListener(null);
        holder.chkIngrediente.setText(ingrediente.getNombre());
        holder.chkIngrediente.setChecked(idsMarcados.contains(idIngrediente));

        holder.chkIngrediente.setOnCheckedChangeListener((boton, marcado) -> {
            if (marcado) {
                idsMarcados.add(idIngrediente);
            } else {
                idsMarcados.remove(idIngrediente);
            }
        });
    }

    @Override
    public int getItemCount() {
        return ingredientes.size();
    }

    public void actualizarIngredientes(ArrayList<OpcionIngrediente> nuevosIngredientes) {
        ingredientes = nuevosIngredientes;
        notifyDataSetChanged();
    }

    public ArrayList<Integer> getIdsMarcados() {
        return new ArrayList<>(idsMarcados);
    }

    public static class IngredienteViewHolder extends RecyclerView.ViewHolder {
        CheckBox chkIngrediente;

        public IngredienteViewHolder(@NonNull View vista) {
            super(vista);
            chkIngrediente = vista.findViewById(R.id.chkIngrediente);
        }
    }
}
