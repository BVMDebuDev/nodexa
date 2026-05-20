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

import android.app.ListActivity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.yariksoffice.lingver.Lingver;

import java.util.Locale;

import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.drawable.DrawableCompat;

public class SelectLanguageActivity extends NodexaListActivity
{
    private static final String TAG = "Ndx.SelectLngActy";

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        MainApplication.applyThemeToActivity(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_language);

        Log.i(TAG, "onCreate:001");

        try
        {
            setupToolbar();

            final LanguageOption[] languages = new LanguageOption[]{
                    new LanguageOption("_default_", "System Default"),
                    new LanguageOption("ar", "Arabic"),
                    new LanguageOption("bg", "Bulgarian"),
                    new LanguageOption("zh-CN", "Chinese Simplified"),
                    new LanguageOption("en", "English"),
                    new LanguageOption("fa", "Persian"),
                    new LanguageOption("fr", "French - Francais"),
                    new LanguageOption("de", "German - Deutsch"),
                    new LanguageOption("el", "Greek"),
                    new LanguageOption("hi", "Hindi"),
                    new LanguageOption("hu", "Hungarian"),
                    new LanguageOption("it", "Italian"),
                    new LanguageOption("kn", "Kannada"),
                    new LanguageOption("lt", "Lithuanian"),
                    new LanguageOption("pl", "Polish"),
                    new LanguageOption("pt", "Portuguese"),
                    new LanguageOption("pt-BR", "Portuguese Brazil"),
                    new LanguageOption("ru", "Russian"),
                    new LanguageOption("es", "Spanish - Espanol"),
                    new LanguageOption("sv", "Swedish"),
                    new LanguageOption("ta", "Tamil"),
                    new LanguageOption("tr", "Turkish"),
            };

            this.setListAdapter(
                    new ArrayAdapter<LanguageOption>(this, R.layout.language_list_item_glass, android.R.id.text1,
                                                     languages));
            ListView lv = getListView();
            getWindow().setBackgroundDrawableResource(R.drawable.main_window_background);
            getWindow().getDecorView().setBackgroundResource(R.drawable.main_window_background);
            lv.setBackgroundResource(R.drawable.main_window_background);
            lv.setCacheColorHint(Color.TRANSPARENT);
            lv.setDivider(new ColorDrawable(Color.TRANSPARENT));
            lv.setSelector(R.drawable.bg_glass_menu_item_pressed);
            lv.setClipToPadding(false);
            int padding = (int) (getResources().getDisplayMetrics().density * 8);
            lv.setPadding(padding, padding, padding, padding);

            Log.i(TAG, "onCreate:008");

            lv.setOnItemClickListener(new AdapterView.OnItemClickListener()
            {
                public void onItemClick(AdapterView<?> parent, View view, int position, long id)
                {
                    LanguageOption selected = (LanguageOption) parent.getItemAtPosition(position);
                    Log.i(TAG, "onItemClick:" + selected.code);

                    Intent data = new Intent();
                    String return_lang = selected.code;

                    try
                    {
                        applyLanguage(selected);
                        data.setData(Uri.parse(return_lang));
                        setResult(RESULT_OK, data);
                        restartApp();
                    }
                    catch (Exception e3)
                    {
                        e3.printStackTrace();
                    }

                    finish();
                }
            });

            Log.i(TAG, "onCreate:009");

        }
        catch (Exception e)
        {
            e.printStackTrace();
            this.finish();
        }

        Log.i(TAG, "onCreate:010");
    }

    private void setupToolbar()
    {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar == null)
        {
            return;
        }

        toolbar.setTitle(R.string.pref_title_language);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        if (toolbar.getNavigationIcon() != null)
        {
            DrawableCompat.setTint(toolbar.getNavigationIcon(), getResources().getColor(R.color.onSurface));
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                finish();
            }
        });
    }

    private void applyLanguage(LanguageOption selected)
    {
        if ("_default_".equals(selected.code))
        {
            Lingver.getInstance().setFollowSystemLocale(this);
        }
        else
        {
            Lingver.getInstance().setLocale(this, Locale.forLanguageTag(selected.code));
        }

        Toast.makeText(this, selected.name, Toast.LENGTH_SHORT).show();
    }

    private void restartApp()
    {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private static class LanguageOption
    {
        final String code;
        final String name;

        LanguageOption(String code, String name)
        {
            this.code = code;
            this.name = name;
        }

        @Override
        public String toString()
        {
            if ("_default_".equals(code))
            {
                return name;
            }
            return name + "\n" + code;
        }
    }
}
