#!/usr/bin/env python3
import argparse
import asyncio
import sys
from reflector_client import ReflectorClient


async def main(url: str, identifier: str):
    client = ReflectorClient()
    
    print(f"Connexion au réflecteur: {url}")
    try:
        await client.connect(url)
        print("Connecté!")
        await client.enter(identifier)
        print(f"Identifiant activé: {identifier}")
        print("-" * 50)
        print("Commandes:")
        print("  <message>     - Envoie: '{identifier} <message>'")
        print("  /raw <msg>    - Envoie le message tel quel")
        print("  /quit         - Quitter")
        print("-" * 50)
        
        async def receive_messages():
            while client.is_connected:
                msg = await client.receive()
                if msg:
                    print(f"< {msg}")
                else:
                    break
        
        receive_task = asyncio.create_task(receive_messages())
        
        loop = asyncio.get_event_loop()
        while client.is_connected:
            try:
                line = await loop.run_in_executor(None, sys.stdin.readline)
                line = line.strip()
                
                if not line:
                    continue
                
                if line == "/quit":
                    break
                elif line.startswith("/raw "):
                    raw_msg = line[5:]
                    await client.send(raw_msg)
                    print(f"> {raw_msg}")
                else:
                    msg = f"{identifier} {line}"
                    await client.send(msg)
                    print(f"> {msg}")
                    
            except EOFError:
                break
        
        receive_task.cancel()
        await client.leave(identifier)
        
    except Exception as e:
        print(f"Erreur: {e}")
    finally:
        await client.disconnect()
        print("Déconnecté.")


def parse_args():
    parser = argparse.ArgumentParser(description="Client interactif pour le réflecteur")
    parser.add_argument("identifier", help="Identifiant du client")
    parser.add_argument("--url", "-u", default="ws://localhost:3000", 
                        help="URL du réflecteur (défaut: ws://localhost:3000)")
    return parser.parse_args()


if __name__ == "__main__":
    args = parse_args()
    asyncio.run(main(args.url, args.identifier))
