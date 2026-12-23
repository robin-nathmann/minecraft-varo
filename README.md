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

## 🛠️ Entwicklung & Build-Setup

Das Projekt wird am besten direkt in IntelliJ IDEA importiert:

1. **Repository klonen:**
   File -> New -> Project from Version Control -> Repository URL -> Clone
2. **Kompilieren:** Maven -> Lifecycle -> package
3. **Server:** `/target/minecraft-varo-x.x.x-SNAPSHOT.jar` in `/plugins` Ordner eines Paper-Servers kopieren
4. **Dependencies:** Alle von Entwicklerseite downloaden und in `/plugins` Ordner des Paper-Servers
5. **Config:** `/plugins/Varo/config.yml` wird beim ersten Start erzeugt. Danach `spectatoruuid` eintragen (dieser Account bekommt automatisch OP) und im Spiel `/wartelobby` und `/setrespawn` setzen. Items unter `randomchest` werden mit Namen statt IDs angegeben (`CARROT, 10, 1`). Öffnungszeit samt Zeitzone (`oeffnungszeit`) und verbotene Items (`verboteneitems`) sind einstellbar.
6. **Song:** `/plugins/Varo/Win.nbs` wird für das Gewinnerteam abgespielt und beim ersten Start mitgeliefert.
7. **Discord:** Konfiguration über `/DiscordSRV/config.yml`, weitere Informationen auf Seite des Entwicklers
8. **Whitelist:** Aktuelle Server starten mit `white-list=true`, ggf. in `server.properties` abschalten.
9. **Funktionalität:** Es gibt keine Dokumentation, Code durchschauen und analysieren ist notwendig!