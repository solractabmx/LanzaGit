# LanzaGit

LanzaGit permite preparar y publicar carpetas completas, archivos individuales y archivos ZIP en repositorios de GitHub, conservando la estructura de directorios.

## Plataformas
- **Android:** Kotlin + Jetpack Compose + Android Storage Access Framework.
- **Web:** Next.js + TypeScript, desplegable en Vercel.
- **GitHub:** API de GitHub; el diseño contempla commits por lotes con Git Trees.
- **ZIP:** extracción con conservación de rutas.

## Estructura
```
.
├── app/                 # Proyecto Android; Gradle está en la raíz
├── gradle/wrapper/
├── web/                 # Aplicación Next.js (Root Directory de Vercel: web)
├── docs/
├── settings.gradle.kts
└── README.md
```

## Android / CodeAssist
Clona el repositorio completo y abre la carpeta raíz (donde está `settings.gradle.kts`). Requisitos: JDK 17 y Android SDK 35. El módulo es `app/`.

## Vercel
Configura **Root Directory** como `web`, Framework como Next.js y Build Command como `npm run build`.

La autenticación real de GitHub requiere configurar OAuth en el servidor con variables de entorno. Nunca incluyas Client Secret ni tokens privados en el código cliente.

## Estado del proyecto
Base inicial en construcción. Próximas etapas: selección de carpetas/ZIP, vista previa, autenticación GitHub y publicación con progreso y manejo de errores. Consulta `docs/ARQUITECTURA.md`.
