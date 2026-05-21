/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2026 BVMDebu <bvmdebu@bvmdebu.cc>
 */

package com.bvmdebu.nodexa;

import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class NodexaFirebaseMessagingService extends FirebaseMessagingService
{
    private static final String TAG = "Ndx.FcmService";

    @Override
    public void onNewToken(String token)
    {
        super.onNewToken(token);
        Log.i(TAG, "FCM token refreshed");
        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        if (settings.getBoolean("use_push_service", false))
        {
            PushNotificationManager.storeFcmToken(getApplicationContext(), token);
        }
        else
        {
            PushNotificationManager.clearStoredToken(getApplicationContext());
        }
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage)
    {
        super.onMessageReceived(remoteMessage);
        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        if (settings.getBoolean("use_push_service", false))
        {
            Log.i(TAG, "FCM wake message received");
            PushNotificationManager.handleIncomingPush(getApplicationContext());
        }
    }
}
