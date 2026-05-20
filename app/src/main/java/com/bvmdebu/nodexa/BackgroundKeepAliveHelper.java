/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2026 BVMDebu <bvmdebu@bvmdebu.cc>
 */

package com.bvmdebu.nodexa;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

public final class BackgroundKeepAliveHelper
{
    public static final String PREF_KEY_BACKGROUND_KEEP_ALIVE = "background_keep_alive";
    public static final String CHANNEL_ID_BACKGROUND_KEEP_ALIVE = "nodexa_background_keep_alive";
    private static final String TAG = "Ndx.KeepAlive";

    private BackgroundKeepAliveHelper()
    {
    }

    public static boolean isRequested(Context context)
    {
        return context != null && PreferenceManager.getDefaultSharedPreferences(context).
                getBoolean(PREF_KEY_BACKGROUND_KEEP_ALIVE, false);
    }

    public static boolean canKeepAlive(Context context)
    {
        return context != null && PowerSaverHelper.canRunWithoutBatteryOptimization(context);
    }

    public static boolean isActive(Context context)
    {
        return isRequested(context) && canKeepAlive(context);
    }

    public static void setRequested(Context context, boolean enabled)
    {
        if (context == null)
        {
            return;
        }

        PreferenceManager.getDefaultSharedPreferences(context).edit().
                putBoolean(PREF_KEY_BACKGROUND_KEEP_ALIVE, enabled).
                apply();
        MainActivity.PREF__background_keep_alive = enabled && canKeepAlive(context);
    }

    public static void sync(Context context)
    {
        if (context == null)
        {
            return;
        }

        final boolean active = isActive(context);
        MainActivity.PREF__background_keep_alive = active;
        if (active)
        {
            start(context);
            try
            {
                NodexaToxService.wakeup_tox_thread();
            }
            catch (Exception e)
            {
                Log.i(TAG, "sync:wakeup:EE:" + e.getMessage());
            }
        }
        else
        {
            stop(context);
        }
    }

    public static void start(Context context)
    {
        if (context == null)
        {
            return;
        }

        ensureNotificationChannel(context);
        try
        {
            Intent intent = new Intent(context, WatchdogService.class);
            ContextCompat.startForegroundService(context.getApplicationContext(), intent);
        }
        catch (Exception e)
        {
            Log.i(TAG, "start:EE:" + e.getMessage());
        }
    }

    public static void stop(Context context)
    {
        if (context == null)
        {
            return;
        }

        try
        {
            context.getApplicationContext().stopService(new Intent(context, WatchdogService.class));
        }
        catch (Exception e)
        {
            Log.i(TAG, "stop:EE:" + e.getMessage());
        }
    }

    public static void ensureNotificationChannel(Context context)
    {
        if ((context == null) || (Build.VERSION.SDK_INT < Build.VERSION_CODES.O))
        {
            return;
        }

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null)
        {
            return;
        }

        NotificationChannel channel = new NotificationChannel(CHANNEL_ID_BACKGROUND_KEEP_ALIVE,
                                                              context.getString(R.string.keep_alive_channel_name),
                                                              NotificationManager.IMPORTANCE_LOW);
        channel.setDescription(context.getString(R.string.keep_alive_channel_description));
        channel.setSound(null, null);
        channel.enableVibration(false);
        manager.createNotificationChannel(channel);
    }
}
