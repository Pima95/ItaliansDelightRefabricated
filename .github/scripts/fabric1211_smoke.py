"""Smoke-test registry IDs and world persistence through local RCON only."""
import socket
import struct
import sys
import time

def receive(sock):
    def exact(n):
        buf = b""
        while len(buf) < n:
            data = sock.recv(n - len(buf))
            if not data:
                raise EOFError("RCON disconnected")
            buf += data
        return buf
    length = struct.unpack("<i", exact(4))[0]
    packet = exact(length)
    return struct.unpack("<ii", packet[:8]), packet[8:-2].decode("utf-8", errors="replace")

def send(sock, request_id, kind, message):
    body = struct.pack("<ii", request_id, kind) + message.encode() + b"\0\0"
    sock.sendall(struct.pack("<i", len(body)) + body)
    return receive(sock)

with socket.create_connection(("127.0.0.1", 25575), timeout=15) as sock:
    (request_id, _), _ = send(sock, 1, 3, "local-fabric1211-ci-only")
    assert request_id != -1, "RCON authentication failed"
    def command(cmd):
        _, response = send(sock, 2, 2, cmd)
        print(cmd, "=>", response)
        return response
    command("forceload add 0 0")
    if sys.argv[1] == "first":
        for x, block in enumerate(("panettone", "pandoro", "ciambellone", "pizza_oven", "cheese_vat", "barrel", "brewing_barrel", "crushing_tub")):
            command(f"setblock {x} 199 0 minecraft:stone")
            assert "Changed the block" in command(f"setblock {x} 200 0 italiansdelight:{block}"), block
    for x, block in enumerate(("panettone", "pandoro", "ciambellone", "pizza_oven", "cheese_vat", "barrel", "brewing_barrel", "crushing_tub")):
        assert "Test passed" in command(f"execute if block {x} 200 0 italiansdelight:{block}"), block
    command("save-all flush")
    command("stop")
