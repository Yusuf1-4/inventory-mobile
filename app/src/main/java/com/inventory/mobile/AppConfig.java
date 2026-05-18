package com.inventory.mobile;

/**
 * Change BASE_URL to match your environment:
 *
 *  Android Emulator  → http://10.0.2.2/inventory-system/public/
 *  Real device (LAN) → http://<YOUR_LAPTOP_IP>/inventory-system/public/
 *  Production        → https://your-domain.com/
 *
 * Run  ipconfig  in Command Prompt to find your laptop's IPv4 address,
 * then replace 192.168.1.105 below with that IP.
 * The URL must end with a trailing slash.
 */
public class AppConfig {
    // ★ CHANGE THIS to your laptop's local IP (run ipconfig to find it)
    public static final String BASE_URL = "http://192.168.0.149:8000/";
}
