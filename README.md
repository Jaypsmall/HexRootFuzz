# 😈 HEX ROOT FUZZ (V.1.0.3) ![Android](https://img.shields.io/badge/Android-181717?style=flat&logo=android&logoColor=green) ![Kotlin](https://img.shields.io/badge/Kotlin-181717?style=flat&logo=kotlin&logoColor=C81AEE) <a href="https://kotlinlang.org" target="_blank"><img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/kotlin/kotlin-original.svg" height="25" alt="Kotlin" /></a>

😈 **HexRootFuzz** es una aplicación para Android diseñada para simplificar el reconocimiento web y las evaluaciones de seguridad mediante una interfaz gráfica intuitiva.

En lugar de ejecutar manualmente comandos en la terminal, HexRootFuzz proporciona un entorno integral para ejecutar herramientas de seguridad populares directamente desde Android.

<p>
  <a href="https://github.com/Jaypsmall/HexRootFuzz/releases/download/android-root/HexRootFuzz_v1.0.3.apk">
    <img src="https://img.shields.io/badge/📥_DESCARGAR_HEXROOTFUZZ_APK_v1.0.3-181717?style=for-the-badge&logo=android&logoColor=00FF66" alt="Descargar APK">
  </a>
</p>

<p>
  <a href="https://github.com/Jaypsmall/HexRootFuzz/issues/new">
    <img src="https://img.shields.io/badge/🐛_Issues-Reportar_o_sugerir-1F2937?style=for-the-badge&logo=github&logoColor=yellow" alt="Issues">
  </a>
  <a href="https://github.com/Jaypsmall/HexRootFuzz/discussions">
    <img src="https://img.shields.io/badge/💬_Discussions-Feedback_y_PRs-111827?style=for-the-badge&logo=githubdiscussions&logoColor=yellow" alt="Discussions">
  </a>
</p>

> **💬 Feedback y aportes:** 100% gratis y sin anuncios. Si la pruebas en tu laboratorio o revisas el código, deja un reporte en **Issues**, abre un hilo en **Discussions** o envía un **Pull Request** indicando dispositivo, versión de Android y herramienta probada.

---

<p align="center" width="100%">
  <img src="https://github.com/Jaypsmall/HexRootFuzz/blob/master/assets/image2.png" width="30%" />
  <img src="https://github.com/Jaypsmall/HexRootFuzz/blob/master/assets/image3.png" width="30%" />
  <img src="https://github.com/Jaypsmall/HexRootFuzz/blob/master/assets/image4.png" width="30%" />
</p>

---

## ✨ Funcionalidades

- 🔍 Integración con FFUF
- 📂 Integración con Gobuster
- 🔑 Integración con Hydra
- 📝 Generador de listas de palabras personalizadas
- 📁 Gestor de listas de palabras
- 📊 Registros de ejecución en tiempo real
- 📋 Copiar resultados
- 📤 Exportar resultados del análisis
- 🎨 Interfaz moderna con Material Design

---

## 🛠 Herramientas incluidas

### FFUF

- Fuzzing de directorios
- Descubrimiento de endpoints / API
- Detección de archivos ocultos
- Filtrado de respuestas
- Filtrado de códigos de estado

### Gobuster

- Enumeración de directorios
- Enumeración de DNS
- Descubrimiento de hosts virtuales

### Hydra

Admite pruebas de credenciales con servicios de autenticación compatibles para evaluaciones de seguridad autorizadas.

### Generador de listas de palabras

Genera listas de palabras personalizadas que incluyen:

- Directorios comunes
- Endpoints de API
- Listas de contraseñas
- Diccionarios personalizados

---

## 🚀 Requisitos

- Android 8.0+
- Termux
- Acceso root (opcional según la configuración)
- FFUF
- Gobuster
- Hydra

---

## 📂 Estructura del proyecto

~~~~text
HexRootFuzz/
│
├── app/
├── ui/
├── tools/
│ ├── ffuf
│ ├── gobuster
│ ├── hydra
│ └── wordlists
├── utilidades/
└── recursos/
~~~~

---

## ⚙ Ejemplo FFUF

~~~~bash
ffuf \
-w wordlists/directories.txt \
-u https://target.com/FUZZ \
-mc 200
~~~~

---

## 🎯 Funcionalidades planificadas

- Mejoras en el modo oscuro
- Historial de escaneo
- Exportación a JSON
- Exportación a CSV
- Informes HTML
- Configuración multihilo
- Encabezados personalizados
- Compatibilidad con cookies
- Compatibilidad con proxies
- Fuzzing recursivo

---

## 🔗 Familia HexRoot

| Aplicación | Enlace | Descripción |
| :--- | :--- | :--- |
| **⚡ HexRootFuzz** *(actual)* | [Repositorio](https://github.com/Jaypsmall/HexRootFuzz) | Fuzzing web y pruebas de estrés en Android. |
| **😈 HexRootScan** | [Repositorio](https://github.com/Jaypsmall/HexRootScan) | Auditoría de redes y pruebas de penetración en Android. |

---

## ⚠ Aviso legal

😈 **HexRootFuzz** está destinado **únicamente para pruebas de seguridad, investigación y fines educativos autorizados**.

Los usuarios son los únicos responsables de asegurarse de tener permiso explícito antes de probar cualquier objetivo.

Las pruebas de seguridad no autorizadas pueden infringir las leyes o los términos de servicio.

---

## 💙 Contribuciones

Se aceptan **Pull Requests**. Si quieres mejorar el proyecto, haz un fork, abre un **Issue** o comenta en **Discussions** con tus ideas.

---

## 📄 Licencia

Licencia MIT

---

Desarrollado con 💙 usando Kotlin + Android + Jetpack Compose
