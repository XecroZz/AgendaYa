package com.itq.agendaya.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.provider.CalendarContract;
import android.widget.Toast;

import com.itq.agendaya.model.Cita;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CalendarHelper {

    public static void agregarCitaAlCalendario(Context context, Cita cita) {
        if (context == null || cita == null) return;

        long beginTime = 0;
        long endTime = 0;

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date date = sdf.parse(cita.getFecha() + " " + cita.getHora());
            if (date != null) {
                beginTime = date.getTime();
                int duracion = cita.getDuracionMinutos() > 0 ? cita.getDuracionMinutos() : 60;
                endTime = beginTime + (duracion * 60L * 1000L);
            }
        } catch (ParseException e) {
            Calendar cal = Calendar.getInstance();
            beginTime = cal.getTimeInMillis();
            endTime = beginTime + (60L * 60L * 1000L);
        }

        String titulo = "Cita AgendaYa: " + (cita.getServicioTitulo() != null ? cita.getServicioTitulo() : "");
        String descripcion = "Negocio: " + cita.getNombreNegocio() +
                "\nEstado: " + cita.getEstado() +
                "\nPrecio: " + AgendaValidator.formatPrecio(cita.getPrecio());
        String ubicacion = cita.getDireccion() != null ? cita.getDireccion() : "";

        Intent intent = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginTime)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endTime)
                .putExtra(CalendarContract.Events.TITLE, titulo)
                .putExtra(CalendarContract.Events.DESCRIPTION, descripcion)
                .putExtra(CalendarContract.Events.EVENT_LOCATION, ubicacion);

        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "No se encontró una aplicación de calendario instalada.", Toast.LENGTH_LONG).show();
        }
    }
}
