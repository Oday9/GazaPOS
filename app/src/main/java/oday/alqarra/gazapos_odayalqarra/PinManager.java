package oday.alqarra.gazapos_odayalqarra;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PinManager {
    private static final String PREFERENCES_NAME = "merchant_pin";
    private static final String KEY_SALT = "salt";
    private static final String KEY_HASH = "hash";
    private static final String KEY_FAILURES = "failures";
    private static final String KEY_LOCKED_UNTIL = "locked_until";
    private static final int ITERATIONS = 120_000;
    private static final int HASH_BITS = 256;
    private static final long LOCK_DURATION_MILLIS = 30_000;
    private static boolean sessionUnlocked;

    private final SharedPreferences preferences;

    public PinManager(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(
                PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public boolean hasPin() {
        return preferences.contains(KEY_SALT) && preferences.contains(KEY_HASH);
    }

    public void savePin(String pin) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = deriveHash(pin, salt);
        boolean saved = preferences.edit()
                .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
                .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
                .remove(KEY_FAILURES)
                .remove(KEY_LOCKED_UNTIL)
                .commit();
        if (!saved) {
            throw new IllegalStateException("Unable to save PIN");
        }
    }

    public boolean verifyPin(String pin) {
        String saltValue = preferences.getString(KEY_SALT, null);
        String hashValue = preferences.getString(KEY_HASH, null);
        if (saltValue == null || hashValue == null) {
            return false;
        }
        try {
            byte[] salt = Base64.decode(saltValue, Base64.NO_WRAP);
            byte[] expectedHash = Base64.decode(hashValue, Base64.NO_WRAP);
            return MessageDigest.isEqual(expectedHash, deriveHash(pin, salt));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Stored PIN data is invalid", exception);
        }
    }

    public int recordFailedAttempt() {
        int failures = preferences.getInt(KEY_FAILURES, 0) + 1;
        if (failures >= 5) {
            preferences.edit()
                    .putInt(KEY_FAILURES, 0)
                    .putLong(KEY_LOCKED_UNTIL, System.currentTimeMillis() + LOCK_DURATION_MILLIS)
                    .apply();
            return 0;
        }
        preferences.edit().putInt(KEY_FAILURES, failures).apply();
        return 5 - failures;
    }

    public long getLockoutRemainingMillis() {
        return Math.max(0, preferences.getLong(KEY_LOCKED_UNTIL, 0)
                - System.currentTimeMillis());
    }

    public void resetFailedAttempts() {
        preferences.edit().remove(KEY_FAILURES).remove(KEY_LOCKED_UNTIL).apply();
    }

    public static synchronized void grantSessionUnlock() {
        sessionUnlocked = true;
    }

    public static synchronized boolean isSessionUnlocked() {
        return sessionUnlocked;
    }

    public static synchronized void lockSession() {
        sessionUnlocked = false;
    }

    private static byte[] deriveHash(String pin, byte[] salt) {
        PBEKeySpec keySpec = new PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(keySpec).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to secure PIN", exception);
        } finally {
            keySpec.clearPassword();
        }
    }
}
