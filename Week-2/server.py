import json
import sqlite3
from http.server import BaseHTTPRequestHandler, HTTPServer

DB_PATH = "Wallet.db"


def connect_db():
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    return conn


class WalletHandler(BaseHTTPRequestHandler):
    def send_json(self, code, payload):
        body = json.dumps(payload).encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def read_json(self):
        length = int(self.headers.get("Content-Length", 0))
        return json.loads(self.rfile.read(length) or b"{}")

    def do_GET(self):
        if self.path.startswith("/wallets/"):
            raw_id = self.path.split("/wallets/", 1)[1]
            if not raw_id.isdigit():
                return self.send_json(400, {"error": "INVALID_WALLET_ID"})
            with connect_db() as conn:
                row = conn.execute(
                    "SELECT wallet_id, user_id, balance FROM wallets WHERE wallet_id = ?",
                    (int(raw_id),),
                ).fetchone()
            if not row:
                return self.send_json(404, {"error": "WALLET_NOT_FOUND"})
            return self.send_json(200, dict(row))
        return self.send_json(404, {"error": "NOT_FOUND"})

    def do_POST(self):
        data = self.read_json()

        if self.path == "/wallets":
            user_id = data.get("user_id")
            balance = data.get("balance")
            if not isinstance(balance, int) or balance < 0:
                return self.send_json(400, {"error": "INVALID_BALANCE"})
            with connect_db() as conn:
                cur = conn.execute(
                    "SELECT COALESCE(MAX(wallet_id), 100) + 1 FROM wallets"
                )
                wallet_id = cur.fetchone()[0]
                try:
                    conn.execute(
                        "INSERT INTO wallets (wallet_id, user_id, balance) VALUES (?, ?, ?)",
                        (wallet_id, user_id, balance),
                    )
                except sqlite3.IntegrityError:
                    return self.send_json(400, {"error": "INVALID_USER_ID"})
            return self.send_json(
                201, {"wallet_id": wallet_id, "user_id": user_id, "balance": balance}
            )

        if self.path == "/transfers":
            txn_id = data.get("txn_id")
            idem_key = data.get("idempotency_key")
            from_id = data.get("from_wallet_id")
            to_id = data.get("to_wallet_id")
            amount = data.get("amount")

            with connect_db() as conn:
                existing = conn.execute(
                    "SELECT txn_id, status FROM transfers WHERE idempotency_key = ?",
                    (idem_key,),
                ).fetchone()
                if existing:
                    return self.send_json(200, dict(existing))

                if not isinstance(amount, int) or amount <= 0 or from_id == to_id:
                    conn.execute(
                        "INSERT INTO transfers VALUES (?, ?, ?, ?, ?, ?)",
                        (txn_id, idem_key, from_id, to_id, amount, "INVALID_REQUEST"),
                    )
                    return self.send_json(
                        400, {"txn_id": txn_id, "status": "INVALID_REQUEST"}
                    )

                sender = conn.execute(
                    "SELECT balance FROM wallets WHERE wallet_id = ?", (from_id,)
                ).fetchone()
                if not sender or sender["balance"] < amount:
                    conn.execute(
                        "INSERT INTO transfers VALUES (?, ?, ?, ?, ?, ?)",
                        (txn_id, idem_key, from_id, to_id, amount, "INSUFFICIENT_BALANCE"),
                    )
                    return self.send_json(
                        409, {"txn_id": txn_id, "status": "INSUFFICIENT_BALANCE"}
                    )

                conn.execute(
                    "UPDATE wallets SET balance = balance - ? WHERE wallet_id = ?",
                    (amount, from_id),
                )
                conn.execute(
                    "UPDATE wallets SET balance = balance + ? WHERE wallet_id = ?",
                    (amount, to_id),
                )
                conn.execute(
                    "INSERT INTO transfers VALUES (?, ?, ?, ?, ?, ?)",
                    (txn_id, idem_key, from_id, to_id, amount, "SUCCESS"),
                )
            return self.send_json(201, {"txn_id": txn_id, "status": "SUCCESS"})

        return self.send_json(404, {"error": "NOT_FOUND"})


if __name__ == "__main__":
    print("Running on http://127.0.0.1:8000")
    HTTPServer(("127.0.0.1", 8000), WalletHandler).serve_forever()
