# StemLedger — Banco de Trabajo de Tallos, Manojos y Cámara Frigorífica

**StemLedger** (`com.northfield.stemledger`) es un banco de trabajo para Android diseñado para floristas independientes de bodas y eventos que funciona 100 % sin conexión. Permite crear recetas de arreglos florales dentro de cámaras frigoríficas, redondear totales de tallos a tamaños reales de manojos mayoristas (10/12/25/50), realizar un seguimiento exacto de mermas y excedentes, separar márgenes florales y de materiales, y verificar listas de cámara desde la pantalla de inicio con un widget Jetpack Glance.

## Funcionalidades Principales
- **Banco de Recetas en Acordeón:** Ramos de novia, centros de mesa e instalaciones ceremoniales con expansión y una barra flotante de resumen de manojos y cámara.
- **Motor de Manojos y Márgenes Mayoristas:** Agrega cantidades de tallos por variedad, añade márgenes de merma configurables, redondea a manojos enteros de mayorista y calcula presupuestos de venta al cliente (`margen floral + margen de materiales + mano de obra + tarifa de entrega`).
- **Anillo de Excedentes y Lienzo de Asignación:** Componente interativo Jetpack Compose `Canvas` para visualizar tallos netos, margen de merma y excedentes de manojos enteros.
- **Lista de Cámara y Widget Glance:** Agrupadas por paleta de colores (`IVORY`, `BLUSH`, `TERRACOTTA`, `EUCALYPTUS`, etc.) con progreso en tiempo real en la pantalla de inicio.
- **Studio Pro (Google Play Billing v8):** Análisis de facturas de mayoristas y tableros de inspiración mediante Gemini 2.5 Flash con selector de fotos sin permisos, PDFs profesionales de propuestas y cámaras, archivos ilimitados y sincronización opcional con Google Cloud Firestore.

## Garantía de Privacidad Local-First
Los cálculos de recetas, el almacenamiento local con Room y SQLite, las exportaciones CSV/JSON y el widget de cámara funcionan 100 % sin conexión, sin anuncios y sin inicios de sesión obligatorios.

## Compilación desde el Código Fuente
```bash
./gradlew assembleDebug
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```