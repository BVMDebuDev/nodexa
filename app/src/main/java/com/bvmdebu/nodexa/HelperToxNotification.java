/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2020 BVMDebu <bvmdebu@bvmdebu.cc>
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

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.widget.RemoteViews;

import androidx.core.app.NotificationCompat;

import static android.content.Context.NOTIFICATION_SERVICE;
import static com.bvmdebu.nodexa.MainActivity.PREF__orbot_enabled;
import static com.bvmdebu.nodexa.MainActivity.context_s;
import static com.bvmdebu.nodexa.MainActivity.nmn3;
import static com.bvmdebu.nodexa.MainActivity.notification_view;
import static com.bvmdebu.nodexa.NodexaGlobals.CONNECTION_STATUS_MANUAL_LOGOUT;
import static com.bvmdebu.nodexa.NodexaGlobals.bootstrapping;
import static com.bvmdebu.nodexa.NodexaToxService.manually_logged_out;

public class HelperToxNotification
{
    private static final String TAG = "Ndx.Hlp.ToxNoti";
    static int ONGOING_NOTIFICATION_ID = 1030;

    private static void setConnectionBanner(int iconRes, int backgroundRes, String title)
    {
        if (notification_view == null)
        {
            return;
        }

        notification_view.setImageViewResource(R.id.image, iconRes);
        notification_view.setInt(R.id.layout, "setBackgroundResource", backgroundRes);
        notification_view.setTextColor(R.id.title, Color.WHITE);
        notification_view.setTextViewText(R.id.title, title);
        notification_view.setTextViewText(R.id.text, "");
    }

    static Notification tox_notification_setup(Context c, NotificationManager nmn2)
    {
        Log.i(TAG, "tox_notification_setup:start");
        Notification notification2 = null;

        Intent notificationIntent = new Intent(c, MainActivity.class);
        notificationIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(c, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        // -- notification ------------------
        // -- notification ------------------
        nmn2 = (NotificationManager) c.getSystemService(NOTIFICATION_SERVICE);

        notification_view = new RemoteViews(c.getPackageName(), R.layout.custom_notification);
        Log.i(TAG, "contentView=" + notification_view);
        setConnectionBanner(R.drawable.circle_red, R.drawable.bg_connection_banner_disconnected, "Disconnected");

        NotificationCompat.Builder b = null;
        Notification.Builder b_new = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
        {
            b_new = new Notification.Builder(c, MainActivity.channelId_toxservice);
            b = null;
        }
        else
        {
            b_new = null;
            b = new NotificationCompat.Builder(c);
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
        {
            b_new.setContent(notification_view);
            b_new.setOnlyAlertOnce(false);
            try
            {
                b_new.setSound(null, null);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            b_new.setContentIntent(pendingIntent);
            b_new.setSmallIcon(R.drawable.circle_red_notification);
            if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
            {
                b_new.setColor(Color.parseColor("#ff0000"));
            }
            notification2 = b_new.build();
        }
        else
        {
            b.setContent(notification_view);
            b.setOnlyAlertOnce(false);
            b.setContentIntent(pendingIntent);
            b.setSmallIcon(R.drawable.circle_red_notification);
            if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
            {
                b.setColor(Color.parseColor("#ff0000"));
            }
            notification2 = b.build();
        }
        // -- notification ------------------
        // -- notification ------------------

        Log.i(TAG, "tox_notification_setup:end");
        return notification2;
    }

    static void tox_notification_cancel(Context c)
    {
        Log.i(TAG, "tox_notification_cancel:start");

        try
        {
            // remove the notification
            NotificationManager nmn2 = (NotificationManager) c.getSystemService(NOTIFICATION_SERVICE);
            nmn2.cancel(ONGOING_NOTIFICATION_ID);
            Log.i(TAG, "tox_notification_cancel:OK");
        }
        catch (Exception e3)
        {
            e3.printStackTrace();
        }

        Log.i(TAG, "tox_notification_cancel:end");
    }

    static void tox_notification_change(Context c, NotificationManager nmn2, int a_TOXCONNECTION, String message)
    {
        Log.i(TAG, "tox_notification_change:start");

        Notification notification2 = null;
        NotificationCompat.Builder b = null;
        Notification.Builder b_new = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        {
            Log.i(NodexaToxService.TAG,
                  "change_notification_fg:SDK:" + Build.VERSION.SDK_INT + " -> O:" + Build.VERSION_CODES.O);
            b_new = new Notification.Builder(c, MainActivity.channelId_toxservice);
            b = null;
        }
        else
        {
            b_new = null;
            b = new NotificationCompat.Builder(c);
        }
        Intent notificationIntent = new Intent(c, MainActivity.class);
        notificationIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        {
            b_new.setOnlyAlertOnce(false);
            try
            {
                b_new.setSound(null, null);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
        else
        {
            b.setOnlyAlertOnce(false);
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(c, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        if ((manually_logged_out) || (a_TOXCONNECTION == CONNECTION_STATUS_MANUAL_LOGOUT))
        {
            // HINT: manually logged out
            setConnectionBanner(R.drawable.circle_red, R.drawable.bg_connection_banner_disconnected, "Logged out");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            {
                b_new.setSmallIcon(R.drawable.circle_manuallyoffline_notification);
            }
            else
            {
                b.setSmallIcon(R.drawable.circle_manuallyoffline_notification);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
            {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                {
                    b_new.setColor(Color.parseColor("#ff0000"));
                }
                else
                {
                    b.setColor(Color.parseColor("#ff0000"));
                }
            }
        }
        else
        {
            if (bootstrapping)
            {
                Log.i(NodexaToxService.TAG, "change_notification_fg:bootstrapping=true");
                setConnectionBanner(R.drawable.circle_orange, R.drawable.bg_connection_banner_connecting,
                                    "Connecting....");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                {
                    b_new.setSmallIcon(R.drawable.circle_orange_notification);
                }
                else
                {
                    b.setSmallIcon(R.drawable.circle_orange_notification);
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
                {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    {
                        b_new.setColor(Color.parseColor("#ffce00"));
                    }
                    else
                    {
                        b.setColor(Color.parseColor("#ffce00"));
                    }
                }
            }
            else
            {
                Log.i(NodexaToxService.TAG, "change_notification_fg:bootstrapping=FALSE");
                if (a_TOXCONNECTION == 0)
                {
                    setConnectionBanner(R.drawable.circle_red, R.drawable.bg_connection_banner_disconnected,
                                        "Disconnected");
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    {
                        b_new.setSmallIcon(R.drawable.circle_red_notification);
                    }
                    else
                    {
                        b.setSmallIcon(R.drawable.circle_red_notification);
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
                    {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                        {
                            b_new.setColor(Color.parseColor("#ff0000"));
                        }
                        else
                        {
                            b.setColor(Color.parseColor("#ff0000"));
                        }
                    }
                }
                else
                {
                    if (PREF__orbot_enabled)
                    {
                        setConnectionBanner(R.drawable.circle_torproxy, R.drawable.bg_connection_banner_connected,
                                            "Connected");
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                        {
                            b_new.setSmallIcon(R.drawable.circle_torproxy_notification);
                        }
                        else
                        {
                            b.setSmallIcon(R.drawable.circle_torproxy_notification);
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
                        {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                            {
                                b_new.setColor(Color.parseColor("#7c16ae"));
                            }
                            else
                            {
                                b.setColor(Color.parseColor("#7c16ae"));
                            }
                        }
                    }
                    else
                    {
                        if (a_TOXCONNECTION == 1)
                        {
                            setConnectionBanner(R.drawable.circle_green, R.drawable.bg_connection_banner_connected,
                                                "Connected");
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                            {
                                b_new.setSmallIcon(R.drawable.circle_green_notification);
                            }
                            else
                            {
                                b.setSmallIcon(R.drawable.circle_green_notification);
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
                            {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                                {
                                    b_new.setColor(Color.parseColor("#04b431"));
                                }
                                else
                                {
                                    b.setColor(Color.parseColor("#04b431"));
                                }
                            }
                            // get_network_connections();
                        }
                        else // if (a_TOXCONNECTION__f == 2)
                        {
                            setConnectionBanner(R.drawable.circle_green, R.drawable.bg_connection_banner_connected,
                                                "Connected");
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                            {
                                b_new.setSmallIcon(R.drawable.circle_green_notification);
                            }
                            else
                            {
                                b.setSmallIcon(R.drawable.circle_green_notification);
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
                            {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                                {
                                    b_new.setColor(Color.parseColor("#04b431"));
                                }
                                else
                                {
                                    b.setColor(Color.parseColor("#04b431"));
                                }
                            }
                            // get_network_connections();
                        }
                    }
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        {
            b_new.setContentIntent(pendingIntent);
            b_new.setContent(notification_view);
            notification2 = b_new.build();
        }
        else
        {
            b.setContentIntent(pendingIntent);
            b.setContent(notification_view);
            notification2 = b.build();
        }
        try
        {
            nmn2.notify(ONGOING_NOTIFICATION_ID, notification2);
        }
        catch(Exception ignored)
        {
        }
        Log.i(TAG, "tox_notification_change:end");
    }

    static void tox_notification_change_wrapper(int a_TOXCONNECTION, final String message)
    {
        Log.i(TAG, "tox_notification_change_wrapper:start");
        final int a_TOXCONNECTION_f = a_TOXCONNECTION;
        final Context static_context = context_s;

        try
        {
            Thread t = new Thread()
            {
                @Override
                public void run()
                {
                    long counter = 0;

                    while (MainActivity.tox_service_fg == null)
                    {
                        counter++;

                        if (counter > 10)
                        {
                            break;
                        }

                        // Log.i(TAG, "change_notification:sleep");

                        try
                        {
                            Thread.sleep(100);
                        }
                        catch (Exception e)
                        {
                            // e.printStackTrace();
                        }
                    }

                    try
                    {
                        tox_notification_change(static_context, nmn3, a_TOXCONNECTION_f, message);
                        Log.i(TAG, "tox_notification_change_wrapper:DONE");
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                }
            };
            t.start();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Log.i(TAG, "tox_notification_change_wrapper:EE01:" + e.getMessage());
        }

        Log.i(TAG, "tox_notification_change_wrapper:end");
    }
}
