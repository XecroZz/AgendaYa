package com.itq.agendaya.ui.adapter;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.itq.agendaya.R;
import com.itq.agendaya.model.Cita;
import java.util.ArrayList;
import java.util.List;

public class CitaAdapter extends RecyclerView.Adapter<CitaAdapter.ViewHolder> {

    private List<Cita> citas = new ArrayList<>();
    private final OnCitaActionListener listener;

    public interface OnCitaActionListener {
        void onCancelarCita(Cita cita);
        void onAgregarCalendario(Cita cita);
        void onProbarAviso(Cita cita);
    }

    public CitaAdapter(OnCitaActionListener listener) {
        this.listener = listener;
    }

    public void setCitas(List<Cita> citas) {
        this.citas = citas;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cita, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Cita c = citas.get(position);
        holder.tvServicio.setText(c.getServicioTitulo());
        holder.tvFechaHora.setText(c.getFecha() + " a las " + c.getHora());
        holder.tvNegocio.setText("Negocio: " + c.getNombreNegocio());
        holder.tvCliente.setText("Cliente: " + c.getClienteNombre());
        holder.chipEstado.setText(c.getEstado());

        if (Cita.ESTADO_CANCELADA.equals(c.getEstado())) {
            holder.chipEstado.setChipBackgroundColorResource(android.R.color.darker_gray);
            holder.btnCancelar.setVisibility(View.GONE);
            holder.btnCal.setVisibility(View.GONE);
            holder.btnProbarAviso.setVisibility(View.GONE);
        } else {
            holder.chipEstado.setChipBackgroundColorResource(android.R.color.holo_green_light);
            holder.btnCancelar.setVisibility(View.VISIBLE);
            holder.btnCal.setVisibility(View.VISIBLE);
            holder.btnProbarAviso.setVisibility(View.VISIBLE);
        }

        holder.btnCancelar.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Cancelar Cita")
                    .setMessage("¿Estás seguro de que deseas cancelar esta cita?")
                    .setPositiveButton("Sí, cancelar", (dialog, which) -> listener.onCancelarCita(c))
                    .setNegativeButton("No", null)
                    .show();
        });

        holder.btnCal.setOnClickListener(v -> listener.onAgregarCalendario(c));
        holder.btnProbarAviso.setOnClickListener(v -> listener.onProbarAviso(c));
    }

    @Override
    public int getItemCount() {
        return citas.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvServicio, tvFechaHora, tvNegocio, tvCliente;
        Chip chipEstado;
        Button btnCancelar, btnCal;
        MaterialButton btnProbarAviso;

        ViewHolder(View itemView) {
            super(itemView);
            tvServicio = itemView.findViewById(R.id.tvServicio);
            tvFechaHora = itemView.findViewById(R.id.tvFechaHora);
            tvNegocio = itemView.findViewById(R.id.tvNegocio);
            tvCliente = itemView.findViewById(R.id.tvCliente);
            chipEstado = itemView.findViewById(R.id.chipEstado);
            btnCancelar = itemView.findViewById(R.id.btnCancelar);
            btnCal = itemView.findViewById(R.id.btnCal);
            btnProbarAviso = itemView.findViewById(R.id.btnProbarAviso);
        }
    }
}
