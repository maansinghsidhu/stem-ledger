# Política de Privacidad — StemLedger

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección:** 89 Queens Head Road, Birmingham, UK  
**Correo de contacto:** maanindersinghsidhu@gmail.com  
**ID de paquete:** `com.northfield.stemledger`

## 1. Almacenamiento Local (Local-First)
StemLedger almacena tus eventos de bodas, recetas florales, variedades de tallos y listas de cámara localmente en tu dispositivo mediante Android Room y DataStore. El uso básico sin conexión no requiere cuenta, inicio de sesión ni recopila datos personales.

## 2. Inicio de Sesión Opcional con Google y Copia en la Nube
Si decides iniciar sesión opcionalmente con Google en las Herramientas de Estudio, StemLedger utiliza Google Credential Manager y Firebase Authentication (aislado por inquilino) para sincronizar tus registros a tu ruta privada de Cloud Firestore (`/users/{uid}/...`). Ningún dato se comparte con anunciantes o corredores de datos terceros.

## 3. Análisis Opcional de Documentos y Fotos por IA
Cuando los suscriptores Pro seleccionan una factura en PDF o foto de inspiración mediante el selector de fotos de Android, el archivo se envía únicamente a tu solicitud explícita a través de Firebase AI Logic (`gemini-2.5-flash`) para extraer nombres de tallos, tamaños de manojo y precios. StemLedger solicita cero permisos amplios de almacenamiento o galería multimedia.

## 4. Suscripciones y Pagos
Las suscripciones in-app y actualizaciones de por vida son procesadas de forma segura por Google Play Billing. Northfield Software LTD nunca recibe ni almacena los datos de tus tarjetas de pago.

## 5. Eliminación de Datos y Soporte
Puedes cerrar sesión, borrar el almacenamiento local de la aplicación o solicitar la eliminación de tus registros sincronizados en la nube en cualquier momento enviando un correo a `maanindersinghsidhu@gmail.com`.