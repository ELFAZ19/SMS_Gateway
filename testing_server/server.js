const express = require('express');
const cors = require('cors');

const app = express();
const PORT = process.env.PORT || 3000;

// Enable CORS for all origins (allows request from any app / domain)
app.use(cors());

// Parse incoming JSON and URL-encoded payloads
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Request logging middleware
app.use((req, res, next) => {
    const timestamp = new Date().toISOString();
    console.log(`[${timestamp}] ${req.method} ${req.url}`);
    if (Object.keys(req.body).length > 0) {
        console.log('  Payload:', JSON.stringify(req.body, null, 2));
    }
    next();
});

// Root welcome endpoint
app.get('/', (req, res) => {
    res.json({
        message: "Welcome to SMS Gateway Testing Server!",
        status: "Running",
        endpoints: {
            health: "GET /api/health",
            incomingSms: "POST /api/sms/incoming",
            smsStatus: "POST /api/sms/status"
        }
    });
});

// Health check endpoint (used by test server button in app)
app.get('/api/health', (req, res) => {
    res.status(200).json({
        status: "OK",
        message: "SMS Gateway test server is healthy and ready to receive SMS payloads!"
    });
});

// Endpoint for receiving SMS forwarded from Android app
app.post('/api/sms/incoming', (req, res) => {
    const { sender, message, timestamp, deviceId, simSlot } = req.body;

    console.log(`\n========================================`);
    console.log(`📩 INCOMING SMS RELAY RECEIVED`);
    console.log(`   From:     ${sender}`);
    console.log(`   Message:  ${message}`);
    console.log(`   Time:     ${timestamp}`);
    console.log(`   Device:   ${deviceId} (SIM ${simSlot})`);
    console.log(`========================================\n`);

    // Respond with a welcome auto-reply message back to the sender
    res.status(200).json({
        status: "success",
        reply: `Welcome! We received your message: "${message}". Thank you for reaching SMS Gateway test server!`,
        receivedAt: new Date().toISOString()
    });
});

// Endpoint for SMS Delivery status reports
app.post('/api/sms/status', (req, res) => {
    console.log(`📋 SMS Status Report received:`, req.body);
    res.status(200).json({
        status: "acknowledged"
    });
});

// Start Express Server
app.listen(PORT, '0.0.0.0', () => {
    console.log(`====================================================`);
    console.log(`🚀 SMS Gateway Test Express Server is running!`);
    console.log(`   Local URL:    http://localhost:${PORT}`);
    console.log(`   Network URL:  http://192.168.x.x:${PORT} (Use your PC IP address)`);
    console.log(`====================================================`);
});
