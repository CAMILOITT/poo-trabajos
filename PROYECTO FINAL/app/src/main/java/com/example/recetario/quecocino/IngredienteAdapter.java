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

    //los marcados (en el orden que se marcaron) y lo ultimo que se busco
    private ArrayList<OpcionIngrediente> marcados = new ArrayList<>();
    private ArrayList<OpcionIngrediente> buscados;

    public IngredienteAdapter(ArrayList<OpcionIngrediente> ingredientes) {
        this.ingredientes = ingredientes;
        this.buscados = ingredientes;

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
                marcados.add(ingrediente);
            } else {
                idsMarcados.remove(idIngrediente);
                for (int i = 0; i < marcados.size(); i++) {
                    if (marcados.get(i).getIdIngrediente() == idIngrediente) {
                        marcados.remove(i);
                        break;
                    }
                }
            }
            ordenarMarcadosPrimero();
        });
    }

    @Override
    public int getItemCount() {
        return ingredientes.size();
    }

    public void actualizarIngredientes(ArrayList<OpcionIngrediente> nuevosIngredientes) {
        buscados = nuevosIngredientes;
        ordenarMarcadosPrimero();
    }

    //los marcados van al frente para verlos y poder desmarcarlos facil
    private void ordenarMarcadosPrimero() {
        ingredientes = new ArrayList<>(marcados);
        for (OpcionIngrediente ingrediente : buscados) {
            if (!idsMarcados.contains(ingrediente.getIdIngrediente())) {
                ingredientes.add(ingrediente);
            }
        }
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
