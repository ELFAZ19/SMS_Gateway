# 📱 SMS Gateway - Android App & Webhook Integration System

> **Turn any Android device into an automated, high-performance SMS Webhook Relay & Auto-Responder.**

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![SDK](https://img.shields.io/badge/Min%20SDK-29%20(Android%2010)-blue.svg)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-35%20(Android%2015)-brightgreen.svg)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Java%2017-orange.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-purple.svg)](LICENSE)

[![Download APK v1.0.0](https://img.shields.io/badge/📥%20Download-APK%20v1.0.0-success?style=for-the-badge&logo=android)](https://github.com/ELFAZ19/SMS_Gateway/raw/main/releases/sms-gateway-v1.0.0.apk)

---

## 📥 Direct APK Download

Download the ready-to-install Android APK directly to your phone:

👉 **[Download SMS Gateway v1.0.0 APK](https://github.com/ELFAZ19/SMS_Gateway/raw/main/releases/sms-gateway-v1.0.0.apk)** *(3.2 MB)*

### 📱 Quick Phone Installation:
1. Tap the download link above on your Android phone.
2. Open the downloaded `sms-gateway-v1.0.0.apk`.
3. If prompted, allow *"Install from Unknown Sources"* for your browser.
4. Tap **Install** and launch **SMS Gateway**!

---

## 🌟 System Overview & Primary Use Cases

**SMS Gateway** is an enterprise-grade Android application designed to intercept incoming SMS messages from specified senders, forward them as JSON payloads via HTTP/HTTPS POST to a remote backend server, and automatically send back SMS replies based on server responses.

### Key Use Cases:
- 🔐 **OTP & Two-Factor Authentication Relay**: Automatically capture verification SMS codes and push them to web server databases.
- 📦 **Order Notifications & Auto-Reply**: Receive SMS orders or status inquiries, query server APIs, and reply instantly with order updates.
- 💬 **Customer Support Webhook Automation**: Convert incoming customer SMS messages into web support tickets or live chat messages.
- 📶 **Multi-SIM SMS Gateway**: Utilize physical dual-SIM Android devices for bulk or segmented SMS communication.

---

## 🚀 Key Features

### 🎨 Modern Glassmorphic Design System
- **Dynamic Dashboard**: Animated glowing status card, success percentage badge (`100% Success`), avg response latency monitor, and live analytics grid.
- **Electric Theme**: Vibrant accent tokens (Electric Indigo `#4F46E5`, Neon Cyan `#06B6D4`, Emerald `#10B981`, Crimson `#F43F5E`).

### 🧪 Built-in Sandbox & Webhook Simulator (4th Tab)
- **In-App Simulator**: Simulate incoming SMS payloads directly inside the app without needing a second phone or sending real SMS.
- **Live Console Trace**: View HTTP request headers, POST body JSON, HTTP response status codes, and network latency in milliseconds.
- **Server Latency Ping**: One-tap diagnostic ping to test server health.

### 👥 Trusted Whitelist & Phone Contacts Import
- **Direct Contacts Picker**: Tap to pick trusted senders directly from your Android Phone Contacts (`ContactsContract`).
- **Open Gateway (Wildcard Mode)**: Toggle *Allow All Incoming Numbers* to forward SMS from any sender when desired.
- **Granular Controls**: Enable/disable individual trusted numbers with a single switch.

### ⚡ Background Service & Offline Resilience
- **24/7 Foreground Service**: Persistent Android Foreground Service with notification indicator that runs continuously in background.
- **Boot Receiver**: Automatically starts gateway background service upon phone reboot.
- **Offline Auto-Reply Fallback**: Send custom auto-replies (e.g. *"Service temporarily offline"*) when mobile data or remote server is unreachable.
- **WorkManager Retry Queue**: Automatically queues failed messages and retries forwarding when network connectivity recovers.

### 🔍 Interactive JSON Log Inspector
- **Full History**: View all incoming, outgoing, replied, failed, and ignored logs.
- **JSON Inspector Modal**: Tap any log row to inspect raw formatted JSON request/response payloads and copy them to clipboard.

---

## 📐 System Architecture & Flow

```mermaid
sequenceDiagram
    autonumber
    actor Customer as Customer / Sender Phone
    participant AndroidApp as SMS Gateway App
    participant Whitelist as Whitelist / Wildcard Check
    participant Server as Remote Webhook Server
    participant DB as Room Database

    Customer->>AndroidApp: Sends SMS Message
    AndroidApp->>Whitelist: Validate Sender Number
    alt Not Allowed & Wildcard Off
        Whitelist-->>AndroidApp: Reject
        AndroidApp->>DB: Log IGNORED (NOT_IN_WHITELIST)
    else Sender Allowed or Wildcard Active
        Whitelist-->>AndroidApp: Pass
        AndroidApp->>DB: Log INCOMING (RECEIVED)
        AndroidApp->>Server: HTTP POST /api/sms/incoming (JSON Payload)
        alt Server Online (HTTP 200)
            Server-->>AndroidApp: Response JSON { "status": "success", "reply": "..." }
            AndroidApp->>DB: Log SUCCESS & Response Latency
            opt Server requested Auto-Reply
                AndroidApp->>Customer: Send SMS Reply via SmsManager
                AndroidApp->>DB: Log OUTGOING (REPLIED)
            end
        else Server Offline / Network Error
            Server--xAndroidApp: Timeout / Exception
            AndroidApp->>DB: Log PENDING_RETRY
            opt Offline Fallback Reply Active
                AndroidApp->>Customer: Send Offline Fallback SMS Reply
            end
        end
    end
```

---

## 🛠️ Technology Stack

| Layer | Component | Description |
| --- | --- | --- |
| **UI Layer** | Material 3 & ViewBinding | Custom Glassmorphic Cards, Material Components, Dynamic Color Tokens |
| **Database** | Room ORM 2.6 | Local SQLite persistence (`LogEntity`, `StatsEntity`, `WhitelistEntity`) |
| **Networking** | Retrofit 2 & OkHttp 4 | Asynchronous HTTP/HTTPS REST client with custom Auth & Retry Interceptors |
| **Async & Queue** | WorkManager & AppExecutors | Background thread execution and offline retry worker |
| **Security** | EncryptedSharedPreferences | AES-256 GCM encrypted storage for sensitive API Bearer Tokens |

---

## 📂 Project Directory Structure

```
Sms_Getway/
├── app/                                 # Android Application Module
│   ├── src/main/
│   │   ├── java/com/elfaz19/smsgateway/
│   │   │   ├── activities/             # MainActivity (4-Tab Layout Container)
│   │   │   ├── adapters/               # LogAdapter & WhitelistAdapter
│   │   │   ├── database/               # Room Database, DAOs, Entities
│   │   │   ├── fragments/              # Dashboard, Whitelist, Sandbox, Settings
│   │   │   ├── models/                 # Request/Response POJOs
│   │   │   ├── network/                # ApiClient, ApiService, Retrofit Interceptors
│   │   │   ├── receivers/              # SmsBroadcastReceiver, BootReceiver, SmsSentReceiver
│   │   │   ├── services/               # SmsGatewayForegroundService
│   │   │   ├── sms/                    # SmsProcessor & SmsSenderManager
│   │   │   ├── storage/                # PreferencesManager (Encrypted Prefs)
│   │   │   └── utils/                  # PermissionUtils, DateTimeUtils, BatteryUtils
│   │   └── res/                        # Layout XMLs, Values, Drawables, Menus
│   └── build.gradle.kts
│
├── testing_server/                      # Express.js Test Backend Server
│   ├── server.js                        # Node.js Express server with CORS & Welcome endpoints
│   ├── package.json                     # Node dependencies
│   └── README.md                        # Express server & Postman testing guide
│
├── build.gradle.kts                     # Root Gradle configuration
├── settings.gradle.kts                  # Gradle settings
└── README.md                            # Global Project Documentation
```

---

## 🔗 REST API Contract Specifications

### 1. Incoming SMS Webhook
- **Method**: `POST`
- **Endpoint**: `/api/sms/incoming`
- **Headers**:
  - `Content-Type: application/json`
  - `Authorization: Bearer <YOUR_API_TOKEN>` *(if token configured in settings)*

#### Request Body (JSON sent by Android App):
```json
{
  "sender": "+251911223344",
  "message": "PAY 500 ETB FOR ORDER #10892",
  "timestamp": "2026-07-27T20:45:00.000Z",
  "deviceId": "a1b2c3d4e5f67890",
  "simSlot": 1
}
```

#### Response Body (JSON expected from Server):
```json
{
  "status": "success",
  "reply": "Thank you! Order #10892 payment of 500 ETB confirmed.",
  "receivedAt": "2026-07-27T20:45:00.120Z"
}
```

---

### 2. Server Health Check Ping
- **Method**: `GET`
- **Endpoint**: `/api/health`

#### Response Body:
```json
{
  "status": "OK",
  "message": "Server active"
}
```

---

## 💻 How to Build & Run

### Prerequisites
- **Android Studio** Jellyfish / Ladybug or newer.
- **JDK 17** configured in Gradle settings.
- **Android Device or Emulator** running Android 10 (API 29) or higher.

### Step 1: Clone & Open Project
Open `Sms_Getway` in Android Studio.

### Step 2: Build APK
Run in terminal:
```bash
./gradlew assembleDebug
```

### Step 3: Launch Express Testing Server
Navigate to the `testing_server` directory and start Node.js server:
```bash
cd testing_server
npm install
npm start
```

### Step 4: Configure App & Start Gateway
1. Launch app on Android device.
2. Grant requested **SMS & Contacts** permissions.
3. Open **Settings** tab and set **Server Base URL** to `http://<YOUR_LOCAL_IP>:3000/` or your ngrok URL.
4. Tap **Start Gateway** on the Dashboard!

---

## 📄 License
This project is open-source under the [MIT License](LICENSE).
