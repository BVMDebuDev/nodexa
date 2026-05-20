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
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.bvmdebu.sorm.GroupPeerDB;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.appcompat.widget.Toolbar;
import androidx.documentfile.provider.DocumentFile;
import de.hdodenhof.circleimageview.CircleImageView;

import static com.bvmdebu.nodexa.CameraWrapper.YUV420rotate90;
import static com.bvmdebu.nodexa.HelperFiletransfer.copy_outgoing_file_to_sdcard_dir;
import static com.bvmdebu.nodexa.HelperGeneric.copy_real_file_to_vfs_file;
import static com.bvmdebu.nodexa.HelperGeneric.del_group_avatar;
import static com.bvmdebu.nodexa.HelperGeneric.display_toast;
import static com.bvmdebu.nodexa.HelperGeneric.fill_group_avatar_icon;
import static com.bvmdebu.nodexa.HelperGeneric.need_rotate_image_to_exif;
import static com.bvmdebu.nodexa.HelperGeneric.rotate_image_to_exif;
import static com.bvmdebu.nodexa.HelperGeneric.scale_bitmap_keep_aspect;
import static com.bvmdebu.nodexa.HelperGeneric.update_savedata_file_wrapper;
import static com.bvmdebu.nodexa.HelperFriend.tox_friend_by_public_key__wrapper;
import static com.bvmdebu.nodexa.HelperGroup.clear_group_group_we_left;
import static com.bvmdebu.nodexa.HelperGroup.can_self_invite_to_group;
import static com.bvmdebu.nodexa.HelperGroup.delete_group;
import static com.bvmdebu.nodexa.HelperGroup.delete_group_all_files;
import static com.bvmdebu.nodexa.HelperGroup.delete_group_all_messages;
import static com.bvmdebu.nodexa.HelperGroup.get_group_peernum_from_peer_pubkey;
import static com.bvmdebu.nodexa.HelperGroup.is_group_we_left;
import static com.bvmdebu.nodexa.HelperGroup.set_group_group_we_left;
import static com.bvmdebu.nodexa.HelperGroup.send_group_profile_update_to_all_peers;
import static com.bvmdebu.nodexa.HelperGroup.tox_group_by_groupid__wrapper;
import static com.bvmdebu.nodexa.HelperGroup.update_group_in_friendlist;
import static com.bvmdebu.nodexa.HelperGroup.update_group_in_groupmessagelist;
import static com.bvmdebu.nodexa.HelperGroup.update_group_peer_in_db;
import static com.bvmdebu.nodexa.MainActivity.context_s;
import static com.bvmdebu.nodexa.MainActivity.main_handler_s;
import static com.bvmdebu.nodexa.MainActivity.SelectFriendSingleActivity_ID;
import static com.bvmdebu.nodexa.MainActivity.tox_group_founder_set_peer_limit;
import static com.bvmdebu.nodexa.MainActivity.tox_group_founder_set_voice_state;
import static com.bvmdebu.nodexa.MainActivity.tox_group_get_name;
import static com.bvmdebu.nodexa.MainActivity.tox_group_get_peerlist;
import static com.bvmdebu.nodexa.MainActivity.tox_group_get_peer_limit;
import static com.bvmdebu.nodexa.MainActivity.tox_group_get_voice_state;
import static com.bvmdebu.nodexa.MainActivity.tox_group_leave;
import static com.bvmdebu.nodexa.MainActivity.tox_group_is_connected;
import static com.bvmdebu.nodexa.MainActivity.tox_group_invite_friend;
import static com.bvmdebu.nodexa.MainActivity.tox_group_mod_set_role;
import static com.bvmdebu.nodexa.MainActivity.tox_group_offline_peer_count;
import static com.bvmdebu.nodexa.MainActivity.tox_group_peer_count;
import static com.bvmdebu.nodexa.MainActivity.tox_group_peer_get_connection_status;
import static com.bvmdebu.nodexa.MainActivity.tox_group_peer_get_name;
import static com.bvmdebu.nodexa.MainActivity.tox_group_peer_get_public_key;
import static com.bvmdebu.nodexa.MainActivity.tox_group_peer_get_role;
import static com.bvmdebu.nodexa.MainActivity.tox_group_reconnect;
import static com.bvmdebu.nodexa.MainActivity.tox_group_savedpeer_get_public_key;
import static com.bvmdebu.nodexa.MainActivity.tox_group_self_get_peer_id;
import static com.bvmdebu.nodexa.MainActivity.tox_group_self_get_public_key;
import static com.bvmdebu.nodexa.MainActivity.tox_group_self_get_role;
import static com.bvmdebu.nodexa.MainActivity.tox_group_self_set_name;
import static com.bvmdebu.nodexa.NodexaGlobals.NGC_NEW_PEERS_TIMEDELTA_IN_MS;
import static com.bvmdebu.nodexa.NodexaGlobals.GROUP_AVATAR_FILENAME;
import static com.bvmdebu.nodexa.NodexaGlobals.GROUP_PROFILE_AVATAR_MAX_BYTE_SIZE;
import static com.bvmdebu.nodexa.NodexaGlobals.Nodexa_SYSTEM_MESSAGE_PEER_PUBKEY;
import static com.bvmdebu.nodexa.NodexaGlobals.VFS_FILE_DIR;
import static com.bvmdebu.nodexa.NodexaGlobals.VFS_PREFIX;
import static com.bvmdebu.nodexa.ToxVars.GC_MAX_SAVED_PEERS;
import static com.bvmdebu.nodexa.NodexaToxService.orma;

public class GroupInfoActivity extends NodexaAppCompatActivity
{
    static final String TAG = "Ndx.GrpInfoActy";
    private static GroupInfoActivity open_group_info_activity = null;
    EditText this_title = null;
    EditText group_myname_text = null;
    EditText peer_limit_text = null;
    TextView this_privacy_status_text = null;
    TextView group_connection_status_text = null;
    TextView group_myrole_text = null;
    TextView group_mypubkey_text = null;
    static TextView group_num_msgs_text = null;
    static TextView group_num_system_msgs_text = null;
    TextView group_display_name_text = null;
    TextView group_display_subtitle_text = null;
    Button group_reconnect_button = null;
    Button group_dumpofflinepeers_button = null;
    Button group_del_sysmsgs_button = null;
    Button group_leave_button = null;
    Button group_delete_button = null;
    Button group_invite_member_button = null;
    CircleImageView group_profile_icon = null;
    FloatingActionButton group_profile_icon_edit = null;
    FloatingActionButton group_profile_icon_remove = null;
    TextView group_members_count_text = null;
    LinearLayout group_members_list_container = null;
    AppCompatSpinner group_voicestate_select = null;
    private AppCompatButton group_voicestate_set_button = null;
    private String[] tox_ngc_group_voicestate_items;
    private final HashMap<Long, String> visible_peer_pubkeys_by_num = new HashMap<>();
    static final int MEDIAPICK_GROUP_AVATAR_ID = 8004;
    String group_id = "-1";

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_groupinfo);

        Intent intent = getIntent();
        group_id = intent.getStringExtra("group_id");

        group_mypubkey_text = (TextView) findViewById(R.id.group_mypubkey_text);
        this_title = (EditText) findViewById(R.id.group_name_text);
        group_myname_text = (EditText) findViewById(R.id.group_myname_text);
        peer_limit_text = (EditText) findViewById(R.id.peer_limit_text);
        group_display_name_text = (TextView) findViewById(R.id.group_display_name_text);
        group_display_subtitle_text = (TextView) findViewById(R.id.group_display_subtitle_text);
        this_privacy_status_text = (TextView) findViewById(R.id.group_privacy_status_text);
        group_connection_status_text = (TextView) findViewById(R.id.group_connection_status_text);
        group_myrole_text = (TextView) findViewById(R.id.group_myrole_text);
        group_num_msgs_text = (TextView) findViewById(R.id.group_num_msgs_text);
        group_num_system_msgs_text = (TextView) findViewById(R.id.group_num_system_msgs_text);
        group_reconnect_button = (Button) findViewById(R.id.group_reconnect_button);
        group_dumpofflinepeers_button = (Button) findViewById(R.id.group_dumpofflinepeers_button);
        group_del_sysmsgs_button = (Button) findViewById(R.id.group_del_sysmsgs_button);
        group_leave_button = (Button) findViewById(R.id.group_leave_button);
        group_delete_button = (Button) findViewById(R.id.group_delete_button);
        group_invite_member_button = (Button) findViewById(R.id.group_invite_member_button);
        group_profile_icon = findViewById(R.id.group_profile_icon);
        group_profile_icon_edit = findViewById(R.id.group_profile_icon_edit);
        group_profile_icon_remove = findViewById(R.id.group_profile_icon_remove);
        group_members_count_text = (TextView) findViewById(R.id.group_members_count_text);
        group_members_list_container = (LinearLayout) findViewById(R.id.group_members_list_container);
        group_voicestate_select = findViewById(R.id.group_voicestate_select);
        group_voicestate_set_button = findViewById(R.id.group_voicestate_set_button);

        this.tox_ngc_group_voicestate_items = new String[]{"---", "Founder", "Moderator", "All"};
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                                                                tox_ngc_group_voicestate_items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        group_voicestate_select.setAdapter(adapter);

        int current_voicestate = 0;
        try
        {
            current_voicestate = tox_group_get_voice_state(tox_group_by_groupid__wrapper(group_id));
            Log.i(TAG, "current_voicestate:" + current_voicestate);
            if (current_voicestate == ToxVars.Tox_Group_Voice_State.TOX_GROUP_VOICE_STATE_FOUNDER.value)
            {
                group_voicestate_select.setSelection(1);
            }
            else if (current_voicestate == ToxVars.Tox_Group_Voice_State.TOX_GROUP_VOICE_STATE_MODERATOR.value)
            {
                group_voicestate_select.setSelection(2);
            }
            else if (current_voicestate == ToxVars.Tox_Group_Voice_State.TOX_GROUP_VOICE_STATE_ALL.value)
            {
                group_voicestate_select.setSelection(3);
            }
            else
            {
                // nothing valid selected
                group_voicestate_select.setSelection(0);
            }
        }
        catch(Exception e)
        {
        }

        group_voicestate_select.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener()
        {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id)
            {
                Log.i(TAG, "selected_new_voicestate:" + parent.getItemAtPosition(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent)
            {

            }
        });

        group_voicestate_set_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                try
                {
                    String role_str = (String) group_voicestate_select.getSelectedItem();
                    int new_role = ToxVars.Tox_Group_Voice_State.TOX_GROUP_VOICE_STATE_ALL.value;
                    if (role_str.equals("Founder"))
                    {
                        new_role = ToxVars.Tox_Group_Voice_State.TOX_GROUP_VOICE_STATE_FOUNDER.value;
                    }
                    else if (role_str.equals("Moderator"))
                    {
                        new_role = ToxVars.Tox_Group_Voice_State.TOX_GROUP_VOICE_STATE_MODERATOR.value;
                    }
                    else if (role_str.equals("All"))
                    {
                        new_role = ToxVars.Tox_Group_Voice_State.TOX_GROUP_VOICE_STATE_ALL.value;
                    }
                    else
                    {
                        // nothing valid selected
                        return;
                    }

                    int result = tox_group_founder_set_voice_state(tox_group_by_groupid__wrapper(group_id), new_role);
                    Log.i(TAG, "setting new voicestate to: " + new_role + " result=" + result);
                    update_savedata_file_wrapper();
                }
                catch (Exception ignored)
                {
                }
            }
        });

        try
        {
            group_reconnect_button.setVisibility(View.GONE);
        }
        catch(Exception ignored)
        {
        }

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if ((group_id == null) || (group_id.equals("-1")))
        {
            Log.i(TAG, "group info opened without a valid group id");
        }
        else
        {
            Log.i(TAG, "group info opened for group");
        }
        this_title.setText("*error*");
        fill_group_avatar_icon(group_id, this, group_profile_icon, 112);

        group_profile_icon_edit.setOnClickListener(v -> {
            Intent pickerIntent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pickerIntent.addCategory(Intent.CATEGORY_OPENABLE);
            pickerIntent.setType("image/*");
            pickerIntent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT)
            {
                pickerIntent.putExtra(Intent.EXTRA_MIME_TYPES, "image/*");
            }
            startActivityForResult(pickerIntent, MEDIAPICK_GROUP_AVATAR_ID);
        });

        group_profile_icon_remove.setOnClickListener(v -> {
            try
            {
                AlertDialog ad = new AlertDialog.Builder(v.getContext()).
                        setNegativeButton(R.string.MainActivity_no_button, null).
                        setPositiveButton(R.string.MainActivity_button_ok, new DialogInterface.OnClickListener()
                        {
                            public void onClick(DialogInterface dialog, int id)
                            {
                                remove_group_avatar();
                            }
                        }).
                        create();
                ad.setTitle("Remove group photo");
                ad.setMessage("Do you want to remove this group photo?");
                ad.setCancelable(false);
                ad.setCanceledOnTouchOutside(false);
                ad.show();
            }
            catch (Exception ignored)
            {
            }
        });

        long group_num = -1;

        try
        {
            group_num = tox_group_by_groupid__wrapper(group_id);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        update_group_profile_edit_permissions(group_num);
        setupGroupQuickActions();

        try
        {
            peer_limit_text.setText("" + tox_group_get_peer_limit(group_num));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        try
        {
            group_myname_text.setText(tox_group_peer_get_name(group_num, tox_group_self_get_peer_id(group_num)));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        try
        {
            group_mypubkey_text.setText(tox_group_self_get_public_key(group_num));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        try
        {
            String group_name = orma.selectFromGroupDB().
                    group_identifierEq(group_id.toLowerCase()).
                    toList().get(0).name;
            this_title.setText(group_name);
            update_group_header_display(group_name);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        this_privacy_status_text.setText("Group");

        group_update_connected_status_on_groupinfo(group_num);
        load_group_member_list(group_num);

        final long group_num_ = group_num;
        group_reconnect_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                try
                {
                    tox_group_reconnect(group_num_);
                    update_savedata_file_wrapper();
                    clear_group_group_we_left(group_id);
                    group_update_connected_status_on_groupinfo(group_num_);
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        });


        group_dumpofflinepeers_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                try
                {
                    long offline_num_peers = tox_group_offline_peer_count(group_num_);

                    if (offline_num_peers > 0)
                    {
                        List<GroupMessageListActivity.group_list_peer> group_peers_offline = new ArrayList<>();
                        long i = 0;
                        for (i = 0; i < GC_MAX_SAVED_PEERS; i++)
                        {
                            try
                            {
                                String peer_pubkey_temp = tox_group_savedpeer_get_public_key(group_num_, i);
                                if (peer_pubkey_temp.compareToIgnoreCase("-1") == 0)
                                {
                                    continue;
                                }
                                String peer_name = "zzzzbvmdebuline " + i;
                                GroupPeerDB peer_from_db = null;
                                try
                                {
                                    peer_from_db = (GroupPeerDB) orma.selectFromGroupPeerDB().group_identifierEq(
                                            group_id).tox_group_peer_pubkeyEq(peer_pubkey_temp).toList().get(0);
                                }
                                catch (Exception e)
                                {
                                }

                                String peerrole = "";

                                if (peer_from_db != null)
                                {
                                    peer_name = peer_from_db.peer_name;
                                    if ((peer_from_db.first_join_timestamp + NGC_NEW_PEERS_TIMEDELTA_IN_MS) >
                                        System.currentTimeMillis())
                                    {
                                        peer_name = "_NEW_ " + peer_name;
                                    }
                                    peerrole = ToxVars.Tox_Group_Role.value_char(peer_from_db.Tox_Group_Role) + " ";
                                }

                                // Log.i(TAG, "groupnum=" + conference_num + " peernum=" + offline_peers[(int) i] + " peer_name=" +
                                //           peer_name);
                                String peer_name_temp =  peerrole + peer_name + " :" + i + ": " + peer_pubkey_temp.substring(0, 6);

                                GroupMessageListActivity.group_list_peer glp3 = new GroupMessageListActivity.group_list_peer();
                                glp3.peer_pubkey = peer_pubkey_temp;
                                glp3.peer_num = i;
                                glp3.peer_name = peer_name_temp;
                                glp3.peer_connection_status = ToxVars.TOX_CONNECTION.TOX_CONNECTION_NONE.value;
                                group_peers_offline.add(glp3);
                            }
                            catch (Exception ignored)
                            {
                            }
                        }

                        try
                        {
                            Collections.sort(group_peers_offline, new Comparator<GroupMessageListActivity.group_list_peer>()
                            {
                                @Override
                                public int compare(GroupMessageListActivity.group_list_peer p1, GroupMessageListActivity.group_list_peer p2)
                                {
                                    String name1 = p1.peer_pubkey;
                                    String name2 = p2.peer_pubkey;
                                    return name1.compareToIgnoreCase(name2);
                                }
                            });
                        }
                        catch (Exception ignored)
                        {
                        }

                        StringBuilder logstr = new StringBuilder();
                        for (GroupMessageListActivity.group_list_peer peerloffline : group_peers_offline)
                        {
                            logstr.append(peerloffline.peer_pubkey).append(":").append(peerloffline.peer_num).append("\n");
                        }
                        Log.i(TAG, "\n\nNGC_GROUP_OFFLINE_PEERLIST:\n" + logstr + "\n\n");

                    }
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        });

        group_del_sysmsgs_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                try
                {
                    AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
                    builder.setTitle("Delete System Messages");
                    builder.setMessage(
                            "Do you want to delete ALL system generated messages (like join/leave/exit messages) in this group permanently?");

                    builder.setPositiveButton("Yes, I want to delete them!", new DialogInterface.OnClickListener()
                    {
                        public void onClick(DialogInterface dialog, int id)
                        {
                            try
                            {
                                final Thread t2 = new Thread()
                                {
                                    @Override
                                    public void run()
                                    {
                                        try
                                        {
                                            Log.i(TAG, "del_group_system_messages:START:");
                                            display_toast("starting to delete, please wait ...", true, 0);
                                            orma.deleteFromGroupMessage().
                                                    group_identifierEq(group_id).
                                                    tox_group_peer_pubkeyEq(Nodexa_SYSTEM_MESSAGE_PEER_PUBKEY).
                                                    execute();
                                            Log.i(TAG, "del_group_system_messages:DONE:");
                                            display_toast("System Messages deleted", true, 0);
                                            reload_message_counts(group_id);
                                        }
                                        catch (Exception e2)
                                        {
                                            e2.printStackTrace();
                                            Log.i(TAG, "del_group_system_messages:EE:" + e2.getMessage());
                                        }
                                    }
                                };
                                t2.start();
                            }
                            catch (Exception e)
                            {
                                e.printStackTrace();
                            }
                        }
                    });
                    builder.setNegativeButton("Cancel", null);

                    AlertDialog dialog = builder.create();
                    dialog.show();
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        });

        try
        {
            final int myrole = tox_group_self_get_role(group_num);
            group_myrole_text.setText(ToxVars.Tox_Group_Role.value_str(myrole));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        setupGroupActionButtons();
    }

    static void reloadOpenGroupInfo(final String changed_group_id)
    {
        try
        {
            final GroupInfoActivity activity = open_group_info_activity;
            if ((activity == null) || (changed_group_id == null) || (!changed_group_id.equals(activity.group_id)))
            {
                return;
            }
            activity.runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    final long group_num = tox_group_by_groupid__wrapper(activity.group_id);
                    activity.group_update_connected_status_on_groupinfo(group_num);
                    activity.load_group_member_list(group_num);
                    activity.setupGroupActionButtons();
                }
            });
        }
        catch (Exception ignored)
        {
        }
    }

    static String findOpenGroupPeerPubkey(final String changed_group_id, final long peer_num)
    {
        try
        {
            final GroupInfoActivity activity = open_group_info_activity;
            if ((activity == null) || (changed_group_id == null) || (!changed_group_id.equals(activity.group_id)))
            {
                return null;
            }
            return activity.visible_peer_pubkeys_by_num.get(peer_num);
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    static void removeOpenGroupInfoPeer(final String changed_group_id, final String peer_pubkey, final long peer_num)
    {
        try
        {
            final GroupInfoActivity activity = open_group_info_activity;
            if ((activity == null) || (changed_group_id == null) || (!changed_group_id.equals(activity.group_id)))
            {
                return;
            }
            activity.runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    try
                    {
                        String resolved_pubkey = peer_pubkey;
                        if (((resolved_pubkey == null) || resolved_pubkey.equals("-1") ||
                             (resolved_pubkey.length() < 6)) && (peer_num >= 0))
                        {
                            resolved_pubkey = activity.visible_peer_pubkeys_by_num.get(peer_num);
                        }
                        if ((resolved_pubkey != null) && (!resolved_pubkey.equals("-1")) &&
                            (resolved_pubkey.length() > 1))
                        {
                            orma.deleteFromGroupPeerDB().
                                    group_identifierEq(changed_group_id).
                                    tox_group_peer_pubkeyEq(resolved_pubkey).
                                    execute();
                        }
                        final long group_num = tox_group_by_groupid__wrapper(activity.group_id);
                        activity.load_group_member_list(group_num);
                    }
                    catch (Exception ignored)
                    {
                    }
                }
            });
        }
        catch (Exception ignored)
        {
        }
    }

    private void setupGroupActionButtons()
    {
        if ((group_id == null) || group_id.equals("-1"))
        {
            return;
        }

        if (group_leave_button != null)
        {
            final boolean alreadyLeft = is_group_we_left(group_id);
            group_leave_button.setVisibility(alreadyLeft ? View.GONE : View.VISIBLE);
            group_leave_button.setEnabled(!alreadyLeft && HelperGroup.can_leave_group_now(group_id));
            group_leave_button.setAlpha(group_leave_button.isEnabled() ? 1.0f : 0.55f);
            group_leave_button.setOnClickListener(v -> {
                if (!HelperGroup.can_leave_group_now(group_id))
                {
                    display_toast(HelperGroup.group_leave_unavailable_message(this), false, 0);
                    return;
                }
                ProtectedActionHelper.confirmAndAuthenticate(this, "Leave Group?",
                        "Leave this group? Chat history will stay on this device.",
                        this::leaveGroupAndClose);
            });
        }

        if (group_delete_button != null)
        {
            final boolean alreadyLeft = is_group_we_left(group_id);
            group_delete_button.setVisibility(alreadyLeft ? View.VISIBLE : View.GONE);
            group_delete_button.setEnabled(alreadyLeft);
            group_delete_button.setOnClickListener(v -> {
                if (!is_group_we_left(group_id))
                {
                    display_toast(getString(R.string.group_delete_after_leave_only), false, 0);
                    return;
                }
                ProtectedActionHelper.confirmAndAuthenticate(this, "Delete Group?",
                        "Delete this group including all messages and files? This cannot be undone.",
                        this::deleteGroupAndClose);
            });
        }
    }

    private void setupGroupQuickActions()
    {
        if (group_invite_member_button != null)
        {
            final boolean canInvite = can_invite_to_group();
            group_invite_member_button.setVisibility(canInvite ? View.VISIBLE : View.GONE);
            group_invite_member_button.setOnClickListener(v -> {
                if (!can_invite_to_group())
                {
                    display_toast(getString(R.string.group_invite_not_allowed), false, 0);
                    return;
                }
                Intent intent = new Intent(this, FriendSelectSingleActivity.class);
                intent.putExtra("group_id", group_id);
                intent.putExtra("offline", 1);
                startActivityForResult(intent, SelectFriendSingleActivity_ID);
            });
        }

    }

    private void inviteFriendToCurrentGroup(final String result_friend_pubkey)
    {
        try
        {
            if (!can_invite_to_group())
            {
                display_toast(getString(R.string.group_invite_not_allowed), false, 0);
                return;
            }

            if ((result_friend_pubkey == null) || (result_friend_pubkey.length() != ToxVars.TOX_PUBLIC_KEY_SIZE * 2))
            {
                display_toast(getString(R.string.group_invite_failed), false, 0);
                return;
            }

            long friend_num = tox_friend_by_public_key__wrapper(result_friend_pubkey);
            long group_num = tox_group_by_groupid__wrapper(group_id);
            if ((friend_num < 0) || (group_num < 0))
            {
                display_toast(getString(R.string.group_invite_failed), false, 0);
                return;
            }

            int result = tox_group_invite_friend(group_num, friend_num);
            Log.d(TAG, "inviteFriendToCurrentGroup:tox_group_invite_friend=" + result);
            if (result < 0)
            {
                display_toast(getString(R.string.group_invite_failed), false, 0);
                return;
            }

            update_savedata_file_wrapper();
            display_toast(getString(R.string.group_invite_sent), false, 0);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            display_toast(getString(R.string.group_invite_failed), false, 0);
        }
    }

    private boolean can_invite_to_group()
    {
        return can_self_invite_to_group(group_id);
    }

    private void leaveGroupAndClose()
    {
        try
        {
            if (!HelperGroup.can_leave_group_now(group_id))
            {
                display_toast(HelperGroup.group_leave_unavailable_message(this), false, 0);
                return;
            }
            if (!HelperGroup.leave_group_now(group_id))
            {
                display_toast(HelperGroup.group_leave_unavailable_message(this), false, 0);
                return;
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
            display_toast(HelperGroup.group_leave_unavailable_message(this), false, 0);
            return;
        }
        finish();
    }

    private void deleteGroupAndClose()
    {
        try
        {
            if (!is_group_we_left(group_id))
            {
                display_toast(getString(R.string.group_delete_after_leave_only), false, 0);
                return;
            }
            delete_group_all_files(group_id);
            delete_group_all_messages(group_id);
            delete_group(group_id);
            HelperFriend.add_all_friends_clear_wrapper(0);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        finish();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == MEDIAPICK_GROUP_AVATAR_ID && resultCode == Activity.RESULT_OK)
        {
            save_group_avatar_from_result(data);
        }
        else if (requestCode == SelectFriendSingleActivity_ID && resultCode == Activity.RESULT_OK)
        {
            try
            {
                if ((data != null) && (data.getData() != null) && (data.getData().toString().length() > 2))
                {
                    String selected = data.getData().toString();
                    if (selected.startsWith("0:"))
                    {
                        inviteFriendToCurrentGroup(selected.substring(2));
                    }
                    else
                    {
                        display_toast(getString(R.string.group_invite_failed), false, 0);
                    }
                }
                else
                {
                    display_toast(getString(R.string.group_invite_failed), false, 0);
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
                display_toast(getString(R.string.group_invite_failed), false, 0);
            }
        }
    }

    private void save_group_avatar_from_result(Intent data)
    {
        if ((data == null) || (data.getData() == null) || (group_id == null) || (group_id.equals("-1")))
        {
            return;
        }

        try
        {
            if (!can_update_group_profile())
            {
                display_toast("Only group founders and moderators can update the group photo", true, 0);
                return;
            }

            final Uri uri = data.getData();
            String file_name = get_display_name_from_uri(uri);
            if ((file_name == null) || (file_name.length() == 0))
            {
                file_name = "group_avatar.jpg";
            }

            long file_size = -1;
            try
            {
                DocumentFile documentFile = DocumentFile.fromSingleUri(this.getApplicationContext(), uri);
                file_size = documentFile.length();
            }
            catch (Exception e)
            {
                e.printStackTrace();
                return;
            }

            if ((file_size < 100) || (file_size > 10 * 1024 * 1024))
            {
                return;
            }

            MessageListActivity.outgoing_file_wrapped ofw = copy_outgoing_file_to_sdcard_dir(
                    uri.toString(), file_name, file_size);
            if (ofw == null)
            {
                return;
            }

            Bitmap source = BitmapFactory.decodeFile(ofw.filepath_wrapped + "/" + ofw.filename_wrapped);
            if (source == null)
            {
                return;
            }

            Bitmap out;
            if (need_rotate_image_to_exif(source, ofw.filepath_wrapped + "/" + ofw.filename_wrapped))
            {
                out = scale_bitmap_keep_aspect(
                        rotate_image_to_exif(source, ofw.filepath_wrapped + "/" + ofw.filename_wrapped), 640, 640);
            }
            else
            {
                out = scale_bitmap_keep_aspect(source, 640, 640);
            }

            java.io.File file = new java.io.File(ofw.filepath_wrapped, ofw.filename_wrapped);
            if (!write_group_avatar_bitmap(file, out))
            {
                return;
            }

            try
            {
                source.recycle();
                out.recycle();
            }
            catch (Exception ignored)
            {
            }

            String group_avatar_path = VFS_PREFIX + VFS_FILE_DIR + "/" + group_id.toLowerCase() + "/";
            copy_real_file_to_vfs_file(ofw.filepath_wrapped, ofw.filename_wrapped, group_avatar_path,
                                       GROUP_AVATAR_FILENAME);

            try
            {
                file.delete();
            }
            catch (Exception ignored)
            {
            }

            orma.updateGroupDB().
                    group_identifierEq(group_id.toLowerCase()).
                    avatar_pathname(group_avatar_path).
                    avatar_filename(GROUP_AVATAR_FILENAME).
                    avatar_update_timestamp(System.currentTimeMillis()).
                    execute();

            fill_group_avatar_icon(group_id, this, group_profile_icon, 112);
            update_group_in_friendlist(group_id);
            send_group_profile_update_to_all_peers(group_id);
            display_toast("Group photo updated", true, 0);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private boolean write_group_avatar_bitmap(java.io.File file, Bitmap bitmap)
    {
        if ((file == null) || (bitmap == null))
        {
            return false;
        }

        int quality = 80;
        ByteArrayOutputStream compressed = null;
        try
        {
            while (quality >= 30)
            {
                compressed = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, compressed);
                if (compressed.size() <= GROUP_PROFILE_AVATAR_MAX_BYTE_SIZE)
                {
                    break;
                }
                quality = quality - 10;
            }

            if ((compressed == null) || (compressed.size() < 100) ||
                (compressed.size() > GROUP_PROFILE_AVATAR_MAX_BYTE_SIZE))
            {
                display_toast("Group photo is too large", true, 0);
                return false;
            }

            java.io.FileOutputStream fOut = null;
            try
            {
                fOut = new java.io.FileOutputStream(file);
                compressed.writeTo(fOut);
                fOut.flush();
            }
            finally
            {
                try
                {
                    if (fOut != null)
                    {
                        fOut.close();
                    }
                }
                catch (Exception ignored)
                {
                }
            }
            return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return false;
        }
    }

    private String get_display_name_from_uri(Uri uri)
    {
        String file_name = null;

        try
        {
            DocumentFile documentFile = DocumentFile.fromSingleUri(this.getApplicationContext(), uri);
            if (documentFile != null)
            {
                file_name = documentFile.getName();
            }

            ContentResolver cr = getApplicationContext().getContentResolver();
            Cursor metaCursor = cr.query(uri, null, null, null, null);
            if (metaCursor != null)
            {
                try
                {
                    if (metaCursor.moveToFirst())
                    {
                        for (int j = 0; j < metaCursor.getColumnNames().length; j++)
                        {
                            if (metaCursor.getColumnName(j).equals(DocumentsContract.Document.COLUMN_DISPLAY_NAME))
                            {
                                if ((metaCursor.getString(j) != null) && (metaCursor.getString(j).length() > 0))
                                {
                                    file_name = metaCursor.getString(j);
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

        return file_name;
    }

    private void remove_group_avatar()
    {
        try
        {
            if (!can_update_group_profile())
            {
                display_toast("Only group founders and moderators can update the group photo", true, 0);
                return;
            }

            del_group_avatar(group_id);
            orma.updateGroupDB().
                    group_identifierEq(group_id.toLowerCase()).
                    avatar_pathname(null).
                    avatar_filename(null).
                    avatar_update_timestamp(System.currentTimeMillis()).
                    execute();
            fill_group_avatar_icon(group_id, this, group_profile_icon, 112);
            update_group_in_friendlist(group_id);
            send_group_profile_update_to_all_peers(group_id);
            display_toast("Group photo removed", true, 0);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private boolean can_update_group_profile()
    {
        return can_self_invite_to_group(group_id);
    }

    private void update_group_profile_edit_permissions(final long group_num)
    {
        final boolean can_update = can_self_invite_to_group(group_id);

        try
        {
            group_profile_icon_edit.setVisibility(can_update ? View.VISIBLE : View.GONE);
            group_profile_icon_remove.setVisibility(can_update ? View.VISIBLE : View.GONE);
            this_title.setEnabled(can_update);
        }
        catch (Exception ignored)
        {
        }
    }

    private void group_update_connected_status_on_groupinfo(final long group_num)
    {
        try
        {
            final int is_connected = tox_group_is_connected(group_num);
            if (is_group_we_left(group_id))
            {
                group_connection_status_text.setText("You left the group, but can rejoin it");
                group_reconnect_button.setVisibility(View.VISIBLE);
            }
            else
            {
                group_connection_status_text.setText(NodexaGlobals.TOX_GROUP_CONNECTION_STATUS.value_str(is_connected));
                if (is_connected == NodexaGlobals.TOX_GROUP_CONNECTION_STATUS.TOX_GROUP_CONNECTION_STATUS_CONNECTED.value)
                {
                    group_reconnect_button.setVisibility(View.GONE);
                }
                else
                {
                    group_reconnect_button.setVisibility(View.VISIBLE);
                }
            }
        }
        catch(Exception ignored)
        {
        }
    }

    private void load_group_member_list(final long group_num)
    {
        if (group_members_list_container == null)
        {
            return;
        }

        group_members_list_container.removeAllViews();
        visible_peer_pubkeys_by_num.clear();

        final List<GroupMessageListActivity.group_list_peer> group_peers = new ArrayList<>();
        long online_count = 0;
        long offline_count = 0;
        long displayed_online_count = 0;
        long displayed_offline_count = 0;
        long self_peer_id = -1;

        try
        {
            online_count = tox_group_peer_count(group_num);
            self_peer_id = tox_group_self_get_peer_id(group_num);
            long[] peers = tox_group_get_peerlist(group_num);

            if ((online_count > 0) && (peers != null))
            {
                for (int i = 0; i < online_count; i++)
                {
                    try
                    {
                        long peer_num = peers[i];
                        String peer_pubkey = tox_group_peer_get_public_key(group_num, peer_num);
                        if ((peer_pubkey == null) || (peer_pubkey.equals("-1")) || (peer_pubkey.length() < 6))
                        {
                            continue;
                        }

                        String peer_name = tox_group_peer_get_name(group_num, peer_num);
                        if ((peer_name == null) || (peer_name.length() == 0) || (peer_name.equals("-1")))
                        {
                            peer_name = "Unknown";
                        }

                        int peerrole = ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_OBSERVER.value;
                        try
                        {
                            peerrole = tox_group_peer_get_role(group_num, peer_num);
                        }
                        catch (Exception ignored)
                        {
                        }

                        boolean notification_silent = false;
                        try
                        {
                            GroupPeerDB peer_from_db = (GroupPeerDB) orma.selectFromGroupPeerDB().
                                    group_identifierEq(group_id).
                                    tox_group_peer_pubkeyEq(peer_pubkey).
                                    toList().
                                    get(0);
                            notification_silent = peer_from_db.notification_silent;
                        }
                        catch (Exception ignored)
                        {
                        }

                        GroupMessageListActivity.group_list_peer peer = new GroupMessageListActivity.group_list_peer();
                        peer.peer_pubkey = peer_pubkey;
                        peer.peer_num = peer_num;
                        peer.peer_role = peerrole;
                        peer.peer_name = clean_member_display_name(peer_name);
                        peer.peer_connection_status = tox_group_peer_get_connection_status(group_num, peer_num);
                        peer.self = peer_num == self_peer_id;
                        peer.notification_silent = notification_silent;
                        group_peers.add(peer);
                        visible_peer_pubkeys_by_num.put(peer_num, peer_pubkey);
                        displayed_online_count++;
                    }
                    catch (Exception ignored)
                    {
                    }
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        try
        {
            offline_count = tox_group_offline_peer_count(group_num);
            if (offline_count > 0)
            {
                for (int i = 0; i < GC_MAX_SAVED_PEERS; i++)
                {
                    try
                    {
                        String peer_pubkey = tox_group_savedpeer_get_public_key(group_num, i);
                        if ((peer_pubkey == null) || (peer_pubkey.equals("-1")) || (peer_pubkey.length() < 6))
                        {
                            continue;
                        }

                        GroupPeerDB peer_from_db = null;
                        try
                        {
                            peer_from_db = (GroupPeerDB) orma.selectFromGroupPeerDB().
                                    group_identifierEq(group_id).
                                    tox_group_peer_pubkeyEq(peer_pubkey).
                                    toList().
                                    get(0);
                        }
                        catch (Exception ignored)
                        {
                        }
                        if (peer_from_db == null)
                        {
                            continue;
                        }

                        String peer_name = "offline " + i;
                        int peerrole = ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_USER.value;
                        boolean notification_silent = false;
                        if (peer_from_db != null)
                        {
                            peer_name = peer_from_db.peer_name;
                            if ((peer_name == null) || (peer_name.length() == 0))
                            {
                                peer_name = "Unknown";
                            }
                            peerrole = peer_from_db.Tox_Group_Role;
                            notification_silent = peer_from_db.notification_silent;
                        }

                        GroupMessageListActivity.group_list_peer peer = new GroupMessageListActivity.group_list_peer();
                        peer.peer_pubkey = peer_pubkey;
                        peer.peer_num = i;
                        peer.peer_role = peerrole;
                        peer.peer_name = clean_member_display_name(peer_name);
                        peer.peer_connection_status = ToxVars.TOX_CONNECTION.TOX_CONNECTION_NONE.value;
                        peer.self = false;
                        peer.notification_silent = notification_silent;
                        group_peers.add(peer);
                        displayed_offline_count++;
                    }
                    catch (Exception ignored)
                    {
                    }
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        try
        {
            Collections.sort(group_peers, new Comparator<GroupMessageListActivity.group_list_peer>()
            {
                @Override
                public int compare(GroupMessageListActivity.group_list_peer p1,
                                   GroupMessageListActivity.group_list_peer p2)
                {
                    return p1.peer_name.compareToIgnoreCase(p2.peer_name);
                }
            });
        }
        catch (Exception ignored)
        {
        }

        if (group_members_count_text != null)
        {
            group_members_count_text.setText(displayed_online_count + " online - " + displayed_offline_count + " saved");
        }

        if (group_display_subtitle_text != null)
        {
            group_display_subtitle_text.setText(displayed_online_count + " online - " + displayed_offline_count + " saved offline");
        }

        if (group_peers.isEmpty())
        {
            LinearLayout empty = create_member_row("No members available", ToxVars.TOX_CONNECTION.TOX_CONNECTION_NONE.value,
                                                   false, false, -1, null, -1);
            empty.setEnabled(false);
            group_members_list_container.addView(empty);
            return;
        }

        for (GroupMessageListActivity.group_list_peer peer : group_peers)
        {
            final String peer_pubkey = peer.peer_pubkey;
            LinearLayout row = create_member_row(peer.peer_name, peer.peer_connection_status, peer.self,
                                                 peer.notification_silent, peer.peer_role, peer_pubkey, peer.peer_num);
            row.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View view)
                {
                    Intent intent = new Intent(view.getContext(), GroupPeerInfoActivity.class);
                    intent.putExtra("peer_pubkey", peer_pubkey);
                    intent.putExtra("group_id", group_id);
                    view.getContext().startActivity(intent);
                }
            });
            group_members_list_container.addView(row);
        }
    }

    private LinearLayout create_member_row(final String text, final int connection_status, final boolean self,
                                           final boolean notification_silent, final int peer_role,
                                           final String peer_pubkey, final long peer_num)
    {
        LinearLayout wrapper = new LinearLayout(this);
        LinearLayout.LayoutParams wrapper_params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                                                                                LinearLayout.LayoutParams.WRAP_CONTENT);
        wrapper_params.setMargins(0, 0, 0, dp(8));
        wrapper.setLayoutParams(wrapper_params);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setBackgroundResource(R.drawable.bg_glass_input);
        wrapper.setTag(new MemberRowTag(peer_pubkey, peer_num));

        LinearLayout row = new LinearLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                                                          LinearLayout.LayoutParams.WRAP_CONTENT));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(68));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(20), dp(10), dp(20), dp(10));

        String primary_text = clean_member_display_name(text);
        String peer_meta = get_member_pubkey_hint(peer_pubkey);

        TextView avatar = new TextView(this);
        LinearLayout.LayoutParams avatar_params = new LinearLayout.LayoutParams(dp(44), dp(44));
        avatar_params.rightMargin = dp(14);
        avatar.setLayoutParams(avatar_params);
        avatar.setGravity(Gravity.CENTER);
        avatar.setText(get_member_initial(primary_text));
        avatar.setTextColor(getResources().getColor(R.color.onPrimary));
        avatar.setTextSize(18);
        avatar.setTypeface(Typeface.DEFAULT_BOLD);
        avatar.setBackground(make_oval_drawable(get_member_avatar_color(connection_status, self, notification_silent)));
        row.addView(avatar);

        LinearLayout text_column = new LinearLayout(this);
        text_column.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        text_column.setOrientation(LinearLayout.VERTICAL);
        text_column.setGravity(Gravity.CENTER_VERTICAL);

        TextView primary = new TextView(this);
        primary.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                                                              LinearLayout.LayoutParams.WRAP_CONTENT));
        primary.setEllipsize(android.text.TextUtils.TruncateAt.END);
        primary.setMaxLines(1);
        primary.setText(primary_text);
        primary.setTextColor(getResources().getColor(R.color.onSurface));
        primary.setTextIsSelectable(false);
        primary.setTextSize(16);
        if (self)
        {
            primary.setTypeface(Typeface.DEFAULT_BOLD);
        }
        text_column.addView(primary);

        TextView secondary = new TextView(this);
        secondary.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                                                                LinearLayout.LayoutParams.WRAP_CONTENT));
        secondary.setEllipsize(android.text.TextUtils.TruncateAt.END);
        secondary.setMaxLines(1);
        secondary.setText(get_member_status_text(connection_status, self, notification_silent, peer_meta));
        secondary.setTextColor(getResources().getColor(R.color.onSurfaceVariant));
        secondary.setTextIsSelectable(false);
        secondary.setTextSize(13);
        text_column.addView(secondary);
        row.addView(text_column);

        TextView role_badge = new TextView(this);
        LinearLayout.LayoutParams role_params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                                                                              dp(28));
        role_params.leftMargin = dp(10);
        role_badge.setLayoutParams(role_params);
        role_badge.setGravity(Gravity.CENTER);
        role_badge.setMinWidth(dp(72));
        role_badge.setPadding(dp(10), 0, dp(10), 0);
        role_badge.setText(get_member_role_label(peer_role));
        role_badge.setTextColor(getResources().getColor(R.color.onPrimary));
        role_badge.setTextSize(12);
        role_badge.setTypeface(Typeface.DEFAULT_BOLD);
        role_badge.setBackground(make_rounded_drawable(get_member_role_color(peer_role), dp(14)));
        role_badge.setVisibility(peer_role >= 0 ? View.VISIBLE : View.GONE);
        row.addView(role_badge);

        TextView status_dot = new TextView(this);
        LinearLayout.LayoutParams status_params = new LinearLayout.LayoutParams(dp(10), dp(10));
        status_params.leftMargin = dp(10);
        status_dot.setLayoutParams(status_params);
        status_dot.setBackground(make_oval_drawable(get_member_status_color(connection_status, self, notification_silent)));
        row.addView(status_dot);

        wrapper.addView(row);

        View divider = new View(this);
        LinearLayout.LayoutParams divider_params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
        divider_params.leftMargin = dp(78);
        divider.setLayoutParams(divider_params);
        divider.setBackgroundColor(Color.TRANSPARENT);
        wrapper.addView(divider);

        return wrapper;
    }

    private static class MemberRowTag
    {
        final String peer_pubkey;
        final long peer_num;

        MemberRowTag(final String peer_pubkey, final long peer_num)
        {
            this.peer_pubkey = peer_pubkey;
            this.peer_num = peer_num;
        }
    }

    private void update_group_header_display(final String group_name)
    {
        String display_name = group_name;
        if ((display_name == null) || (display_name.trim().length() == 0) || (display_name.equals("*error*")))
        {
            display_name = getString(R.string.title_activity_groupinfo);
        }

        if (group_display_name_text != null)
        {
            group_display_name_text.setText(display_name);
        }
    }

    private String get_member_status_text(final int connection_status, final boolean self,
                                          final boolean notification_silent, final String peer_meta)
    {
        String status = "Online";
        if (connection_status == ToxVars.TOX_CONNECTION.TOX_CONNECTION_TCP.value)
        {
            status = "Online via TCP";
        }
        else if (connection_status == ToxVars.TOX_CONNECTION.TOX_CONNECTION_NONE.value)
        {
            status = "Saved offline";
        }

        if (self)
        {
            status = "You";
        }
        else if (notification_silent)
        {
            status = status + " - muted";
        }

        if ((peer_meta != null) && (peer_meta.length() > 0))
        {
            status = status + " - " + peer_meta;
        }

        return status;
    }

    private String clean_member_display_name(final String raw_name)
    {
        if (raw_name == null)
        {
            return "Unknown";
        }

        String name = raw_name.replace("_NEW_", "").trim();
        String[] role_prefixes = new String[]{"Founder ", "Moderator ", "User ", "Observer "};
        for (String prefix : role_prefixes)
        {
            if (name.startsWith(prefix))
            {
                name = name.substring(prefix.length()).trim();
                break;
            }
        }

        int meta_start = name.lastIndexOf(" :");
        if (meta_start > 0)
        {
            name = name.substring(0, meta_start).trim();
        }

        if (name.length() == 0)
        {
            return "Unknown";
        }

        return name;
    }

    private String get_member_pubkey_hint(final String peer_pubkey)
    {
        if ((peer_pubkey == null) || (peer_pubkey.length() < 6))
        {
            return "";
        }
        return peer_pubkey.substring(0, 6);
    }

    private String get_member_role_label(final int peer_role)
    {
        if (peer_role < 0)
        {
            return "";
        }
        return ToxVars.Tox_Group_Role.value_str(peer_role);
    }

    private int get_member_role_color(final int peer_role)
    {
        if (peer_role == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_FOUNDER.value)
        {
            return getResources().getColor(R.color.md_green_700);
        }
        else if (peer_role == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_MODERATOR.value)
        {
            return getResources().getColor(R.color.md_green_600);
        }
        else if (peer_role == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_OBSERVER.value)
        {
            return getResources().getColor(R.color.date_bg_color);
        }

        return getResources().getColor(R.color.colorPrimary);
    }

    private String get_member_initial(final String name)
    {
        if (name == null)
        {
            return "?";
        }

        String cleaned_name = name.replace("_NEW_", "").trim();
        for (int i = 0; i < cleaned_name.length(); i++)
        {
            char c = cleaned_name.charAt(i);
            if (Character.isLetterOrDigit(c))
            {
                return ("" + Character.toUpperCase(c));
            }
        }

        return "?";
    }

    private int get_member_avatar_color(final int connection_status, final boolean self, final boolean notification_silent)
    {
        if (self)
        {
            return getResources().getColor(R.color.colorAccent);
        }
        else if (notification_silent)
        {
            return getResources().getColor(R.color.date_bg_color);
        }
        else if (connection_status == ToxVars.TOX_CONNECTION.TOX_CONNECTION_TCP.value)
        {
            return getResources().getColor(R.color.md_grey_300_seperator);
        }
        else if (connection_status == ToxVars.TOX_CONNECTION.TOX_CONNECTION_NONE.value)
        {
            return getResources().getColor(R.color.surfaceVariant);
        }

        return getResources().getColor(R.color.colorPrimary);
    }

    private int get_member_status_color(final int connection_status, final boolean self, final boolean notification_silent)
    {
        if (self)
        {
            return getResources().getColor(R.color.colorAccent);
        }
        else if (notification_silent)
        {
            return getResources().getColor(R.color.date_bg_color);
        }
        else if (connection_status == ToxVars.TOX_CONNECTION.TOX_CONNECTION_TCP.value)
        {
            return getResources().getColor(R.color.md_grey_300_seperator);
        }
        else if (connection_status == ToxVars.TOX_CONNECTION.TOX_CONNECTION_NONE.value)
        {
            return getResources().getColor(R.color.surfaceVariant);
        }

        return getResources().getColor(R.color.colorPrimary);
    }

    private GradientDrawable make_oval_drawable(final int color)
    {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }

    private GradientDrawable make_rounded_drawable(final int color, final int radius)
    {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(final int value)
    {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    static void reload_message_counts(final String group_id)
    {
        try
        {
            Thread t = new Thread()
            {
                @Override
                public void run()
                {
                    String num_str1 = "*ERROR*";
                    String num_str2 = "*ERROR*";
                    try
                    {
                        num_str1 = "" + orma.selectFromGroupMessage().group_identifierEq(group_id).tox_group_peer_pubkeyNotEq(Nodexa_SYSTEM_MESSAGE_PEER_PUBKEY).count();
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }

                    try
                    {
                        num_str2 = "" + orma.selectFromGroupMessage().group_identifierEq(group_id).tox_group_peer_pubkeyEq(
                                Nodexa_SYSTEM_MESSAGE_PEER_PUBKEY).count();
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }

                    final String num_str_1 = num_str1;
                    final String num_str_2 = num_str2;

                    Runnable myRunnable = new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            try
                            {
                                group_num_msgs_text.setText("Non System Messages: " + num_str_1);
                                group_num_system_msgs_text.setText("System Messages: " + num_str_2);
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
            };
            t.start();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        open_group_info_activity = this;
        reload_message_counts(group_id);
        try
        {
            load_group_member_list(tox_group_by_groupid__wrapper(group_id));
        }
        catch (Exception ignored)
        {
        }
    }

    @Override
    protected void onPause()
    {
        if (open_group_info_activity == this)
        {
            open_group_info_activity = null;
        }
        super.onPause();
        // TODO dirty hack, just write "conf title"

        try
        {
            if (can_update_group_profile())
            {
                String group_new_name = this_title.getText().toString();
                if (group_new_name != null)
                {
                    group_new_name = group_new_name.trim();
                    if (group_new_name.length() > 0)
                    {
                        String old_group_name = null;
                        try
                        {
                            old_group_name = orma.selectFromGroupDB().
                                    group_identifierEq(group_id.toLowerCase()).
                                    toList().
                                    get(0).
                                    name;
                        }
                        catch (Exception ignored)
                        {
                        }

                        if ((old_group_name == null) || (!old_group_name.equals(group_new_name)))
                        {
                            orma.updateGroupDB().
                                    group_identifierEq(group_id.toLowerCase()).
                                    name(group_new_name).
                                    avatar_update_timestamp(System.currentTimeMillis()).
                                    execute();
                            update_group_header_display(group_new_name);
                            update_group_in_friendlist(group_id);
                            send_group_profile_update_to_all_peers(group_id);
                        }
                    }
                }
            }
        }
        catch (Exception ignored)
        {
        }

        // Peer limits are intentionally no longer exposed in the Nodexa group info UI.
    }
}
