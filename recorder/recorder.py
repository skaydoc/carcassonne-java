#!/usr/bin/env python3
import argparse
import asyncio
from datetime import datetime
import sys
from reflector_client import ReflectorClient


class Recorder:
    def __init__(self, output_file: str):
        self.output_file = output_file
        self.client = ReflectorClient()
        self.message_count = 0
        self._file = None
    
    def _write_message(self, message: str) -> None:
        self.message_count += 1
        timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S.%f")[:-3]
        
        # Écrire l'horodatage
        self._file.write(f"# [{timestamp}] Message #{self.message_count}\n")
        self._file.write(f"{message}\n")
        self._file.flush()
        
        print(f"[{self.message_count}] {message}")
    
    async def start(self, url: str, identifier: str = None) -> None:
        print(f"Connexion au réflecteur: {url}")
        
        try:
            await self.client.connect(url)
            print("Connecté!")
            
            # Ouvrir le fichier de sortie
            self._file = open(self.output_file, 'w', encoding='utf-8')
            
            # Écrire l'en-tête
            self._file.write(f"# Session enregistrée le {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
            self._file.write(f"# Réflecteur: {url}\n")
            self._file.write("\n")
            self._file.flush()
            
            # S'annoncer si un identifiant est fourni
            if identifier:
                await self.client.enter(identifier)
                print(f"Enregistré avec l'identifiant: {identifier}")
            
            print(f"Enregistrement dans: {self.output_file}")
            print("En attente de messages... (Ctrl+C pour arrêter)")
            print("-" * 50)
            
            # Définir le callback et écouter
            self.client.set_on_message(self._write_message)
            await self.client.listen()
            
        except KeyboardInterrupt:
            print("\n\nArrêt demandé par l'utilisateur.")
        except Exception as e:
            print(f"Erreur: {e}", file=sys.stderr)
        finally:
            if identifier and self.client.is_connected:
                try:
                    await self.client.leave(identifier)
                except:
                    pass
            await self.client.disconnect()
            
            if self._file:
                self._file.write(f"\n# Fin de session - {self.message_count} messages enregistrés\n")
                self._file.close()
            
            print(f"\nSession terminée. {self.message_count} messages enregistrés.")


def parse_args():
    parser = argparse.ArgumentParser(
        description="Enregistre le flux de messages du réflecteur.",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Exemples:
  %(prog)s --url ws://localhost:8080 --output session.txt
  %(prog)s --url ws://localhost:8080 --output session.txt --id recorder1
        """
    )
    parser.add_argument(
        "--url", "-u",
        default="ws://localhost:8080",
        help="URL du réflecteur (défaut: ws://localhost:8080)"
    )
    parser.add_argument(
        "--output", "-o",
        default="session.txt",
        help="Fichier de sortie (défaut: session.txt)"
    )
    parser.add_argument(
        "--id", "-i",
        default=None,
        help="Identifiant pour s'annoncer au réflecteur (optionnel, mode passif sinon)"
    )
    return parser.parse_args()


def main():
    args = parse_args()
    
    recorder = Recorder(args.output)
    asyncio.run(recorder.start(args.url, args.id))


if __name__ == "__main__":
    main()
