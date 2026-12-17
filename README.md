# Vocal FX Studio — Android starter

Acesta este proiectul sursă inițial pentru aplicația Android Vocal FX Studio.

## Construirea APK-ului fără PC (prin GitHub Actions)
1. Creează un cont GitHub sau autentifică-te în contul existent, din browserul telefonului.
2. Creează un repository nou, de exemplu `VocalFXStudio`.
3. Încarcă toate fișierele și folderele din acest ZIP în repository, păstrând structura.
4. Deschide fila **Actions** din repository.
5. Alege workflow-ul **Build Vocal FX Studio APK** și apasă **Run workflow**.
6. Când execuția se termină cu succes, deschide execuția respectivă și descarcă artifact-ul `VocalFXStudio-debug-apk`.
7. În interiorul arhivei artifact se află `app-debug.apk`. Deschide-l pe telefon pentru instalare.

Dacă GitHub cere activarea Actions pentru repository, activează-le.

## Ce conține
- Cinci secțiuni de interfață: Stage, Voices, Tuning, Chain, Audio.
- Interfață întunecată cu accente aurii.
- Listă inițială de efecte și fereastră de adăugare.
- Configurație de bază pentru permisiunea microfonului și USB host.
- Workflow GitHub Actions pentru compilare APK în cloud.

## Stadiul real al aplicației
Aceasta este o versiune de început a interfeței, NU un procesor vocal live complet.
Nu include încă motorul DSP, rutarea audio USB cu latență redusă, algoritm de pitch correction/Auto-Tune, reverb/echo procesate în timp real, salvare persistentă de preseturi sau testare pe UMC22.
Acestea trebuie implementate și testate înainte ca aplicația să fie considerată profesională sau sigură pentru utilizare live.

## Cerințe tehnice
- Android Studio / Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17
- Compile SDK 35
- Minimum Android 8.0 (API 26)
