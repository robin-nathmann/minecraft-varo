# Minecraft Varo System (Paper 26.4.1)

Ein Minecraft Varo System für aktuelle Paper-Server. Die ursprüngliche Fassung für Spigot 1.8.8 steht in der Git-Historie (Version 6.3.1). 

> [!WARNING]
> **Archiv- & Legacy-Code (Stand: 2016)**  
> Dieses Plugin habe ich 2016 im Alter von 13 Jahren geschrieben. Der Code spiegelt diesen Stand wider: Er funktioniert im Kern, ist aber unstrukturiert, fehleranfällig und entspricht keinen modernen Software-Design-Standards.  
> 
> Es handelt sich um **keine Plug-and-Play-Lösung**! Um das Plugin zu kompilieren, einzurichten und fehlerfrei zu Verwenden, ist ein solides Verständnis von Java und der Paper-API erforderlich.

---

## 📦 Abhängigkeiten (Dependencies)

Für die Ausführung auf dem Server werden folgende Komponenten in den exakten (oder kompatiblen) Versionen benötigt:

| Komponente           | Version      |
|----------------------|--------------|
| **Java**             | Java 25      |
| **Minecraft Server** | Paper 26.4.1 (kein reines Spigot) |
| **DiscordSRV**       | `1.30.6` (optional, Discord-Meldungen) |
| **NoteBlockAPI**     | `1.7.0` (optional, Siegermusik) |

---

## 🔄 Umstieg von 6.3.1 (Spigot 1.8.8) auf 7.0.0 (Paper 26.4.1)

1. **Server:** Paper 26.4.1 mit Java 25 verwenden, reines Spigot reicht nicht mehr. Paper 26.4.1 ist aktuell (Dezember 2026) noch als Alpha gekennzeichnet.
2. **ProtocolLib** wird nicht mehr benötigt und kann entfernt werden.
3. **Neue Config:** Die alte `/plugins/Varo/config.yml` nicht übernehmen, sondern neu erzeugen lassen. `randomchest` braucht jetzt Item-Namen statt IDs.
4. **Einrichten:** `spectatoruuid` in der Config eintragen, danach im Spiel `/wartelobby` und `/setrespawn` setzen. Mit `/finish` wird der Server für alle geöffnet.
5. **Whitelist:** Neue Server starten mit `white-list=true`.

**Neu in der Config**

- `verboteneitems`: zusätzlich verbotene Items, voreingestellt sind Elytra, Totem, Mace, Shulkerkisten und Endkristalle.
- `oeffnungszeit`: Öffnungszeit mit Zeitzone. Ersetzt den festen Versatz von 2 Stunden und berücksichtigt Sommer- und Winterzeit. Auch der tägliche Reset der Spielzeit richtet sich danach.

**Teststand**

- Mit einem echten Client auf Paper 26.4.1 geprüft: Countdown, Schutzzeit, Teamkisten, Blockschutz, Zufallskisten, verbotene Items, Tod, Weltgrenze und Spielende.
- Noch **nicht** getestet: Discord mit echtem Bot, Spectator-Account, hörbare Siegermusik und mehrere Spieler gleichzeitig. Vor einem echten Projekt ist eine Proberunde sinnvoll.

---

## 🛠️ Entwicklung & Build-Setup

Das Projekt wird am besten direkt in IntelliJ IDEA importiert:

1. **Repository klonen:**
   File -> New -> Project from Version Control -> Repository URL -> Clone
2. **Kompilieren:** Maven -> Lifecycle -> package
3. **Server:** `/target/minecraft-varo-x.x.x-SNAPSHOT.jar` in `/plugins` Ordner eines Paper-Servers kopieren
4. **Dependencies (optional):** Von Entwicklerseite downloaden und in `/plugins` Ordner des Paper-Servers
5. **Config:** `/plugins/Varo/config.yml` wird beim ersten Start erzeugt. Danach `spectatoruuid` eintragen (dieser Account bekommt automatisch OP) und im Spiel `/wartelobby` und `/setrespawn` setzen. Items unter `randomchest` werden mit Namen statt IDs angegeben (`CARROT, 10, 1`). Öffnungszeit samt Zeitzone (`oeffnungszeit`) und verbotene Items (`verboteneitems`) sind einstellbar.
6. **Song:** `/plugins/Varo/Win.nbs` wird für das Gewinnerteam abgespielt und beim ersten Start mitgeliefert.
7. **Discord:** Konfiguration über `/DiscordSRV/config.yml`, weitere Informationen auf Seite des Entwicklers
8. **Whitelist:** Aktuelle Server starten mit `white-list=true`, ggf. in `server.properties` abschalten.
9. **Funktionalität:** Es gibt keine Dokumentation, Code durchschauen und analysieren ist notwendig!