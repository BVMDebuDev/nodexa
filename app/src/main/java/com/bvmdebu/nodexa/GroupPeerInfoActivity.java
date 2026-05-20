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

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.mikepenz.google_material_typeface_library.GoogleMaterial;
import com.mikepenz.iconics.IconicsDrawable;
import com.bvmdebu.sorm.GroupMessage;
import com.bvmdebu.sorm.GroupPeerDB;

import java.util.Random;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.appcompat.widget.Toolbar;

import static com.bvmdebu.nodexa.HelperGeneric.dp2px;
import static com.bvmdebu.nodexa.HelperGeneric.hash_to_bucket;
import static com.bvmdebu.nodexa.HelperGeneric.long_date_time_format;
import static com.bvmdebu.nodexa.HelperGeneric.update_savedata_file_wrapper;
import static com.bvmdebu.nodexa.HelperGroup.get_group_peernum_from_peer_pubkey;
import static com.bvmdebu.nodexa.HelperGroup.group_notification_silent_peer_get;
import static com.bvmdebu.nodexa.HelperGroup.group_notification_silent_peer_set;
import static com.bvmdebu.nodexa.HelperGroup.insert_into_group_message_db;
import static com.bvmdebu.nodexa.HelperGroup.tox_group_by_groupid__wrapper;
import static com.bvmdebu.nodexa.HelperGroup.tox_group_peer_get_name__wrapper;
import static com.bvmdebu.nodexa.HelperGroup.update_group_in_groupmessagelist;
import static com.bvmdebu.nodexa.HelperGroup.update_group_peer_in_db;
import static com.bvmdebu.nodexa.MainActivity.context_s;
import static com.bvmdebu.nodexa.MainActivity.group_message_list_activity;
import static com.bvmdebu.nodexa.MainActivity.tox_group_mod_kick_peer;
import static com.bvmdebu.nodexa.MainActivity.tox_group_mod_set_role;
import static com.bvmdebu.nodexa.MainActivity.tox_group_peer_get_role;
import static com.bvmdebu.nodexa.MainActivity.tox_group_self_get_peer_id;
import static com.bvmdebu.nodexa.MainActivity.tox_group_self_get_public_key;
import static com.bvmdebu.nodexa.MainActivity.tox_group_self_get_role;
import static com.bvmdebu.nodexa.MainActivity.tox_group_send_custom_private_packet;
import static com.bvmdebu.nodexa.MainActivity.tox_group_send_private_message_by_peerpubkey;
import static com.bvmdebu.nodexa.NodexaGlobals.Nodexa_MSG_TYPE.Nodexa_MSG_TYPE_TEXT;
import static com.bvmdebu.nodexa.NodexaToxService.orma;

public class GroupPeerInfoActivity extends NodexaAppCompatActivity
{
    static final String TAG = "Ndx.GrpPeerInfoActy";
    de.hdodenhof.circleimageview.CircleImageView profile_icon = null;
    TextView peer_toxid = null;
    TextView peer_name = null;
    EditText group_send_private_message = null;
    String peer_pubkey = null;
    TextView group_peerrole_text = null;
    TextView peer_first_join_text = null;
    AppCompatButton group_kickpeer_button = null;
    AppCompatButton group_notification_silent_button = null;
    AppCompatSpinner group_peerrole_select = null;
    String group_id = null;
    private String[] tox_ngc_group_role_items;
    private AppCompatButton group_peerrole_set_button = null;
    private View group_peerrole_controls_card = null;
    private long group_num = -1;
    private long peer_num = -1;
    private int peer_role = ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_USER.value;
    private int self_role = ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_USER.value;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        MainApplication.applyThemeToActivity(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_peer_info);

        Intent intent = getIntent();
        peer_pubkey = intent.getStringExtra("peer_pubkey");
        group_id = intent.getStringExtra("group_id");
        group_num = tox_group_by_groupid__wrapper(group_id);
        peer_num = get_group_peernum_from_peer_pubkey(group_id, peer_pubkey);
        try
        {
            self_role = tox_group_self_get_role(group_num);
        }
        catch (Exception ignored)
        {
        }

        profile_icon = (de.hdodenhof.circleimageview.CircleImageView) findViewById(R.id.pi_profile_icon);
        peer_toxid = (TextView) findViewById(R.id.pi_toxprvkey_textview);
        peer_name = (TextView) findViewById(R.id.pi_nick_text);
        group_peerrole_text = (TextView) findViewById(R.id.group_peerrole_text);
        group_send_private_message = (EditText) findViewById(R.id.group_send_private_message);
        group_kickpeer_button = findViewById(R.id.group_kickpeer_button);
        group_notification_silent_button = findViewById(R.id.group_notification_silent_button);
        group_peerrole_select = findViewById(R.id.group_peerrole_select);
        group_peerrole_set_button = findViewById(R.id.group_peerrole_set_button);
        group_peerrole_controls_card = findViewById(R.id.group_peerrole_controls_card);
        peer_first_join_text = findViewById(R.id.peer_first_join_text);

        this.tox_ngc_group_role_items = getRoleItemsForSelfRole(self_role);
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                                                                tox_ngc_group_role_items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        group_peerrole_select.setAdapter(adapter);

        group_peerrole_select.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener()
        {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id)
            {
                Log.i(TAG, "selected_new_role:" + parent.getItemAtPosition(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent)
            {

            }
        });

        group_peerrole_set_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                try
                {
                    String role_str = (String) group_peerrole_select.getSelectedItem();
                    int new_role = ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_USER.value;
                    if (role_str.equals("Moderator"))
                    {
                        new_role = ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_MODERATOR.value;
                    }
                    else if (role_str.equals("User"))
                    {
                        new_role = ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_USER.value;
                    }
                    else if (role_str.equals("Observer"))
                    {
                        new_role = ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_OBSERVER.value;
                    }
                    else
                    {
                        // nothing valid selected
                        return;
                    }

                    if (!canModeratePeer(peer_role) || !canSetRole(new_role))
                    {
                        Toast.makeText(GroupPeerInfoActivity.this, "You cannot change this peer role", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    peer_num = get_group_peernum_from_peer_pubkey(group_id, peer_pubkey);
                    if (peer_num < 0)
                    {
                        Toast.makeText(GroupPeerInfoActivity.this, "Peer is not online in this group", Toast.LENGTH_SHORT).show();
                        refreshModerationControls();
                        return;
                    }

                    int result = tox_group_mod_set_role(group_num, peer_num, new_role);
                    Log.i(TAG, "setting new role to: " + new_role + " result=" + result);
                    update_savedata_file_wrapper();

                    if (result == 1)
                    {
                        peer_role = new_role;
                        update_group_peer_in_db(group_num, group_id, peer_num, peer_pubkey, new_role);
                        update_group_in_groupmessagelist(group_id);
                        group_peerrole_text.setText(ToxVars.Tox_Group_Role.value_str(peer_role));
                        setRoleSpinnerSelection(peer_role);
                        refreshModerationControls();
                        Toast.makeText(GroupPeerInfoActivity.this, "Role updated", Toast.LENGTH_SHORT).show();
                    }
                    else
                    {
                        Toast.makeText(GroupPeerInfoActivity.this, "Role change failed", Toast.LENGTH_SHORT).show();
                    }
                }
                catch (Exception ignored)
                {
                }
            }
        });

        boolean notification_silent = group_notification_silent_peer_get(group_id, peer_pubkey);
        if (notification_silent) {
            group_notification_silent_button.setText("Unmute notifications");
        } else {
            group_notification_silent_button.setText("Mute notifications");
        }
        group_notification_silent_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                try
                {
                    boolean notification_silent1 = group_notification_silent_peer_get(group_id, peer_pubkey);
                    group_notification_silent_peer_set(group_id, peer_pubkey, !notification_silent1);
                    if (!notification_silent1) {
                        group_notification_silent_button.setText("Unmute notifications");
                    } else {
                        group_notification_silent_button.setText("Mute notifications");
                    }
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        });


        group_kickpeer_button.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                try
                {
                    if (!canModeratePeer(peer_role))
                    {
                        Toast.makeText(GroupPeerInfoActivity.this, "You cannot remove this peer", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    peer_num = get_group_peernum_from_peer_pubkey(group_id, peer_pubkey);
                    if (peer_num < 0)
                    {
                        Toast.makeText(GroupPeerInfoActivity.this, "Peer is not online in this group", Toast.LENGTH_SHORT).show();
                        refreshModerationControls();
                        return;
                    }

                    int result = tox_group_mod_kick_peer(group_num, peer_num);
                    Log.i(TAG, "kicking peer. result=" + result);
                    update_savedata_file_wrapper();
                    if (result == 1)
                    {
                        update_group_peer_in_db(group_num, group_id, peer_num, peer_pubkey,
                                                ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_OBSERVER.value);
                        update_group_in_groupmessagelist(group_id);
                        Toast.makeText(GroupPeerInfoActivity.this, "Peer removed", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                    else
                    {
                        Toast.makeText(GroupPeerInfoActivity.this, "Remove failed", Toast.LENGTH_SHORT).show();
                    }
                }
                catch (Exception ignored)
                {
                }
            }
        });

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        try
        {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Group Peer");
            toolbar.setNavigationOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View view)
                {
                    finish();
                }
            });
        }
        catch (Exception ignored)
        {
        }

        final Drawable d1 = new IconicsDrawable(this).icon(GoogleMaterial.Icon.gmd_face).color(
                getResources().getColor(R.color.colorPrimaryDark)).sizeDp(200);
        profile_icon.setImageDrawable(d1);

        String peer_name_txt = tox_group_peer_get_name__wrapper(group_id, peer_pubkey);

        if ((peer_name_txt == null) || (peer_name_txt.equals("")) || (peer_name_txt.equals("-1")))
        {
            peer_name_txt = "Unknown";
        }

        peer_toxid.setText(peer_pubkey);
        peer_name.setText(peer_name_txt);

        peer_first_join_text.setText("unknown");
        try
        {
           GroupPeerDB peer_from_db = (GroupPeerDB) orma.selectFromGroupPeerDB().group_identifierEq(group_id).
                    tox_group_peer_pubkeyEq(peer_pubkey).toList().get(0);
            peer_first_join_text.setText(long_date_time_format(peer_from_db.first_join_timestamp));
            peer_role = peer_from_db.Tox_Group_Role;
            group_peerrole_text.setText(ToxVars.Tox_Group_Role.value_str(peer_role));
            setRoleSpinnerSelection(peer_role);
        }
        catch (Exception e)
        {
        }

        try
        {
            peer_num = get_group_peernum_from_peer_pubkey(group_id, peer_pubkey);
            peer_role = tox_group_peer_get_role(group_num, peer_num);
            group_peerrole_text.setText(ToxVars.Tox_Group_Role.value_str(peer_role));
            setRoleSpinnerSelection(peer_role);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        refreshModerationControls();

        try
        {
            int peer_color_fg = getResources().getColor(R.color.colorPrimaryDark);
            int peer_color_bg = ChatColors.get_shade(
                    ChatColors.PeerAvatarColors[hash_to_bucket(peer_pubkey, ChatColors.get_size())], peer_pubkey);

            final Drawable smiley_face = new IconicsDrawable(context_s).icon(
                    GoogleMaterial.Icon.gmd_sentiment_satisfied).backgroundColor(Color.TRANSPARENT).color(
                    peer_color_fg).sizeDp(70);

            profile_icon.setPadding((int) dp2px(0), (int) dp2px(0), (int) dp2px(0), (int) dp2px(0));
            profile_icon.setImageDrawable(smiley_face);

            // we need to do the rounded corner background manually here, to change the color ---------------
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(peer_color_bg);
            profile_icon.setBackground(shape);
            // we need to do the rounded corner background manually here, to change the color ---------------

        }
        catch (Exception e2)
        {
            e2.printStackTrace();
        }
    }

    private String[] getRoleItemsForSelfRole(final int role)
    {
        if (role == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_FOUNDER.value)
        {
            return new String[]{"---", "Moderator", "User", "Observer"};
        }
        else if (role == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_MODERATOR.value)
        {
            return new String[]{"---", "User", "Observer"};
        }
        return new String[]{"---"};
    }

    private boolean isSelfPeer()
    {
        try
        {
            String self_pubkey = tox_group_self_get_public_key(group_num);
            if ((self_pubkey != null) && self_pubkey.equalsIgnoreCase(peer_pubkey))
            {
                return true;
            }
        }
        catch (Exception ignored)
        {
        }

        try
        {
            return (peer_num >= 0) && (tox_group_self_get_peer_id(group_num) == peer_num);
        }
        catch (Exception ignored)
        {
            return false;
        }
    }

    private boolean canModeratePeer(final int targetRole)
    {
        if ((group_num < 0) || (peer_num < 0) || isSelfPeer())
        {
            return false;
        }

        if (self_role == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_FOUNDER.value)
        {
            return targetRole != ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_FOUNDER.value;
        }
        else if (self_role == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_MODERATOR.value)
        {
            return (targetRole == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_USER.value) ||
                   (targetRole == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_OBSERVER.value);
        }

        return false;
    }

    private boolean canSetRole(final int newRole)
    {
        if (newRole == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_FOUNDER.value)
        {
            return false;
        }

        if (self_role == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_FOUNDER.value)
        {
            return true;
        }

        return (self_role == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_MODERATOR.value) &&
               ((newRole == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_USER.value) ||
                (newRole == ToxVars.Tox_Group_Role.TOX_GROUP_ROLE_OBSERVER.value));
    }

    private void setRoleSpinnerSelection(final int role)
    {
        if (group_peerrole_select == null)
        {
            return;
        }

        for (int i = 0; i < tox_ngc_group_role_items.length; i++)
        {
            if (tox_ngc_group_role_items[i].equals(ToxVars.Tox_Group_Role.value_str(role)))
            {
                group_peerrole_select.setSelection(i);
                return;
            }
        }
        group_peerrole_select.setSelection(0);
    }

    private void refreshModerationControls()
    {
        try
        {
            peer_num = get_group_peernum_from_peer_pubkey(group_id, peer_pubkey);
        }
        catch (Exception ignored)
        {
            peer_num = -1;
        }

        boolean canModerate = canModeratePeer(peer_role);
        if (group_peerrole_controls_card != null)
        {
            group_peerrole_controls_card.setVisibility(canModerate ? View.VISIBLE : View.GONE);
        }
        if (group_peerrole_select != null)
        {
            group_peerrole_select.setEnabled(canModerate);
        }
        if (group_peerrole_set_button != null)
        {
            group_peerrole_set_button.setEnabled(canModerate);
        }
        if (group_kickpeer_button != null)
        {
            group_kickpeer_button.setEnabled(canModerate);
        }
    }

    @Override
    protected void onPause()
    {
        super.onPause();

        try
        {
            String private_message_text = group_send_private_message.getText().toString();
            if (private_message_text != null)
            {
                if (private_message_text.length() > 0)
                {
                    int res = tox_group_send_private_message_by_peerpubkey(tox_group_by_groupid__wrapper(group_id),
                                                                           peer_pubkey, 0, private_message_text);
                    Log.i(TAG, "onPause:tox_group_send_private_message_by_peerpubkey:res=" + res);

                    if (res == 0)
                    {
                        GroupMessage m = new GroupMessage();
                        m.is_new = false; // own messages are always "not new"
                        m.tox_group_peer_pubkey = tox_group_self_get_public_key(
                                tox_group_by_groupid__wrapper(group_id)).toUpperCase();
                        m.direction = 1; // msg sent
                        m.TOX_MESSAGE_TYPE = 0;
                        m.read = true; // !!!! there is not "read status" with conferences in Tox !!!!
                        m.tox_group_peername = null;
                        m.sent_privately_to_tox_group_peer_pubkey = peer_pubkey;
                        m.private_message = 1;
                        m.group_identifier = group_id;
                        m.Nodexa_MESSAGE_TYPE = Nodexa_MSG_TYPE_TEXT.value;
                        m.sent_timestamp = System.currentTimeMillis();
                        m.rcvd_timestamp = System.currentTimeMillis(); // since we do not have anything better assume "now"
                        m.text = private_message_text;
                        m.was_synced = false;
                        m.Nodexa_SYNC_TYPE = NodexaGlobals.Nodexa_SYNC_TYPE.Nodexa_SYNC_TYPE_NONE.value;

                        insert_into_group_message_db(m, true);
                    }
                }
            }
        }
        catch (Exception ignored)
        {
        }
    }

    @Override
    protected void onResume()
    {
        super.onResume();
    }
}
