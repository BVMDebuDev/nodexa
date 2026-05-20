package com.bvmdebu.nodexa;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.text.InputType;
import android.text.TextUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import java.util.concurrent.Executor;

import static com.bvmdebu.nodexa.NodexaGlobals.PREF__DB_secrect_key__user_hash;

final class ProtectedActionHelper
{
    private ProtectedActionHelper()
    {
    }

    static void confirmAndAuthenticate(Context context, String title, String message, Runnable action)
    {
        Activity activity = findActivity(context);
        if ((activity == null) || activity.isFinishing())
        {
            return;
        }

        new AlertDialog.Builder(activity).
                setTitle(title).
                setMessage(message).
                setNegativeButton("Cancel", null).
                setPositiveButton("OK, sure", (dialog, which) -> authenticate(activity, action)).
                show();
    }

    static void authenticateWithPassword(Context context, Runnable action)
    {
        Activity activity = findActivity(context);
        if ((activity == null) || activity.isFinishing())
        {
            return;
        }

        showPasswordPrompt(activity, action);
    }

    static Activity findActivity(Context context)
    {
        Context current = context;
        while (current instanceof ContextWrapper)
        {
            if (current instanceof Activity)
            {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    private static void authenticate(Activity activity, Runnable action)
    {
        if ((activity instanceof FragmentActivity) && BiometricHelper.isBiometricAvailable(activity) &&
            BiometricHelper.isBiometricSet(activity))
        {
            startBiometricPrompt((FragmentActivity) activity, action);
            return;
        }

        showPasswordPrompt(activity, action);
    }

    private static void startBiometricPrompt(FragmentActivity activity, Runnable action)
    {
        Executor executor = ContextCompat.getMainExecutor(activity);
        BiometricPrompt biometricPrompt = new BiometricPrompt(activity, executor,
                new BiometricPrompt.AuthenticationCallback()
                {
                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString)
                    {
                        super.onAuthenticationError(errorCode, errString);
                        if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON)
                        {
                            showPasswordPrompt(activity, action);
                        }
                    }

                    @Override
                    public void onAuthenticationSucceeded(
                            @NonNull BiometricPrompt.AuthenticationResult result)
                    {
                        super.onAuthenticationSucceeded(result);
                        String biometricHash = BiometricHelper.decryptPasswordHash(activity);
                        if (passwordHashMatches(biometricHash))
                        {
                            runAction(action);
                        }
                        else
                        {
                            Toast.makeText(activity, "Biometric unlock could not verify this action",
                                           Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder().
                setTitle("Confirm secure action").
                setSubtitle("Use your biometric credential or Nodexa password").
                setNegativeButtonText("Use Password").
                build();
        biometricPrompt.authenticate(promptInfo);
    }

    private static void showPasswordPrompt(Activity activity, Runnable action)
    {
        if (TextUtils.isEmpty(PREF__DB_secrect_key__user_hash))
        {
            Toast.makeText(activity, "Unlock password is not available. Please restart Nodexa and unlock again.",
                           Toast.LENGTH_LONG).show();
            return;
        }

        EditText passwordInput = new EditText(activity);
        passwordInput.setSingleLine(true);
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordInput.setHint("Password");
        int horizontalPadding = (int) HelperGeneric.dp2px(20);
        passwordInput.setPadding(horizontalPadding, passwordInput.getPaddingTop(), horizontalPadding,
                                 passwordInput.getPaddingBottom());

        AlertDialog dialog = new AlertDialog.Builder(activity).
                setTitle("Enter Password").
                setMessage("Confirm with your setup password.").
                setView(passwordInput).
                setNegativeButton("Cancel", null).
                setPositiveButton("OK", null).
                create();
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                if (passwordHashMatches(hashPassword(passwordInput.getText().toString())))
                {
                    dialog.dismiss();
                    runAction(action);
                }
                else
                {
                    passwordInput.setText("");
                    Toast.makeText(activity, "Wrong password", Toast.LENGTH_SHORT).show();
                }
            });
            passwordInput.requestFocus();
            if (dialog.getWindow() != null)
            {
                dialog.getWindow().setSoftInputMode(
                        android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            }
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null)
            {
                imm.showSoftInput(passwordInput, InputMethodManager.SHOW_IMPLICIT);
            }
        });
        dialog.show();
    }

    private static boolean passwordHashMatches(String hash)
    {
        return !TextUtils.isEmpty(hash) && hash.equals(PREF__DB_secrect_key__user_hash);
    }

    private static String hashPassword(String password)
    {
        if (TextUtils.isEmpty(password))
        {
            return "";
        }

        try
        {
            return NodexaSetPatternActivity.bytesToString(
                    NodexaSetPatternActivity.sha256(NodexaSetPatternActivity.StringToBytes2(password)));
        }
        catch (Exception ignored)
        {
            return "";
        }
    }

    private static void runAction(Runnable action)
    {
        if (action != null)
        {
            action.run();
        }
    }
}
