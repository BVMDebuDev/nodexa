package com.bvmdebu.nodexa;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;

import static com.bvmdebu.nodexa.CallingActivity.initializeScreenshotSecurity;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF__DB_secrect_key__user_hash;

public class BiometricSettingsActivity extends NodexaAppCompatActivity
{
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_biometric_setup);
        initializeScreenshotSecurity(this);

        if (!BiometricHelper.isBiometricAvailable(this))
        {
            finishWithFailure(R.string.setup_biometric_unavailable);
            return;
        }

        if (TextUtils.isEmpty(PREF__DB_secrect_key__user_hash))
        {
            finishWithFailure(R.string.biometric_settings_failed);
            return;
        }

        startBiometricPrompt();
    }

    private void startBiometricPrompt()
    {
        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor,
                new BiometricPrompt.AuthenticationCallback()
                {
                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString)
                    {
                        super.onAuthenticationError(errorCode, errString);
                        setResult(RESULT_CANCELED);
                        finish();
                    }

                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result)
                    {
                        super.onAuthenticationSucceeded(result);
                        enableBiometricUnlock();
                    }
                });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder().
                setTitle(getString(R.string.biometric_settings_title)).
                setSubtitle(getString(R.string.biometric_settings_message)).
                setNegativeButtonText(getString(android.R.string.cancel)).
                build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void enableBiometricUnlock()
    {
        BiometricHelper.clearBiometric(this);
        BiometricHelper.savePasswordHash(this, PREF__DB_secrect_key__user_hash);
        if (!BiometricHelper.isBiometricSet(this))
        {
            finishWithFailure(R.string.biometric_settings_failed);
            return;
        }

        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(this);
        settings.edit().putBoolean("biometric_required", true).apply();
        Toast.makeText(this, R.string.biometric_settings_enabled, Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }

    private void finishWithFailure(int message)
    {
        PreferenceManager.getDefaultSharedPreferences(this).edit().
                putBoolean("biometric_required", false).
                apply();
        BiometricHelper.clearBiometric(this);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        setResult(RESULT_CANCELED);
        finish();
    }
}
