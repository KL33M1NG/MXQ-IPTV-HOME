# MXQ IPTV Home — Decodificador Edition

Launcher Android nativo para MXQ Pro RK3229, Android 7.1.2 (API 25), sin bibliotecas externas ni permisos de red. No modifica el firmware ni desactiva el launcher original. No incorpora contenido: abre OTT Navigator, conservando sus datos.

## Compilar

Subir el contenido de esta carpeta a un repositorio GitHub propio (incluyendo `.github/workflows/build.yml`). En Actions, seleccionar **Compilar MXQ IPTV Home**, Run workflow (si no se inició con el push). Descargar el artefacto MXQ-IPTV-HOME y descomprimirlo. Contiene MXQ-IPTV-HOME.apk si la compilación y lint pasan. Alternativa local: JDK 17, Gradle 8.7, SDK 34 y `gradle :app:assembleDebug`.

## Instalar y probar

Desde la carpeta de scrcpy en PowerShell, con el APK guardado en Descargas:

```powershell
$device = '192.168.100.171:5555'
.\adb.exe -s $device install -r "$env:USERPROFILE\Downloads\MXQ-IPTV-HOME.apk"
.\adb.exe -s $device shell am start -n ar.mxq.iptvhome/.HomeActivity
```

Probar «Ver televisión», botón Atrás, configuración y el control remoto antes de cambiar Home. El arranque automático se dispara al recibir el intent HOME, no con el comando de prueba explícito. Desde la pantalla del launcher, elegir «Cambiar pantalla de inicio» y seleccionar MXQ IPTV Home si el firmware permite hacerlo. Si no aparece, consultar `adb shell cmd package help` y `adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME`; no deshabilitar el launcher original. Mantener ADB hasta probar el reinicio. Desactivar en OTT su propio autoarranque si ambos mecanismos se interfieren.

El launcher abre OTT una vez por arranque si puede identificar el arranque mediante boot_id o boot_count; si no, una vez por proceso. En este último caso, Android puede volver a abrir OTT si recrea el proceso; el botón de inicio automático permite desactivar esta conducta. La reanudación del último canal depende de las opciones de OTT. El logo de firmware y el tiempo de inicialización Android no cambian.

## Recuperación

```powershell
.\adb.exe -s $device shell pm enable --user 0 com.droidlogic.mboxlauncher
.\adb.exe -s $device uninstall ar.mxq.iptvhome
.\adb.exe -s $device shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
```

Solo se elimina el launcher nuevo; no se elimina OTT Navigator ni su lista. Las compilaciones debug de distintos ejecutores de GitHub pueden estar firmadas con claves diferentes. Si una actualización devuelve INSTALL_FAILED_UPDATE_INCOMPATIBLE, volver al launcher original, desinstalar únicamente ar.mxq.iptvhome y reinstalar. Para actualizaciones regulares usar una clave propia persistente.

## Estado

Código inicial V1.0, no compilado ni probado en el TV Box al momento de entrega. Requiere comprobar que el firmware permita elegir un HOME de terceros y que el control remoto navegue correctamente. No usa root, servicios residentes, ni cambios de particiones.
