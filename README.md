<div align="center">

<img src="docs/img/logo.png" alt="BackToMe" width="160" />

# BackToMe

### Hackatec 2025 · Ingeniería de Lenguaje

App Android que conecta a pacientes con su psicólogo y usa **procesamiento de lenguaje natural** para analizar las notas que escribe el paciente y detectar señales emocionales.

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?logo=firebase&logoColor=black)
![Hilt](https://img.shields.io/badge/Hilt-DI-34A853)
![Android](https://img.shields.io/badge/Android-24%2B-3DDC84?logo=android&logoColor=white)

</div>

---

## ¿De qué trata?

**BackToMe** es un prototipo para acompañar procesos de terapia psicológica entre sesiones.

- El **paciente** escribe notas (una especie de diario) sobre cómo se siente.
- El **psicólogo** lee esas notas, las comenta y puede pedir un **análisis automático del texto**. El análisis le muestra el sentimiento de cada oración, el sentimiento que predomina y alertas sobre frases preocupantes.

La idea es que el psicólogo llegue a la siguiente sesión con un **reporte interpretativo** de lo que el paciente escribió, en vez de leer todo desde cero.

<table>
  <tr>
    <td align="center" width="25%"><img src="docs/img/welcome1.png" width="140" /><br /><b>¡Bienvenido!</b><br /><sub>Detección rápida de señales emocionales</sub></td>
    <td align="center" width="25%"><img src="docs/img/welcome2.png" width="140" /><br /><b>Análisis inteligente de textos</b><br /><sub>Reportes interpretativos para la próxima sesión</sub></td>
    <td align="center" width="25%"><img src="docs/img/welcome3.png" width="140" /><br /><b>Privacidad y ética clínica</b><br /><sub>Datos protegidos con protocolos éticos</sub></td>
    <td align="center" width="25%"><img src="docs/img/welcome4.png" width="140" /><br /><b>Comienza tu viaje</b><br /><sub>Crea tu perfil en un minuto</sub></td>
  </tr>
</table>

---

## Tipos de usuario

La app tiene dos roles (`USER` y `PROFESSIONAL`). Cada rol entra a una sección distinta después del login.

### Paciente
- **Inicio:** un consejo del día y tips de bienestar (respiración 4-7-8, meditación, gratitud).
- **Notas:** escribe notas con título y contenido, y ve los comentarios que deja su psicólogo.
- **Elegir psicólogo:** consulta el perfil del profesional (especialidad, experiencia y biografía) y lo elige como su psicólogo de confianza.
- **Mi cuenta:** sus datos personales.

### Psicólogo
- **Perfil profesional:** especialidad, número de cédula, años de experiencia y biografía. Sirve para verificar el perfil.
- **Pacientes:** la lista de pacientes asignados.
- **Notas:** lee las notas de sus pacientes, las marca como vistas y agrega comentarios.
- **Análisis de sentimiento:** con un botón manda la nota al modelo de lenguaje y recibe el reporte.

---

## Análisis de lenguaje

Es el núcleo del reto de **Ingeniería de Lenguaje**. La app manda el texto de la nota a un servicio de NLP, `POST /analyze`, que responde con:

| Campo | Qué contiene |
|---|---|
| `sentence_analysis` | Cada oración con su etiqueta (**positivo**, **negativo** o **neutro/ambivalente**) y la confianza del modelo |
| `sentiment_distribution` | Cuántas oraciones hay de cada sentimiento |
| `predominant_sentiment` | El sentimiento que predomina en la nota |
| `alerts` | Alertas detectadas, cada una con su tipo, una descripción y las oraciones de contexto |

En la app, el reporte se muestra así:
- una tarjeta con el **sentimiento predominante**,
- una gráfica con la **distribución de sentimientos**,
- la lista de **oraciones** con su etiqueta y su confianza, que se puede filtrar y buscar,
- tarjetas de **alerta** que señalan las frases que el psicólogo debería revisar.

Cada sentimiento tiene su color: verde para positivo, rojo para negativo, azul para neutro/ambivalente y gris para cualquier otro.

> El modelo de NLP corre en un servidor aparte que no está en este repositorio. Durante el hackatón se expuso con **ngrok**, así que la URL en `NetworkModule.kt` era temporal y ya no funciona.

---

## Arquitectura

```
app/src/main/java/com/prototipo/
├── ui/
│   ├── view/section1/   # Splash, onboarding, login y registro
│   ├── view/section2/   # Pantallas del paciente
│   ├── view/section3/   # Pantallas del psicólogo
│   └── components/      # Componentes reutilizables, drawer y vista del análisis
├── viewModel/           # Un ViewModel por flujo (auth, registro, paciente, psicólogo…)
├── data/
│   ├── repository/      # Auth, notas, usuario y psicólogo (interfaz + implementación)
│   ├── service/         # Retrofit: NoteService → POST /analyze
│   ├── module/          # Módulos de Hilt (Firebase, red, auth)
│   ├── model/           # User, Note, PatientData, PsychologistData, PredictionResponse…
│   └── store/           # DataStore para recordar si ya se vio el onboarding
└── nav/                 # Navegación según el tipo de usuario
```

- **Patrón:** MVVM con repositorios, e inyección de dependencias con Hilt.
- **Datos:** Firebase Auth para las cuentas, y Firestore con las colecciones `users` y `notes`.

## Stack

| Capa | Tecnología |
|---|---|
| UI | Kotlin, Jetpack Compose, Material 3, Lottie, Haze (efecto blur) |
| Navegación | Navigation Compose |
| Estado y DI | ViewModel, Coroutines, Hilt |
| Backend | Firebase Auth, Firestore, Realtime Database, Remote Config, Crashlytics |
| NLP | Retrofit + Gson contra el servicio `/analyze` |
| Persistencia local | DataStore Preferences |

**Android:** `minSdk 24`, `targetSdk 36`.

---

## Cómo correrlo

1. Abre el proyecto en **Android Studio**.
2. Coloca tu `google-services.json` de Firebase en `app/`.
3. Levanta el servicio de análisis de texto y cambia la `baseUrl` en `data/module/NetworkModule.kt` por su URL.
4. Ejecuta la configuración `app` en un emulador o dispositivo.

---

## Equipo

Proyecto desarrollado para **Hackatec 2025**, en la categoría de Ingeniería de Lenguaje, con el equipo de **Luminyx**.

<img src="docs/img/luminyx.png" alt="Luminyx" width="90" />
