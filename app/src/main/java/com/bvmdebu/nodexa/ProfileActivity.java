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

import android.app.Activity;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.DocumentsContract;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.WriterException;
import com.mikepenz.google_material_typeface_library.GoogleMaterial;
import com.mikepenz.iconics.IconicsDrawable;

import java.util.ArrayList;
import java.util.Arrays;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.text.PrecomputedTextCompat;
import androidx.core.widget.TextViewCompat;
import androidx.documentfile.provider.DocumentFile;
import de.hdodenhof.circleimageview.CircleImageView;

import static com.bvmdebu.nodexa.HelperFiletransfer.copy_outgoing_file_to_sdcard_dir;
import static com.bvmdebu.nodexa.HelperGeneric.copy_real_file_to_vfs_file;
import static com.bvmdebu.nodexa.HelperGeneric.del_g_opts;
import static com.bvmdebu.nodexa.HelperGeneric.del_own_avatar;
import static com.bvmdebu.nodexa.HelperGeneric.get_network_connections;
import static com.bvmdebu.nodexa.HelperGeneric.get_vfs_image_filename_own_avatar;
import static com.bvmdebu.nodexa.HelperGeneric.is_nightmode_active;
import static com.bvmdebu.nodexa.HelperGeneric.need_rotate_image_to_exif;
import static com.bvmdebu.nodexa.HelperGeneric.put_vfs_image_on_imageview_real;
import static com.bvmdebu.nodexa.HelperGeneric.rotate_image_to_exif;
import static com.bvmdebu.nodexa.HelperGeneric.scale_bitmap_keep_aspect;
import static com.bvmdebu.nodexa.HelperGeneric.send_avatar_to_all_friends;
import static com.bvmdebu.nodexa.HelperGeneric.set_g_opts;
import static com.bvmdebu.nodexa.HelperGeneric.set_new_random_nospam_value;
import static com.bvmdebu.nodexa.HelperGeneric.update_savedata_file_wrapper;
import static com.bvmdebu.nodexa.HelperRelay.get_own_relay_pubkey;
import static com.bvmdebu.nodexa.HelperRelay.have_own_pushurl;
import static com.bvmdebu.nodexa.HelperRelay.have_own_relay;
import static com.bvmdebu.nodexa.HelperRelay.own_push_token_load;
import static com.bvmdebu.nodexa.HelperRelay.push_token_to_push_url;
import static com.bvmdebu.nodexa.HelperRelay.remove_own_pushurl_in_db;
import static com.bvmdebu.nodexa.HelperRelay.remove_own_relay_in_db;
import static com.bvmdebu.nodexa.MainActivity.clipboard;
import static com.bvmdebu.nodexa.MainActivity.friend_list_fragment;
import static com.bvmdebu.nodexa.MainActivity.main_handler_s;
import static com.bvmdebu.nodexa.MainActivity.tox_get_all_tcp_relays;
import static com.bvmdebu.nodexa.MainActivity.tox_get_all_udp_connections;
import static com.bvmdebu.nodexa.MainActivity.tox_self_set_name;
import static com.bvmdebu.nodexa.MainActivity.tox_self_set_status;
import static com.bvmdebu.nodexa.MainActivity.tox_self_set_status_message;
import static com.bvmdebu.nodexa.NodexaGlobals.DEFAULT_STATUS_MESSAGE;
import static com.bvmdebu.nodexa.NodexaGlobals.VFS_OWN_AVATAR_DIR;
import static com.bvmdebu.nodexa.NodexaGlobals.VFS_OWN_AVATAR_DIR_FILENAME_WITH_EXTENSION;
import static com.bvmdebu.nodexa.NodexaGlobals.VFS_OWN_AVATAR_DIR_FILE_EXTENSION;
import static com.bvmdebu.nodexa.NodexaGlobals.VFS_PREFIX;
import static com.bvmdebu.nodexa.NodexaGlobals.global_my_name;
import static com.bvmdebu.nodexa.NodexaGlobals.global_my_status_message;
import static com.bvmdebu.nodexa.NodexaGlobals.global_tox_self_status;
import static com.bvmdebu.nodexa.ToxVars.TOX_MAX_NAME_LENGTH;
import static com.bvmdebu.nodexa.ToxVars.TOX_MAX_STATUS_MESSAGE_LENGTH;
import static com.bvmdebu.nodexa.ToxVars.TOX_USER_STATUS.TOX_USER_STATUS_AWAY;
import static com.bvmdebu.nodexa.ToxVars.TOX_USER_STATUS.TOX_USER_STATUS_BUSY;
import static com.bvmdebu.nodexa.ToxVars.TOX_USER_STATUS.TOX_USER_STATUS_NONE;
import static com.bvmdebu.nodexa.NodexaToxService.is_tox_started;

public class ProfileActivity extends NodexaAppCompatActivity
{
    static final String TAG = "Ndx.ProfileActy";
    CircleImageView profile_icon = null;
    Button profile_icon_edit = null;
    Button profile_done_button = null;
    ImageView mytoxid_imageview = null;
    TextView mytoxid_textview = null;
    EditText mynick_edittext = null;
    EditText mystatus_message_edittext = null;
    Spinner spinner_own_status = null;
    Button new_nospam_button = null;
    Button copy_toxid_button = null;
    Button remove_own_relay_button = null;
    Button remove_own_pushurl_button = null;
    Button load_network_connections_button = null;
    TextView my_relay_toxid_textview = null;
    TextView my_relay_toxid_text = null;
    TextView my_pushurl_textview = null;
    TextView my_pushurl_text = null;
    ImageView my_identicon_imageview = null;
    TextView mytox_network_connections = null;
    static final int MEDIAPICK_ID_002 = 8003;

    static Handler profile_handler_s = null;
    private boolean stop_me_netconn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        MainApplication.applyThemeToActivity(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        profile_icon = findViewById(R.id.profile_icon);
        profile_icon_edit = findViewById(R.id.profile_icon_edit);
        profile_done_button = findViewById(R.id.profile_done_button);
        mytoxid_imageview = findViewById(R.id.mytoxid_imageview);
        mytoxid_textview = findViewById(R.id.mytoxid_textview);
        mynick_edittext = findViewById(R.id.mynick_edittext);
        mystatus_message_edittext = findViewById(R.id.mystatus_message_edittext);
        spinner_own_status = findViewById(R.id.spinner_own_status);
        my_identicon_imageview = findViewById(R.id.my_identicon_imageview);

        new_nospam_button = findViewById(R.id.new_nospam_button);
        remove_own_relay_button = findViewById(R.id.remove_relay_button);
        my_relay_toxid_textview = findViewById(R.id.my_relay_toxid_textview);
        my_relay_toxid_text = findViewById(R.id.my_relay_toxid_text);
        remove_own_pushurl_button = findViewById(R.id.remove_own_pushurl_button);
        my_pushurl_textview = findViewById(R.id.my_pushurl_textview);
        my_pushurl_text = findViewById(R.id.my_pushurl_text);
        copy_toxid_button = findViewById(R.id.copy_toxid_button);

        setupOwnStatusSpinner();

        mytox_network_connections = findViewById(R.id.mytox_network_connections);
        load_network_connections_button = findViewById(R.id.load_network_connections_button);

        load_network_connections_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                try
                {
                    final Thread t4 = new Thread()
                    {
                        @Override
                        public void run()
                        {
                            try
                            {
                                final String net_conn_text =
                                        "THIS feature is BETA, and does not show all connections yet!!\n\nCurrently conntected TCP Relays:\n(If you are using a Proxy this will show the connections after the Proxy!)\n\n" +
                                        tox_get_all_tcp_relays() + "\nCurrent UDP connections:\n\n" +
                                        tox_get_all_udp_connections() + "\n\nOLD:\n" + get_network_connections();
                                PrecomputedTextCompat.Params tvcp = TextViewCompat.getTextMetricsParams(
                                        mytox_network_connections);
                                PrecomputedTextCompat pText = PrecomputedTextCompat.create(net_conn_text, tvcp);
                                Runnable myRunnable = new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        try
                                        {
                                            TextViewCompat.setPrecomputedText(mytox_network_connections, pText);
                                        }
                                        catch (Exception e)
                                        {
                                            e.printStackTrace();
                                        }
                                    }
                                };
                                if (main_handler_s != null)
                                {
                                    main_handler_s.post(myRunnable);
                                }
                            }
                            catch (Exception ignored)
                            {
                            }
                        }
                    };
                    t4.start();
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        });

        new_nospam_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                try
                {
                    set_new_random_nospam_value();
                    Toast.makeText(v.getContext(), R.string.profile_generated_new_qr_code, Toast.LENGTH_SHORT).show();

                    // ---- change display to the new ToxID ----
                    update_toxid_display();
                    // ---- change display to the new ToxID ----
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        });

        my_relay_toxid_text.setVisibility(View.GONE);

        if (have_own_relay())
        {
            my_relay_toxid_text.setVisibility(View.VISIBLE);

            remove_own_relay_button.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    try
                    {
                        remove_own_relay_in_db();

                        // load all friends into data list ---
                        Log.i(TAG, "onMenuItemClick:6");
                        try
                        {
                            if (friend_list_fragment != null)
                            {
                                // reload friendlist
                                friend_list_fragment.add_all_friends_clear(0);
                            }
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                        }

                        my_relay_toxid_textview.setVisibility(View.INVISIBLE);
                        remove_own_relay_button.setVisibility(View.INVISIBLE);

                        try
                        {
                            remove_own_relay_button.setVisibility(View.GONE);
                        }
                        catch (Exception e1)
                        {
                        }

                        try
                        {
                            my_relay_toxid_textview.setVisibility(View.GONE);
                        }
                        catch (Exception e1)
                        {
                        }

                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                }
            });
            my_relay_toxid_textview.setText(get_own_relay_pubkey());
            my_relay_toxid_textview.setVisibility(View.VISIBLE);
        }
        else
        {
            remove_own_relay_button.setVisibility(View.INVISIBLE);
            try
            {
                remove_own_relay_button.setVisibility(View.GONE);
            }
            catch (Exception e1)
            {
            }

            my_relay_toxid_textview.setText("--");
            my_relay_toxid_textview.setVisibility(View.INVISIBLE);
            try
            {
                my_relay_toxid_textview.setVisibility(View.GONE);
            }
            catch (Exception e1)
            {
            }
        }

        remove_own_pushurl_button.setVisibility(View.GONE);
        my_pushurl_textview.setVisibility(View.GONE);
        my_pushurl_text.setVisibility(View.GONE);

        if (have_own_pushurl())
        {
            own_push_token_load();
            remove_own_pushurl_button.setVisibility(View.VISIBLE);

            remove_own_pushurl_button.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    try
                    {
                        remove_own_pushurl_in_db();

                        my_pushurl_textview.setVisibility(View.INVISIBLE);
                        remove_own_pushurl_button.setVisibility(View.INVISIBLE);

                        try
                        {
                            remove_own_pushurl_button.setVisibility(View.GONE);
                        }
                        catch (Exception e1)
                        {
                        }

                        try
                        {
                            my_pushurl_textview.setVisibility(View.GONE);
                        }
                        catch (Exception e1)
                        {
                        }

                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                }
            });

            final String push_url_temp = push_token_to_push_url(NodexaGlobals.global_notification_token);
            if (push_url_temp != null)
            {
                my_pushurl_textview.setText(push_url_temp);
                my_pushurl_textview.setVisibility(View.VISIBLE);
                my_pushurl_text.setVisibility(View.VISIBLE);
            }
        }

        copy_toxid_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                try
                {
                    clipboard.setPrimaryClip(ClipData.newPlainText("", "tox:" + MainActivity.get_my_toxid()));
                    Toast.makeText(v.getContext(), "ToxID copied to Clipboard", Toast.LENGTH_SHORT).show();
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // don't show keyboard when activity starts
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        final Drawable d1 = HelperGeneric.get_default_avatar_drawable(this, 200);
        profile_icon.setImageDrawable(d1);

        mytoxid_textview.setText("");
        mynick_edittext.setText(global_my_name);
        if ((global_my_status_message == null) || (global_my_status_message.trim().length() == 0) ||
            "this is Nodexa".equals(global_my_status_message))
        {
            global_my_status_message = DEFAULT_STATUS_MESSAGE;
        }
        mystatus_message_edittext.setText(global_my_status_message);

        profile_icon_edit.setOnClickListener(v -> showProfilePictureActions());
        profile_done_button.setOnClickListener(v -> saveProfileChanges(true));
        profile_handler_s = profile_handler;
    }

    private void showProfilePictureActions()
    {
        try
        {
            final String[] items = new String[] {
                    getString(R.string.profile_change_picture),
                    getString(R.string.profile_remove_picture)
            };
            new AlertDialog.Builder(this).
                    setTitle(R.string.profile_picture_actions_title).
                    setItems(items, (dialog, which) -> {
                        if (which == 0)
                        {
                            selectProfilePicture();
                        }
                        else if (which == 1)
                        {
                            confirmRemoveProfilePicture();
                        }
                    }).
                    show();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private void selectProfilePicture()
    {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT)
        {
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {"image/*"});
        }
        startActivityForResult(intent, MEDIAPICK_ID_002);
    }

    private void confirmRemoveProfilePicture()
    {
        try
        {
            AlertDialog ad = new AlertDialog.Builder(this).
                    setNegativeButton(R.string.MainActivity_no_button, (dialog, id) -> {
                    }).
                    setPositiveButton(R.string.MainActivity_button_ok, (dialog, id) -> removeProfilePicture()).
                    create();
            ad.setTitle(getString(R.string.ProfileActivity_delete_avatar_dialog_title));
            ad.setMessage(getString(R.string.ProfileActivity_delete_avatar_dialog_text));
            ad.setCancelable(false);
            ad.setCanceledOnTouchOutside(false);
            ad.show();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private void removeProfilePicture()
    {
        try
        {
            del_own_avatar();
        }
        catch (Exception ignored)
        {
        }

        try
        {
            del_g_opts("VFS_OWN_AVATAR_FNAME");
            del_g_opts("VFS_OWN_AVATAR_FILE_EXTENSION");
        }
        catch (Exception ignored)
        {
        }

        try
        {
            profile_icon.setImageDrawable(HelperGeneric.get_default_avatar_drawable(ProfileActivity.this, 200));
        }
        catch (Exception ignored)
        {
        }
    }

    private void setupOwnStatusSpinner()
    {
        if (spinner_own_status == null)
        {
            return;
        }

        ArrayList<String> own_online_status_string_values = new ArrayList<String>(
                Arrays.asList(getString(R.string.MainActivity_available), getString(R.string.MainActivity_away),
                              getString(R.string.MainActivity_busy)));
        ArrayAdapter<String> myAdapter = new OwnStatusSpinnerAdapter(this, R.layout.own_status_spinner_item,
                                                                     own_online_status_string_values);
        spinner_own_status.setAdapter(myAdapter);
        spinner_own_status.setSelection(global_tox_self_status);
        spinner_own_status.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener()
        {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View v, int position, long id)
            {
                if (is_tox_started)
                {
                    try
                    {
                        if (id == 0)
                        {
                            tox_self_set_status(TOX_USER_STATUS_NONE.value);
                            global_tox_self_status = TOX_USER_STATUS_NONE.value;
                        }
                        else if (id == 1)
                        {
                            tox_self_set_status(TOX_USER_STATUS_AWAY.value);
                            global_tox_self_status = TOX_USER_STATUS_AWAY.value;
                        }
                        else if (id == 2)
                        {
                            tox_self_set_status(TOX_USER_STATUS_BUSY.value);
                            global_tox_self_status = TOX_USER_STATUS_BUSY.value;
                        }
                    }
                    catch (Exception e2)
                    {
                        e2.printStackTrace();
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView)
            {
            }
        });
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        mytox_network_connections.setText("");

        final Thread t1 = new Thread()
        {
            @Override
            public void run()
            {
                try
                {
                    Thread.sleep(50);
                    android.os.Message msg2 = new android.os.Message();
                    Bundle b2 = new Bundle();
                    msg2.what = 3;
                    msg2.setData(b2);
                    profile_handler_s.sendMessage(msg2);
                }
                catch (Exception ignored)
                {
                }
            }
        };
        t1.start();

        final Thread t2 = new Thread()
        {
            @Override
            public void run()
            {
                try
                {
                    Thread.sleep(50);
                    android.os.Message msg2 = new android.os.Message();
                    Bundle b2 = new Bundle();
                    msg2.what = 1;
                    msg2.setData(b2);
                    profile_handler_s.sendMessage(msg2);
                }
                catch (Exception ignored)
                {
                }
            }
        };
        t2.start();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MEDIAPICK_ID_002 && resultCode == Activity.RESULT_OK)
        {
            if (data == null)
            {
                //Display an error
                return;
            }
            else
            {
                try
                {
                    String fileName1 = null;

                    try
                    {
                        DocumentFile documentFile = DocumentFile.fromSingleUri(this.getApplicationContext(),
                                                                               data.getData());
                        fileName1 = documentFile.getName();
                        ContentResolver cr = getApplicationContext().getContentResolver();
                        Cursor metaCursor = cr.query(data.getData(), null, null, null, null);
                        if (metaCursor != null)
                        {
                            try
                            {
                                if (metaCursor.moveToFirst())
                                {
                                    int j;
                                    for (j = 0; j < metaCursor.getColumnNames().length; j++)
                                    {
                                        if (metaCursor.getColumnName(j).equals(
                                                DocumentsContract.Document.COLUMN_DISPLAY_NAME))
                                        {
                                            if (metaCursor.getString(j) != null)
                                            {
                                                if (metaCursor.getString(j).length() > 0)
                                                {
                                                    fileName1 = metaCursor.getString(j);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            finally
                            {
                                metaCursor.close();
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }

                    final String fileName_ = fileName1;

                    if (fileName_ != null)
                    {
                        final Uri uri = data.getData();
                        long file_size = -1;
                        try
                        {
                            DocumentFile documentFile = DocumentFile.fromSingleUri(this.getApplicationContext(), uri);
                            file_size = documentFile.length();
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                            // file length unknown?
                            return;
                        }

                        if (file_size < 100)
                        {
                            // file length very small?
                            return;
                        }

                        if (file_size > 10 * 1024 * 1024)
                        {
                            // file size too large
                            return;
                        }

                        MessageListActivity.outgoing_file_wrapped ofw = copy_outgoing_file_to_sdcard_dir(
                                data.getData().toString(), fileName_, file_size);
                        if (ofw == null)
                        {
                            return;
                        }

                        Bitmap out = null;
                        Bitmap b = BitmapFactory.decodeFile(ofw.filepath_wrapped + "/" + ofw.filename_wrapped);
                        if (need_rotate_image_to_exif(b, ofw.filepath_wrapped + "/" + ofw.filename_wrapped))
                        {
                            out = scale_bitmap_keep_aspect(
                                    rotate_image_to_exif(b, ofw.filepath_wrapped + "/" + ofw.filename_wrapped), 640,
                                    640);
                        }
                        else
                        {
                            out = scale_bitmap_keep_aspect(b, 640, 640);
                        }
                        java.io.File file = new java.io.File(ofw.filepath_wrapped, ofw.filename_wrapped);
                        Log.i(TAG, "profile_avatar:1:w x h=" + out.getWidth() + " " + out.getHeight());
                        java.io.FileOutputStream fOut;
                        try
                        {
                            fOut = new java.io.FileOutputStream(file);
                            out.compress(Bitmap.CompressFormat.JPEG, 80, fOut);
                            fOut.flush();
                            fOut.close();
                            b.recycle();
                            out.recycle();
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                        }

                        Log.i(TAG, "select_avatar:p=" + ofw.filepath_wrapped + " f=" + ofw.filename_wrapped);
                        copy_real_file_to_vfs_file(ofw.filepath_wrapped, ofw.filename_wrapped,
                                                   VFS_PREFIX + VFS_OWN_AVATAR_DIR,
                                                   VFS_OWN_AVATAR_DIR_FILENAME_WITH_EXTENSION);

                        try
                        {
                            file.delete();
                        }
                        catch (Exception e)
                        {

                        }

                        set_g_opts("VFS_OWN_AVATAR_FNAME",
                                   VFS_PREFIX + VFS_OWN_AVATAR_DIR + "/" + VFS_OWN_AVATAR_DIR_FILENAME_WITH_EXTENSION);

                        set_g_opts("VFS_OWN_AVATAR_FILE_EXTENSION", VFS_OWN_AVATAR_DIR_FILE_EXTENSION);

                        final Drawable d2 = new IconicsDrawable(this).icon(GoogleMaterial.Icon.gmd_face).color(
                                getResources().getColor(R.color.colorPrimaryDark)).sizeDp(200);
                        put_vfs_image_on_imageview_real(ProfileActivity.this, profile_icon, d2,
                                                        VFS_PREFIX + VFS_OWN_AVATAR_DIR + "/" +
                                                        VFS_OWN_AVATAR_DIR_FILENAME_WITH_EXTENSION, true, false, null);

                        send_avatar_to_all_friends();
                    }
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        }
    }

    static void update_toxid_display_s()
    {
        try
        {
            android.os.Message msg2 = new android.os.Message();
            Bundle b2 = new Bundle();
            msg2.what = 1;
            msg2.setData(b2);
            profile_handler_s.sendMessage(msg2);
        }
        catch (Exception e)
        {
            // e.printStackTrace();
        }
    }

    void update_toxid_display()
    {
        try
        {
            // HINT: https://toktok.ltd/spec.html#messenger -> "Tox ID:"
            // 32 	long term public key
            // 4 	nospam
            // 2 	checksum
            String my_tox_id_temp = MainActivity.get_my_toxid();

            if ((my_tox_id_temp == null) || (my_tox_id_temp.length() < 76))
            {
                mytoxid_imageview.setImageBitmap(encodeAsBitmap(""));
                mytoxid_textview.setText("");
                return;
            }

            mytoxid_imageview.setImageBitmap(encodeAsBitmap("tox:" + my_tox_id_temp));
            String my_pk_key_temp = my_tox_id_temp.substring(0, 64);
            String my_nospam_temp = my_tox_id_temp.substring(64, 72);
            String my_chksum_temp = my_tox_id_temp.substring(72, my_tox_id_temp.length());
            String color_pkey = "<font color=\"#331bc5\">";
            String color_nospam = "<font color=\"#990d45\">";
            String color_chksum = "<font color=\"#006600\">";
            String ec = "</font>";

            if (is_nightmode_active(this))
            {
                color_pkey = "<font color=\"#8affffff\">";
            }

            mytoxid_textview.setText(Html.fromHtml(
                    color_pkey + my_pk_key_temp + ec + color_nospam + my_nospam_temp + ec + color_chksum +
                    my_chksum_temp + ec));
        }
        catch (WriterException e)
        {
            e.printStackTrace();

            try
            {
                mytoxid_imageview.setImageBitmap(encodeAsBitmap("123")); // in case something goes wrong
                mytoxid_textview.setText(MainActivity.get_my_toxid());
            }
            catch (WriterException e2)
            {
                e2.printStackTrace();
            }

        }
        catch (Exception e3)
        {
            e3.printStackTrace();
        }

        try
        {
            my_identicon_imageview.setImageDrawable(HelperGeneric.get_default_avatar_drawable(this, 120));
            my_identicon_imageview.invalidate();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Log.i(TAG, "update_toxid_display:EE:" + e.getMessage());
        }
    }

    @Override
    public void finish()
    {
        super.finish();
    }

    @Override
    protected void onPause()
    {
        super.onPause();
        saveProfileChanges(false);
    }

    private void saveProfileChanges(boolean showToast)
    {
        try
        {
            global_my_name = mynick_edittext.getText().toString().substring(0, Math.min(
                    mynick_edittext.getText().toString().length(), TOX_MAX_NAME_LENGTH));
            global_my_status_message = mystatus_message_edittext.getText().toString().substring(0, Math.min(
                    mystatus_message_edittext.getText().toString().length(), TOX_MAX_STATUS_MESSAGE_LENGTH));
            tox_self_set_name(global_my_name);
            tox_self_set_status_message(global_my_status_message);
            update_savedata_file_wrapper(); // after exiting from Profile Activity
            if (showToast)
            {
                Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show();
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    Bitmap encodeAsBitmap(String str) throws WriterException
    {
        return NodexaQrCode.create(this, str, 512);
    }

    Handler profile_handler = new Handler()
    {
        @Override
        public void handleMessage(android.os.Message msg)
        {
            super.handleMessage(msg);

            try
            {
                int id = msg.what;

                if (id == 1)
                {
                    update_toxid_display();
                }
                else if (id == 3)
                {
                    try
                    {
                        String fname = get_vfs_image_filename_own_avatar();
                        if (fname != null)
                        {
                            final Drawable d1 = HelperGeneric.get_default_avatar_drawable(ProfileActivity.this, 200);
                            put_vfs_image_on_imageview_real(getApplicationContext(), profile_icon, d1, fname, true,
                                                            false, null);
                        }
                        else
                        {
                            profile_icon.setImageDrawable(HelperGeneric.get_default_avatar_drawable(
                                    ProfileActivity.this, 200));
                        }
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
    };

}
