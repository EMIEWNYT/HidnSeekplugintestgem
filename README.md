# 100% Automatisierter YouTube Channel Bot

Dieses Projekt ist ein Python-basierter Bot, der entwickelt wurde, um automatisch "Edit"-Stil-Videos zu erstellen und auf YouTube hochzuladen. Der anfängliche Fokus liegt auf der Erstellung von Dexter-Edits, die mit Phonk-Musik synchronisiert sind, kann aber für andere Serien oder Stile angepasst werden.

## So funktioniert's

Der Bot folgt einer vollautomatischen Pipeline:

1.  **Inhalts-Entdeckung:** Er durchsucht YouTube nach Quellmaterial basierend auf vordefinierten Suchanfragen (z.B. "Dexter best scenes no music" und "aggressive phonk no copyright").
2.  **Medien-Download:** Er lädt die besten Video- und Audiospuren mit `yt-dlp` herunter.
3.  **Musik-Analyse:** Die heruntergeladene Audiodatei wird mit `librosa` analysiert, um das Tempo, die Beat-Zeitstempel und den Haupt-"Drop" des Songs zu erkennen.
4.  **Szenen-Erkennung:** Das Quellvideo wird mit `scenedetect` in einzelne, auf Szenen basierende Clips aufgeteilt.
5.  **Automatisierte Bearbeitung:** Der Bot verwendet `moviepy`, um ein neues Video zu erstellen. Er wählt zufällige Szenen aus und schneidet sie im Takt der Musik, um einen schnellen, synchronisierten Edit zu erstellen.
6.  **YouTube-Upload:** Das fertige, gerenderte Video wird automatisch auf einen angegebenen YouTube-Kanal über die YouTube Data API v3 hochgeladen.

## Setup-Anweisungen

Um diesen Bot auszuführen, müssen Sie Ihre Umgebung korrekt einrichten.

### 1. Voraussetzungen
*   Python 3.7+
*   Anaconda (optional, aber für die Verwaltung von Umgebungen empfohlen)

### 2. Python-Bibliotheken installieren

Installieren Sie alle notwendigen Bibliotheken mit pip:
```bash
pip install moviepy librosa scenedetect[opencv] google-api-python-client yt-dlp
```

### 3. Kritische Abhängigkeit: `ffmpeg`

Dieses Projekt **benötigt zwingend `ffmpeg`**, um zu funktionieren.

*   Laden Sie einen **statischen Build** von `ffmpeg` für Ihr Betriebssystem herunter. Eine zuverlässige Quelle ist: [https://johnvansickle.com/ffmpeg/](https://johnvansickle.com/ffmpeg/) (für Linux den `amd64-static` Build besorgen).
*   Entpacken Sie das Archiv.
*   Platzieren Sie die einzelne ausführbare `ffmpeg`-Datei im Hauptverzeichnis dieses Projekts. Der Bot ist so konfiguriert, dass er dort danach sucht.

### 4. YouTube-API-Anmeldeinformationen

Damit der Bot Videos auf Ihren Kanal hochladen kann, müssen Sie API-Anmeldeinformationen bereitstellen.

1.  Gehen Sie zur [Google Cloud Console](https://console.cloud.google.com/).
2.  Erstellen Sie ein neues Projekt.
3.  Aktivieren Sie die **"YouTube Data API v3"**.
4.  Gehen Sie zu "Anmeldedaten", klicken Sie auf "Anmeldedaten erstellen" und wählen Sie "OAuth-Client-ID".
5.  Wählen Sie **"Desktop-App"** als Anwendungstyp.
6.  Klicken Sie auf "Erstellen". Ein "JSON HERUNTERLADEN"-Button erscheint. Klicken Sie darauf, um Ihre Anmeldedatendatei herunterzuladen.
7.  Benennen Sie die heruntergeladene Datei in `client_secret.json` um und platzieren Sie sie im Hauptverzeichnis dieses Projekts.

**Wichtig:** Wenn Sie den Bot zum ersten Mal ausführen, wird ein Webbrowser geöffnet, in dem Sie sich mit Ihrem Google-Konto anmelden und die Erlaubnis erteilen müssen. Danach wird eine `token.pickle`-Datei gespeichert und Sie werden nicht erneut gefragt.

## Wie man den Bot startet

Sobald das Setup abgeschlossen ist, können Sie den Bot mit einem einzigen Befehl starten:

```bash
python main.py
```
Der Bot startet dann den gesamten Prozess und gibt seinen Fortschritt in der Konsole aus.

## Konfiguration

Sie können das Verhalten des Bots anpassen, indem Sie die Datei `config.py` bearbeiten. Hier können Sie ändern:
*   Suchanfragen für Video und Musik.
*   Titel, Beschreibung und Tags für das hochgeladene Video.
*   Die Zieldauer des finalen Edits.
*   Und mehr.
