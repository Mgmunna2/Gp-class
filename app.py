"""
MG Glomo - Local HTTP Server
Serves static website files & handles inquiry API endpoint.
Created by: Manikant Maurya

Usage:
    python app.py              # Starts on http://localhost:8000
    python app.py 9000         # Custom port
"""

import http.server
import json
import os
import sys
from datetime import datetime

# ---------- Configuration ----------
PORT = int(sys.argv[1]) if len(sys.argv) > 1 else 8000
HOST = "127.0.0.1"
SERVE_DIR = os.path.dirname(os.path.abspath(__file__)) or "."
INQUIRIES_FILE = os.path.join(SERVE_DIR, "inquiries.json")


# ---------- Inquiry Persistence ----------
def load_inquiries():
    """Load inquiries from the JSON file, creating it if needed."""
    if os.path.exists(INQUIRIES_FILE):
        try:
            with open(INQUIRIES_FILE, "r", encoding="utf-8") as f:
                return json.load(f)
        except (json.JSONDecodeError, IOError):
            return []
    return []


def save_inquiry(inquiry):
    """Append a single inquiry to the JSON file."""
    inquiries = load_inquiries()
    inquiries.append(inquiry)
    with open(INQUIRIES_FILE, "w", encoding="utf-8") as f:
        json.dump(inquiries, f, indent=2, ensure_ascii=False)


# ---------- HTTP Request Handler ----------
class MGHandler(http.server.SimpleHTTPRequestHandler):
    """Extends SimpleHTTPRequestHandler to add /api/inquiry POST support."""

    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=SERVE_DIR, **kwargs)

    # ---- GET request ----
    def do_GET(self):
        # Serve /index.html for root path so browser URL stays clean
        if self.path == "/" or self.path == "/index.html":
            self.path = "/index.html"
        return super().do_GET()

    # ---- POST request — Save Inquiry ----
    def do_POST(self):
        if self.path != "/api/inquiry":
            self.send_error(404, "Not Found")
            return

        content_length = int(self.headers.get("Content-Length", 0))
        body = self.rfile.read(content_length)

        try:
            data = json.loads(body.decode("utf-8"))
        except (json.JSONDecodeError, UnicodeDecodeError) as exc:
            self.send_response(400)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(json.dumps({"error": "Invalid JSON"}).encode())
            return

        required_fields = ["name", "phone", "service", "pinStart", "pinEnd"]
        missing = [f for f in required_fields if f not in data]
        if missing:
            self.send_response(400)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(
                json.dumps({"error": "Missing fields: " + ", ".join(missing)}).encode()
            )
            return

        # Ensure timestamp exists
        if "timestamp" not in data:
            data["timestamp"] = datetime.now().isoformat()

        # Persist
        save_inquiry(data)

        self.send_response(201)
        self.send_header("Content-Type", "application/json")
        self.end_headers()
        self.wfile.write(
            json.dumps({
                "status": "ok",
                "message": "Inquiry saved successfully.",
                "pinStart": data["pinStart"],
                "pinEnd": data["pinEnd"],
            }).encode()
        )


# ---------- Startup ----------
def main():
    server = http.server.HTTPServer((HOST, PORT), MGHandler)
    print("=" * 50)
    print("  MG Glomo - Local Dev Server")
    print(f"  Serving from : {SERVE_DIR}")
    print(f"  Open at      : http://{HOST}:{PORT}")
    print("-" * 50)
    print("  Press Ctrl+C to stop.")
    print("=" * 50)

    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\n\nServer stopped. Bye!")
        server.shutdown()


if __name__ == "__main__":
    main()
