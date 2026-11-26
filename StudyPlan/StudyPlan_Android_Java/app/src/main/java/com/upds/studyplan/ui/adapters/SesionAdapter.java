package com.upds.studyplan.ui.adapters;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.SesionEstudio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SesionAdapter extends RecyclerView.Adapter<SesionAdapter.SesionViewHolder> {

    public interface OnSesionClickListener {
        void onSesionClick(SesionEstudio sesion);
        void onToggleCompletada(SesionEstudio sesion);
    }

    private List<SesionEstudio> sesiones = new ArrayList<>();
    private final Map<Integer, Materia> materiaMap = new HashMap<>();
    private final OnSesionClickListener listener;

    public SesionAdapter(OnSesionClickListener listener) {
        this.listener = listener;
    }

    public void setSesiones(List<SesionEstudio> sesiones) {
        this.sesiones = sesiones != null ? sesiones : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setMaterias(List<Materia> materias) {
        materiaMap.clear();
        if (materias != null) {
            for (Materia m : materias) {
                materiaMap.put(m.idMateria, m);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SesionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sesion, parent, false);
        return new SesionViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SesionViewHolder holder, int position) {
        SesionEstudio s = sesiones.get(position);
        Materia m = materiaMap.get(s.idMateria);

        String nombreMateria = (m != null) ? m.nombreMat : "Materia";
        String hexColor = (m != null) ? m.hexColor : "#4A56E2";

        holder.tvMateria.setText(nombreMateria);
        holder.tvHorario.setText(s.horaInicio + " - " + s.horaFin);
        holder.tvEstado.setText(s.estado);

        boolean completada = "Completada".equalsIgnoreCase(s.estado);
        if (completada) {
            holder.ivEstado.setImageResource(R.drawable.ic_check_circle);
            holder.ivEstado.setColorFilter(Color.parseColor("#2ECC71"));
            holder.tvEstado.setTextColor(Color.parseColor("#1E8449"));
            holder.tvEstado.setBackgroundResource(R.drawable.bg_badge_completada);
        } else if ("Reprogramada".equalsIgnoreCase(s.estado)) {
            holder.ivEstado.setImageResource(R.drawable.ic_circle_outline);
            holder.ivEstado.setColorFilter(Color.parseColor("#F39C12"));
            holder.tvEstado.setTextColor(Color.parseColor("#B9770E"));
            holder.tvEstado.setBackgroundResource(R.drawable.bg_badge_reprogramada);
        } else {
            holder.ivEstado.setImageResource(R.drawable.ic_circle_outline);
            try {
                holder.ivEstado.setColorFilter(Color.parseColor(hexColor));
            } catch (Exception e) {
                holder.ivEstado.setColorFilter(Color.parseColor("#4A56E2"));
            }
            holder.tvEstado.setTextColor(Color.parseColor("#4A56E2"));
            holder.tvEstado.setBackgroundResource(R.drawable.bg_badge_pendiente);
        }

        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        try {
            dot.setColor(Color.parseColor(hexColor));
        } catch (Exception e) {
            dot.setColor(Color.parseColor("#4A56E2"));
        }
        holder.viewColorDot.setBackground(dot);

        holder.ivEstado.setOnClickListener(v -> {
            if (listener != null) listener.onToggleCompletada(s);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onSesionClick(s);
        });
    }

    @Override
    public int getItemCount() {
        return sesiones.size();
    }

    static class SesionViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivEstado;
        final View viewColorDot;
        final TextView tvMateria;
        final TextView tvHorario;
        final TextView tvEstado;

        SesionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivEstado = itemView.findViewById(R.id.ivEstado);
            viewColorDot = itemView.findViewById(R.id.viewColorDot);
            tvMateria = itemView.findViewById(R.id.tvMateria);
            tvHorario = itemView.findViewById(R.id.tvHorario);
            tvEstado = itemView.findViewById(R.id.tvEstado);
        }
    }
}
