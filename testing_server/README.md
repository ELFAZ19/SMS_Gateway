# SMS Gateway Testing Express Server

A lightweight Node.js Express server to test SMS forwarding & server responses from the SMS Gateway Android Application.

## Features
- **CORS Enabled**: Accepts requests from any app, web domain, Postman, or emulator.
- **Auto-Reply Welcome Message**: Responds to `POST /api/sms/incoming` with a welcome reply text.
- **Health Check Endpoint**: Supports `GET /api/health` for testing connection in the Android app.
- **Payload Logging**: Beautiful console logs for all incoming SMS messages and status reports.

---

## Quick Start Guide

### 1. Install Dependencies
```bash
npm install
```

### 2. Start Server
```bash
npm start
```
The server will start listening on port `3000`.

### 3. Use ngrok (Public URL for Physical Phone)
```bash
ngrok http 3000
```
Copy the generated ngrok URL (e.g. `https://e9b194d30a33.ngrok-free.app`).

### 4. Connect from Android App
In your SMS Gateway Android App:
1. Go to **Settings**.
2. Set **Server Base URL** to your computer's local IP address (e.g. `http://192.168.1.10:3000/`), ngrok URL (e.g. `https://e9b194d30a33.ngrok-free.app/`), or `http://10.0.2.2:3000/` if testing in Android Emulator.
3. Tap **Test Server** or run a simulation in the **Sandbox** tab!

---

## 📮 Postman Testing Guide

You can easily test all server endpoints using [Postman](https://www.postman.com/) or any HTTP client.

---

### Endpoint 1: Health Check / Server Ping

- **Method**: `GET`
- **URL**: `http://localhost:3000/api/health` (or your ngrok URL: `https://<YOUR_NGROK_ID>.ngrok-free.app/api/health`)
- **Headers**:
  - `Content-Type`: `application/json`
- **Body**: None

#### Expected Response (`200 OK`):
```json
{
  "status": "OK",
  "message": "SMS Gateway test server is healthy and ready to receive SMS payloads!"
}
```

---

### Endpoint 2: Incoming SMS Forwarding Webhook

- **Method**: `POST`
- **URL**: `http://localhost:3000/api/sms/incoming` (or your ngrok URL: `https://<YOUR_NGROK_ID>.ngrok-free.app/api/sms/incoming`)
- **Headers**:
  - `Content-Type`: `application/json`
- **Body**: Select **raw** -> **JSON** in Postman:
```json
{
  "sender": "+251911223344",
  "message": "Hello from Postman test!",
  "timestamp": "2026-07-27T20:45:00.000Z",
  "deviceId": "postman_client_device_99",
  "simSlot": 1
}
```

#### Expected Response (`200 OK`):
```json
{
  "status": "success",
  "reply": "Welcome! We received your message: \"Hello from Postman test!\". Thank you for reaching SMS Gateway test server!",
  "receivedAt": "2026-07-27T20:45:00.123Z"
}
```

---

### Endpoint 3: Delivery Status Report

- **Method**: `POST`
- **URL**: `http://localhost:3000/api/sms/status` (or your ngrok URL: `https://<YOUR_NGROK_ID>.ngrok-free.app/api/sms/status`)
- **Headers**:
  - `Content-Type`: `application/json`
- **Body**: Select **raw** -> **JSON** in Postman:
```json
{
  "logId": 1,
  "status": "DELIVERED",
  "deliveredAt": "2026-07-27T20:45:05.000Z"
}
```

#### Expected Response (`200 OK`):
```json
{
  "status": "acknowledged"
}
```
