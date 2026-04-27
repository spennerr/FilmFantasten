# FilmFantasten

## 📖 Om programmet
**FilmFantasten** är en kraftfull och användarvänlig skrivbordsapplikation för hantering av filmuthyrning. Programmet är byggt med fokus på en stabil arkitektur och modern objektorienterad programmering (OOP). Genom att separera datalagring, affärslogik och användargränssnitt erbjuder systemet en skalbar lösning som fungerar lika bra för små lokala filmbutiker som för större digitala sortiment.

Systemet är designat för att kännas som en modern tjänst, där vi har valt att dölja tekniska detaljer som ID-nummer för slutanvändaren och istället fokusera på ett intuitivt flöde baserat på namn och visuella listor.

---

## ✨ Funktioner

### För Medlemmar (Kunder)
*   **ID-fri Inloggning:** Logga in snabbt genom att söka på ditt namn.
*   **Avancerad Katalog:** Bläddra i sortimentet och filtrera filmer baserat på titel, regissör eller genre med realtidsuppdatering.
*   **Smidig Uthyrning:** Hyr filmer med ett klick. Systemet håller koll på dina aktiva lån.
*   **Lånehantering:** Se dina hyrda filmer, lämna tillbaka dem eller förläng låneperioden med en vecka.
*   **Personlig Profil:** Visa och uppdatera dina medlemsuppgifter direkt i programmet.

### För Administratörer
*   **Lagerhantering:** Fullständig kontroll över sortimentet. Lägg till, redigera och ta bort filmer, regissörer och filmkategorier.
*   **Medlemsadministration:** Registrera nya medlemmar och hantera kontostatus. Möjlighet att spärra konton vid behov.
*   **Insikter & Statistik:** Se topplistor över de mest populära filmerna och få en snabb överblick över förfallna lån som behöver åtgärdas.
*   **Kommunikation:** Skicka notifikationer till medlemmar direkt via medlemsregistret.

---

## 🚀 Hur man använder det

1.  **Förberedelser:** Importera det medföljande SQL-skriptet till din MySQL-databas för att skapa tabeller för filmer, medlemmar, regissörer och lån.
2.  **Konfiguration:** Kontrollera att anslutningsuppgifterna i `DatabaseConnection.java` stämmer överens med din lokala miljö.
3.  **Start:** Kör `Main.java` för att öppna inloggningsskärmen.
4.  **Logga in:**
    *   Välj **"Kund"** och skriv in ditt namn för att komma till din personliga portal.
    *   Välj **"Personal"** och ange lösenordet `admin` för att nå administrationsverktygen.
5.  **Navigering:** Använd flikarna högst upp för att växla mellan filmutbudet, dina lån och din profil (eller administrativa verktyg).

---

## 🛠 Teknisk Stack

Applikationen bygger på en modern Java-stack med välkända designmönster:

*   **Programspråk:** Java
*   **Databas:** MySQL (kopplat via JDBC)
*   **Gränssnitt:** Java Swing

