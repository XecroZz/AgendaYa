package com.itq.agendaya.repository;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.itq.agendaya.model.Cita;
import com.itq.agendaya.model.Servicio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AgendaRepository {

    private final FirebaseFirestore db;

    public AgendaRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public void obtenerServicios(MutableLiveData<List<Servicio>> serviciosLiveData) {
        db.collection("servicios").addSnapshotListener((value, error) -> {
            if (error != null) return;
            if (value != null) {
                if (value.isEmpty()) {
                    seedServiciosLocales();
                } else {
                    List<Servicio> lista = value.toObjects(Servicio.class);
                    serviciosLiveData.setValue(lista);
                }
            }
        });
    }

    public void crearServicio(Servicio servicio, MutableLiveData<Boolean> success, MutableLiveData<String> errorMsg) {
        DocumentReference ref = db.collection("servicios").document();
        servicio.setId(ref.getId());
        ref.set(servicio)
                .addOnSuccessListener(aVoid -> success.setValue(true))
                .addOnFailureListener(e -> errorMsg.setValue(e.getMessage()));
    }

    public void reservarCitaConTransaccion(Cita cita, MutableLiveData<Boolean> success, MutableLiveData<String> errorMsg) {
        DocumentReference slotRef = db.collection("slots_ocupados").document(cita.getSlotKey());
        DocumentReference citaRef = db.collection("citas").document(cita.getId());

        db.runTransaction(transaction -> {
            DocumentSnapshot slotSnap = transaction.get(slotRef);
            if (slotSnap.exists()) {
                throw new FirebaseFirestoreException("Este horario ya fue reservado por otro usuario.", FirebaseFirestoreException.Code.ABORTED);
            }

            Map<String, Object> slotData = new HashMap<>();
            slotData.put("citaId", cita.getId());
            slotData.put("servicioId", cita.getServicioId());
            slotData.put("fecha", cita.getFecha());
            slotData.put("hora", cita.getHora());
            slotData.put("clienteId", cita.getClienteId());

            transaction.set(slotRef, slotData);
            transaction.set(citaRef, cita);
            return null;
        }).addOnSuccessListener(aVoid -> success.setValue(true))
          .addOnFailureListener(e -> errorMsg.setValue(e.getMessage()));
    }

    public void cancelarCitaConTransaccion(Cita cita, MutableLiveData<Boolean> success, MutableLiveData<String> errorMsg) {
        DocumentReference slotRef = db.collection("slots_ocupados").document(cita.getSlotKey());
        DocumentReference citaRef = db.collection("citas").document(cita.getId());

        db.runTransaction(transaction -> {
            transaction.update(citaRef, "estado", Cita.ESTADO_CANCELADA);
            transaction.delete(slotRef);
            return null;
        }).addOnSuccessListener(aVoid -> success.setValue(true))
          .addOnFailureListener(e -> errorMsg.setValue(e.getMessage()));
    }

    public void obtenerCitasPorUsuario(String uid, String rol, MutableLiveData<List<Cita>> citasLiveData, MutableLiveData<String> errorLiveData) {
        if (uid == null || uid.trim().isEmpty()) {
            citasLiveData.setValue(new ArrayList<>());
            return;
        }

        boolean esNegocio = "NEGOCIO".equalsIgnoreCase(rol != null ? rol.trim() : "");
        String queryField = esNegocio ? "proveedorId" : "clienteId";

        // Query sin orderBy para evitar exigir índice compuesto en Firestore
        db.collection("citas")
                .whereEqualTo(queryField, uid)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        if (errorLiveData != null) {
                            errorLiveData.setValue("Error de Firestore: " + error.getLocalizedMessage());
                        }
                        return;
                    }
                    if (value != null) {
                        List<Cita> lista = value.toObjects(Cita.class);
                        // Ordenamiento seguro en memoria Java
                        Collections.sort(lista, (c1, c2) -> {
                            if (c1.getCreadaEn() != 0 && c2.getCreadaEn() != 0) {
                                return Long.compare(c2.getCreadaEn(), c1.getCreadaEn());
                            }
                            String fh1 = (c1.getFecha() != null ? c1.getFecha() : "") + (c1.getHora() != null ? c1.getHora() : "");
                            String fh2 = (c2.getFecha() != null ? c2.getFecha() : "") + (c2.getHora() != null ? c2.getHora() : "");
                            return fh2.compareTo(fh1);
                        });
                        citasLiveData.setValue(lista);
                    }
                });
    }

    public void obtenerHorariosOcupados(String servicioId, String fecha, MutableLiveData<List<String>> horariosOcupados) {
        db.collection("slots_ocupados")
                .whereEqualTo("servicioId", servicioId)
                .whereEqualTo("fecha", fecha)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;
                    List<String> ocupados = new ArrayList<>();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        ocupados.add(doc.getString("hora"));
                    }
                    horariosOcupados.setValue(ocupados);
                });
    }

    private void seedServiciosLocales() {
        List<String> horarios = Arrays.asList("09:00", "10:00", "11:00", "12:00", "16:00", "17:00");
        List<Servicio> seed = Arrays.asList(
                new Servicio(null, "demo_prov_1", "Barbería El Centro", "Corte de Cabello y Barba", "Barbería", "Servicio completo de corte y arreglo de barba con toalla caliente.", 250.0, 60, "Calle Madero 10, Centro, Qro", horarios),
                new Servicio(null, "demo_prov_2", "Clínica Dental Qro", "Limpieza Dental Ultrasónica", "Salud", "Limpieza profunda para remover sarro y manchas.", 600.0, 45, "Zaragoza 45, Centro, Qro", horarios),
                new Servicio(null, "demo_prov_3", "Taller Express", "Afinación Mayor", "Taller", "Cambio de aceite, filtros y revisión de frenos.", 1200.0, 120, "Av. 5 de Febrero 100, Qro", horarios),
                new Servicio(null, "demo_prov_4", "Spa Armonía", "Masaje Relajante", "Estética", "Masaje antiestrés de cuerpo completo con aromaterapia.", 800.0, 60, "Juriquilla 20, Qro", horarios),
                new Servicio(null, "demo_prov_5", "Asesoría Tech", "Revisión de PC/Laptop", "Asesoría", "Diagnóstico de fallas, limpieza de virus y optimización.", 350.0, 60, "Plaza del Parque, Qro", horarios)
        );
        for (Servicio s : seed) {
            DocumentReference ref = db.collection("servicios").document();
            s.setId(ref.getId());
            ref.set(s);
        }
    }
}
