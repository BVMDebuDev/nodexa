/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2017 BVMDebu <bvmdebu@bvmdebu.cc>
 */

package com.bvmdebu.nodexa;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.preference.PreferenceManager;

import com.yariksoffice.lingver.Lingver;

import java.util.Locale;

final class NodexaContext
{
    private static final float FONT_SCALE_SMALL = 0.90f;
    private static final float FONT_SCALE_NORMAL = 1.00f;
    private static final float FONT_SCALE_LARGE = 1.16f;
    private static final int DEFAULT_FONT_SIZE = 1;

    private NodexaContext()
    {
    }

    static Context wrap(Context base)
    {
        if (base == null)
        {
            return null;
        }

        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.fontScale = getFontScale(base);

        Locale locale = getActiveLocale();
        if (locale != null)
        {
            Locale.setDefault(locale);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1)
            {
                configuration.setLocale(locale);
                configuration.setLayoutDirection(locale);
            }
            else
            {
                configuration.locale = locale;
            }
        }

        return base.createConfigurationContext(configuration);
    }

    static float getFontScale(Context context)
    {
        int value = DEFAULT_FONT_SIZE;

        try
        {
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
            value = Integer.parseInt(preferences.getString("global_font_size", "" + DEFAULT_FONT_SIZE));
        }
        catch (Exception e)
        {
            value = DEFAULT_FONT_SIZE;
        }

        if (value <= 0)
        {
            return FONT_SCALE_SMALL;
        }
        if (value >= 2)
        {
            return FONT_SCALE_LARGE;
        }
        return FONT_SCALE_NORMAL;
    }

    private static Locale getActiveLocale()
    {
        try
        {
            Lingver lingver = Lingver.getInstance();
            if (lingver != null)
            {
                return lingver.isFollowingSystemLocale() ? Locale.getDefault() : lingver.getLocale();
            }
        }
        catch (Exception ignored)
        {
        }
        return Locale.getDefault();
    }
}
