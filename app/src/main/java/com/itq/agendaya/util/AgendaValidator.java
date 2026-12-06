package com.itq.agendaya.util;

import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Locale;

public class AgendaValidator {

    public static String buildSlotKey(String servicioId, String fecha, String hora) {
        if (servicioId == null || fecha == null || hora == null) {
            return "";
        }
        return servicioId + "_" + fecha + "_" + hora;
    }

    public static String formatPrecio(double precio) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        return format.format(precio);
    }

    public static boolean isValidFutureDate(long timeInMillis) {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        return timeInMillis >= today.getTimeInMillis();
    }
}
