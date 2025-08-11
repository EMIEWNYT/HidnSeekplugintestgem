import os
import subprocess
import json
import random

# Importiere Konfigurationen und Helfer-Module
import config
from music_analyzer import analyze_music
from youtube_uploader import get_authenticated_service, upload_video

# Wir importieren die Klassen hier, damit der Code bereit ist.
# Die tatsächliche Ausführung wird übersprungen, wenn ffmpeg fehlt.
try:
    from moviepy.editor import VideoFileClip, AudioFileClip, concatenate_videoclips
    from scenedetect import detect, ContentDetector, split_video_ffmpeg
    MOVIEPY_AVAILABLE = True
except (ImportError, OSError):
    print("Warnung: moviepy oder scenedetect konnten nicht vollständig importiert werden. Wahrscheinlich fehlt ffmpeg.")
    MOVIEPY_AVAILABLE = False


def setup_workspace():
    """Erstellt die notwendigen Verzeichnisse für das Projekt."""
    print("Richte den Arbeitsbereich ein...")
    os.makedirs(config.DOWNLOAD_DIR, exist_ok=True)
    os.makedirs(config.CLIPS_DIR, exist_ok=True)
    print(f"Arbeitsbereich unter '{config.WORKSPACE_DIR}' ist bereit.")

def search_youtube(query, num_results=1):
    print(f"Suche auf YouTube nach: '{query}'...")
    try:
        command = ["yt-dlp", f"ytsearch{num_results}:{query}", "--dump-json"]
        result = subprocess.run(command, capture_output=True, text=True, check=True)
        video_info = json.loads(result.stdout.splitlines()[0])
        video_url = video_info.get('webpage_url')
        print(f"Video gefunden: {video_info.get('title')} ({video_url})")
        return video_url
    except FileNotFoundError:
        print("Fehler: 'yt-dlp' wurde nicht gefunden.")
        return None
    except Exception as e:
        print(f"Ein Fehler ist bei der YouTube-Suche aufgetreten: {e}")
        return None

def download_media(url, output_path, media_type='video'):
    print(f"Lade Medium von {url} nach {output_path} herunter...")
    if not os.path.exists("ffmpeg"):
        print("!!! ACHTUNG: 'ffmpeg' nicht im Verzeichnis gefunden. Download wird wahrscheinlich fehlschlagen. !!!")
        return False
    try:
        format_option = "bestaudio[ext=m4a]/bestaudio" if media_type == 'audio' else "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best"
        command = ["yt-dlp", "-o", output_path, "-f", format_option, "--ffmpeg-location", ".", url]
        subprocess.run(command, check=True, capture_output=True, text=True)
        print("Download erfolgreich.")
        return True
    except subprocess.CalledProcessError as e:
        print(f"Download fehlgeschlagen. Fehler: {e.stderr}")
        return False
    except Exception as e:
        print(f"Ein unerwarteter Fehler beim Download ist aufgetreten: {e}")
        return False

def split_video_into_scenes(video_path, output_dir):
    print(f"Teile Video {video_path} in Szenen auf...")
    if not (os.path.exists("ffmpeg") and MOVIEPY_AVAILABLE):
        print("!!! ACHTUNG: 'ffmpeg' oder moviepy nicht verfügbar. Szenenaufteilung kann nicht durchgeführt werden. !!!")
        return []

    try:
        scene_list = detect(video_path, ContentDetector())
        split_video_ffmpeg(video_path, scene_list, output_dir=output_dir)
        num_scenes = len(scene_list)
        print(f"Video in {num_scenes} Szenen in '{output_dir}' aufgeteilt.")

        # Erstelle eine Liste der Pfade zu den neuen Szenen-Clips
        scene_paths = [os.path.join(output_dir, f"Scene-{i+1:03d}.mp4") for i in range(num_scenes)]
        # Überprüfe, welche tatsächlich erstellt wurden
        existing_scenes = [p for p in scene_paths if os.path.exists(p)]
        return existing_scenes
    except Exception as e:
        print(f"Fehler bei der Szenenaufteilung: {e}")
        return []

def create_video_edit(music_analysis, scene_paths):
    print("Erstelle den finalen Videoschnitt...")
    if not (os.path.exists("ffmpeg") and MOVIEPY_AVAILABLE):
        print("!!! ACHTUNG: 'ffmpeg' oder moviepy nicht verfügbar. Videoschnitt kann nicht durchgeführt werden. !!!")
        return False

    try:
        audio_clip = AudioFileClip(config.SOURCE_AUDIO_PATH)
        video_clips = [VideoFileClip(p) for p in scene_paths]

        valid_clips = [c for c in video_clips if config.MIN_CLIP_DURATION <= c.duration <= config.MAX_CLIP_DURATION]
        if not valid_clips:
            print("Keine passenden Clips nach Längenfilterung gefunden.")
            return False

        final_clips = []
        beats = music_analysis['beats']

        target_duration = config.TARGET_EDIT_DURATION_S
        # Nimm Beats, bis die Zieldauer erreicht ist
        edit_beats = [b for b in beats if b <= target_duration]
        if len(edit_beats) < 2:
            print("Nicht genügend Beats für ein Edit gefunden.")
            return False

        for i in range(len(edit_beats) - 1):
            start_beat = edit_beats[i]
            end_beat = edit_beats[i+1]
            beat_duration = end_beat - start_beat

            chosen_scene = random.choice(valid_clips)

            start_time_in_scene = max(0, (chosen_scene.duration - beat_duration) / 2)
            subclip = chosen_scene.subclip(start_time_in_scene, start_time_in_scene + beat_duration)

            final_clips.append(subclip)

        final_video = concatenate_videoclips(final_clips)
        final_video = final_video.set_audio(audio_clip)
        final_video = final_video.set_duration(edit_beats[-1])

        print(f"Schreibe das finale Video nach: {config.OUTPUT_VIDEO_PATH}")
        final_video.write_videofile(config.OUTPUT_VIDEO_PATH, codec="libx264", audio_codec="aac")
        return True
    except Exception as e:
        print(f"Fehler beim Erstellen des Videoschnitts: {e}")
        return False

def main():
    print("--- Starte Dexter Edit Bot ---")
    setup_workspace()

    video_url = search_youtube(config.VIDEO_SEARCH_QUERY)
    music_url = search_youtube(config.MUSIC_SEARCH_QUERY)
    if not (video_url and music_url):
        print("Konnte kein Quellmaterial finden. Bot wird beendet.")
        return

    video_downloaded = download_media(video_url, config.SOURCE_VIDEO_PATH, 'video')
    music_downloaded = download_media(music_url, config.SOURCE_AUDIO_PATH, 'audio')
    if not (video_downloaded and music_downloaded):
        print("\nDownload der Medien fehlgeschlagen. Bot wird beendet.")
        return

    print("\nAnalysiere Musik...")
    music_analysis = analyze_music(config.SOURCE_AUDIO_PATH)
    if not music_analysis:
        print("Musikanalyse fehlgeschlagen. Bot wird beendet.")
        return
    print(f"Musikanalyse komplett. Drop bei {music_analysis['drop_timestamp']:.2f}s gefunden.")

    print("\nTeile Video in Szenen auf...")
    scene_paths = split_video_into_scenes(config.SOURCE_VIDEO_PATH, config.CLIPS_DIR)
    if not scene_paths:
        print("Videoaufteilung fehlgeschlagen. Bot wird beendet.")
        return

    print("\nErstelle den Videoschnitt...")
    edit_success = create_video_edit(music_analysis, scene_paths)
    if not edit_success:
        print("Videoschnitt fehlgeschlagen. Bot wird beendet.")
        return

    print("\nBereite den YouTube-Upload vor...")
    youtube_service = get_authenticated_service()
    if youtube_service:
        upload_video(youtube_service, config.OUTPUT_VIDEO_PATH, config.UPLOAD_TITLE, config.UPLOAD_DESCRIPTION, config.UPLOAD_TAGS, config.UPLOAD_PRIVACY_STATUS)
    else:
        print("Konnte nicht mit YouTube authentifizieren. Upload wird übersprungen.")

    print("\n--- Dexter Edit Bot Beendet ---")

if __name__ == '__main__':
    main()
