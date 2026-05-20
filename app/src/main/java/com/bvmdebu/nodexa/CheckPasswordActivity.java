/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2017 BVMDebu <bvmdebu@bvmdebu.cc>
 * <p>
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * version 2 as published by the Free Software Foundation.
 * <p>
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * <p>
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the
 * Free Software Foundation, Inc., 51 Franklin Street, Fifth Floor,
 * Boston, MA  02110-1301, USA.
 */

package com.bvmdebu.nodexa;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;

import static com.bvmdebu.nodexa.SetPasswordActivity.isPasswordValid;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF__DB_secrect_key__user_hash;

public class CheckPasswordActivity extends NodexaAppCompatActivity
{
    private static final String TAG = "Ndx.CheckPasswordActy";

    // UI references.
    private EditText mPasswordView1;
    private Button passwordUnlockButton;
    private Button biometricButton;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        Log.i(TAG, "onCreate");

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_password);

        mPasswordView1 = (EditText) findViewById(R.id.password_1_c);
        biometricButton = (Button) findViewById(R.id.biometric_button);
        passwordUnlockButton = (Button) findViewById(R.id.set_button_2);

        mPasswordView1.requestFocus();
        mPasswordView1.setOnEditorActionListener(new TextView.OnEditorActionListener()
        {
            @Override
            public boolean onEditorAction(TextView textView, int id, KeyEvent keyEvent)
            {
                return true;
            }
        });

        passwordUnlockButton.setOnClickListener(new OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                Log.i(TAG, "unlock:002");
                attemptUnlock_new(view.getContext(), false, mPasswordView1.getText().toString());
            }
        });

        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(this);
        if (settings.getBoolean("biometric_required", false) && BiometricHelper.isBiometricAvailable(this) &&
            BiometricHelper.isBiometricSet(this)) {
            biometricButton.setVisibility(View.VISIBLE);
            biometricButton.setOnClickListener(v -> startBiometricPrompt());
            // Auto-start biometric prompt
            mPasswordView1.postDelayed(new Runnable()
            {
                @Override
                public void run()
                {
                    startBiometricPrompt();
                }
            }, 500);
        }

        try
        {
            /* if the database secret key is saved in preferences, it means the user did NOT want to set a password.
             * and for our purpose we can also skip the password enter screen
             */
            final String DB_secrect_key__tmp = settings.getString("DB_secrect_key", "");

            Log.i(TAG, "001");

            if (!TextUtils.isEmpty(DB_secrect_key__tmp))
            {
                Log.i(TAG, "auto_generated_password:true");
                Log.i(TAG, "003");
                attemptUnlock_new(this, true, DB_secrect_key__tmp);
                Log.i(TAG, "004");
            }
        }
        catch (Exception e)
        {
            Log.i(TAG, "EE:002");
        }
        Log.i(TAG, "006");
    }

    private void startBiometricPrompt() {
        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Log.e(TAG, "Biometric error: " + errString);
                if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON && errorCode != BiometricPrompt.ERROR_USER_CANCELED) {
                    Toast.makeText(CheckPasswordActivity.this, "Biometric error: " + errString, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                Log.i(TAG, "Biometric success!");
                String decryptedHash = BiometricHelper.decryptPasswordHash(CheckPasswordActivity.this);
                if (decryptedHash != null) {
                    Toast.makeText(CheckPasswordActivity.this, "Biometric Unlocked", Toast.LENGTH_SHORT).show();
                    attemptUnlock_new(CheckPasswordActivity.this, true, decryptedHash);
                } else {
                    Log.e(TAG, "Failed to decrypt hash after biometric success");
                    Toast.makeText(CheckPasswordActivity.this, "Decryption failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Log.i(TAG, "Biometric failed");
            }
        });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Unlock Nodexa")
                .setSubtitle("Use your biometric credential to unlock")
                .setNegativeButtonText("Use Password")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void attemptUnlock_new(Context c, boolean auto_generated_pass, String pass)
    {
        if (TextUtils.isEmpty(pass))
        {
            return;
        }

        if (!isPasswordValid(pass))
        {
            return;
        }

        String try_password_hash = "";

        if (auto_generated_pass)
        {
            try_password_hash = pass;
        }
        else
        {
            try
            {
                try_password_hash = NodexaSetPatternActivity.bytesToString(
                        NodexaSetPatternActivity.sha256(NodexaSetPatternActivity.StringToBytes2(pass)));

                // HINT: used_password = base64encode_as_string(sha256hash(encode_UTF8string_to_bytes(user_entered_password)))
            }
            catch (Exception e)
            {
                Log.i(TAG, "EE:001");
            }
        }

        PREF__DB_secrect_key__user_hash = try_password_hash;

        Intent main_act = new Intent(c, MainActivity.class);
        startActivity(main_act);
        finish();
    }

    /*
    @Override
    public void onBackPressed()
    {
        // super.onBackPressed();
        // do nothing!!
    }
     */
}
