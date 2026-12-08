package com.itq.agendaya.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.itq.agendaya.MainActivity;
import com.itq.agendaya.R;
import com.itq.agendaya.model.Cita;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class NotificationHelper {

    public static final String CHANNEL_ID = "agendaya_citas_channel";
    public static final String CHANNEL_NAME = "Recordatorios de Citas";

    public static void crearCanalNotificaciones(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notificaciones y recordatorios de citas en AgendaYa");

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void mostrarNotificacionConfirmacion(Context context, Cita cita) {
        crearCanalNotificaciones(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String titulo = "¡Cita confirmada!";
        String mensaje = (cita.getServicioTitulo() != null ? cita.getServicioTitulo() : "Tu servicio") +
                " el " + cita.getFecha() + " a las " + cita.getHora();

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(mensaje))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    public static void mostrarNotificacionRecordatorio(Context context, String servicioTitulo, String fechaHora) {
        crearCanalNotificaciones(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String titulo = "Recordatorio de cita próxima";
        String mensaje = "Tienes una cita programada para " + servicioTitulo + " (" + fechaHora + ").";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(mensaje))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    public static void programarRecordatorio(Context context, Cita cita) {
        programarRecordatorioConDelay(context, cita, calcularDelay(cita));
    }

    public static void programarRecordatorioPrueba(Context context, Cita cita) {
        // Fallback rápido de 5 segundos para pruebas del docente
        programarRecordatorioConDelay(context, cita, 5);
    }

    private static long calcularDelay(Cita cita) {
        if (cita == null || cita.getFecha() == null || cita.getHora() == null) {
            return 15; // Fallback corto
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date citaDate = sdf.parse(cita.getFecha() + " " + cita.getHora());
            if (citaDate != null) {
                long appointmentTime = citaDate.getTime();
                long targetTime = appointmentTime - TimeUnit.HOURS.toMillis(1);
                long delayMillis = targetTime - System.currentTimeMillis();
                long delaySeconds = delayMillis / 1000;

                if (delaySeconds > 0) {
                    return delaySeconds;
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        // Si la cita es en menos de 1 hora o pasada o falla el parseo, fallback de 15 segundos
        return 15;
    }

    private static void programarRecordatorioConDelay(Context context, Cita cita, long delaySeconds) {
        Data inputData = new Data.Builder()
                .putString(CitaReminderWorker.KEY_SERVICIO_TITULO, cita.getServicioTitulo())
                .putString(CitaReminderWorker.KEY_FECHA_HORA, cita.getFecha() + " " + cita.getHora())
                .build();

        OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(CitaReminderWorker.class)
                .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
                .setInputData(inputData)
                .build();

        String uniqueWorkName = "reminder_" + cita.getId();
        WorkManager.getInstance(context).enqueueUniqueWork(
                uniqueWorkName,
                ExistingWorkPolicy.REPLACE,
                workRequest
        );
    }

    public static void cancelarRecordatorio(Context context, String citaId) {
        if (context != null && citaId != null) {
            String uniqueWorkName = "reminder_" + citaId;
            WorkManager.getInstance(context).cancelUniqueWork(uniqueWorkName);
        }
    }
}
