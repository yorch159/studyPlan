# StudyPlan - Aplicación Android Nativa (Java)

Proyecto Android Studio basado en la documentación técnica de **StudyPlan** (UPDS - Aplicaciones Móviles I).

## Características Implementadas
- **Autenticación Local (Login y Registro)**: `LoginActivity` y `RegisterActivity` conectados a Room (`EstudianteDao`) y `SessionManager` (`SharedPreferences`). Al crear una cuenta nueva se inicializan automáticamente 3 materias base y una meta semanal de 20 horas.
- **Arquitectura MVVM**: `ViewModel`, `LiveData`, `StudyPlanRepository` y `Room Database` (SQLite) con ejecución asíncrona mediante `ExecutorService`.
- **Dashboard (`InicioFragment`)**: Saludo personalizado, barra de progreso de Meta Semanal, tarjeta de Próxima Sesión, botón `+ Nueva sesión` y lista de Sesiones de Hoy.
- **Registro y Edición de Sesiones (`RegistroSesionActivity`)**: Selector de materia, `DatePicker`, `TimePicker` con validación (`horaFin > horaInicio`), chips de estado (`Completada`, `Pendiente`, `Reprogramada`) y notas opcionales.
- **Calendario (`CalendarioFragment`)**: Vista mensual interactiva con filtrado reactivo de sesiones por fecha.
- **Estadísticas (`EstadisticasFragment`)**: Total de horas semanales, comparativa porcentual vs. semana anterior, progreso de meta y gráfico circular (Donut) con `MPAndroidChart` (agrupación en "Otras" a partir de 6 materias).
- **Motivación (`MotivacionActivity`)**: Pantalla de logro con trofeo al cumplir la meta semanal.
- **Configuración y Materias (`MasFragment`)**: CRUD de materias con colores, edición de meta semanal y cierre de sesión.

## Cómo abrir en Android Studio
1. Descomprime el archivo `StudyPlan_Android_Java.zip`.
2. Abre **Android Studio** -> **File > Open** y selecciona la carpeta `StudyPlan_Android_Java`.
3. Espera a que **Gradle Sync** descargue las dependencias (requiere conexión a internet para Room, Material 3 y JitPack/MPAndroidChart).
4. Ejecuta la aplicación en un emulador (API 26+) o dispositivo físico Android.
