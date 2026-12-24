# Scoutvia – Android aplikacija (telefon i tablet)

Jedna aplikacija za Android telefon i tablet: ikonica, početni ekran sa logom, poruka kad nema interneta. Otvara **tvoju Scoutvia sa Firebase-a**, pa prvo postavi paket **scoutvia-server**. Prijava imejlom i do 10 naloga rade isto kao na sajtu.

## Kako dobiješ aplikaciju (.apk)

1. Napravi **nov GitHub repozitorijum** (npr. `scoutvia-aplikacija-android`) i postavi u njega ceo sadržaj ovog foldera (sa skrivenim folderom `.github`).
2. **Settings → Secrets and variables → Actions → Variables → New repository variable**
   - Name: `SCOUTVIA_URL`
   - Value: `https://TVOJ-PROJEKAT.web.app`
3. **Actions → Android aplikacija → Run workflow**.
4. Za ~5–10 minuta, na telefonu ili tabletu: **Code → Releases** → preuzmi `scoutvia.apk` i otvori ga.
5. Telefon traži dozvolu za **instalaciju iz nepoznatih izvora**: dozvoli je za pregledač iz kog preuzimaš.

Bez GitHub-a: na računaru sa Android Studiom, u folderu `mobile` pokreni `npm install`, `npx cap sync android`, `npx cap open android` i napravi APK (Build → Build APK).

Za Google Play treba potpisana verzija (.aab) i nalog Google Play developera. iPhone/iPad verzija traži Mac računar i Apple developer nalog.
