package com.itq.agendaya.ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.itq.agendaya.R;
import com.itq.agendaya.model.Servicio;
import com.itq.agendaya.ui.servicios.ReservarCitaActivity;
import com.itq.agendaya.util.AgendaValidator;
import java.util.ArrayList;
import java.util.List;

public class ServicioAdapter extends RecyclerView.Adapter<ServicioAdapter.ViewHolder> {

    private List<Servicio> servicios = new ArrayList<>();
    private Context context;

    public void setServicios(List<Servicio> servicios) {
        this.servicios = servicios;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_servicio, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Servicio s = servicios.get(position);
        holder.tvTitulo.setText(s.getTitulo());
        holder.tvNegocio.setText(s.getNombreNegocio());
        holder.tvDireccion.setText(s.getDireccion());
        holder.tvPrecio.setText(AgendaValidator.formatPrecio(s.getPrecio()));
        holder.chipCategoria.setText(s.getCategoria());
        holder.chipDuracion.setText(s.getDuracionMinutos() + " min");

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ReservarCitaActivity.class);
            intent.putExtra("servicioId", s.getId());
            intent.putExtra("titulo", s.getTitulo());
            intent.putExtra("negocio", s.getNombreNegocio());
            intent.putExtra("proveedorId", s.getProveedorId());
            intent.putExtra("direccion", s.getDireccion());
            intent.putExtra("precio", s.getPrecio());
            intent.putExtra("duracion", s.getDuracionMinutos());
            intent.putStringArrayListExtra("horarios", new ArrayList<>(s.getHorariosDisponibles()));
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return servicios.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvPrecio, tvNegocio, tvDireccion;
        Chip chipCategoria, chipDuracion;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvPrecio = itemView.findViewById(R.id.tvPrecio);
            tvNegocio = itemView.findViewById(R.id.tvNegocio);
            tvDireccion = itemView.findViewById(R.id.tvDireccion);
            chipCategoria = itemView.findViewById(R.id.chipCategoria);
            chipDuracion = itemView.findViewById(R.id.chipDuracion);
        }
    }
}
