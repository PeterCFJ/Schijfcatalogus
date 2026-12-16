# Schijfcatalogus – Android-app

Scan de barcodes van je CD's, DVD's en Blu-rays met de camera van je telefoon. De app zoekt titel,
artiest, jaar, uitgever, soort en tracklijst op (MusicBrainz, daarna UPCitemdb) en bouwt één
doorzoekbare lijst op.

## Functies
- **Scan barcode**: opent de Google-barcodescanner. Hiervoor zijn geen camerarechten nodig, wel
  Google Play-services. Met *Doorlopend* aan opent de scanner na elke scan meteen opnieuw.
- Wordt een barcode al gevonden in je lijst, dan voegt de app hem niet nog eens toe. Bij een fout
  gescande code trilt de telefoon lang.
- Het opzoeken gebeurt op de achtergrond, zodat je gewoon door kunt scannen.
- Tik op een schijf om hem te bewerken, opnieuw op te zoeken of te verwijderen.
- **Menu (⋮)**:
  - Exporteren naar CSV (opent in Excel).
  - Exporteren als JSON: dit is je back-up, en dit bestand kun je in het PC-programma importeren.
  - Importeren uit een back-up.
  - Onbekende schijven opnieuw opzoeken.
- Je lijst staat op de telefoon zelf. Maak af en toe een JSON-back-up.

## APK maken – manier 1: via GitHub (geen software nodig)
1. Maak een gratis account op github.com.
2. Kies **New repository**, geef het de naam `schijfcatalogus` en kies Private of Public.
   Vink niets aan en klik op **Create repository**.
3. Klik op **uploading an existing file**.
4. Pak de zip uit. Sleep **de inhoud** van de map `SchijfcatalogusApp` naar het uploadvenster,
   dus de mappen `app`, `gradle` en `.github` plus de losse bestanden.
   Controleer of de map `.github` erbij zit. Klik daarna op **Commit changes**.
5. Open het tabblad **Actions**. Daar loopt nu "APK bouwen"; dat duurt ongeveer 5 minuten.
   Wordt het groen, dan is het gelukt.
6. Open op je telefoon de pagina van je repository en ga naar **Releases**. Tik op
   `Schijfcatalogus.apk` om hem te downloaden. Is je repository Private, log dan eerst in.
7. Open het gedownloade bestand en sta "installeren van onbekende bronnen" toe voor je browser.

Komt er later een nieuwe versie, upload dan de gewijzigde bestanden opnieuw. Er wordt dan vanzelf
een nieuwe APK gebouwd. Elke versie gebruikt dezelfde sleutel, dus hij installeert gewoon over de
oude heen en je lijst blijft bewaard.

## APK maken – manier 2: met Android Studio op de PC
Open de map `SchijfcatalogusApp` in Android Studio en kies
**Build → Build App Bundle(s) / APK(s) → Build APK(s)**.

## Testen in een browser
Open `app/src/main/assets/index.html` in Chrome. Scannen werkt daar niet, maar barcodes intypen wel.
