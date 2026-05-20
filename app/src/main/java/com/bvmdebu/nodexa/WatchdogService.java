/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2017 - 2024 BVMDebu <bvmdebu@bvmdebu.cc>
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

import android.app.ForegroundServiceStartNotAllowedException;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;

import static com.bvmdebu.nodexa.MainActivity.WATCHDOG_NOTIFICATION_ID;

public class WatchdogService extends Service
{
    static final String TAG = "Ndx.WatchdogService";

    @Nullable
    @Override
    public IBinder onBind(Intent intent)
    {
        Log.i(TAG, "onBind intent=" + intent);
        return null;
    }

    @Override
    public boolean onUnbind(Intent intent)
    {
        Log.i(TAG, "onUnbind" + intent);
        return super.onUnbind(intent);
    }

    @Override
    public void unbindService(ServiceConnection conn)
    {
        Log.i(TAG, "unbindService conn=" + conn);
        super.unbindService(conn);
    }

    @Override
    public void onDestroy()
    {
        Log.i(TAG, "onDestroy");
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId)
    {
        Log.i(TAG, "onStartCommand intent=" + intent + " flags=" + flags + " startId=" + startId);
        if (!BackgroundKeepAliveHelper.isActive(this))
        {
            try
            {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE);
            }
            catch (Exception ignored)
            {
            }
            stopSelf();
            return START_NOT_STICKY;
        }

        try {
            BackgroundKeepAliveHelper.ensureNotificationChannel(this);
            Intent notificationIntent = new Intent(this, StartMainActivityWrapper.class);
            notificationIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent,
                                                                    PendingIntent.FLAG_IMMUTABLE |
                                                                    PendingIntent.FLAG_UPDATE_CURRENT);
            Notification notification = new NotificationCompat.Builder(
                    this, BackgroundKeepAliveHelper.CHANNEL_ID_BACKGROUND_KEEP_ALIVE).
                    setSmallIcon(R.mipmap.ic_launcher).
                    setContentTitle(getString(R.string.keep_alive_notification_title)).
                    setContentText(getString(R.string.keep_alive_notification_text)).
                    setContentIntent(pendingIntent).
                    setOngoing(true).
                    setLocalOnly(true).
                    setVisibility(NotificationCompat.VISIBILITY_PUBLIC).
                    setPriority(NotificationCompat.PRIORITY_LOW).
                    build();
            int type = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            {
                type = ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE;
            }
            ServiceCompat.startForeground(this,
                                          WATCHDOG_NOTIFICATION_ID,
                                          notification,
                                          type);

        }
        catch (Exception e)
        {
            if ((Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) && (e instanceof ForegroundServiceStartNotAllowedException))
            {
                // App not in a valid state to start foreground service
                // (e.g started from bg)
                Log.i(TAG, "onStartCommand: App not in a valid state to start foreground service");
            }
            else
            {
                Log.i(TAG, "onStartCommand: Some Error occured");
            }
        }

        return START_STICKY;
    }

    @Override
    public void onCreate()
    {
        Log.i(TAG, "onCreate");
        super.onCreate();
    }
}
