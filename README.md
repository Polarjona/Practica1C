# Contactes — Pràctica 1C

| | |
|---|---|
| **Autor** | Pol Arjona Eroles |
| **Assignatura** | Programació Multimèdia i Dispositius Mòbils (mòdul 0489) — DAM |
| **Data** | 18 de novembre de 2026 |

## Descripció

Aplicació Android que mostra una agenda de contactes carregada d'Internet. La
pantalla principal té un cercador, un botó per tornar a carregar les dades, un
avís quan es fa servir la còpia local i la llista de contactes amb les inicials,
el nom, la ciutat, el correu i una casella de favorit. En prémer una fila s'obre
la fitxa del contacte, amb la foto, les dades i sis botons que obren altres
aplicacions del sistema (trucar, escriure, mapa, web, alarma i galeria).

Quan la llista s'ha carregat es mostra una notificació amb el nombre de
contactes. L'app està traduïda al català, al castellà i a l'anglès, i funciona
amb tema clar i tema fosc.

## Estructura

```
app/src/main/
├── AndroidManifest.xml                     Permisos i les dues Activities
├── assets/contactes.json                   Còpia local de les dades
├── java/cat/institut/dam/contactes/
│   ├── MainActivity.kt                     Llista, cerca, càrrega i permís
│   ├── ContacteDetallActivity.kt           Fitxa i Intents implícits
│   ├── Contacte.kt                         Model i lectura del JSON
│   ├── ContactesRepository.kt              Dades compartides, favorits, fotos
│   ├── ContactesService.kt                 HTTP, còpia local i imatges
│   ├── ContacteAdapter.kt                  Adapter del RecyclerView
│   ├── Notificacions.kt                    Canal i notificació
│   └── Finestres.kt                        Insets i edge-to-edge (base)
└── res/
    ├── layout/activity_main.xml            Llista (base)
    ├── layout/item_contacte.xml            Fila de la llista
    ├── layout/activity_detall.xml          Fitxa del contacte
    ├── drawable/                           Icones i fons (base)
    ├── values/ values-es/ values-en/       Textos i paleta (base)
    └── values-night/                       Tema fosc (base)
```

## Com executar-lo

1. Obre la carpeta del projecte (la que conté `settings.gradle.kts`) amb
   Android Studio: `File` → `Open`.
2. Espera que acabi el **Gradle Sync**.
3. Tria un emulador (o un mòbil connectat) i prem **Run** (▶).

Des de la línia de comandes també es pot compilar amb `./gradlew assembleDebug`.

## Proves de validació

Proves fetes en un emulador de Pixel 6 amb **Android 15 (API 35) i Google APIs**. Les
captures de pantalla de cada prova són a `informe/informe-prac1c.pdf`.

| # | Prova | Resultat |
|---|---|---|
| 1 | Obrir l'app amb connexió | Es mostren 10 contactes i el títol |
| 2 | Prémer «Actualitza» | Torna a carregar la llista |
| 3 | Cercar «Barcelona» amb les dades locals | Queden 3 contactes: Marta Ferrer, Anna Sala i Clara Vidal |
| 4 | Cercar un text que no hi és | Es mostra «Cap contacte coincideix amb la cerca» |
| 5 | Marcar un favorit | La casella queda marcada |
| 6 | Prémer una fila | S'obre la fitxa amb les dades i la foto |
| 7 | Tornar enrere | La llista torna amb el favorit marcat |
| 8 | «Trucar» | S'obre el marcador amb el número |
| 9 | «Escriu» | S'obre Gmail amb el destinatari |
| 10 | «Mapa» | S'obre el mapa amb la posició |
| 11 | «Web» | S'obre el navegador amb la pàgina |
| 12 | «Alarma» | S'obre el rellotge amb una alarma a les 9:00 |
| 13 | «Galeria» i tria una foto | La foto es mostra a la fitxa |
| 14 | Sense xarxa, «Actualitza» | Es mostren les dades locals i l'avís taronja |
| 15 | Denegar el permís de notificacions | L'app continua i no hi ha notificació |

Totes les proves han donat el resultat esperat. També s'ha comprovat l'app en castellà,
en anglès, amb el tema fosc del sistema i que el contingut no queda sota les barres del
sistema.

L'informe complet és a `informe/informe-prac1c.pdf`.

## Versions

| Component | Versió |
|---|---|
| Kotlin | 1.9.24 |
| AGP | 8.6.1 |
| Gradle | 8.7 |
| compileSdk / targetSdk | 35 |
| minSdk | 24 |
| Package | `cat.institut.dam.contactes` |
