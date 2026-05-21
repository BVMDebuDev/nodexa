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

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceManager;
import android.preference.RingtonePreference;
import android.preference.SwitchPreference;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import static com.bvmdebu.nodexa.HelperGeneric.IPisValid;
import static com.bvmdebu.nodexa.HelperGeneric.isIPPortValid;
import static com.bvmdebu.nodexa.HelperGeneric.is_valid_tox_public_key;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF_KEY_CUSTOM_BOOTSTRAP_TCP_IP;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF_KEY_CUSTOM_BOOTSTRAP_TCP_KEYHEX;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF_KEY_CUSTOM_BOOTSTRAP_TCP_PORT;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF_KEY_CUSTOM_BOOTSTRAP_UDP_IP;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF_KEY_CUSTOM_BOOTSTRAP_UDP_KEYHEX;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF_KEY_CUSTOM_BOOTSTRAP_UDP_PORT;
public class SettingsActivity extends AppCompatPreferenceActivity
{
    private static final String TAG = "Ndx.SettingsActivity";
    private static final int REQUEST_CHAT_BACKGROUND_IMAGE = 8104;
    private static final int REQUEST_ENABLE_BIOMETRIC = 8105;
    private final List<Header> glassHeaders = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState)
    {
        super.onPostCreate(savedInstanceState);

        try
        {
            View list = findViewById(android.R.id.list);
            if (list != null)
            {
                ListView preferenceList = (list instanceof ListView) ? (ListView) list : null;
                applyGlassPreferenceList(list, preferenceList);
                applyGlassHeaderAdapter(preferenceList);

                View current = list;
                while (current.getParent() != null && current.getParent() instanceof View)
                {
                    current = (View) current.getParent();
                    if (current instanceof LinearLayout)
                    {
                        LinearLayout root = (LinearLayout) current;
                        root.setBackgroundResource(R.drawable.main_window_background);
                        Toolbar bar = (Toolbar) LayoutInflater.from(this).inflate(R.layout.settings_toolbar, root, false);
                        root.addView(bar, 0); // insert at top
                        bar.setNavigationOnClickListener(new View.OnClickListener()
                        {
                            @Override
                            public void onClick(View v)
                            {
                                finish();
                            }
                        });
                        break;
                    }
                }
            }
        }
        catch (Exception e)
        {
            Log.e(TAG, "Failed to inject settings toolbar", e);
        }
    }

    private static void applyGlassPreferenceList(View root, ListView list)
    {
        if (root != null)
        {
            root.setBackgroundResource(R.drawable.main_window_background);
        }

        if (list == null)
        {
            return;
        }

        list.setBackgroundResource(R.drawable.main_window_background);
        list.setCacheColorHint(Color.TRANSPARENT);
        list.setDivider(new ColorDrawable(Color.TRANSPARENT));
        list.setSelector(R.drawable.bg_glass_menu_item_pressed);
        list.setClipToPadding(false);
        int padding = (int) (list.getResources().getDisplayMetrics().density * 8);
        list.setPadding(padding, padding, padding, padding);

        View current = list;
        int depth = 0;
        while ((current.getParent() instanceof View) && (depth < 12))
        {
            current = (View) current.getParent();
            current.setBackgroundColor(Color.TRANSPARENT);
            depth++;
        }
    }

    private static void applyGlassPreferenceWindow(Activity activity, View view)
    {
        try
        {
            if (activity != null)
            {
                Window window = activity.getWindow();
                if (window != null)
                {
                    window.setBackgroundDrawableResource(R.drawable.main_window_background);
                    View decor = window.getDecorView();
                    if (decor != null)
                    {
                        decor.setBackgroundResource(R.drawable.main_window_background);
                    }
                }
            }

            if (view != null)
            {
                view.setBackgroundResource(R.drawable.main_window_background);
                View root = view.getRootView();
                if (root != null)
                {
                    root.setBackgroundResource(R.drawable.main_window_background);
                }
            }
        }
        catch (Exception e)
        {
            Log.i(TAG, "applyGlassPreferenceWindow:EE:" + e.getMessage());
        }
    }

    private void applyGlassHeaderAdapter(ListView list)
    {
        if (list == null)
        {
            return;
        }

        try
        {
            if ((getIntent() != null) && (getIntent().hasExtra(EXTRA_SHOW_FRAGMENT)))
            {
                return;
            }

            List<Header> headers = glassHeaders;
            if ((headers != null) && (!headers.isEmpty()))
            {
                list.setAdapter(new GlassHeaderAdapter(this, headers));
            }
        }
        catch (Exception e)
        {
            Log.i(TAG, "applyGlassHeaderAdapter:EE:" + e.getMessage());
        }
    }

    private static class GlassHeaderAdapter extends BaseAdapter
    {
        private final Context context;
        private final LayoutInflater inflater;
        private final List<Header> headers;

        GlassHeaderAdapter(Context context, List<Header> headers)
        {
            this.context = context;
            this.inflater = LayoutInflater.from(context);
            this.headers = headers;
        }

        @Override
        public int getCount()
        {
            return headers == null ? 0 : headers.size();
        }

        @Override
        public Object getItem(int position)
        {
            return headers.get(position);
        }

        @Override
        public long getItemId(int position)
        {
            Header header = headers.get(position);
            return header == null ? position : header.id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent)
        {
            View view = convertView;
            if (view == null)
            {
                view = inflater.inflate(R.layout.preference_glass_item, parent, false);
            }

            Header header = headers.get(position);
            ImageView icon = (ImageView) view.findViewById(android.R.id.icon);
            TextView title = (TextView) view.findViewById(android.R.id.title);
            TextView summary = (TextView) view.findViewById(android.R.id.summary);

            if (icon != null)
            {
                if ((header != null) && (header.iconRes != 0))
                {
                    icon.setVisibility(View.VISIBLE);
                    icon.setImageResource(header.iconRes);
                }
                else
                {
                    icon.setVisibility(View.GONE);
                }
            }

            if (title != null)
            {
                title.setText(header == null ? "" : header.getTitle(context.getResources()));
            }

            if (summary != null)
            {
                CharSequence summaryText = header == null ? null : header.getSummary(context.getResources());
                if (TextUtils.isEmpty(summaryText))
                {
                    summary.setVisibility(View.GONE);
                }
                else
                {
                    summary.setVisibility(View.VISIBLE);
                    summary.setText(summaryText);
                }
            }

            return view;
        }
    }

    private static ListView findPreferenceList(View root)
    {
        if (root == null)
        {
            return null;
        }

        View list = root.findViewById(android.R.id.list);
        if (list instanceof ListView)
        {
            return (ListView) list;
        }
        return null;
    }

    private static void applyGlassPreferenceRows(Preference preference)
    {
        if (preference == null)
        {
            return;
        }

        if (preference instanceof PreferenceCategory)
        {
            preference.setLayoutResource(R.layout.preference_glass_category);
        }
        else if (!"android.preference.SeekBarPreference".equals(preference.getClass().getName()))
        {
            preference.setLayoutResource(R.layout.preference_glass_item);
        }

        if (preference instanceof SwitchPreference)
        {
            preference.setWidgetLayoutResource(R.layout.preference_glass_switch_widget);
        }

        if (preference instanceof PreferenceGroup)
        {
            PreferenceGroup group = (PreferenceGroup) preference;
            for (int i = 0; i < group.getPreferenceCount(); i++)
            {
                applyGlassPreferenceRows(group.getPreference(i));
            }
        }
    }

    private static void restartMainTask(Context context)
    {
        if (context == null)
        {
            return;
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    private static Preference.OnPreferenceChangeListener sBindPreferenceSummaryToValueListener = new Preference.OnPreferenceChangeListener()
    {
        @Override
        public boolean onPreferenceChange(Preference preference, Object value)
        {
            String stringValue = value == null ? "" : value.toString();

            if (preference instanceof ListPreference)
            {
                // For list preferences, look up the correct display value in
                // the preference's 'entries' list.
                ListPreference listPreference = (ListPreference) preference;
                int index = listPreference.findIndexOfValue(stringValue);

                // Set the summary to reflect the new value.
                preference.setSummary(index >= 0 ? listPreference.getEntries()[index] : null);

            }
            else if (preference instanceof RingtonePreference)
            {
                // For ringtone preferences, look up the correct display value
                // using RingtoneManager.
                if (TextUtils.isEmpty(stringValue))
                {
                    // Empty values correspond to 'silent' (no ringtone).
                    preference.setSummary(R.string.pref_ringtone_silent);

                }
                else
                {
                    Ringtone ringtone = RingtoneManager.getRingtone(preference.getContext(), Uri.parse(stringValue));

                    if (ringtone == null)
                    {
                        // Clear the summary if there was a lookup error.
                        preference.setSummary(null);
                    }
                    else
                    {
                        // Set the summary to reflect the new ringtone display
                        // name.
                        String name = ringtone.getTitle(preference.getContext());
                        preference.setSummary(name);
                    }
                }

            }
            else
            {
                // For all other preferences, set the summary to the value's
                // simple string representation.
                preference.setSummary(stringValue);
            }
            return true;
        }
    };

    /**
     * Helper method to determine if the device has an extra-large screen. For
     * example, 10" tablets are extra-large.
     */
    private static boolean isXLargeTablet(Context context)
    {
        return (context.getResources().getConfiguration().screenLayout & Configuration.SCREENLAYOUT_SIZE_MASK) >=
               Configuration.SCREENLAYOUT_SIZE_XLARGE;
    }

    private static void bindPreferenceSummaryToValue(Preference preference)
    {
        if (preference == null)
        {
            return;
        }

        // Set the listener to watch for value changes.
        preference.setOnPreferenceChangeListener(sBindPreferenceSummaryToValueListener);

        // Trigger the listener immediately with the preference's
        // current value.
        if (preference instanceof ListPreference)
        {
            sBindPreferenceSummaryToValueListener.onPreferenceChange(preference,
                                                                     ((ListPreference) preference).getValue());
        }
        else
        {
            sBindPreferenceSummaryToValueListener.onPreferenceChange(preference,
                                                                     PreferenceManager.getDefaultSharedPreferences(
                                                                             preference.getContext()).getString(
                                                                             preference.getKey(), ""));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean onIsMultiPane()
    {
        return isXLargeTablet(this);
    }

    @Override
    public void finish()
    {
        super.finish();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    public void onBuildHeaders(List<Header> target)
    {
        loadHeadersFromResource(R.xml.pref_headers, target);
        glassHeaders.clear();
        glassHeaders.addAll(target);
    }

    protected boolean isValidFragment(String fragmentName)
    {
        return PreferenceFragment.class.getName().equals(fragmentName) ||
               GeneralPreferenceFragment.class.getName().equals(fragmentName) ||
               BatteryPreferenceFragment.class.getName().equals(fragmentName) ||
               PrivacySecurityPreferenceFragment.class.getName().equals(fragmentName) ||
               NetworkPreferenceFragment.class.getName().equals(fragmentName) ||
               NotificationPreferenceFragment.class.getName().equals(fragmentName);
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    public static class GeneralPreferenceFragment extends PreferenceFragment
    {
        @Override
        public void onActivityCreated(Bundle savedInstanceState)
        {
            super.onActivityCreated(savedInstanceState);
            View view = getView();
            applyGlassPreferenceWindow(getActivity(), view);
            applyGlassPreferenceList(view, findPreferenceList(view));
        }

        @Override
        public void onCreate(Bundle savedInstanceState)
        {
            super.onCreate(savedInstanceState);
            addPreferencesFromResource(R.xml.pref_general);
            applyGlassPreferenceRows(getPreferenceScreen());
            final Preference pref_global_font_size = findPreference("global_font_size");
            bindPreferenceSummaryToValue(pref_global_font_size);
            if (pref_global_font_size != null)
            {
                pref_global_font_size.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object newValue)
                    {
                        String value = newValue == null ? "" + MainActivity.PREF_GLOBAL_FONT_SIZE_DEFAULT :
                                       newValue.toString();
                        sBindPreferenceSummaryToValueListener.onPreferenceChange(preference, value);
                        PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                                putString("global_font_size", value).apply();
                        try
                        {
                            MainActivity.PREF__global_font_size = Integer.parseInt(value);
                        }
                        catch (Exception e)
                        {
                            MainActivity.PREF__global_font_size = MainActivity.PREF_GLOBAL_FONT_SIZE_DEFAULT;
                        }
                        restartMainTask(preference.getContext());
                        return false;
                    }
                });
            }
            Preference pref_set_app_language = findPreference("set_app_language");
            if (pref_set_app_language != null)
            {
                pref_set_app_language.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener()
                {
                    @Override
                    public boolean onPreferenceClick(Preference preference)
                    {
                        try
                        {
                            Intent intent = new Intent(preference.getContext(), SelectLanguageActivity.class);
                            startActivity(intent);
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                        }
                        return true;
                    }
                });
            }

            final Preference pref_chat_background = (Preference) findPreference("chat_background");
            updateChatBackgroundSummary(pref_chat_background);
            pref_chat_background.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener()
            {
                @Override
                public boolean onPreferenceClick(Preference preference)
                {
                    showChatBackgroundDialog(preference);
                    return true;
                }
            });

        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data)
        {
            super.onActivityResult(requestCode, resultCode, data);

            if (requestCode != REQUEST_CHAT_BACKGROUND_IMAGE)
            {
                return;
            }

            Preference pref_chat_background = (Preference) findPreference("chat_background");

            if ((resultCode == Activity.RESULT_OK) && (data != null) && (data.getData() != null))
            {
                boolean saved = ChatBackgroundHelper.saveCustomBackground(getActivity(), data.getData());
                Toast.makeText(getActivity(),
                               saved ? R.string.chat_background_saved : R.string.chat_background_error,
                               Toast.LENGTH_SHORT).show();
                updateChatBackgroundSummary(pref_chat_background);
            }
        }

        private void showChatBackgroundDialog(final Preference preference)
        {
            String[] options = {getString(R.string.chat_background_choose_image),
                                getString(R.string.chat_background_remove_image)};

            AlertDialog.Builder builder = new AlertDialog.Builder(preference.getContext());
            builder.setTitle(R.string.pref_title_chat_background);
            builder.setItems(options, new DialogInterface.OnClickListener()
            {
                @Override
                public void onClick(DialogInterface dialog, int which)
                {
                    if (which == 0)
                    {
                        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("image/*");

                        try
                        {
                            startActivityForResult(intent, REQUEST_CHAT_BACKGROUND_IMAGE);
                        }
                        catch (Exception e)
                        {
                            Toast.makeText(getActivity(), R.string.chat_background_error, Toast.LENGTH_SHORT).show();
                        }
                    }
                    else
                    {
                        ChatBackgroundHelper.clearCustomBackground(preference.getContext());
                        updateChatBackgroundSummary(preference);
                        Toast.makeText(preference.getContext(), R.string.chat_background_removed,
                                       Toast.LENGTH_SHORT).show();
                    }
                }
            });
            builder.show();
        }

        private void updateChatBackgroundSummary(Preference preference)
        {
            if (preference == null)
            {
                return;
            }

            if (ChatBackgroundHelper.hasCustomBackground(preference.getContext()))
            {
                preference.setSummary(R.string.pref_description_chat_background_custom);
            }
            else
            {
                preference.setSummary(R.string.pref_description_chat_background_default);
            }
        }

        @Override
        public void onResume()
        {
            super.onResume();
        }

        protected void openBatteryOptimizationSettings(Context context)
        {
            Intent intent = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            {
                intent = PowerSaverHelper.prepareIntentForWhiteListingOfBatteryOptimization(
                        context, context.getPackageName(), true);
                if (intent == null)
                {
                    intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                }
            }

            if (intent == null)
            {
                intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(
                        Uri.parse("package:" + context.getPackageName()));
            }

            try
            {
                startActivity(intent);
                Toast.makeText(context, R.string.battery_optimization_settings_opened, Toast.LENGTH_LONG).show();
            }
            catch (Exception e)
            {
                try
                {
                    Intent fallback = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(
                            Uri.parse("package:" + context.getPackageName()));
                    startActivity(fallback);
                    Toast.makeText(context, R.string.battery_optimization_settings_opened,
                                   Toast.LENGTH_LONG).show();
                }
                catch (Exception e2)
                {
                    Toast.makeText(context, R.string.battery_optimization_settings_missing,
                                   Toast.LENGTH_SHORT).show();
                }
            }
        }

        protected void updateBatteryOptimizationPreference(SwitchPreference preference)
        {
            if (preference == null)
            {
                return;
            }

            PowerSaverHelper.WhiteListedInBatteryOptimizations state =
                    PowerSaverHelper.getIfAppIsWhiteListedFromBatteryOptimizations(preference.getContext(),
                                                                                   preference.getContext().getPackageName());

            switch (state)
            {
                case WHITE_LISTED:
                    preference.setChecked(true);
                    preference.setEnabled(true);
                    preference.setSummary(R.string.pref_description_battery_optimization_enabled);
                    break;
                case NOT_WHITE_LISTED:
                    preference.setChecked(false);
                    preference.setEnabled(true);
                    preference.setSummary(R.string.pref_description_battery_optimization_disabled);
                    break;
                case IRRELEVANT_OLD_ANDROID_API:
                case UNKNOWN_TOO_OLD_ANDROID_API_FOR_CHECKING:
                    preference.setChecked(true);
                    preference.setEnabled(false);
                    preference.setSummary(R.string.pref_description_battery_optimization_old_android);
                    break;
                case ERROR_GETTING_STATE:
                default:
                    preference.setChecked(false);
                    preference.setEnabled(true);
                    preference.setSummary(R.string.pref_description_battery_optimization_unknown);
                    break;
            }
        }

        protected void updateBiometricUnlockPreference(SwitchPreference preference)
        {
            if (preference == null)
            {
                return;
            }

            boolean enabled = PreferenceManager.getDefaultSharedPreferences(preference.getContext()).
                    getBoolean("biometric_required", false) && BiometricHelper.isBiometricSet(preference.getContext());

            if (!enabled)
            {
                PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                        putBoolean("biometric_required", false).
                        apply();
            }

            preference.setChecked(enabled);
            preference.setEnabled(BiometricHelper.isBiometricAvailable(preference.getContext()));
            preference.setSummary(BiometricHelper.isBiometricAvailable(preference.getContext()) ?
                                  R.string.pref_description_biometric_unlock :
                                  R.string.setup_biometric_unavailable);
        }

        protected void updateBackgroundKeepAlivePreference(SwitchPreference preference)
        {
            if (preference == null)
            {
                return;
            }

            final Context context = preference.getContext();
            final boolean canKeepAlive = BackgroundKeepAliveHelper.canKeepAlive(context);
            final boolean requested = BackgroundKeepAliveHelper.isRequested(context);
            preference.setEnabled(true);
            preference.setChecked(requested && canKeepAlive);

            if (!canKeepAlive)
            {
                preference.setSummary(R.string.pref_description_background_keep_alive_needs_battery);
            }
            else if (requested)
            {
                preference.setSummary(R.string.pref_description_background_keep_alive_enabled);
            }
            else
            {
                preference.setSummary(R.string.pref_description_background_keep_alive);
            }
        }
    }

    @NonNull
    private static SharedPreferences change_custombootstrapnode_summary_text(Preference pref_custom_bootstrap_nodes)
    {
        if (pref_custom_bootstrap_nodes == null)
        {
            throw new IllegalArgumentException("custom_bootstrap_nodes preference missing");
        }

        pref_custom_bootstrap_nodes.setSummary("using default bootstrap nodes.");

        final SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(
                pref_custom_bootstrap_nodes.getContext());
        final String bs_udp_ip = settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_UDP_IP, "");
        final String bs_udp_port = settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_UDP_PORT, "");
        final String bs_udp_keyhex = settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_UDP_KEYHEX, "");
        final String bs_tcp_ip = settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_TCP_IP, "");
        final String bs_tcp_port = settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_TCP_PORT, "");
        final String bs_tcp_keyhex = settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_TCP_KEYHEX, "");

        boolean udp_valid = false;
        boolean tcp_valid = false;

        if ((bs_udp_ip.length() > 0) && (bs_udp_port.length() > 0) && (IPisValid(bs_udp_ip)) &&
            (isIPPortValid(bs_udp_port)) && (is_valid_tox_public_key(bs_udp_keyhex)))
        {
            udp_valid = true;
        }

        if ((bs_tcp_ip.length() > 0) && (bs_tcp_port.length() > 0) && (IPisValid(bs_tcp_ip)) &&
            (isIPPortValid(bs_tcp_port)) && (is_valid_tox_public_key(bs_tcp_keyhex)))
        {
            tcp_valid = true;
        }

        if (udp_valid)
        {
            pref_custom_bootstrap_nodes.setSummary(
                    "using custom bootstrapnode:\nfor UDP: " + bs_udp_ip + ":" + bs_udp_port + "\nKEY: " +
                    bs_udp_keyhex);
        }

        if (tcp_valid)
        {
            if (!udp_valid)
            {
                pref_custom_bootstrap_nodes.setSummary(
                        "using custom bootstrapnode:\nfor TCP: " + bs_tcp_ip + ":" + bs_tcp_port + "\nKEY: " +
                        bs_tcp_keyhex);
            }
            else
            {
                pref_custom_bootstrap_nodes.setSummary(
                        "using custom bootstrapnode:\nfor TCP: " + bs_tcp_ip + ":" + bs_tcp_port + "\nKEY: " +
                        bs_tcp_keyhex);
            }
        }
        return settings;
    }

    private static void setupCustomBootstrapPreference(final Preference pref_custom_bootstrap_nodes)
    {
        if (pref_custom_bootstrap_nodes == null)
        {
            return;
        }

        final SharedPreferences settings = change_custombootstrapnode_summary_text(pref_custom_bootstrap_nodes);

        pref_custom_bootstrap_nodes.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener()
        {
            @Override
            public boolean onPreferenceClick(Preference preference)
            {
                LayoutInflater li = LayoutInflater.from(preference.getContext());
                View promptsView = li.inflate(R.layout.custom_bootstrap_prompt, null);

                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(preference.getContext());

                alertDialogBuilder.setView(promptsView);
                final EditText edit_bootstrap_udp_ip = (EditText) promptsView.findViewById(
                        R.id.edit_bootstrap_udp_ip);
                final EditText edit_bootstrap_udp_port = (EditText) promptsView.findViewById(
                        R.id.edit_bootstrap_udp_port);
                final EditText edit_bootstrap_udp_keyhex = (EditText) promptsView.findViewById(
                        R.id.edit_bootstrap_udp_keyhex);
                final EditText edit_bootstrap_tcp_ip = (EditText) promptsView.findViewById(
                        R.id.edit_bootstrap_tcp_ip);
                final EditText edit_bootstrap_tcp_port = (EditText) promptsView.findViewById(
                        R.id.edit_bootstrap_tcp_port);
                final EditText edit_bootstrap_tcp_keyhex = (EditText) promptsView.findViewById(
                        R.id.edit_bootstrap_tcp_keyhex);

                edit_bootstrap_udp_ip.setText(settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_UDP_IP, ""));
                edit_bootstrap_udp_port.setText(settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_UDP_PORT, ""));
                edit_bootstrap_udp_keyhex.setText(settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_UDP_KEYHEX, ""));
                edit_bootstrap_tcp_ip.setText(settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_TCP_IP, ""));
                edit_bootstrap_tcp_port.setText(settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_TCP_PORT, ""));
                edit_bootstrap_tcp_keyhex.setText(settings.getString(PREF_KEY_CUSTOM_BOOTSTRAP_TCP_KEYHEX, ""));

                alertDialogBuilder.setCancelable(false).setPositiveButton("OK",
                                                                          new DialogInterface.OnClickListener()
                                                                          {
                                                                              public void onClick(DialogInterface dialog, int id)
                                                                              {
                                                                                  try
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_UDP_IP,
                                                                                              edit_bootstrap_udp_ip.getText().toString()).apply();
                                                                                  }
                                                                                  catch (Exception e)
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_UDP_IP,
                                                                                              "").apply();
                                                                                  }

                                                                                  try
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_UDP_PORT,
                                                                                              edit_bootstrap_udp_port.getText().toString()).apply();
                                                                                  }
                                                                                  catch (Exception e)
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_UDP_PORT,
                                                                                              "").apply();
                                                                                  }

                                                                                  try
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_UDP_KEYHEX,
                                                                                              edit_bootstrap_udp_keyhex.getText().toString().toUpperCase()).apply();
                                                                                  }
                                                                                  catch (Exception e)
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_UDP_KEYHEX,
                                                                                              "").apply();
                                                                                  }

                                                                                  try
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_TCP_IP,
                                                                                              edit_bootstrap_tcp_ip.getText().toString()).apply();
                                                                                  }
                                                                                  catch (Exception e)
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_TCP_IP,
                                                                                              "").apply();
                                                                                  }

                                                                                  try
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_TCP_PORT,
                                                                                              edit_bootstrap_tcp_port.getText().toString()).apply();
                                                                                  }
                                                                                  catch (Exception e)
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_TCP_PORT,
                                                                                              "").apply();
                                                                                  }

                                                                                  try
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_TCP_KEYHEX,
                                                                                              edit_bootstrap_tcp_keyhex.getText().toString().toUpperCase()).apply();
                                                                                  }
                                                                                  catch (Exception e)
                                                                                  {
                                                                                      settings.edit().putString(
                                                                                              PREF_KEY_CUSTOM_BOOTSTRAP_TCP_KEYHEX,
                                                                                              "").apply();
                                                                                  }

                                                                                  try
                                                                                  {
                                                                                      change_custombootstrapnode_summary_text(
                                                                                              pref_custom_bootstrap_nodes);
                                                                                  }
                                                                                  catch (Exception ignored)
                                                                                  {
                                                                                  }
                                                                              }
                                                                          }).setNegativeButton("Cancel",
                                                                                               new DialogInterface.OnClickListener()
                                                                                               {
                                                                                                   public void onClick(DialogInterface dialog, int id)
                                                                                                   {
                                                                                                       dialog.cancel();
                                                                                                   }
                                                                                               });

                AlertDialog alertDialog = alertDialogBuilder.create();
                alertDialog.show();
                return true;
            }
        });
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    public static class PrivacySecurityPreferenceFragment extends PreferenceFragment
    {
        @Override
        public void onActivityCreated(Bundle savedInstanceState)
        {
            super.onActivityCreated(savedInstanceState);
            View view = getView();
            applyGlassPreferenceWindow(getActivity(), view);
            applyGlassPreferenceList(view, findPreferenceList(view));
        }

        @Override
        public void onCreate(Bundle savedInstanceState)
        {
            super.onCreate(savedInstanceState);
            addPreferencesFromResource(R.xml.pref_privacy_security);
            applyGlassPreferenceRows(getPreferenceScreen());

            Preference pref_use_push_service = findPreference("use_push_service");
            if (pref_use_push_service != null)
            {
                pref_use_push_service.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object newValue)
                    {
                        try
                        {
                            PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                                    putBoolean("use_push_service", Boolean.TRUE.equals(newValue)).apply();
                            PushNotificationManager.syncFcmTokenWithPreference(preference.getContext());
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                        }
                        return true;
                    }
                });
            }

            final SwitchPreference pref_biometric_unlock = (SwitchPreference) findPreference("biometric_required");
            updateBiometricUnlockPreference(pref_biometric_unlock);
            if (pref_biometric_unlock != null)
            {
                pref_biometric_unlock.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(final Preference preference, Object newValue)
                    {
                        final boolean enableBiometric = Boolean.TRUE.equals(newValue);
                        if (enableBiometric && !BiometricHelper.isBiometricAvailable(preference.getContext()))
                        {
                            Toast.makeText(preference.getContext(), R.string.setup_biometric_unavailable,
                                           Toast.LENGTH_SHORT).show();
                            updateBiometricUnlockPreference(pref_biometric_unlock);
                            return false;
                        }

                        ProtectedActionHelper.authenticateWithPassword(preference.getContext(), new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                if (enableBiometric)
                                {
                                    Intent intent = new Intent(preference.getContext(),
                                                               BiometricSettingsActivity.class);
                                    startActivityForResult(intent, REQUEST_ENABLE_BIOMETRIC);
                                }
                                else
                                {
                                    PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                                            putBoolean("biometric_required", false).
                                            apply();
                                    BiometricHelper.clearBiometric(preference.getContext());
                                    Toast.makeText(preference.getContext(), R.string.biometric_settings_disabled,
                                                   Toast.LENGTH_SHORT).show();
                                    updateBiometricUnlockPreference(pref_biometric_unlock);
                                }
                            }
                        });
                        return false;
                    }
                });
            }
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data)
        {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode == REQUEST_ENABLE_BIOMETRIC)
            {
                updateBiometricUnlockPreference((SwitchPreference) findPreference("biometric_required"));
            }
        }

        @Override
        public void onResume()
        {
            super.onResume();
            updateBiometricUnlockPreference((SwitchPreference) findPreference("biometric_required"));
        }

        private void updateBiometricUnlockPreference(SwitchPreference preference)
        {
            if (preference == null)
            {
                return;
            }

            boolean enabled = PreferenceManager.getDefaultSharedPreferences(preference.getContext()).
                    getBoolean("biometric_required", false) && BiometricHelper.isBiometricSet(preference.getContext());

            if (!enabled)
            {
                PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                        putBoolean("biometric_required", false).
                        apply();
            }

            preference.setChecked(enabled);
            preference.setEnabled(BiometricHelper.isBiometricAvailable(preference.getContext()));
            preference.setSummary(BiometricHelper.isBiometricAvailable(preference.getContext()) ?
                                  R.string.pref_description_biometric_unlock :
                                  R.string.setup_biometric_unavailable);
        }
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    public static class BatteryPreferenceFragment extends PreferenceFragment
    {
        @Override
        public void onActivityCreated(Bundle savedInstanceState)
        {
            super.onActivityCreated(savedInstanceState);
            View view = getView();
            applyGlassPreferenceWindow(getActivity(), view);
            applyGlassPreferenceList(view, findPreferenceList(view));
        }

        @Override
        public void onCreate(Bundle savedInstanceState)
        {
            super.onCreate(savedInstanceState);
            addPreferencesFromResource(R.xml.pref_battery);
            applyGlassPreferenceRows(getPreferenceScreen());

            bindPreferenceSummaryToValue(findPreference("X_battery_saving_timeout"));
            final SwitchPreference pref_battery_optimization = (SwitchPreference) findPreference(
                    "battery_optimization_settings");
            final SwitchPreference pref_background_keep_alive = (SwitchPreference) findPreference(
                    BackgroundKeepAliveHelper.PREF_KEY_BACKGROUND_KEEP_ALIVE);
            final SwitchPreference pref_battery_saving_mode = (SwitchPreference) findPreference(
                    "X_battery_saving_mode");
            enforceBatteryModeExclusion(getActivity(), pref_background_keep_alive, pref_battery_saving_mode);
            updateBatteryOptimizationPreference(pref_battery_optimization);
            updateBackgroundKeepAlivePreference(pref_background_keep_alive);

            if (pref_battery_optimization != null)
            {
                pref_battery_optimization.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object newValue)
                    {
                        openBatteryOptimizationSettings(preference.getContext());
                        updateBatteryOptimizationPreference(pref_battery_optimization);
                        updateBackgroundKeepAlivePreference(pref_background_keep_alive);
                        return false;
                    }
                });
            }

            if (pref_background_keep_alive != null)
            {
                pref_background_keep_alive.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object newValue)
                    {
                        final boolean enabled = Boolean.TRUE.equals(newValue);
                        if (enabled && !BackgroundKeepAliveHelper.canKeepAlive(preference.getContext()))
                        {
                            BackgroundKeepAliveHelper.setRequested(preference.getContext(), false);
                            BackgroundKeepAliveHelper.sync(preference.getContext());
                            updateBackgroundKeepAlivePreference(pref_background_keep_alive);
                            Toast.makeText(preference.getContext(), R.string.keep_alive_needs_battery_exemption,
                                           Toast.LENGTH_LONG).show();
                            openBatteryOptimizationSettings(preference.getContext());
                            return false;
                        }

                        if (enabled)
                        {
                            setBatterySavingMode(preference.getContext(), pref_battery_saving_mode, false);
                        }

                        BackgroundKeepAliveHelper.setRequested(preference.getContext(), enabled);
                        BackgroundKeepAliveHelper.sync(preference.getContext());
                        updateBackgroundKeepAlivePreference(pref_background_keep_alive);
                        Toast.makeText(preference.getContext(),
                                       enabled ? R.string.keep_alive_enabled : R.string.keep_alive_disabled,
                                       Toast.LENGTH_SHORT).show();
                        return false;
                    }
                });
            }

            if (pref_battery_saving_mode != null)
            {
                pref_battery_saving_mode.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object newValue)
                    {
                        final boolean enabled = Boolean.TRUE.equals(newValue);
                        setBatterySavingMode(preference.getContext(), pref_battery_saving_mode, enabled);
                        if (enabled)
                        {
                            BackgroundKeepAliveHelper.setRequested(preference.getContext(), false);
                            BackgroundKeepAliveHelper.sync(preference.getContext());
                            updateBackgroundKeepAlivePreference(pref_background_keep_alive);
                        }
                        return false;
                    }
                });
            }
        }

        @Override
        public void onResume()
        {
            super.onResume();
            enforceBatteryModeExclusion(getActivity(),
                                        (SwitchPreference) findPreference(
                                                BackgroundKeepAliveHelper.PREF_KEY_BACKGROUND_KEEP_ALIVE),
                                        (SwitchPreference) findPreference("X_battery_saving_mode"));
            updateBatteryOptimizationPreference((SwitchPreference) findPreference("battery_optimization_settings"));
            updateBackgroundKeepAlivePreference((SwitchPreference) findPreference(
                    BackgroundKeepAliveHelper.PREF_KEY_BACKGROUND_KEEP_ALIVE));
            BackgroundKeepAliveHelper.sync(getActivity());
        }

        private void enforceBatteryModeExclusion(Context context, SwitchPreference keepAlivePreference,
                                                 SwitchPreference batterySavingPreference)
        {
            if (context == null)
            {
                return;
            }

            boolean batterySaving = PreferenceManager.getDefaultSharedPreferences(context).
                    getBoolean("X_battery_saving_mode", false);
            boolean keepAlive = BackgroundKeepAliveHelper.isRequested(context);
            if (batterySaving && keepAlive)
            {
                BackgroundKeepAliveHelper.setRequested(context, false);
                BackgroundKeepAliveHelper.sync(context);
                keepAlive = false;
            }

            if (batterySavingPreference != null)
            {
                batterySavingPreference.setChecked(batterySaving);
            }
            if (keepAlivePreference != null)
            {
                keepAlivePreference.setChecked(keepAlive && BackgroundKeepAliveHelper.canKeepAlive(context));
            }
        }

        private void setBatterySavingMode(Context context, SwitchPreference preference, boolean enabled)
        {
            if (context == null)
            {
                return;
            }

            PreferenceManager.getDefaultSharedPreferences(context).edit().
                    putBoolean("X_battery_saving_mode", enabled).
                    apply();
            MainActivity.PREF__X_battery_saving_mode = enabled;
            if (preference != null)
            {
                preference.setChecked(enabled);
            }
        }

        private void openBatteryOptimizationSettings(Context context)
        {
            Intent intent = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            {
                intent = PowerSaverHelper.prepareIntentForWhiteListingOfBatteryOptimization(
                        context, context.getPackageName(), true);
                if (intent == null)
                {
                    intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                }
            }

            if (intent == null)
            {
                intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(
                        Uri.parse("package:" + context.getPackageName()));
            }

            try
            {
                startActivity(intent);
                Toast.makeText(context, R.string.battery_optimization_settings_opened, Toast.LENGTH_LONG).show();
            }
            catch (Exception e)
            {
                try
                {
                    Intent fallback = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(
                            Uri.parse("package:" + context.getPackageName()));
                    startActivity(fallback);
                    Toast.makeText(context, R.string.battery_optimization_settings_opened,
                                   Toast.LENGTH_LONG).show();
                }
                catch (Exception e2)
                {
                    Toast.makeText(context, R.string.battery_optimization_settings_missing,
                                   Toast.LENGTH_SHORT).show();
                }
            }
        }

        private void updateBatteryOptimizationPreference(SwitchPreference preference)
        {
            if (preference == null)
            {
                return;
            }

            PowerSaverHelper.WhiteListedInBatteryOptimizations state =
                    PowerSaverHelper.getIfAppIsWhiteListedFromBatteryOptimizations(preference.getContext(),
                                                                                   preference.getContext().getPackageName());

            switch (state)
            {
                case WHITE_LISTED:
                    preference.setChecked(true);
                    preference.setEnabled(true);
                    preference.setSummary(R.string.pref_description_battery_optimization_enabled);
                    break;
                case NOT_WHITE_LISTED:
                    preference.setChecked(false);
                    preference.setEnabled(true);
                    preference.setSummary(R.string.pref_description_battery_optimization_disabled);
                    break;
                case IRRELEVANT_OLD_ANDROID_API:
                case UNKNOWN_TOO_OLD_ANDROID_API_FOR_CHECKING:
                    preference.setChecked(true);
                    preference.setEnabled(false);
                    preference.setSummary(R.string.pref_description_battery_optimization_old_android);
                    break;
                case ERROR_GETTING_STATE:
                default:
                    preference.setChecked(false);
                    preference.setEnabled(true);
                    preference.setSummary(R.string.pref_description_battery_optimization_unknown);
                    break;
            }
        }

        private void updateBackgroundKeepAlivePreference(SwitchPreference preference)
        {
            if (preference == null)
            {
                return;
            }

            final Context context = preference.getContext();
            final boolean canKeepAlive = BackgroundKeepAliveHelper.canKeepAlive(context);
            final boolean requested = BackgroundKeepAliveHelper.isRequested(context);
            preference.setEnabled(true);
            preference.setChecked(requested && canKeepAlive);

            if (!canKeepAlive)
            {
                preference.setSummary(R.string.pref_description_background_keep_alive_needs_battery);
            }
            else if (requested)
            {
                preference.setSummary(R.string.pref_description_background_keep_alive_enabled);
            }
            else
            {
                preference.setSummary(R.string.pref_description_background_keep_alive);
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    public static class NetworkPreferenceFragment extends PreferenceFragment
    {
        @Override
        public void onActivityCreated(Bundle savedInstanceState)
        {
            super.onActivityCreated(savedInstanceState);
            View view = getView();
            applyGlassPreferenceWindow(getActivity(), view);
            applyGlassPreferenceList(view, findPreferenceList(view));
        }

        @Override
        public void onCreate(Bundle savedInstanceState)
        {
            super.onCreate(savedInstanceState);
            addPreferencesFromResource(R.xml.pref_network);
            applyGlassPreferenceRows(getPreferenceScreen());
            setupCustomBootstrapPreference(findPreference("custom_bootstrap_nodes"));
            setupNetworkModePreferences();
        }

        private void setupNetworkModePreferences()
        {
            final SwitchPreference udpEnabled = (SwitchPreference) findPreference("udp_enabled");
            final SwitchPreference forceUdpOnly = (SwitchPreference) findPreference("force_udp_only");
            final SwitchPreference forceTcpOnly = (SwitchPreference) findPreference("force_tcp_only");
            final SwitchPreference hybridAutoMode = (SwitchPreference) findPreference("hybrid_auto_mode");

            normalizeNetworkModePreferences(udpEnabled, forceUdpOnly, forceTcpOnly, hybridAutoMode);

            if (forceTcpOnly != null)
            {
                forceTcpOnly.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object newValue)
                    {
                        boolean enabled = Boolean.TRUE.equals(newValue);
                        if (enabled)
                        {
                            PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                                    putBoolean("force_udp_only", false).
                                    putBoolean("hybrid_auto_mode", false).
                                    putBoolean("udp_enabled", false).
                                    apply();
                            setChecked(forceUdpOnly, false);
                            setChecked(hybridAutoMode, false);
                            setChecked(udpEnabled, false);
                        }
                        return true;
                    }
                });
            }

            if (forceUdpOnly != null)
            {
                forceUdpOnly.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object newValue)
                    {
                        boolean enabled = Boolean.TRUE.equals(newValue);
                        if (enabled)
                        {
                            PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                                    putBoolean("force_tcp_only", false).
                                    putBoolean("hybrid_auto_mode", false).
                                    putBoolean("udp_enabled", true).
                                    apply();
                            setChecked(forceTcpOnly, false);
                            setChecked(hybridAutoMode, false);
                            setChecked(udpEnabled, true);
                        }
                        return true;
                    }
                });
            }

            if (hybridAutoMode != null)
            {
                hybridAutoMode.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object newValue)
                    {
                        boolean enabled = Boolean.TRUE.equals(newValue);
                        if (enabled)
                        {
                            PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                                    putBoolean("force_tcp_only", false).
                                    putBoolean("force_udp_only", false).
                                    putBoolean("udp_enabled", true).
                                    apply();
                            setChecked(forceTcpOnly, false);
                            setChecked(forceUdpOnly, false);
                            setChecked(udpEnabled, true);
                        }
                        return true;
                    }
                });
            }

            if (udpEnabled != null)
            {
                udpEnabled.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener()
                {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object newValue)
                    {
                        boolean enabled = Boolean.TRUE.equals(newValue);
                        if (enabled)
                        {
                            PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                                    putBoolean("force_tcp_only", false).
                                    apply();
                            setChecked(forceTcpOnly, false);
                        }
                        else
                        {
                            PreferenceManager.getDefaultSharedPreferences(preference.getContext()).edit().
                                    putBoolean("force_udp_only", false).
                                    putBoolean("hybrid_auto_mode", false).
                                    apply();
                            setChecked(forceUdpOnly, false);
                            setChecked(hybridAutoMode, false);
                        }
                        return true;
                    }
                });
            }
        }

        private void normalizeNetworkModePreferences(SwitchPreference udpEnabled, SwitchPreference forceUdpOnly,
                                                     SwitchPreference forceTcpOnly, SwitchPreference hybridAutoMode)
        {
            SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(getActivity());
            boolean forceTcp = settings.getBoolean("force_tcp_only", false);
            boolean forceUdp = settings.getBoolean("force_udp_only", false);
            boolean hybrid = settings.getBoolean("hybrid_auto_mode", true);

            SharedPreferences.Editor editor = settings.edit();
            if (forceTcp)
            {
                forceUdp = false;
                hybrid = false;
                editor.putBoolean("force_udp_only", false).
                        putBoolean("hybrid_auto_mode", false).
                        putBoolean("udp_enabled", false);
            }
            else if (forceUdp)
            {
                hybrid = false;
                editor.putBoolean("hybrid_auto_mode", false).
                        putBoolean("udp_enabled", true);
            }
            else if (hybrid)
            {
                editor.putBoolean("udp_enabled", true);
            }
            editor.apply();

            setChecked(forceTcpOnly, forceTcp);
            setChecked(forceUdpOnly, forceUdp);
            setChecked(hybridAutoMode, hybrid);
            if (udpEnabled != null)
            {
                udpEnabled.setChecked(settings.getBoolean("udp_enabled", false));
            }
        }

        private void setChecked(SwitchPreference preference, boolean checked)
        {
            if (preference != null)
            {
                preference.setChecked(checked);
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    public static class NotificationPreferenceFragment extends PreferenceFragment
    {
        @Override
        public void onActivityCreated(Bundle savedInstanceState)
        {
            super.onActivityCreated(savedInstanceState);
            View view = getView();
            applyGlassPreferenceWindow(getActivity(), view);
            applyGlassPreferenceList(view, findPreferenceList(view));
        }

        @Override
        public void onCreate(Bundle savedInstanceState)
        {
            super.onCreate(savedInstanceState);
            addPreferencesFromResource(R.xml.pref_notification);
            applyGlassPreferenceRows(getPreferenceScreen());

            bindPreferenceSummaryToValue(findPreference("notifications_new_message_ringtone"));
        }
    }
}
