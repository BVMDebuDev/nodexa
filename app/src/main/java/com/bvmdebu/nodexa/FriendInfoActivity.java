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
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.mikepenz.google_material_typeface_library.GoogleMaterial;
import com.mikepenz.iconics.IconicsDrawable;
import com.bvmdebu.sorm.FriendList;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import static com.bvmdebu.nodexa.HelperFriend.main_get_friend;
import static com.bvmdebu.nodexa.HelperFriend.tox_friend_by_public_key__wrapper;
import static com.bvmdebu.nodexa.HelperFriend.tox_friend_get_public_key__wrapper;
import static com.bvmdebu.nodexa.HelperGeneric.get_vfs_image_filename_friend_avatar;
import static com.bvmdebu.nodexa.HelperGeneric.is_nightmode_active;
import static com.bvmdebu.nodexa.HelperGeneric.put_vfs_image_on_imageview_real;
import static com.bvmdebu.nodexa.HelperRelay.get_relay_for_friend;
import static com.bvmdebu.nodexa.HelperRelay.remove_friend_relay_in_db;
import static com.bvmdebu.nodexa.MainActivity.friend_list_fragment;
import static com.bvmdebu.nodexa.MainActivity.main_handler_s;
import static com.bvmdebu.nodexa.NodexaToxService.orma;

public class FriendInfoActivity extends NodexaAppCompatActivity
{
    static final String TAG = "Ndx.FriendInfoActy";
    de.hdodenhof.circleimageview.CircleImageView profile_icon = null;
    TextView mytoxid = null;
    TextView mynick = null;
    TextView mystatus_message = null;
    TextView friend_presence_text = null;
    EditText alias_text = null;
    TextView fi_relay_pubkey_textview = null;
    TextView fi_relay_text = null;
    TextView friend_num_msgs_text = null;
    Button remove_friend_relay_button = null;
    TextView fi_pushurl_textview = null;
    TextView fi_pushurl_text = null;
    Button remove_friend_pushurl_button = null;
    Button block_friend_button = null;
    Button delete_friend_button = null;
    String friend_pubkey = null;

    long friendnum = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friendinfo);

        Intent intent = getIntent();
        friendnum = intent.getLongExtra("friendnum", -1);
        friend_pubkey = intent.getStringExtra("friend_pubkey");
        if (friend_pubkey == null && friendnum != -1)
        {
            friend_pubkey = tox_friend_get_public_key__wrapper(friendnum);
        }
        else if (friend_pubkey != null && friendnum == -1)
        {
            friendnum = tox_friend_by_public_key__wrapper(friend_pubkey);
        }

        profile_icon = (de.hdodenhof.circleimageview.CircleImageView) findViewById(R.id.fi_profile_icon);
        mytoxid = (TextView) findViewById(R.id.fi_toxprvkey_textview);
        mynick = (TextView) findViewById(R.id.fi_nick_text);
        mystatus_message = (TextView) findViewById(R.id.fi_status_message_text);
        friend_presence_text = (TextView) findViewById(R.id.fi_friend_presence_text);
        alias_text = (EditText) findViewById(R.id.fi_alias_text);
        fi_relay_pubkey_textview = (TextView) findViewById(R.id.fi_relay_pubkey_textview);
        fi_relay_text = (TextView) findViewById(R.id.fi_relay_text);
        remove_friend_relay_button = (Button) findViewById(R.id.remove_friend_relay_button);
        fi_pushurl_textview = (TextView) findViewById(R.id.fi_pushurl_textview);
        fi_pushurl_text = (TextView) findViewById(R.id.fi_pushurl_text);
        remove_friend_pushurl_button = (Button) findViewById(R.id.remove_friend_pushurl_button);
        friend_num_msgs_text = (TextView) findViewById(R.id.friend_num_msgs_text);
        block_friend_button = (Button) findViewById(R.id.fi_block_friend_button);
        delete_friend_button = (Button) findViewById(R.id.fi_delete_friend_button);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        mytoxid.setText("*error*");
        mynick.setText("*error*");
        mystatus_message.setText("*error*");
        friend_presence_text.setText("Offline");

        alias_text.setText("");

        try
        {
            alias_text.setText(orma.selectFromFriendList().
                    tox_public_key_stringEq(friend_pubkey).
                    toList().get(0).alias_name);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        String friend_relay_pubkey = get_relay_for_friend(friend_pubkey);

        fi_relay_pubkey_textview.setText("");

        try
        {
            if (friend_relay_pubkey == null)
            {
                fi_relay_text.setVisibility(View.GONE);
                fi_relay_pubkey_textview.setVisibility(View.GONE);
                remove_friend_relay_button.setVisibility(View.GONE);
            }
            else
            {
                fi_relay_text.setVisibility(View.VISIBLE);
                fi_relay_pubkey_textview.setVisibility(View.VISIBLE);
                fi_relay_pubkey_textview.setText(friend_relay_pubkey);

                remove_friend_relay_button.setText("remove Friends Relay");
                remove_friend_relay_button.setOnClickListener(new View.OnClickListener()
                {
                    @Override
                    public void onClick(View v)
                    {
                        try
                        {
                            remove_friend_relay_in_db(friend_pubkey);
                            remove_friend_relay_button.setVisibility(View.GONE);
                            fi_relay_text.setVisibility(View.GONE);
                            fi_relay_pubkey_textview.setVisibility(View.GONE);
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                        }

                        // update friendlist on screen
                        try
                        {
                            friend_list_fragment.add_all_friends_clear(0);
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                        }

                    }
                });
                remove_friend_relay_button.setVisibility(View.VISIBLE);
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        fi_pushurl_text.setVisibility(View.GONE);
        fi_pushurl_textview.setVisibility(View.GONE);
        remove_friend_pushurl_button.setVisibility(View.GONE);

        final Drawable d1 = new IconicsDrawable(this).icon(GoogleMaterial.Icon.gmd_face).color(
                getResources().getColor(R.color.colorPrimaryDark)).sizeDp(200);
        profile_icon.setImageDrawable(d1);

        try
        {
            final long friendnum_ = friendnum;
            Thread t = new Thread()
            {
                @Override
                public void run()
                {
                    try
                    {
                        final FriendList f = (FriendList) orma.selectFromFriendList().tox_public_key_stringEq(
                                tox_friend_get_public_key__wrapper(friendnum_)).toList().get(0);

                        Runnable myRunnable = new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                try
                                {
                                    String pubkey_temp = f.tox_public_key_string;
                                    String color_pkey = "<font color=\"#331bc5\">";
                                    String ec = "</font>";

                                    if (is_nightmode_active(FriendInfoActivity.this))
                                    {
                                        color_pkey = "<font color=\"#8affffff\">";
                                    }

                                    mytoxid.setText(Html.fromHtml(color_pkey + pubkey_temp + ec));

                                    mynick.setText(f.name);
                                    mystatus_message.setText(f.status_message);
                                    updateFriendPresence(f);
                                }
                                catch (Exception e)
                                {
                                    e.printStackTrace();
                                    Log.i(TAG, "CALL:start:EE:" + e.getMessage());
                                }
                            }
                        };
                        main_handler_s.post(myRunnable);
                    }
                    catch (Exception e2)
                    {
                        e2.printStackTrace();
                    }
                }
            };
            t.start();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }


        try
        {
            String fname = get_vfs_image_filename_friend_avatar(friendnum);
            // Log.i(TAG, "fname=" + fname);
            if (fname != null)
            {
                put_vfs_image_on_imageview_real(this, profile_icon, d1, fname, false, true, main_get_friend(friendnum));
            }
            else
            {
                profile_icon.setImageDrawable(HelperGeneric.get_default_avatar_drawable(this, 200));
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Log.i(TAG, "EE2:" + e.getMessage());
        }

        setupFriendActionButtons();

    }

    private void setupFriendActionButtons()
    {
        if ((friend_pubkey == null) || (block_friend_button == null) || (delete_friend_button == null))
        {
            return;
        }

        updateBlockFriendButton();

        block_friend_button.setOnClickListener(v -> {
            if (HelperFriend.is_blocked_friend(friend_pubkey))
            {
                HelperFriend.unblock_friend(friend_pubkey);
            }
            else
            {
                HelperFriend.block_friend(friend_pubkey);
            }
            HelperFriend.add_all_friends_clear_wrapper(0);
            updateBlockFriendButton();
        });

        delete_friend_button.setOnClickListener(v ->
                ProtectedActionHelper.confirmAndAuthenticate(this, "Delete Friend?",
                        "Delete this friend and all messages? This cannot be undone.", this::deleteFriendAndClose));
    }

    private void updateBlockFriendButton()
    {
        if (block_friend_button == null)
        {
            return;
        }

        block_friend_button.setText(HelperFriend.is_blocked_friend(friend_pubkey) ?
                                    R.string.layout___unblock_friend : R.string.layout___block_friend);
    }

    private void deleteFriendAndClose()
    {
        try
        {
            long friendNumber = tox_friend_by_public_key__wrapper(friend_pubkey);
            if (friendNumber != -1)
            {
                MainActivity.tox_friend_delete(friendNumber);
            }
            HelperFriend.delete_friend(friend_pubkey);
            HelperFriend.delete_friend_all_messages(friend_pubkey);
            HelperFriend.add_all_friends_clear_wrapper(0);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        finish();
    }

    private void updateFriendPresence(FriendList friend)
    {
        if ((friend_presence_text == null) || (friend == null))
        {
            return;
        }

        if (friend.TOX_CONNECTION_real == 0)
        {
            friend_presence_text.setText("Offline");
            friend_presence_text.setTextColor(getResources().getColor(R.color.onSurfaceVariant));
        }
        else if (friend.TOX_USER_STATUS == 1)
        {
            friend_presence_text.setText("Away");
            friend_presence_text.setTextColor(Color.parseColor("#FFA500"));
        }
        else if (friend.TOX_USER_STATUS == 2)
        {
            friend_presence_text.setText("Busy");
            friend_presence_text.setTextColor(Color.RED);
        }
        else
        {
            friend_presence_text.setText("Available");
            friend_presence_text.setTextColor(getResources().getColor(R.color.md_green_600));
        }
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        Thread t = new Thread()
        {
            @Override
            public void run()
            {
                String num_str1 = "*ERROR*";
                try
                {
                    num_str1 = "" + orma.selectFromMessage().
                    tox_friendpubkeyEq(friend_pubkey).count();
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }

                final String num_str_1 = num_str1;

                Runnable myRunnable = new Runnable()
                {
                    @Override
                    public void run()
                    {
                        try
                        {
                            friend_num_msgs_text.setText("Messages: " + num_str_1);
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

    @Override
    protected void onPause()
    {
        super.onPause();
        // TODO dirty hack, just write "alias"

        try
        {
            String alias_name = alias_text.getText().toString();
            if (alias_name != null)
            {
                if (alias_name.length() > 0)
                {
                    orma.updateFriendList().
                            tox_public_key_stringEq(friend_pubkey).
                            alias_name(alias_name).execute();
                }
                else
                {
                    orma.updateFriendList().
                            tox_public_key_stringEq(friend_pubkey).
                            alias_name("").execute();
                }
            }
            else
            {
                orma.updateFriendList().
                        tox_public_key_stringEq(friend_pubkey).
                        alias_name("").execute();
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
            try
            {
            }
            catch (Exception e1)
            {
                e1.printStackTrace();
                orma.updateFriendList().
                        tox_public_key_stringEq(friend_pubkey).
                        alias_name("").execute();
            }
        }
    }
}
