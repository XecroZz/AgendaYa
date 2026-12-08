package com.itq.agendaya.util;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class CitaReminderWorker extends Worker {

    public static final String KEY_SERVICIO_TITULO = "servicio_titulo";
    public static final String KEY_FECHA_HORA = "fecha_hora";

    public CitaReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Data inputData = getInputData();
        String servicioTitulo = inputData.getString(KEY_SERVICIO_TITULO);
        String fechaHora = inputData.getString(KEY_FECHA_HORA);

        if (servicioTitulo == null) servicioTitulo = "Tu cita";
        if (fechaHora == null) fechaHora = "pronto";

        NotificationHelper.mostrarNotificacionRecordatorio(
                getApplicationContext(),
                servicioTitulo,
                fechaHora
        );

        return Result.success();
    }
}
