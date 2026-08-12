from flask import Flask, request, jsonify
from flask_cors import CORS
from dotenv import load_dotenv
import requests
import os

# ==========================================
# Load Environment Variables
# ==========================================

load_dotenv()

app = Flask(__name__)

CORS(app)


# ==========================================
# Groq Configuration
# ==========================================

GROQ_API_KEY = os.getenv(
    "GROQ_API_KEY",
    ""
).strip()

GROQ_BASE_URL = os.getenv(
    "GROQ_BASE_URL",
    "https://api.groq.com/openai/v1"
).rstrip("/")

GROQ_MODEL = os.getenv(
    "GROQ_MODEL",
    "llama-3.3-70b-versatile"
)

PORT = int(
    os.getenv(
        "PORT",
        "5000"
    )
)


# ==========================================
# Home Route
# ==========================================

@app.route("/", methods=["GET"])
def home():

    return jsonify({
        "message": "Groq Flask Backend is running!",
        "status": "success"
    })


# ==========================================
# Health Check
# ==========================================

@app.route("/health", methods=["GET"])
def health():

    return jsonify({

        "status": "ok",

        "groq_key_configured":
            bool(GROQ_API_KEY),

        "model":
            GROQ_MODEL

    })


# ==========================================
# Chat API
# ==========================================

@app.route(
    "/api/chat",
    methods=["POST"]
)
def chat():

    try:

        # --------------------------------------
        # Check API key
        # --------------------------------------

        if not GROQ_API_KEY:

            return jsonify({

                "error":
                    "GROQ_API_KEY is not configured."

            }), 500


        # --------------------------------------
        # Read JSON
        # --------------------------------------

        data = request.get_json(
            silent=True
        ) or {}


        message = data.get(
            "message",
            ""
        ).strip()


        history = data.get(
            "history",
            []
        )


        # --------------------------------------
        # Validate message
        # --------------------------------------

        if not message:

            return jsonify({

                "error":
                    "Message cannot be empty."

            }), 400


        # --------------------------------------
        # Build conversation
        # --------------------------------------

        messages = [

            {
                "role": "system",

                "content":
                    (
                        "You are a helpful AI "
                        "assistant. Give clear, "
                        "accurate and friendly "
                        "answers."
                    )
            }

        ]


        # --------------------------------------
        # Add previous messages
        # --------------------------------------

        if isinstance(
            history,
            list
        ):

            for item in history:

                if not isinstance(
                    item,
                    dict
                ):
                    continue


                role = item.get(
                    "role"
                )


                content = item.get(
                    "content"
                )


                if (
                    role
                    in [
                        "user",
                        "assistant"
                    ]
                    and content
                ):

                    messages.append({

                        "role": role,

                        "content": content

                    })


        # --------------------------------------
        # Add current message
        # --------------------------------------

        messages.append({

            "role": "user",

            "content": message

        })


        # --------------------------------------
        # Groq Request
        # --------------------------------------

        payload = {

            "model": GROQ_MODEL,

            "messages": messages,

            "temperature": 0.7,

            "max_tokens": 1000

        }


        headers = {

            "Authorization":
                f"Bearer {GROQ_API_KEY}",

            "Content-Type":
                "application/json"

        }


        response = requests.post(

            f"{GROQ_BASE_URL}/chat/completions",

            headers=headers,

            json=payload,

            timeout=60

        )


        # --------------------------------------
        # API Error
        # --------------------------------------

        if not response.ok:

            return jsonify({

                "error":
                    f"Groq API error: "
                    f"{response.status_code}",

                "details":
                    response.text

            }), response.status_code


        # --------------------------------------
        # Parse Response
        # --------------------------------------

        result = response.json()


        reply = (

            result
            .get("choices", [{}])[0]
            .get("message", {})
            .get("content", "")
        )


        # --------------------------------------
        # Empty response
        # --------------------------------------

        if not reply:

            return jsonify({

                "error":
                    "Groq returned an empty response."

            }), 500


        # --------------------------------------
        # Return response
        # --------------------------------------

        return jsonify({

            "reply": reply

        })


    except requests.exceptions.Timeout:

        return jsonify({

            "error":
                "Groq API request timed out."

        }), 504


    except requests.exceptions.RequestException as e:

        return jsonify({

            "error":
                f"Network error: {str(e)}"

        }), 500


    except Exception as e:

        return jsonify({

            "error":
                f"Server error: {str(e)}"

        }), 500


# ==========================================
# Start Flask
# ==========================================

if __name__ == "__main__":

    print("")
    print("======================================")
    print("         GROQ FLASK BACKEND")
    print("======================================")

    print(
        f"Model: {GROQ_MODEL}"
    )

    print(
        f"Port: {PORT}"
    )

    print(
        "API Key configured: "
        f"{bool(GROQ_API_KEY)}"
    )

    print("======================================")
    print("")


    app.run(

        host="0.0.0.0",

        port=PORT,

        debug=True

    )