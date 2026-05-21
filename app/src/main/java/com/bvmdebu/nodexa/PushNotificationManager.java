/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2026 BVMDebu <bvmdebu@bvmdebu.cc>
 */

package com.bvmdebu.nodexa;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.PowerManager;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessaging;

import static com.bvmdebu.nodexa.HelperFriend.send_pushurl_to_all_friends;
import static com.bvmdebu.nodexa.HelperGeneric.append_logger_msg;
import static com.bvmdebu.nodexa.HelperGeneric.del_g_opts;
import static com.bvmdebu.nodexa.HelperGeneric.set_g_opts;
import static com.bvmdebu.nodexa.HelperGeneric.trigger_proper_wakeup_outside_tox_service_thread;
import static com.bvmdebu.nodexa.HelperRelay.send_pushtoken_to_relay;
import static com.bvmdebu.nodexa.NodexaGlobals.NOTIFICATION_TOKEN_DB_KEY;
import static com.bvmdebu.nodexa.NodexaToxService.Nodexa_service_thread;

public class PushNotificationManager
{
    private static final String TAG = "Ndx.PushManager";
    private static final int INCOMING_PUSH_NOTIFICATION_ID = 886676;
    private static final String FCM_CHANNEL_ID = "nodexa_fcm_wakeup";
    private static PowerManager.WakeLock fcmWakeLock = null;

    private PushNotificationManager()
    {
    }

    static void syncFcmTokenWithPreference(Context context)
    {
        if (context == null)
        {
            return;
        }

        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
        if (settings.getBoolean("use_push_service", false))
        {
            requestFcmToken(context);
        }
        else
        {
            clearStoredToken(context);
            try
            {
                FirebaseMessaging.getInstance().deleteToken();
            }
            catch (Exception e)
            {
                Log.i(TAG, "delete FCM token unavailable: " + e.getMessage());
            }
        }
    }

    private static void requestFcmToken(Context context)
    {
        try
        {
            FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                if (!task.isSuccessful())
                {
                    Exception e = task.getException();
                    Log.i(TAG, "FCM token request failed: " + (e == null ? "unknown" : e.getMessage()));
                    return;
                }

                storeFcmToken(context.getApplicationContext(), task.getResult());
            });
        }
        catch (Exception e)
        {
            Log.i(TAG, "FCM is not configured yet: " + e.getMessage());
        }
    }

    static void storeFcmToken(Context context, String token)
    {
        if ((context == null) || (token == null) || (token.trim().length() == 0))
        {
            return;
        }

        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
        if (!settings.getBoolean("use_push_service", false))
        {
            clearStoredToken(context);
            return;
        }

        try
        {
            set_g_opts(NOTIFICATION_TOKEN_DB_KEY, token);
            NodexaGlobals.global_notification_token = token;
            MainActivity.PREF__use_push_service = true;
            send_pushurl_to_all_friends();
            send_pushtoken_to_relay();
        }
        catch (Exception e)
        {
            Log.i(TAG, "store FCM token failed: " + e.getMessage());
        }
    }

    static void clearStoredToken(Context context)
    {
        try
        {
            del_g_opts(NOTIFICATION_TOKEN_DB_KEY);
        }
        catch (Exception e)
        {
            Log.i(TAG, "clear FCM token failed: " + e.getMessage());
        }

        NodexaGlobals.global_notification_token = null;
        MainActivity.PREF__use_push_service = false;
    }

    static void handleIncomingPush(Context context)
    {
        if (context == null)
        {
            return;
        }

        acquireWakeLock(context.getApplicationContext());

        Thread t = new Thread(() -> {
            try
            {
                if (!isServiceRunning(NodexaToxService.class.getName(), context))
                {
                    showWakeNotification(context.getApplicationContext());
                    if (Build.VERSION.SDK_INT < 29)
                    {
                        Intent openNodexaIntent = new Intent(context, StartMainActivityWrapper.class);
                        openNodexaIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(openNodexaIntent);
                    }
                    Thread.sleep(20 * 1000);
                }

                if (Nodexa_service_thread != null)
                {
                    append_logger_msg(TAG + "::need_wakeup_now");
                    trigger_proper_wakeup_outside_tox_service_thread();
                }

                Thread.sleep(10 * 1000);
            }
            catch (Exception e)
            {
                Log.i(TAG, "incoming FCM wake failed: " + e.getMessage());
            }
            finally
            {
                releaseWakeLock();
            }
        });
        t.start();
    }

    private static void showWakeNotification(Context context)
    {
        try
        {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            Intent fullScreenIntent = new Intent(context, StartMainActivityWrapper.class);
            PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(context, 0, fullScreenIntent,
                                                                             PendingIntent.FLAG_UPDATE_CURRENT |
                                                                             PendingIntent.FLAG_IMMUTABLE);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            {
                NotificationChannel channel = new NotificationChannel(FCM_CHANNEL_ID, "Nodexa Push",
                                                                      NotificationManager.IMPORTANCE_HIGH);
                nm.createNotificationChannel(channel);
            }

            Notification notification = new NotificationCompat.Builder(context, FCM_CHANNEL_ID).
                    setSmallIcon(R.mipmap.ic_launcher).
                    setColor(context.getResources().getColor(R.color.colorPrimary)).
                    setContentTitle("Nodexa").
                    setContentText("Incoming message").
                    setPriority(NotificationCompat.PRIORITY_HIGH).
                    setCategory(NotificationCompat.CATEGORY_MESSAGE).
                    setAutoCancel(true).
                    setFullScreenIntent(fullScreenPendingIntent, true).
                    build();
            nm.notify(INCOMING_PUSH_NOTIFICATION_ID, notification);
        }
        catch (Exception e)
        {
            Log.i(TAG, "show push wake notification failed: " + e.getMessage());
        }
    }

    private static void acquireWakeLock(Context context)
    {
        try
        {
            if (fcmWakeLock == null)
            {
                PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
                fcmWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "nodexa:nodexa_fcm_wakeup_lock");
            }
            if (!fcmWakeLock.isHeld())
            {
                fcmWakeLock.acquire();
            }
        }
        catch (Exception e)
        {
            Log.i(TAG, "acquire FCM wake lock failed: " + e.getMessage());
        }
    }

    private static void releaseWakeLock()
    {
        try
        {
            if ((fcmWakeLock != null) && fcmWakeLock.isHeld())
            {
                fcmWakeLock.release();
            }
        }
        catch (Exception e)
        {
            Log.i(TAG, "release FCM wake lock failed: " + e.getMessage());
        }
        fcmWakeLock = null;
    }

    private static boolean isServiceRunning(String serviceClassName, Context context)
    {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE))
        {
            if (serviceClassName.equals(service.service.getClassName()))
            {
                return true;
            }
        }
        return false;
    }
}
