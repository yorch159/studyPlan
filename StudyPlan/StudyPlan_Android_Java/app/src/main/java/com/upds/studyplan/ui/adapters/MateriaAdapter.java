package com.upds.studyplan.ui.adapters;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.Materia;

import java.util.ArrayList;
import java.util.List;

public class MateriaAdapter extends RecyclerView.Adapter<MateriaAdapter.MateriaViewHolder> {

    public interface OnMateriaDeleteListener {
        void onDelete(Materia materia);
    }

    private List<Materia> materias = new ArrayList<>();
    private final OnMateriaDeleteListener deleteListener;

    public MateriaAdapter(OnMateriaDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setMaterias(List<Materia> materias) {
        this.materias = materias != null ? materias : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MateriaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_materia, parent, false);
        return new MateriaViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MateriaViewHolder holder, int position) {
        Materia m = materias.get(position);
        holder.tvNombre.setText(m.nombreMat);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        try {
            circle.setColor(Color.parseColor(m.hexColor));
        } catch (Exception e) {
            circle.setColor(Color.parseColor("#4A56E2"));
        }
        holder.viewColor.setBackground(circle);

        holder.btnEliminar.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(m);
        });
    }

    @Override
    public int getItemCount() {
        return materias.size();
    }

    static class MateriaViewHolder extends RecyclerView.ViewHolder {
        final View viewColor;
        final TextView tvNombre;
        final ImageButton btnEliminar;

        MateriaViewHolder(@NonNull View itemView) {
            super(itemView);
            viewColor = itemView.findViewById(R.id.viewMateriaColor);
            tvNombre = itemView.findViewById(R.id.tvMateriaNombre);
            btnEliminar = itemView.findViewById(R.id.btnEliminarMateria);
        }
    }
}
