import librosa
import numpy as np

def analyze_music(audio_path):
    """
    Analysiert eine Musikdatei, um Tempo, Beat-Timestamps und den Haupt-Drop zu finden.

    Args:
        audio_path (str): Der Pfad zur Audiodatei.

    Returns:
        dict: Ein Wörterbuch mit 'tempo', 'beats' und 'drop_timestamp'.
              Gibt None zurück, wenn die Audiodatei nicht verarbeitet werden kann.
    """
    try:
        # Lade die Audiodatei. `sr=None` behält die ursprüngliche Samplerate bei,
        # was für einige Analysen besser sein kann. Für Beat-Tracking ist es aber
        # oft stabiler, eine feste Samplerate zu verwenden. Der Standard ist 22050 Hz.
        y, sr = librosa.load(audio_path)

        # 1. Tempo und Beat-Frames ermitteln
        tempo, beat_frames = librosa.beat.beat_track(y=y, sr=sr)

        # Konvertiere Beat-Frames in Zeitstempel
        beat_times = librosa.frames_to_time(beat_frames, sr=sr)

        # 2. Den "Drop" finden
        # Eine gängige Heuristik für einen Drop ist eine signifikante Änderung des
        # spektralen Inhalts oder der Lautstärke. Ich verwende hier die Energie (RMS).

        # Berechne die Root-Mean-Square (RMS) Energie pro Frame
        rms = librosa.feature.rms(y=y)[0]

        # Berechne die Differenz der RMS-Energie von Frame zu Frame
        rms_diff = np.diff(rms)

        # Wir wollen den größten *Anstieg* der Energie finden.
        # Um zu vermeiden, dass das Intro des Tracks fälschlicherweise als Drop erkannt wird,
        # beginnen wir die Suche erst nach den ersten 15% des Tracks.
        start_search_frame = int(len(rms_diff) * 0.15)

        # Finde den Frame mit dem maximalen Energieanstieg
        # Wir addieren 1, weil np.diff die Länge um 1 reduziert.
        drop_frame = np.argmax(rms_diff[start_search_frame:]) + start_search_frame + 1

        # Konvertiere den Frame in einen Zeitstempel
        drop_timestamp = librosa.frames_to_time([drop_frame], sr=sr)[0]

        analysis = {
            'tempo': float(tempo),
            'beats': beat_times.tolist(),  # In Liste konvertieren für JSON-Serialisierung
            'drop_timestamp': float(drop_timestamp)
        }

        return analysis

    except Exception as e:
        print(f"Fehler bei der Analyse der Musikdatei ({audio_path}): {e}")
        return None

if __name__ == '__main__':
    # Dies ist ein Beispiel, wie die Funktion verwendet wird.
    # Zum Testen wird eine Audiodatei benötigt, die wir noch nicht haben.

    print("Musik-Analyse-Skript")
    print("Dieses Skript ist dafür gedacht, vom Haupt-Bot importiert und verwendet zu werden.")
    print("Um es manuell zu testen, übergeben Sie den Pfad zu einer Audiodatei, z.B.:")
    print("\n  # Beispiel-Code:")
    print("  # audio_file = 'path/to/your/music.mp3'")
    print("  # analysis = analyze_music(audio_file)")
    print("  # if analysis:")
    print("  #     print(f\"Tempo: {analysis['tempo']:.2f} BPM\")")
    print(f"  #     print(f\"Anzahl der erkannten Beats: {len(analysis['beats'])}\")")
    print(f"  #     print(f\"Geschätzter Drop bei: {analysis['drop_timestamp']:.2f} Sekunden\")")
