import asyncio
from typing import Callable, Optional
import websockets
from websockets.client import WebSocketClientProtocol


class ReflectorClient:
    def __init__(self):
        self._websocket: Optional[WebSocketClientProtocol] = None
        self._url: Optional[str] = None
        self._on_message: Optional[Callable[[str], None]] = None
        self._running: bool = False
    
    async def connect(self, url: str) -> None:
        self._url = url
        self._websocket = await websockets.connect(url)
        self._running = True
    
    async def disconnect(self) -> None:
        self._running = False
        if self._websocket:
            await self._websocket.close()
            self._websocket = None
    
    async def send(self, message: str) -> None:
        if not self._websocket:
            raise RuntimeError("Client non connecté. Appelez connect() d'abord.")
        await self._websocket.send(message)
    
    async def receive(self) -> Optional[str]:
        if not self._websocket:
            return None
        try:
            message = await self._websocket.recv()
            return str(message)
        except websockets.exceptions.ConnectionClosed:
            self._running = False
            return None
    
    async def enter(self, identifier: str) -> None:
        await self.send(f"{identifier} ENTERS")
    
    async def leave(self, identifier: str) -> None:
        await self.send(f"{identifier} LEAVES")
    
    async def close(self, identifier: str) -> None:
        await self.send(f"{identifier} CLOSES")
    
    def set_on_message(self, callback: Callable[[str], None]) -> None:
        self._on_message = callback
    
    async def listen(self) -> None:
        while self._running:
            message = await self.receive()
            if message is None:
                break
            if self._on_message:
                self._on_message(message)
            # Arrêt si CLOSES
            if " CLOSES" in message:
                break
    
    @property
    def is_connected(self) -> bool:
        return self._websocket is not None and self._running


def validate_message(message: str) -> bool:
    import re
    valid_pattern = r'^[a-zA-Z0-9_\-.:/ \t\r\n]+$'
    if not re.match(valid_pattern, message):
        return False
    
    words = message.split()
    return len(words) >= 2
