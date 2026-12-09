# AgendaYa - Reserva de Citas y Servicios Locales

> **Proyecto Final de Asignatura**  
> **Tecnológico Nacional de México - Campus Querétaro**  
> **Asignatura:** Tópicos Avanzados de Programación (SCD-1027)  
> **PRD:** #5 AgendaYa  

---

## 1. Título y Datos del Proyecto

* **Nombre de la Aplicación:** AgendaYa - Reserva de Citas y Servicios Locales
* **Institución:** Tecnológico Nacional de México (TecNM) - Campus Querétaro
* **Carrera / Asignatura:** Ingeniería en Sistemas Computacionales / Tópicos Avanzados de Programación (SCD-1027)
* **Alumno:** Emilio Martínez Villanueva
* **Grupo:** 6V
* **Docente:** Luis Arturo Barajas Hernández
* **Periodo:** Agosto - Diciembre 2026

---

## 2. Visión General y Roles

### Visión General
**AgendaYa** es una solución móvil nativa para Android desarrollada en Java siguiendo la arquitectura **MVVM (Model-View-ViewModel)** y **XML Views**. Su objetivo principal es resolver la problemática recurrente de la gestión manual e ineficiente de citas en establecimientos locales de Querétaro (tales como barberías, clínicas dentales, talleres mecánicos, spas y consultorías). 

Mediante el uso de **Cloud Firestore Transactions** atómicas, la aplicación garantiza la prevención total de duplicidad en la reserva de horarios (race conditions). Además, integra la agenda nativa del dispositivo mediante **CalendarContract** y un sistema de notificaciones locales y recordatorios programados en segundo plano con **WorkManager**.

---

### Roles de Usuario

#### 1. Cliente
* **Exploración de Catálogo:** Consulta el catálogo de servicios locales con búsqueda por texto y filtros interactivos por categoría (Barbería, Salud, Taller, Estética, Asesoría).
* **Reserva de Citas:** Selecciona una fecha mediante `MaterialDatePicker` y un horario disponible para generar la reserva en tiempo real con confirmación atómica.
* **Integración con Calendario Nativo:** Exporta directamente cualquier cita reservada al calendario del dispositivo mediante `CalendarContract`.
* **Notificaciones y Recordatorios:** Recibe una notificación local inmediata tras la confirmación de la cita y una notificación programada 1 hora antes (o de prueba en 5 segundos).
* **Gestión de Mis Citas:** Visualiza y cancela sus citas desde la pestaña "Citas", liberando automáticamente el horario reservado.

#### 2. Negocio / Proveedor
* **Publicación de Servicios:** Publica nuevos servicios locales especificando título, categoría, descripción, precio ($MXN), duración estimada en minutos y dirección del establecimiento.
* **Gestión de Agenda:** Consulta las citas solicitadas por sus clientes vinculadas a su identificador de proveedor (`proveedorId`).
* **Cancelación Operativa:** Cancela citas en caso de eventualidades, liberando atómicamente la disponibilidad en Firestore.

---

## 3. Matriz de Requisitos Técnicos

| Componente / Característica | Tecnología / API | Descripción de Implementación |
| :--- | :--- | :--- |
| **Autenticación de Usuarios** | Firebase Auth | Registro e inicio de sesión por correo y contraseña. Manejo de sesiones persistentes y cierre de sesión seguro. |
| **Gestión de Roles** | Cloud Firestore (`usuarios/{uid}`) | Control de acceso diferenciado (`CLIENTE` vs `NEGOCIO`) asignado durante el registro y almacenado en Firestore. |
| **Catálogo de Servicios** | Cloud Firestore (`servicios`) | Lectura en tiempo real mediante `SnapshotListener`. Incluye sembrado automático (*seeding*) de 5 negocios representativos de Querétaro en el primer arranque. |
| **Transacciones Atómicas** | Cloud Firestore (`slots_ocupados`, `citas`) | Uso de `db.runTransaction(...)` para evaluar la existencia previa de un horario (`slotKey = servicioId_fecha_hora`) antes de insertar la cita, evitando colisiones. |
| **Integración con Calendario** | `CalendarContract.Events` | Lanzamiento de `Intent.ACTION_INSERT` parametrizando horas de inicio/fin, título, descripción y ubicación en la app de calendario nativa. |
| **Notificaciones Locales** | Android `NotificationManager` | Creación del canal `agendaya_citas_channel` (`IMPORTANCE_HIGH`) y envío de notificaciones inmediatas al confirmar una cita. Solicitud de permiso `POST_NOTIFICATIONS` en Android 13+. |
| **Recordatorios en Segundo Plano** | AndroidX `WorkManager` | Programación de tareas únicas (`OneTimeWorkRequest` con `ExistingWorkPolicy.REPLACE`) a través de `CitaReminderWorker` para alertas 1 hora antes de la cita o de prueba en 5 segundos. |
| **Arquitectura de Software** | MVVM (Java + XML Views) | Separación en capas: `model`, `repository`, `viewmodel`, `ui` (Activities, Fragments, Adapters) y `util` con `LiveData`. |

---

## 4. Demostración Visual

A continuación se presentan las capturas de pantalla representativas del flujo funcional de **AgendaYa**:

| Pantalla de Inicio de Sesión | Pantalla de Registro | Catálogo de Servicios |
| :---: | :---: | :---: |
| ![Inicio de Sesión](screenshots/01_login.png) | ![Registro de Usuario](screenshots/02_registro.png) | ![Catálogo de Servicios](screenshots/03_servicios.png) |

| Reserva de Cita | Gestión de Mis Citas | Notificación y Calendario |
| :---: | :---: | :---: |
| ![Reserva de Cita](screenshots/04_reservar_cita.png) | ![Gestión de Citas](screenshots/05_citas.png) | ![Notificación y Calendario](screenshots/06_notificacion.png) |

---

## 5. Instrucciones de Compilación y Ejecución

### Prerrequisitos
* **Android Studio:** Jellyfish / Koala (2024.1+) o superior.
* **JDK:** Versión 17 o 21 configurada en Gradle.
* **Dispositivo / Emulador:** Android 8.0 (API Nivel 26) o superior.
* **Google Play Services:** Requerido para Firebase en el emulador o dispositivo físico.

---

### Pasos para Clonar y Compilar

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/emiliomartinez/AgendaYa.git
   cd AgendaYa
   ```

2. **Abrir en Android Studio:**
   Seleccionar `File > Open` y elegir el directorio raíz del proyecto.

3. **Verificar Configuración de Firebase:**
   Asegurarse de que el archivo `app/google-services.json` esté ubicado correctamente dentro de la carpeta `app/` para que el plugin `com.google.gms.google-services` procese la configuración.

4. **Sincronizar y Compilar:**
   Ejecutar la sincronización de Gradle desde la barra superior de Android Studio o mediante terminal:
   ```bash
   ./gradlew assembleDebug
   ```

5. **Instalación Directa del Binario (APK):**
   Si deseas instalar el archivo APK precompilado incluido en el proyecto:
   ```bash
   adb install apk/app-debug.apk
   ```

---

## 6. Ejecución de Pruebas

El proyecto cuenta con una suite completa de pruebas unitarias locales (**JUnit 4**) y pruebas de interfaz de usuario instrumentadas (**Espresso**).

### 1. Pruebas Unitarias Locales (JVM)
Se ejecutan sobre la JVM local sin necesidad de emulador o contexto de Android:
```bash
./gradlew testDebugUnitTest
```
* **`AuthValidatorTest.java`**: Verifica la validación de formato de correo electrónico, longitud mínima de contraseña ($\ge 6$ caracteres), nombres no vacíos y constantes de rol (`ROL_CLIENTE`, `ROL_NEGOCIO`).
* **`AgendaValidatorTest.java`**: Valida la construcción determinista de la clave `slotKey` (`servicioId_fecha_hora`), el formateo de precios en moneda local ($MXN) y la lógica de validación de fechas presentes/futuras vs pasadas.

### 2. Pruebas Instrumentadas de UI (Espresso)
Se ejecutan en un emulador o dispositivo físico conectado:
```bash
./gradlew connectedDebugAndroidTest
```
* **`LoginActivityEspressoTest.java`**: Ejecuta las pruebas de UI utilizando `ActivityScenarioRule<LoginActivity>`. Verifica la visibilidad de los elementos en `LoginActivity`, el auto-llenado de credenciales con el Chip "Demo Cliente", y la navegación a `RegisterActivity`.

---

## 7. Cuentas de Prueba (Demo Accounts)

Para facilitar la evaluación docente y auditoría de la aplicación, la pantalla de inicio de sesión incluye accesos rápidos (*Chips*) que auto-llenan las siguientes credenciales de prueba:

| Rol | Correo Electrónico | Contraseña | Descripción de Uso |
| :---: | :---: | :---: | :--- |
| **Cliente** | `cliente@agendaya.com` | `AgendaYa123!` | Cuenta de pruebas para explorar servicios, filtrar categorías, agendar citas con transacciones y probar notificaciones/calendario. |
| **Negocio** | `negocio@agendaya.com` | `AgendaYa123!` | Cuenta de proveedor para publicar nuevos servicios locales a través del botón flotante y visualizar citas recibidas. |

---
*© 2026 Emilio Martínez Villanueva - TecNM Campus Querétaro.*
