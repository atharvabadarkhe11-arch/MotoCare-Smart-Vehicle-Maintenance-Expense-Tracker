package com.example.motocare.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.MessageDigest;

public class PinSecurityManager {

    private static final String PREF_NAME = "motocare_security_prefs";
    private static final String KEY_PIN_HASH = "key_pin_hash";
    private static final String KEY_PIN_ENABLED = "key_pin_enabled";
    private static final String SALT = "MotoCareSecureSalt2024";

    public static boolean isPinEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_PIN_ENABLED, false);
    }

    public static void setPinEnabled(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_PIN_ENABLED, enabled).apply();
    }

    public static boolean savePin(Context context, String pin) {
        if (pin == null || (pin.length() != 4 && pin.length() != 6)) {
            return false;
        }
        String hashedPin = hashPin(pin);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_PIN_HASH, hashedPin).putBoolean(KEY_PIN_ENABLED, true).apply();
        return true;
    }

    public static boolean verifyPin(Context context, String inputPin) {
        if (inputPin == null) return false;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String savedHash = prefs.getString(KEY_PIN_HASH, null);
        if (savedHash == null) return false;
        return savedHash.equals(hashPin(inputPin));
    }

    private static String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((SALT + pin).getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return pin;
        }
    }
}
