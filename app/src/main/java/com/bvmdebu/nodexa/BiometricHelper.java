package com.bvmdebu.nodexa;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class BiometricHelper {
    private static final String TAG = "Ndx.BiometricHelper";
    private static final String KEY_NAME = "nodexa_biometric_key";
    private static final String PREF_ENCRYPTED_HASH = "biometric_encrypted_hash";
    private static final String PREF_IV = "biometric_iv";
    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";

    public static boolean isBiometricAvailable(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return false;
        }
        BiometricManager biometricManager = BiometricManager.from(context);
        int canAuthenticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG);
        return canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS;
    }

    public static void savePasswordHash(Context context, String passwordHash) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return;
        }

        if (savePasswordHashInternal(context, passwordHash, false)) {
            return;
        }

        savePasswordHashInternal(context, passwordHash, true);
    }

    private static boolean savePasswordHashInternal(Context context, String passwordHash, boolean recreateKey) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return false;
        }

        try {
            KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
            keyStore.load(null);

            if (recreateKey && keyStore.containsAlias(KEY_NAME)) {
                keyStore.deleteEntry(KEY_NAME);
            }

            if (!keyStore.containsAlias(KEY_NAME)) {
                KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE);
                KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(KEY_NAME,
                        KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setUserAuthenticationRequired(true)
                        .setUserAuthenticationValidityDurationSeconds(30); // 30 second window to avoid CryptoObject init paradox
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    builder.setInvalidatedByBiometricEnrollment(true);
                }
                
                keyGenerator.init(builder.build());
                keyGenerator.generateKey();
            }

            SecretKey secretKey = (SecretKey) keyStore.getKey(KEY_NAME, null);
            Cipher cipher = Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/"
                    + KeyProperties.BLOCK_MODE_GCM + "/"
                    + KeyProperties.ENCRYPTION_PADDING_NONE);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            byte[] iv = cipher.getIV();
            byte[] encryptedBytes = cipher.doFinal(passwordHash.getBytes(StandardCharsets.UTF_8));

            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
            prefs.edit()
                    .putString(PREF_ENCRYPTED_HASH, Base64.encodeToString(encryptedBytes, Base64.NO_WRAP))
                    .putString(PREF_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                    .apply();

            Log.i(TAG, "Password hash encrypted and saved for biometrics");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error saving biometric key", e);
            return false;
        }
    }

    public static BiometricPrompt.CryptoObject getCryptoObject(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return null;
        }

        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
            String ivString = prefs.getString(PREF_IV, null);
            if (ivString == null) return null;
            byte[] iv = Base64.decode(ivString, Base64.NO_WRAP);

            KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
            keyStore.load(null);
            SecretKey secretKey = (SecretKey) keyStore.getKey(KEY_NAME, null);

            if (secretKey == null) return null;

            Cipher cipher = Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/"
                    + KeyProperties.BLOCK_MODE_GCM + "/"
                    + KeyProperties.ENCRYPTION_PADDING_NONE);
            
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, iv));
            
            return new BiometricPrompt.CryptoObject(cipher);
        } catch (Exception e) {
            Log.e(TAG, "Error getting CryptoObject for decryption", e);
            return null;
        }
    }

    public static String decryptPasswordHash(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return null;
        }

        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
            String encryptedHash = prefs.getString(PREF_ENCRYPTED_HASH, null);
            String ivString = prefs.getString(PREF_IV, null);

            if (encryptedHash == null || ivString == null) return null;

            byte[] encryptedBytes = Base64.decode(encryptedHash, Base64.NO_WRAP);
            byte[] iv = Base64.decode(ivString, Base64.NO_WRAP);

            KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
            keyStore.load(null);
            SecretKey secretKey = (SecretKey) keyStore.getKey(KEY_NAME, null);

            Cipher cipher = Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/"
                    + KeyProperties.BLOCK_MODE_GCM + "/"
                    + KeyProperties.ENCRYPTION_PADDING_NONE);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, iv));
            
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.e(TAG, "Error decrypting hash (window mode)", e);
            return null;
        }
    }
    
    public static boolean isBiometricSet(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.contains(PREF_ENCRYPTED_HASH);
    }

    public static void clearBiometric(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        prefs.edit().remove(PREF_ENCRYPTED_HASH).remove(PREF_IV).apply();
    }
}
