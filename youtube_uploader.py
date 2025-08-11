import os
import pickle
from google_auth_oauthlib.flow import InstalledAppFlow
from google.auth.transport.requests import Request
from googleapiclient.discovery import build
from googleapiclient.http import MediaFileUpload

# Die CLIENT_SECRETS_FILE ist eine Datei, die Sie aus Ihrer Google Cloud Console
# herunterladen müssen. Sie enthält Ihre Client-ID und Ihr Client-Geheimnis.
CLIENT_SECRETS_FILE = "client_secret.json"
API_NAME = 'youtube'
API_VERSION = 'v3'
# Dieser Geltungsbereich ermöglicht den vollständigen Zugriff auf das YouTube-Konto
# des Benutzers, einschließlich des Hochladens von Videos.
SCOPES = ['https://www.googleapis.com/auth/youtube.upload']

def get_authenticated_service():
    """
    Authentifiziert sich bei der YouTube-API und gibt ein Service-Objekt zurück.
    Behandelt den OAuth 2.0-Flow.
    """
    creds = None
    # Die Datei token.pickle speichert die Zugriffs- und Aktualisierungstoken des Benutzers
    # und wird automatisch erstellt, wenn der Autorisierungsflow zum ersten Mal abgeschlossen wird.
    if os.path.exists('token.pickle'):
        with open('token.pickle', 'rb') as token:
            creds = pickle.load(token)

    # Wenn keine (gültigen) Anmeldeinformationen verfügbar sind, lassen Sie den Benutzer sich anmelden.
    if not creds or not creds.valid:
        if creds and creds.expired and creds.refresh_token:
            creds.refresh(Request())
        else:
            if not os.path.exists(CLIENT_SECRETS_FILE):
                print(f"Fehler: Die Client-Secrets-Datei '{CLIENT_SECRETS_FILE}' wurde nicht gefunden.")
                print("Bitte laden Sie sie von der Google Cloud Console herunter und legen Sie sie im selben Verzeichnis ab.")
                return None

            flow = InstalledAppFlow.from_client_secrets_file(CLIENT_SECRETS_FILE, SCOPES)
            creds = flow.run_local_server(port=0)

        # Speichern Sie die Anmeldeinformationen für den nächsten Durchlauf
        with open('token.pickle', 'wb') as token:
            pickle.dump(creds, token)

    return build(API_NAME, API_VERSION, credentials=creds)

def upload_video(youtube_service, file_path, title, description, tags, privacy_status="private"):
    """
    Lädt ein Video auf YouTube hoch.

    Args:
        youtube_service: Das authentifizierte YouTube-Service-Objekt.
        file_path (str): Pfad zur Videodatei.
        title (str): Der Titel des Videos.
        description (str): Die Beschreibung des Videos.
        tags (list): Eine Liste von Tags für das Video.
        privacy_status (str): Der Datenschutzstatus ('public', 'private', 'unlisted').

    Returns:
        Die API-Antwort vom YouTube-Upload.
    """
    if not os.path.exists(file_path):
        print(f"Fehler: Videodatei nicht unter '{file_path}' gefunden")
        return None

    try:
        body = {
            'snippet': {
                'title': title,
                'description': description,
                'tags': tags,
                'categoryId': '24' # 24 ist die Kategorie für "Unterhaltung"
            },
            'status': {
                'privacyStatus': privacy_status
            }
        }

        media = MediaFileUpload(file_path, chunksize=-1, resumable=True)

        request = youtube_service.videos().insert(
            part=",".join(body.keys()),
            body=body,
            media_body=media
        )

        response = None
        print("Starte den Upload...")
        while response is None:
            status, response = request.next_chunk()
            if status:
                print(f"Hochgeladen {int(status.progress() * 100)}%.")

        print(f"Upload erfolgreich! Video-ID: {response.get('id')}")
        return response

    except Exception as e:
        print(f"Während des Uploads ist ein Fehler aufgetreten: {e}")
        return None

if __name__ == '__main__':
    print("YouTube Uploader Skript")
    print("Dieses Skript behandelt Video-Uploads auf YouTube.")
    print("\nWICHTIGES SETUP:")
    print(f"1. Sie benötigen eine '{CLIENT_SECRETS_FILE}' in diesem Verzeichnis.")
    print("2. Um diese Datei zu erhalten, erstellen Sie ein Projekt in der Google Cloud Console, aktivieren Sie die YouTube Data API v3 und erstellen Sie OAuth 2.0 Client-Anmeldeinformationen für eine 'Desktop-App'.")
    print("3. Wenn Sie dies zum ersten Mal ausführen, werden Sie aufgefordert, sich in einem Browser bei Ihrem Google-Konto anzumelden.")

    print("\n# Beispiel für die Verwendung (als Modul):")
    print("#   from youtube_uploader import get_authenticated_service, upload_video")
    print("#   service = get_authenticated_service()")
    print("#   if service:")
    print("#       upload_video(service, 'pfad/zum/video.mp4', 'Mein cooles Video', 'Schau dir das an!', ['tags', 'cool'])")
