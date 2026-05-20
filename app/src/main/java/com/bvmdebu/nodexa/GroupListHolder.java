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

import android.app.ProgressDialog;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.Html;
import android.view.ContextThemeWrapper;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.mikepenz.google_material_typeface_library.GoogleMaterial;
import com.mikepenz.iconics.IconicsDrawable;
import com.bvmdebu.sorm.GroupDB;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import static com.bvmdebu.nodexa.FriendListFragment.fl_loading_progressbar;
import static com.bvmdebu.nodexa.HelperFriend.delete_friend_all_files;
import static com.bvmdebu.nodexa.HelperGeneric.update_savedata_file_wrapper;
import static com.bvmdebu.nodexa.HelperGroup.delete_group;
import static com.bvmdebu.nodexa.HelperGroup.delete_group_all_files;
import static com.bvmdebu.nodexa.HelperGroup.delete_group_all_messages;
import static com.bvmdebu.nodexa.HelperGroup.group_identifier_short;
import static com.bvmdebu.nodexa.HelperGroup.is_group_we_left;
import static com.bvmdebu.nodexa.HelperGroup.set_group_group_we_left;
import static com.bvmdebu.nodexa.HelperGroup.tox_group_by_groupid__wrapper;
import static com.bvmdebu.nodexa.MainActivity.context_s;
import static com.bvmdebu.nodexa.MainActivity.main_handler_s;
import static com.bvmdebu.nodexa.MainActivity.tox_group_disconnect;
import static com.bvmdebu.nodexa.MainActivity.tox_group_get_name;
import static com.bvmdebu.nodexa.MainActivity.tox_group_is_connected;
import static com.bvmdebu.nodexa.MainActivity.tox_group_leave;
import static com.bvmdebu.nodexa.MainActivity.tox_group_offline_peer_count;
import static com.bvmdebu.nodexa.MainActivity.tox_group_peer_count;
import static com.bvmdebu.nodexa.NodexaGlobals.FL_NOTIFICATION_ICON_ALPHA_NOT_SELECTED;
import static com.bvmdebu.nodexa.NodexaGlobals.FL_NOTIFICATION_ICON_ALPHA_SELECTED;
import static com.bvmdebu.nodexa.NodexaGlobals.FL_NOTIFICATION_ICON_SIZE_DP_NOT_SELECTED;
import static com.bvmdebu.nodexa.NodexaGlobals.FL_NOTIFICATION_ICON_SIZE_DP_SELECTED;
import static com.bvmdebu.nodexa.NodexaToxService.orma;

public class GroupListHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener
{
    private static final String TAG = "Ndx.GroupLstHldr";

    private GroupDB group;
    private Context context;

    private TextView textView;
    private TextView statusText;
    private TextView unread_count;
    private de.hdodenhof.circleimageview.CircleImageView avatar;
    private ImageView imageView;
    private ImageView imageView2;
    private ImageView f_notification;
    private ImageView f_pin_indicator;
    private ViewGroup f_conf_container_parent;

    synchronized static void remove_progress_dialog()
    {
        try
        {
            fl_loading_progressbar.setVisibility(View.GONE);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public GroupListHolder(View itemView, Context c)
    {
        super(itemView);

        // Log.i(TAG, "FriendListHolder");

        this.context = c;

        f_conf_container_parent = (ViewGroup) itemView.findViewById(R.id.f_conf_container_parent);

        textView = (TextView) itemView.findViewById(R.id.f_name);
        statusText = (TextView) itemView.findViewById(R.id.f_status_message);
        unread_count = (TextView) itemView.findViewById(R.id.f_unread_count);
        avatar = (de.hdodenhof.circleimageview.CircleImageView) itemView.findViewById(R.id.f_avatar_icon);
        imageView = (ImageView) itemView.findViewById(R.id.f_status_icon);
        imageView2 = (ImageView) itemView.findViewById(R.id.f_user_status_icon);
        f_notification = (ImageView) itemView.findViewById(R.id.f_notification);
        f_pin_indicator = (ImageView) itemView.findViewById(R.id.f_pin_indicator);
    }

    public void bindFriendList(GroupDB fl)
    {
        if (fl == null)
        {
            textView.setText("*ERROR*");
            statusText.setText("fl == null");
            return;
        }

        // Log.i(TAG, "bindFriendList:" + fl.tox_conference_number);

        this.group = fl;

        long group_number = tox_group_by_groupid__wrapper(fl.group_identifier);

        itemView.setOnClickListener(this);
        itemView.setOnLongClickListener(this);

        if (fl.notification_silent)
        {
            final Drawable d_notification = new IconicsDrawable(context).
                    icon(GoogleMaterial.Icon.gmd_notifications_off).
                    color(context.getResources().
                            getColor(R.color.icon_colors)).
                    alpha(FL_NOTIFICATION_ICON_ALPHA_NOT_SELECTED).sizeDp(FL_NOTIFICATION_ICON_SIZE_DP_NOT_SELECTED);
            f_notification.setImageDrawable(d_notification);
            f_notification.setVisibility(View.VISIBLE);
            f_notification.setOnClickListener(this);
        }
        else
        {
            f_notification.setVisibility(View.GONE);
        }

        if (ChatListPinHelper.isGroupPinned(context, fl.group_identifier))
        {
            f_pin_indicator.setVisibility(View.VISIBLE);
            f_pin_indicator.setImageDrawable(new IconicsDrawable(context).
                    icon(GoogleMaterial.Icon.gmd_bookmark).
                    color(context.getResources().getColor(R.color.primary)).
                    sizeDp(14));
        }
        else
        {
            f_pin_indicator.setVisibility(View.GONE);
        }

        HelperGeneric.fill_group_avatar_icon(fl.group_identifier, context, avatar, 60);

        try
        {
            long user_count = tox_group_peer_count(fl.tox_group_number);
            long offline_user_count = tox_group_offline_peer_count(fl.tox_group_number);

            if (user_count < 0)
            {
                user_count = 0;
            }

            String peer_num_text_color_text = "";
            String peer_num_text_color_text_end = "";

            statusText.setText(Html.fromHtml("#" + fl.tox_group_number + " "
                                             //
                                             + group_identifier_short(fl.group_identifier, true)
                                             //
                                             + " " + "<b>" + peer_num_text_color_text + "Users:" + user_count + "(" +
                                             offline_user_count + ")" + peer_num_text_color_text_end + "</b>"));
        }
        catch (Exception e)
        {
            e.printStackTrace();
            statusText.setText("#" + fl.tox_group_number);
        }

        try
        {
            if (is_group_we_left(fl.group_identifier))
            {
                imageView.setImageResource(R.drawable.circle_pink);
            }
            else
            {
                if (fl.group_active)
                {
                    if (tox_group_is_connected(tox_group_by_groupid__wrapper(fl.group_identifier)) == NodexaGlobals.TOX_GROUP_CONNECTION_STATUS.TOX_GROUP_CONNECTION_STATUS_CONNECTED.value)
                    {
                        imageView.setImageDrawable(new IconicsDrawable(context).icon(GoogleMaterial.Icon.gmd_done_all).color(context.getResources().getColor(R.color.primary)).sizeDp(12));
                    }
                    else
                    {
                        imageView.setImageDrawable(new IconicsDrawable(context).icon(GoogleMaterial.Icon.gmd_access_time).color(Color.GRAY).sizeDp(12));
                    }
                }
                else
                {
                    imageView.setImageDrawable(new IconicsDrawable(context).icon(GoogleMaterial.Icon.gmd_done).color(Color.GRAY).sizeDp(12));
                }
            }
        }
        catch(Exception ignored)
        {
        }

        String group_title = tox_group_get_name(group_number);
        if (group_title == null)
        {
            group_title = "";
        }
        textView.setText(group_title);

        imageView2.setVisibility(View.INVISIBLE);

        try
        {
            int new_messages_count = orma.selectFromGroupMessage().
                    group_identifierEq(fl.group_identifier.toLowerCase()).is_newEq(true).count();

            if (new_messages_count > 0)
            {
                if (new_messages_count > 99)
                {
                    unread_count.setText("+"); //("∞");
                }
                else
                {
                    unread_count.setText("" + new_messages_count);
                }
                unread_count.setVisibility(View.VISIBLE);
            }
            else
            {
                unread_count.setText("");
                unread_count.setVisibility(View.INVISIBLE);
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();

            unread_count.setText("");
            unread_count.setVisibility(View.INVISIBLE);
        }
    }

    @Override
    public void onClick(View v)
    {
        Log.i(TAG, "onClick");
        try
        {
            if (v.equals(f_notification))
            {
                if (!this.group.notification_silent)
                {
                    this.group.notification_silent = true;
                    orma.updateGroupDB().group_identifierEq(this.group.group_identifier.toLowerCase()).
                            notification_silent(this.group.notification_silent).execute();

                    final Drawable d_notification = new IconicsDrawable(context).
                            icon(GoogleMaterial.Icon.gmd_notifications_off).
                            color(context.getResources().
                                    getColor(R.color.icon_colors)).
                            alpha(FL_NOTIFICATION_ICON_ALPHA_NOT_SELECTED).sizeDp(
                            FL_NOTIFICATION_ICON_SIZE_DP_NOT_SELECTED);
                    f_notification.setImageDrawable(d_notification);
                    f_notification.setVisibility(View.VISIBLE);
                }
                else
                {
                    this.group.notification_silent = false;
                    orma.updateGroupDB().group_identifierEq(this.group.group_identifier.toLowerCase()).
                            notification_silent(this.group.notification_silent).execute();

                    f_notification.setVisibility(View.GONE);
                }
            }
            else
            {
                try
                {
                    fl_loading_progressbar.setVisibility(View.VISIBLE);
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }

                if (this.group.privacy_state == ToxVars.TOX_GROUP_PRIVACY_STATE.TOX_GROUP_PRIVACY_STATE_PUBLIC.value)
                {
                    Intent intent = new Intent(v.getContext(), GroupMessageListActivity.class);
                    intent.putExtra("group_id", this.group.group_identifier);
                    v.getContext().startActivity(intent);
                }
                else
                {
                    Intent intent = new Intent(v.getContext(), GroupMessageListActivity.class);
                    intent.putExtra("group_id", this.group.group_identifier);
                    v.getContext().startActivity(intent);
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Log.i(TAG, "onClick:EE:" + e.getMessage());
        }
    }

    @Override
    public boolean onLongClick(final View v)
    {
        Log.i(TAG, "onLongClick");

        final GroupDB f2 = this.group;

        PopupMenu menu = new PopupMenu(new ContextThemeWrapper(v.getContext(), R.style.GlassPopupMenuTheme), v);
        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener()
        {
            @Override
            public boolean onMenuItemClick(MenuItem item)
            {
                int id = item.getItemId();
                switch (id)
                {
                    case R.id.item_info:
                        // show group info page -----------------
                        Intent intent = new Intent(v.getContext(), GroupInfoActivity.class);
                        intent.putExtra("group_id", f2.group_identifier);
                        v.getContext().startActivity(intent);
                        // show group info page -----------------
                        break;
                    case R.id.item_pin:
                        ChatListPinHelper.setGroupPinned(v.getContext(), f2.group_identifier,
                                                         !ChatListPinHelper.isGroupPinned(v.getContext(),
                                                                                          f2.group_identifier));
                        HelperFriend.add_all_friends_clear_wrapper(0);
                        break;
                    case R.id.item_mute:
                        NodexaToxService.orma.updateGroupDB().group_identifierEq(f2.group_identifier).notification_silent(!f2.notification_silent).execute();
                        HelperFriend.add_all_friends_clear_wrapper(0);
                        break;
                    case R.id.item_clear_chat:
                        ProtectedActionHelper.confirmAndAuthenticate(v.getContext(), "Clear Group Chat?",
                                "Clear all messages in this group chat? This cannot be undone.",
                                () -> HelperGroup.delete_group_all_messages(f2.group_identifier));
                        break;
                    case R.id.item_leave:
                        // leave group -----------------
                        show_confirm_group_leave_dialog(v, f2);
                        // leave group -----------------
                        break;
                    case R.id.item_delete:
                        // delete group -----------------
                        show_confirm_group_del_dialog(v, f2);
                        // delete group -----------------
                        break;
                }
                return true;
            }
        });
        menu.inflate(R.menu.menu_grouplist_item);
        MenuItem leaveItem = menu.getMenu().findItem(R.id.item_leave);
        final boolean alreadyLeft = is_group_we_left(f2.group_identifier);
        if (leaveItem != null)
        {
            leaveItem.setVisible(!alreadyLeft);
            leaveItem.setEnabled(!alreadyLeft && HelperGroup.can_leave_group_now(f2.group_identifier));
        }
        MenuItem deleteItem = menu.getMenu().findItem(R.id.item_delete);
        if (deleteItem != null)
        {
            deleteItem.setVisible(alreadyLeft);
            deleteItem.setEnabled(alreadyLeft);
        }
        menu.getMenu().findItem(R.id.item_pin).setTitle(
                ChatListPinHelper.isGroupPinned(v.getContext(), f2.group_identifier) ?
                R.string.layout___unpin_chat : R.string.layout___pin_chat);
        menu.getMenu().findItem(R.id.item_mute).setTitle(
                f2.notification_silent ? R.string.layout___unmute_notifications : R.string.layout___mute_notifications);

        menu.show();

        return true;

    }

    public void show_confirm_group_leave_dialog(final View view, final GroupDB f2)
    {
        if (!HelperGroup.can_leave_group_now(f2.group_identifier))
        {
            HelperGeneric.display_toast(HelperGroup.group_leave_unavailable_message(view.getContext()), false, 0);
            return;
        }

        ProtectedActionHelper.confirmAndAuthenticate(view.getContext(), "Leave Group?",
                "Leave this group? Chat history will stay on this device.", () -> {
                if (f2.group_identifier != null)
                {
                    if (!HelperGroup.leave_group_now(f2.group_identifier))
                    {
                        HelperGeneric.display_toast(HelperGroup.group_leave_unavailable_message(view.getContext()),
                                                    false, 0);
                        return;
                    }
                }

                Runnable myRunnable2 = new Runnable()
                {
                    @Override
                    public void run()
                    {
                        try
                        {
                            try
                            {
                                if (MainActivity.friend_list_fragment != null)
                                {
                                    // reload friendlist
                                    MainActivity.friend_list_fragment.add_all_friends_clear(0);
                                }
                            }
                            catch (Exception e)
                            {
                                e.printStackTrace();
                            }
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                            Log.i(TAG, "onMenuItemClick:8:EE:" + e.getMessage());
                        }
                    }
                };

                // TODO: use own handler
                if (main_handler_s != null)
                {
                    main_handler_s.post(myRunnable2);
                }
        });
    }

    public void show_confirm_group_del_dialog(final View view, final GroupDB f2)
    {
        if (!is_group_we_left(f2.group_identifier))
        {
            HelperGeneric.display_toast(view.getContext().getString(R.string.group_delete_after_leave_only), false, 0);
            return;
        }

        ProtectedActionHelper.confirmAndAuthenticate(view.getContext(), "Delete Group?",
                "Delete this group including all messages and files? This cannot be undone.", () -> {
                Log.i(TAG, "onMenuItemClick:info:33");
                delete_group_all_files(f2.group_identifier);
                delete_group_all_messages(f2.group_identifier);
                delete_group(f2.group_identifier);
                Log.i(TAG, "onMenuItemClick:info:34");

                Runnable myRunnable2 = new Runnable()
                {
                    @Override
                    public void run()
                    {
                        try
                        {
                            try
                            {
                                if (MainActivity.friend_list_fragment != null)
                                {
                                    // reload friendlist
                                    // TODO: only remove 1 item, don't clear all!! this can crash
                                    MainActivity.friend_list_fragment.add_all_friends_clear(0);
                                }
                            }
                            catch (Exception e)
                            {
                                e.printStackTrace();
                            }
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                            Log.i(TAG, "onMenuItemClick:8:EE:" + e.getMessage());
                        }
                    }
                };

                // TODO: use own handler
                if (main_handler_s != null)
                {
                    main_handler_s.post(myRunnable2);
                }
        });
    }

}
