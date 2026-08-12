# 🤖 Grok AI Chatbot

An AI-powered mobile chatbot application developed using Kotlin, XML, Flask and Groq API.

## 📱 Project Overview

This project implements a complete conversational AI flow in an Android mobile application.

The Android application communicates with a Python Flask backend, which securely communicates with the Groq API and returns AI-generated responses to the mobile application.

## ✨ Features

- AI-powered chatbot
- Kotlin Android application
- XML-based user interface
- Flask Python backend
- Groq API integration
- Conversational history
- User and AI message bubbles
- Typing indicator
- Clear conversation option
- Error handling
- Android Emulator support

## 🏗️ Architecture

Android Application
        ↓
Kotlin + XML
        ↓
Flask Backend
        ↓
Groq API
        ↓
AI Model
        ↓
Flask Backend
        ↓
Android Application

## 🛠️ Technologies Used

### Android

- Kotlin
- XML
- Android Studio
- RecyclerView
- View Binding
- Kotlin Coroutines
- OkHttp
- Gson

### Backend

- Python
- Flask
- Flask-CORS
- Requests
- python-dotenv

### AI

- Groq API
- Llama model

## 📂 Project Structure

```text
3-1_Mod2_H1/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           └── res/
│
├── backend/
│   ├── app.py
│   ├── requirements.txt
│   ├── .env.example
│   └── .gitignore
│
├── gradle/
├── .gitignore
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
