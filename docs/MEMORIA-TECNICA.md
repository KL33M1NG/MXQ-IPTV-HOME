# MXQ IPTV Home — Memoria técnica del proyecto

**Antes y después de la reconversión de un MXQ Pro 4K en decodificador IPTV dedicado**  
Fecha de corte: 27 de noviembre de 2026 · Versión validada parcialmente en equipo: 1.1 (API 25)  
Repositorio: [KL33M1NG/MXQ-IPTV-HOME](https://github.com/KL33M1NG/MXQ-IPTV-HOME)

## 1. Resumen ejecutivo

El proyecto reutiliza un TV Box de recursos limitados como receptor de televisión por Internet. Se conservó Android original, se redujeron aplicaciones y servicios prescindibles, se instaló OTT Navigator y se desarrolló un launcher nativo específico. No se flasheó el firmware, no se modificaron particiones del sistema y no se obtuvo acceso root. Se incorporaron compilación automatizada, firma permanente de APK y mecanismos de recuperación.

## 2. Identificación del equipo

| Parámetro | Identificación técnica |
|---|---|
| Nombre comercial | MXQ Pro 4K 5G |
| Plataforma | Rockchip RK3229 / rk322x_box; placa rk30sdk |
| CPU | 4 núcleos Cortex-A7, ARMv7 de 32 bits; hasta 1008 MHz según firmware |
| Sistema real | Android 7.1.2 (API 25); la propiedad de versión anuncia 11.1, incompatible con API y fingerprint |
| Kernel | Linux 3.10.104 |
| RAM reconocida | 1.021.880 KiB (997,93 MiB) |
| Almacenamiento | eMMC de 7,29 GiB; partición /data de 4,8 G según df |
| Resolución comprobada | 1280 × 720 |
| Seguridad | Parche declarado 2017-04-05; SELinux deshabilitado; ADB shell UID 2000, sin root |

La denominación comercial 4K no acredita reproducción 4K ni rendimiento de todos los formatos. No se verificó una ROM alternativa compatible ni se realizó una imagen completa del firmware.

## 3. Comparación cuantitativa

| Indicador | Antes | Después | Diferencia observada |
|---|---:|---:|---:|
| RAM disponible (MemAvailable) | 416,21 MiB | 656,13 MiB | +239,92 MiB |
| RAM disponible / total | 41,7 % | 65,7 % | +24,0 puntos porcentuales |
| PSS launcher | 19,96 MiB (original) | 8,17 MiB (V1.1) | −59,1 % |
| Espacio libre /data (df -h) | 1,2 G | 2,5 G | +1,3 G aprox. |
| Finalización de animación Android | 42,280 s | 38,601 s | −3,679 s (−8,7 %) |
| Habilitación de pantalla | 38,446 s | 35,503 s | −2,943 s |
| Duración de apertura OTT | 4,880 s | 4,165 s | −0,715 s |
| Tamaño APK launcher | 12,41 KiB (V1.0 debug) | 14,84 KiB (V1.1 debug) | +2,43 KiB |

**Método y límites.** Los datos son instantáneas de ADB en diferentes momentos y condiciones, no un ensayo controlado. PSS es memoria proporcional del proceso, no memoria exclusiva. MemAvailable incluye memoria recuperable. El valor de APK V1.1 corresponde a la compilación debug anterior a la firma permanente: el tamaño de la release firmada no fue registrado. Los eventos internos de arranque no incluyen necesariamente el tiempo de bootloader ni el tiempo hasta el primer canal. La medición externa anterior de 56,55 s hasta sys.boot_completed no tiene una medición final equivalente. No se atribuye causalidad a una sola intervención.

### Evolución de la memoria utilizada

| Etapa | Used RAM según dumpsys |
|---|---:|
| Diagnóstico original | 616.374 KiB / 601,93 MiB |
| Limpieza inicial, reposo | 336.940 KiB / 329,04 MiB |
| IPTV en primer plano, antes de desactivar MediaCenter | 371.661 KiB / 362,95 MiB |
| Reproducción, MediaCenter activo | 400.439 KiB / 391,05 MiB |
| Reproducción, MediaCenter desactivado | 390.408 KiB / 381,26 MiB |

No se registró Used RAM en la última medición V1.1; no se debe inferir a partir de MemAvailable.

## 4. Intervenciones realizadas

1. Diagnóstico por ADB y visualización con scrcpy; identificación del hardware real.
2. Desactivación reversible de componentes innecesarios, eliminación de aplicaciones de entretenimiento y navegadores, y ajuste de las tres escalas de animación de Android a cero.
3. Instalación de OTT Navigator (`studio.scillarium.ottnavigator`) y prueba con lista IPTV pública de Argentina. Se recomienda utilizar fuentes autorizadas.
4. Desarrollo del launcher `ar.mxq.iptvhome`, conservando el launcher original habilitado como alternativa.
5. Auditoría de servicios del fabricante. MediaCenter (`com.rockchips.mediacenter`) fue desactivado; inicialmente reapareció después de reiniciar. Tras una segunda desactivación y detención, una verificación posterior al reinicio confirmó que estaba deshabilitado y sin procesos activos.
6. Se conservaron los servicios críticos y los decodificadores nativos. Se decidió no modificar bootloader, bootanimation.zip, ZRAM ni firmware; el ajuste temporal `debug.sf.nobootanimation` no persistió.

### Inventario de cambios

**Desinstalaciones confirmadas:** `com.android.mgstv`, `ar.com.cablevision.attv.android.myminerva`, `tv.pluto.android`, `org.xbmc.kodi`, `com.netflix.mediaclient`, `com.google.android.youtube.tv`, `com.bbqbar.browser`, `com.android.chrome`, `org.mozilla.firefox`, `com.esaba.downloader`.

**Deshabilitados registrados:** `com.abupdate.fota_demo_iot`, `com.rockchips.dlna`, `com.rockchip.wfd`, `com.android.vending`, `com.android.printspooler`, `com.android.dreams.basic`, `com.system.android.infos.guard`, `com.google.android.syncadapters.contacts`, `com.google.android.gms`, `com.google.android.syncadapters.calendar`, `com.google.android.backuptransport`, `com.android.calculator2`, `com.android.music`, y posteriormente `com.rockchips.mediacenter`. No se certifica que todos permanezcan deshabilitados en cada reinicio; comprobar antes de replicar.

## 5. Arquitectura del launcher

- Java nativo; sin bibliotecas externas, WebView ni servicios permanentes propios.
- minSdk/targetSdk 25, compileSdk 34; interfaz minimalista compatible con navegación D-pad.
- HOME predeterminado, apertura de OTT Navigator y preferencia de inicio automático. Identificación del arranque mediante boot_id o boot_count, con alternativa limitada al proceso.
- V1.1: detección de red mediante ACCESS_NETWORK_STATE; espera acotada de 15 s si no hay conexión, hasta tres intentos de apertura ante errores de lanzamiento, cancelación al abandonar la actividad.
- Menú de mantenimiento bajo demanda: RAM, almacenamiento, red activa, tiempo encendido e inicio automático. No verifica disponibilidad del servidor IPTV ni supervisa fallos de reproducción en segundo plano.

![Pantalla principal V1.1](img/launcher-v1.1.png)

![Diagnóstico de mantenimiento V1.1](img/mantenimiento-v1.1.png)

Capturas reales del equipo, recortadas al área de Android. El menú mostró 612 MiB disponibles de 997 MiB, 2563 MiB libres, Wi-Fi y 8 minutos de actividad. La pulsación táctil larga funcionó; la simulación de OK prolongado no fue concluyente.

## 6. Validación multimedia y estabilidad

Los registros de MediaCodec identificaron `OMX.rk.video_decoder.avc` (H.264) y `OMX.rk.video_decoder.m2v` (MPEG-2), con envío de datos al VPU mediante `Rkvpu_SendInputData`. El audio AAC utilizó `OMX.google.aac.decoder`. Se observaron advertencias de capacidades del controlador antiguo; no se consideran por sí solas prueba de fallo. Los registros de inicialización no certifican todos los formatos, resoluciones ni reproducción visual sostenida.

Prueba de reproducción de un canal: 11 muestras, intervalo nominal de 30 s, duración real de 5 min 10 s (22:24:38–22:29:48).

| Minuto nominal | RAM disponible (MiB) | OTT PSS (MiB) |
|---:|---:|---:|
| 0 | 550,55 | 83,87 |
| 0,5 | 550,20 | 84,33 |
| 1 | 553,18 | 84,95 |
| 1,5 | 553,15 | 82,53 |
| 2 | 549,73 | 85,41 |
| 2,5 | 555,73 | 80,74 |
| 3 | 557,75 | 79,28 |
| 3,5 | 553,38 | 84,03 |
| 4 | 550,09 | 86,54 |
| 4,5 | 550,20 | 84,93 |
| 5 | 548,14 | 86,39 |

RAM disponible: 548,14–557,75 MiB. OTT PSS: 79,28–86,54 MiB. No hubo crecimiento sostenido evidente en este intervalo; no descarta fugas durante sesiones prolongadas. Swap total: cero. Temperatura del SoC: no validada.

## 7. Historial de desarrollo y firma

| Hito | Referencia |
|---|---|
| V1.0 respaldada | [v1.0.0](https://github.com/KL33M1NG/MXQ-IPTV-HOME/tree/v1.0.0), commit 9050daa |
| Rama de desarrollo | [desarrollo-v1.1](https://github.com/KL33M1NG/MXQ-IPTV-HOME/tree/desarrollo-v1.1) |
| CI de desarrollo | 0bfcf2f |
| Inicio inteligente y mantenimiento | 4b73dbd; [CI 46093587071](https://github.com/KL33M1NG/MXQ-IPTV-HOME/actions/runs/46093587071) |
| Firma permanente y verificación | 11735b9; [CI 46094093483](https://github.com/KL33M1NG/MXQ-IPTV-HOME/actions/runs/46094093483) |

La compilación debug inicial no pudo actualizarse por diferencia de certificados (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). Se generó una clave RSA de 4096 bits, válida hasta abril de 2054, se configuró GitHub Actions con secretos y se añadió verificación SHA-256 antes de publicar la APK release. La migración requirió desinstalar únicamente el launcher anterior; OTT Navigator es independiente. Se confirmó posteriormente `versionCode=2`, `versionName=1.1`. Las futuras actualizaciones requieren conservar firma y código de versión compatibles. No se incluyen claves privadas, contraseñas ni direcciones de red particulares.

## 8. Reproducción del diagnóstico y recuperación

Ejecutar en PowerShell con adb disponible y sustituir `<IP>` por la dirección del equipo. No exponer ADB a Internet.

```powershell
$device = "<IP>:5555"
adb connect $device
adb -s $device shell cat /proc/meminfo
adb -s $device shell dumpsys meminfo ar.mxq.iptvhome
adb -s $device shell dumpsys package ar.mxq.iptvhome
adb -s $device shell pm list packages -d
adb -s $device shell logcat -b events -d
```

Actualización de APK release con la misma firma: `adb -s $device install -r MXQ-IPTV-HOME.apk`. No desinstalar por rutina. Si MediaCenter es necesario para alguna función, revertir con `adb -s $device shell pm enable --user 0 com.rockchips.mediacenter`.

Recuperación del HOME original, si el launcher personalizado falla (la desinstalación elimina sus preferencias):

```powershell
adb -s $device shell pm enable --user 0 com.droidlogic.mboxlauncher
adb -s $device uninstall ar.mxq.iptvhome
adb -s $device shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
```

## 9. Estado y pendientes

- [x] Identificación del equipo, limpieza y launcher dedicado.
- [x] Inicialización de decodificadores Rockchip H.264 y MPEG-2.
- [x] Estabilidad de memoria en prueba corta.
- [x] Compilación release y verificación de firma permanente.
- [x] Instalación V1.1 y menú de mantenimiento visible.
- [x] MediaCenter deshabilitado en último reinicio comprobado.
- [ ] Ensayo controlado de arranque sin red y recuperación tras reconexión.
- [ ] Reproducción prolongada y validación completa del control remoto.
- [ ] Publicación de V1.1 como versión estable (no se ha fusionado a main).
- [ ] Desactivar ADB al finalizar; utilizar red aislada y evitar cuentas personales.

El servicio privilegiado `com.android.service` merece auditoría adicional, pero no se demostró que sea malware. El firmware antiguo y SELinux desactivado siguen siendo riesgos; la limpieza no equivale a una actualización de seguridad. No se recomienda continuar deshabilitando servicios sin una copia de firmware y pruebas de dependencias.

## 10. Conclusión

El MXQ pasó de ser un TV Box generalista con aplicaciones sobrantes a un equipo dedicado a IPTV, con aproximadamente 240 MiB adicionales de memoria disponible en las instantáneas comparadas, un launcher de bajo consumo y un proceso propio de compilación y firma. El objetivo de reutilizar el hardware sin modificar el firmware se cumplió; la validación final a largo plazo continúa pendiente.

**Fuentes primarias:** diagnóstico inicial ADB (`Texto pegado(1).txt`), auditoría `MXQ-Diagnostico-Final.txt`, registros de arranque y compilación de la sesión del 27/11/2026, monitor de estabilidad de PowerShell y capturas reales del launcher. Se registran aquí los resultados relevantes sin publicar los volcados completos ni datos privados.
