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

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.TargetApi;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Build;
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

import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.concurrent.Executor;

import static com.bvmdebu.nodexa.NodexaGlobals.LEN_Nodexa_MANUAL_PASSWORD_MIN_LEN;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF__DB_secrect_key__user_hash;

public class SetPasswordActivity extends NodexaAppCompatActivity
{
    private static final String TAG = "Ndx.SetPasswordActy";

    private check_user_password_criteria mAuthTask = null;

    // UI references.
    private TextView githash_text;
    private EditText mNicknameView;
    private EditText mPasswordView1;
    private EditText mPasswordView2;
    private SwitchMaterial mBiometricToggle;
    private View mProgressView;
    private View mWelcomeFormView;
    private View mAccountChoiceFormView;
    private View mNicknameFormView;
    private View mPasswordFormView;

    private SharedPreferences settings;
    private boolean pendingSetupBiometric = false;
    private boolean pendingSetupImport = false;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        Log.i(TAG, "onCreate");

        setContentView(R.layout.activity_set_password);

        settings = PreferenceManager.getDefaultSharedPreferences(this);

        githash_text = findViewById(R.id.githash_text);

        mNicknameView = (EditText) findViewById(R.id.nickname);

        mPasswordView1 = (EditText) findViewById(R.id.password_1);
        mPasswordView1.setOnEditorActionListener(new TextView.OnEditorActionListener()
        {
            @Override
            public boolean onEditorAction(TextView textView, int id, KeyEvent keyEvent)
            {
                return true;
            }
        });

        mPasswordView2 = (EditText) findViewById(R.id.password_2);
        mPasswordView2.setOnEditorActionListener(new TextView.OnEditorActionListener()
        {
            @Override
            public boolean onEditorAction(TextView textView, int id, KeyEvent keyEvent)
            {
                return true;
            }
        });

        mBiometricToggle = (SwitchMaterial) findViewById(R.id.biometric_toggle);
        if (mBiometricToggle != null)
        {
            boolean biometricAvailable = BiometricHelper.isBiometricAvailable(this);
            mBiometricToggle.setChecked(biometricAvailable);
            mBiometricToggle.setEnabled(biometricAvailable);
        }

        Button SetupStartButton = (Button) findViewById(R.id.setup_start_button);
        SetupStartButton.setOnClickListener(new OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                showAccountChoiceForm();
            }
        });

        Button SetupNewUserButton = (Button) findViewById(R.id.setup_new_user_button);
        SetupNewUserButton.setOnClickListener(new OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                showNicknameForm();
            }
        });

        Button SetupImportBackupButton = (Button) findViewById(R.id.setup_import_backup_button);
        SetupImportBackupButton.setOnClickListener(new OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                pendingSetupImport = true;
                showPasswordForm();
            }
        });

        Button NicknameNextButton = (Button) findViewById(R.id.nickname_next_button);
        NicknameNextButton.setOnClickListener(new OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                pendingSetupImport = false;
                showPasswordForm();
            }
        });

        Button SignInButton = (Button) findViewById(R.id.set_button);
        SignInButton.setOnClickListener(new OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                check_password_validity();
            }
        });

        mWelcomeFormView = findViewById(R.id.welcome_form);
        mAccountChoiceFormView = findViewById(R.id.account_choice_form);
        mNicknameFormView = findViewById(R.id.nickname_form);
        mPasswordFormView = findViewById(R.id.password_form);
        mProgressView = findViewById(R.id.login_progress);

        try
        {
            githash_text.setText("build: ????????");
        }
        catch(Exception ignored)
        {
        }

        String abis = "??";
        try
        {
            abis = Build.SUPPORTED_ABIS[0];
        }
        catch(Exception e)
        {
            try
            {
                abis = Build.CPU_ABI;
            }
            catch(Exception e2)
            {
            }
        }

        try
        {
            githash_text.setText("build: " + BuildConfig.GitHash +
                                 "\n" + "API: " + Build.VERSION.SDK_INT + "            " +
                                 "\n" + "ABI: " + abis + "            ");
        }
        catch(Exception ignored)
        {
        }
    }

    private void showPasswordForm()
    {
        mWelcomeFormView.setVisibility(View.GONE);
        mAccountChoiceFormView.setVisibility(View.GONE);
        mNicknameFormView.setVisibility(View.GONE);
        mPasswordFormView.setVisibility(View.VISIBLE);
        mPasswordView1.requestFocus();
    }

    private void showAccountChoiceForm()
    {
        mWelcomeFormView.setVisibility(View.GONE);
        mPasswordFormView.setVisibility(View.GONE);
        mNicknameFormView.setVisibility(View.GONE);
        mAccountChoiceFormView.setVisibility(View.VISIBLE);
    }

    private void showNicknameForm()
    {
        pendingSetupImport = false;
        mWelcomeFormView.setVisibility(View.GONE);
        mAccountChoiceFormView.setVisibility(View.GONE);
        mPasswordFormView.setVisibility(View.GONE);
        mNicknameFormView.setVisibility(View.VISIBLE);
        mNicknameView.requestFocus();
    }

    private void finishNewUserSetup()
    {
        mNicknameView.setError(null);
        String nickname = mNicknameView.getText().toString().trim();
        if (TextUtils.isEmpty(nickname))
        {
            mNicknameView.setError(this.getString(R.string.set_password_message_nickname_empty));
            mNicknameView.requestFocus();
            return;
        }

        nickname = nickname.substring(0, Math.min(nickname.length(), ToxVars.TOX_MAX_NAME_LENGTH));
        NodexaGlobals.global_my_name = nickname;
        settings.edit().
                putString("setup_nickname", nickname).
                commit();
        if (pendingSetupBiometric)
        {
            startSetupBiometricPrompt(PREF__DB_secrect_key__user_hash, new Runnable()
            {
                @Override
                public void run()
                {
                    proceedToMain();
                }
            });
        }
        else
        {
            proceedToMain();
        }
    }

    private void check_password_validity()
    {
        Log.i(TAG, "attemptLogin");

        if (mAuthTask != null)
        {
            return;
        }

        // Reset errors.
        mNicknameView.setError(null);
        mPasswordView1.setError(null);
        mPasswordView2.setError(null);

        // Store values at the time of the login attempt.
        String nickname = mNicknameView.getText().toString().trim();
        String password1 = mPasswordView1.getText().toString();
        String password2 = mPasswordView2.getText().toString();
        boolean requireBiometric = (mBiometricToggle != null) && mBiometricToggle.isChecked();

        boolean cancel = false;
        View focusView = null;

        if (requireBiometric && !BiometricHelper.isBiometricAvailable(this))
        {
            Toast.makeText(this, R.string.setup_biometric_unavailable, Toast.LENGTH_SHORT).show();
            focusView = mBiometricToggle;
            cancel = true;
        }

        if (!pendingSetupImport && TextUtils.isEmpty(nickname))
        {
            mNicknameView.setError(this.getString(R.string.set_password_message_nickname_empty));
            focusView = mNicknameView;
            cancel = true;
        }

        // Check for a valid password, if the user entered one.
        if (TextUtils.isEmpty(password1))
        {
            mPasswordView1.setError(this.getString(R.string.set_password_message_empty));
            focusView = mPasswordView1;
            cancel = true;
        }

        if (!isPasswordValid(password1))
        {
            mPasswordView1.setError(this.getString(R.string.set_password_message_password_invalid));
            focusView = mPasswordView1;
            cancel = true;
        }

        if (TextUtils.isEmpty(password2))
        {
            mPasswordView2.setError(this.getString(R.string.set_password_message_empty));
            focusView = mPasswordView2;
            cancel = true;
        }

        if (!isPasswordValid(password2))
        {
            mPasswordView2.setError(this.getString(R.string.set_password_message_password_invalid));
            focusView = mPasswordView2;
            cancel = true;
        }

        if (!TextUtils.equals(password1, password2))
        {
            mPasswordView2.setError(this.getString(R.string.set_password_message_password_dont_match));
            focusView = mPasswordView2;
            cancel = true;
        }

        if (cancel)
        {
            // There was an error; don't attempt login and focus the first
            // form field with an error.
            if (focusView == mNicknameView)
            {
                showNicknameForm();
            }
            focusView.requestFocus();
        }
        else
        {
            // Show a progress spinner, and kick off a background task to
            // perform the user password criteria check.
            showProgress(true);
            mAuthTask = new check_user_password_criteria(password1, password2, requireBiometric, nickname,
                                                         pendingSetupImport);
            mAuthTask.execute((Void) null);
        }
    }

    private void proceedToMain()
    {
        Intent main_act = new Intent(SetPasswordActivity.this, MainActivity.class);
        startActivity(main_act);
        finish();
    }

    private void startSetupBiometricPrompt(final String passwordHash, final Runnable onFinished)
    {
        Executor executor = ContextCompat.getMainExecutor(SetPasswordActivity.this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(SetPasswordActivity.this, executor,
                new BiometricPrompt.AuthenticationCallback()
                {
                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString)
                    {
                        super.onAuthenticationError(errorCode, errString);
                        pendingSetupBiometric = false;
                        settings.edit().
                                putBoolean("biometric_required", false).
                                commit();
                        BiometricHelper.clearBiometric(SetPasswordActivity.this);
                        Toast.makeText(SetPasswordActivity.this, errString, Toast.LENGTH_SHORT).show();
                        onFinished.run();
                    }

                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result)
                    {
                        super.onAuthenticationSucceeded(result);
                        BiometricHelper.savePasswordHash(SetPasswordActivity.this, passwordHash);
                        if (!BiometricHelper.isBiometricSet(SetPasswordActivity.this))
                        {
                            pendingSetupBiometric = false;
                            settings.edit().
                                    putBoolean("biometric_required", false).
                                    commit();
                            Toast.makeText(SetPasswordActivity.this, R.string.setup_biometric_unavailable,
                                           Toast.LENGTH_SHORT).show();
                            onFinished.run();
                            return;
                        }
                        pendingSetupBiometric = false;
                        settings.edit().
                                putBoolean("biometric_required", true).
                                commit();
                        onFinished.run();
                    }
                });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder().
                setTitle(getString(R.string.setup_biometric_title)).
                setSubtitle(getString(R.string.setup_biometric_subtitle)).
                setNegativeButtonText(getString(android.R.string.cancel)).
                build();

        biometricPrompt.authenticate(promptInfo);
    }

    static boolean isPasswordValid(String password)
    {
        //TODO: Replace this with better criteria
        return password.length() >= LEN_Nodexa_MANUAL_PASSWORD_MIN_LEN;
    }

    /**
     * Shows the progress UI and hides the login form.
     */
    @TargetApi(Build.VERSION_CODES.HONEYCOMB_MR2)
    private void showProgress(final boolean show)
    {
        // On Honeycomb MR2 we have the ViewPropertyAnimator APIs, which allow
        // for very easy animations. If available, use these APIs to fade-in
        // the progress spinner.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB_MR2)
        {
            int shortAnimTime = getResources().getInteger(android.R.integer.config_shortAnimTime);

            mPasswordFormView.setVisibility(show ? View.GONE : View.VISIBLE);
            mPasswordFormView.animate().setDuration(shortAnimTime).alpha(show ? 0 : 1).setListener(
                    new AnimatorListenerAdapter()
                    {
                        @Override
                        public void onAnimationEnd(Animator animation)
                        {
                            mPasswordFormView.setVisibility(show ? View.GONE : View.VISIBLE);
                        }
                    });

            mProgressView.setVisibility(show ? View.VISIBLE : View.GONE);
            mProgressView.animate().setDuration(shortAnimTime).alpha(show ? 1 : 0).setListener(
                    new AnimatorListenerAdapter()
                    {
                        @Override
                        public void onAnimationEnd(Animator animation)
                        {
                            mProgressView.setVisibility(show ? View.VISIBLE : View.GONE);
                        }
                    });
        }
        else
        {
            // The ViewPropertyAnimator APIs are not available, so simply show
            // and hide the relevant UI components.
            mProgressView.setVisibility(show ? View.VISIBLE : View.GONE);
            mPasswordFormView.setVisibility(show ? View.GONE : View.VISIBLE);
        }
    }


    /**
     * Represents an asynchronous login/registration task used to authenticate
     * the user.
     */
    public class check_user_password_criteria extends AsyncTask<Void, Void, Boolean>
    {

        private final String mPassword1;
        private final String mPassword2;
        private final boolean mRequireBiometric;
        private final String mNickname;
        private final boolean mSetupImport;

        check_user_password_criteria(String password1, String password2, boolean requireBiometric, String nickname,
                                     boolean setupImport)
        {
            mPassword1 = password1;
            mPassword2 = password2;
            mRequireBiometric = requireBiometric;
            mNickname = nickname;
            mSetupImport = setupImport;
        }

        @Override
        protected Boolean doInBackground(Void... params)
        {
            // just in case, check here again if both passwords actually match
            if (!TextUtils.equals(mPassword1, mPassword2))
            {
                return false;
            }

            String try_password_hash = NodexaSetPatternActivity.bytesToString(
                    NodexaSetPatternActivity.sha256(NodexaSetPatternActivity.StringToBytes2(mPassword1)));

            // remember hash ---------------
            PREF__DB_secrect_key__user_hash = try_password_hash;
            // remember hash ---------------

            return true;
        }

        @Override
        protected void onPostExecute(final Boolean success)
        {
            mAuthTask = null;
            showProgress(false);

            if (success)
            {
                pendingSetupBiometric = mRequireBiometric && !mSetupImport;
                settings.edit().
                        putBoolean("PW_SET_SCREEN_DONE", true).
                        putBoolean("biometric_required", false).
                        commit();
                BiometricHelper.clearBiometric(SetPasswordActivity.this);

                if (mSetupImport)
                {
                    pendingSetupImport = false;
                    Intent backupIntent = new Intent(SetPasswordActivity.this, BackupActivity.class);
                    backupIntent.putExtra("setup_import", true);
                    startActivity(backupIntent);
                    return;
                }

                String nickname = mNickname.trim();
                nickname = nickname.substring(0, Math.min(nickname.length(), ToxVars.TOX_MAX_NAME_LENGTH));
                NodexaGlobals.global_my_name = nickname;
                settings.edit().
                        putString("setup_nickname", nickname).
                        commit();

                if (pendingSetupBiometric)
                {
                    SetPasswordActivity.this.startSetupBiometricPrompt(PREF__DB_secrect_key__user_hash, new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            proceedToMain();
                        }
                    });
                }
                else
                {
                    proceedToMain();
                }
            }
            else
            {
                mPasswordView1.setError("* Error *");
                mPasswordView1.requestFocus();
            }
        }

        private void startSetupBiometricPrompt(final String passwordHash)
        {
            Executor executor = ContextCompat.getMainExecutor(SetPasswordActivity.this);
            BiometricPrompt biometricPrompt = new BiometricPrompt(SetPasswordActivity.this, executor,
                    new BiometricPrompt.AuthenticationCallback()
                    {
                        @Override
                        public void onAuthenticationError(int errorCode, @NonNull CharSequence errString)
                        {
                            super.onAuthenticationError(errorCode, errString);
                            Toast.makeText(SetPasswordActivity.this, errString, Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result)
                        {
                            super.onAuthenticationSucceeded(result);
                            BiometricHelper.savePasswordHash(SetPasswordActivity.this, passwordHash);
                            if (!BiometricHelper.isBiometricSet(SetPasswordActivity.this))
                            {
                                Toast.makeText(SetPasswordActivity.this, R.string.setup_biometric_unavailable,
                                               Toast.LENGTH_SHORT).show();
                                return;
                            }
                            settings.edit().
                                    putBoolean("PW_SET_SCREEN_DONE", true).
                                    putBoolean("biometric_required", true).
                                    commit();
                            showAccountChoiceForm();
                        }
                    });

            BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder().
                    setTitle(getString(R.string.setup_biometric_title)).
                    setSubtitle(getString(R.string.setup_biometric_subtitle)).
                    setNegativeButtonText(getString(android.R.string.cancel)).
                    build();

            biometricPrompt.authenticate(promptInfo);
        }

        @Override
        protected void onCancelled()
        {
            mAuthTask = null;
            showProgress(false);
        }
    }

    @Override
    public void onBackPressed()
    {
        if ((mPasswordFormView != null) && (mPasswordFormView.getVisibility() == View.VISIBLE) &&
            (mWelcomeFormView != null))
        {
            mPasswordFormView.setVisibility(View.GONE);
            if (pendingSetupImport)
            {
                pendingSetupImport = false;
                mAccountChoiceFormView.setVisibility(View.VISIBLE);
            }
            else
            {
                mNicknameFormView.setVisibility(View.VISIBLE);
            }
            return;
        }

        if ((mAccountChoiceFormView != null) && (mAccountChoiceFormView.getVisibility() == View.VISIBLE) &&
            (mPasswordFormView != null))
        {
            mAccountChoiceFormView.setVisibility(View.GONE);
            mPasswordFormView.setVisibility(View.VISIBLE);
            return;
        }

        if ((mNicknameFormView != null) && (mNicknameFormView.getVisibility() == View.VISIBLE) &&
            (mAccountChoiceFormView != null))
        {
            mNicknameFormView.setVisibility(View.GONE);
            mAccountChoiceFormView.setVisibility(View.VISIBLE);
            return;
        }

        super.onBackPressed();
    }
}
