package com.bvmdebu.nodexa;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.ContextThemeWrapper;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mikepenz.google_material_typeface_library.GoogleMaterial;
import com.mikepenz.iconics.IconicsDrawable;
import com.bvmdebu.sorm.FriendList;

import androidx.recyclerview.widget.RecyclerView;

import static com.bvmdebu.nodexa.HelperFriend.tox_friend_by_public_key__wrapper;
import static com.bvmdebu.nodexa.HelperGeneric.dp2px;
import static com.bvmdebu.nodexa.NodexaToxService.orma;

public class FriendListHolder extends RecyclerView.ViewHolder
{
    private static final String TAG = "FriendListHolder";
    public TextView textView;
    public TextView statusText;
    public TextView unread_count;
    public de.hdodenhof.circleimageview.CircleImageView avatar;
    public ImageView f_status_icon;
    public ImageView f_user_status_icon;
    public ImageView f_notification;
    public ImageView f_pin_indicator;
    public ImageView f_relay_icon;
    public TextView f_ip_addr_text;
    public TextView f_last_online_timestamp;
    public Context context;
    public FriendList fl;
    public View outside_friend_info_container;
    public ViewGroup f_status_container;
    public ViewGroup f_status_info_container;

    public FriendListHolder(View itemView, Context c)
    {
        super(itemView);
        this.context = c;
        outside_friend_info_container = itemView.findViewById(R.id.outside_friend_info_container);
        textView = (TextView) itemView.findViewById(R.id.f_name);
        statusText = (TextView) itemView.findViewById(R.id.f_status_message);
        unread_count = (TextView) itemView.findViewById(R.id.f_unread_count);
        avatar = (de.hdodenhof.circleimageview.CircleImageView) itemView.findViewById(R.id.f_avatar_icon);
        f_status_icon = (ImageView) itemView.findViewById(R.id.f_status_icon);
        f_user_status_icon = (ImageView) itemView.findViewById(R.id.f_user_status_icon);
        f_notification = (ImageView) itemView.findViewById(R.id.f_notification);
        f_pin_indicator = (ImageView) itemView.findViewById(R.id.f_pin_indicator);
        f_relay_icon = (ImageView) itemView.findViewById(R.id.f_relay_icon);
        f_ip_addr_text = (TextView) itemView.findViewById(R.id.f_ip_addr_text);
        f_last_online_timestamp = (TextView) itemView.findViewById(R.id.f_last_online_timestamp);
        f_status_container = (ViewGroup) itemView.findViewById(R.id.f_status_container);
        f_status_info_container = (ViewGroup) itemView.findViewById(R.id.f_status_info_container);
    }

    public static void remove_progress_dialog()
    {
    }

    public void bindFriendList(FriendList fl)
    {
        this.fl = fl;

        // Guard: if fl is null (called from FriendlistAdapter error path), hide this item
        if (fl == null)
        {
            itemView.setVisibility(View.GONE);
            return;
        }
        itemView.setVisibility(View.VISIBLE);

        itemView.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(v.getContext(), MessageListActivity.class);
                intent.putExtra("friend_pubkey", fl.tox_public_key_string);
                v.getContext().startActivity(intent);
            }
        });

        itemView.setOnLongClickListener(new View.OnLongClickListener()
        {
            @Override
            public boolean onLongClick(final View v)
            {
                final FriendList f2 = fl;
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
                                Intent intent = new Intent(v.getContext(), FriendInfoActivity.class);
                                intent.putExtra("friend_pubkey", f2.tox_public_key_string);
                                v.getContext().startActivity(intent);
                                break;
                            case R.id.item_pin:
                                int newSort = (f2.sort >= 1000) ? 0 : 1000;
                                NodexaToxService.orma.updateFriendList().tox_public_key_stringEq(f2.tox_public_key_string).sort(newSort).execute();
                                HelperFriend.add_all_friends_clear_wrapper(0);
                                break;
                            case R.id.item_mute:
                                NodexaToxService.orma.updateFriendList().tox_public_key_stringEq(f2.tox_public_key_string).notification_silent(!f2.notification_silent).execute();
                                HelperFriend.add_all_friends_clear_wrapper(0);
                                break;
                            case R.id.item_clear_chat:
                                ProtectedActionHelper.confirmAndAuthenticate(v.getContext(), "Clear Chat?",
                                        "Clear all messages in this chat? This cannot be undone.",
                                        () -> HelperFriend.delete_friend_all_messages(f2.tox_public_key_string));
                                break;
                            case R.id.item_block:
                                if (HelperFriend.is_blocked_friend(f2.tox_public_key_string))
                                {
                                    HelperFriend.unblock_friend(f2.tox_public_key_string);
                                }
                                else
                                {
                                    HelperFriend.block_friend(f2.tox_public_key_string);
                                }
                                HelperFriend.add_all_friends_clear_wrapper(0);
                                break;
                            case R.id.item_delete:
                                ProtectedActionHelper.confirmAndAuthenticate(v.getContext(), "Delete Friend?",
                                        "Delete this friend and all messages? This cannot be undone.", () -> {
                                    final long fn = tox_friend_by_public_key__wrapper(f2.tox_public_key_string);
                                    if (fn != -1) MainActivity.tox_friend_delete(fn);
                                    HelperFriend.delete_friend(f2.tox_public_key_string);
                                    HelperFriend.delete_friend_all_messages(f2.tox_public_key_string);
                                    HelperFriend.add_all_friends_clear_wrapper(0);
                                });
                                break;
                        }
                        return true;
                    }
                });
                menu.inflate(R.menu.menu_friendlist_item);
                menu.getMenu().findItem(R.id.item_pin).setTitle(
                        ChatListPinHelper.isFriendPinned(f2) ? R.string.layout___unpin_chat : R.string.layout___pin_chat);
                menu.getMenu().findItem(R.id.item_mute).setTitle(
                        f2.notification_silent ? R.string.layout___unmute_notifications : R.string.layout___mute_notifications);
                menu.getMenu().findItem(R.id.item_block).setTitle(
                        HelperFriend.is_blocked_friend(f2.tox_public_key_string) ?
                        R.string.layout___unblock_friend : R.string.layout___block_friend);
                menu.show();
                return true;
            }
        });

        textView.setText(fl.name);
        if (fl.alias_name != null && !fl.alias_name.isEmpty())
        {
            textView.setText(fl.alias_name);
        }

        long friendnum_to_use = tox_friend_by_public_key__wrapper(fl.tox_public_key_string);
        if (HelperGeneric.typing_friends.containsKey(friendnum_to_use))
        {
            statusText.setText("typing...");
            statusText.setTextColor(context.getResources().getColor(R.color.primary));
            statusText.setCompoundDrawablesWithIntrinsicBounds(new IconicsDrawable(context).icon(GoogleMaterial.Icon.gmd_keyboard).color(context.getResources().getColor(R.color.primary)).sizeDp(14), null, null, null);
            statusText.setCompoundDrawablePadding((int) dp2px(4));
        }
        else if (fl.TOX_CONNECTION_real != 0)
        {
            String statusString = "online";
            int statusColor = context.getResources().getColor(R.color.md_green_600);
            
            if (fl.TOX_USER_STATUS == 1) {
                statusString = "away";
                statusColor = Color.parseColor("#FFA500");
            } else if (fl.TOX_USER_STATUS == 2) {
                statusString = "busy";
                statusColor = Color.RED;
            }
            
            statusText.setText(statusString);
            statusText.setTextColor(statusColor);
            statusText.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
        }
        else
        {
            statusText.setText(fl.status_message != null && !fl.status_message.trim().isEmpty() ? fl.status_message : "Offline");
            statusText.setTextColor(context.getResources().getColor(R.color.onSurfaceVariant));
            statusText.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
        }

        HelperGeneric.fill_friend_avatar_icon_f(fl, context, avatar, 60);

        if (fl.notification_silent)
        {
            f_notification.setVisibility(View.VISIBLE);
            f_notification.setImageDrawable(new IconicsDrawable(context).icon(GoogleMaterial.Icon.gmd_notifications_off).color(context.getResources().getColor(R.color.icon_colors)).sizeDp(14));
        }
        else
        {
            f_notification.setVisibility(View.GONE);
        }

        if (ChatListPinHelper.isFriendPinned(fl))
        {
            f_pin_indicator.setVisibility(View.VISIBLE);
            f_pin_indicator.setImageDrawable(new IconicsDrawable(context).icon(GoogleMaterial.Icon.gmd_bookmark).color(context.getResources().getColor(R.color.primary)).sizeDp(14));
        }
        else
        {
            f_pin_indicator.setVisibility(View.GONE);
        }

        // Unread count badge
        try
        {
            int new_messages_count = orma.selectFromMessage().
                    tox_friendpubkeyEq(fl.tox_public_key_string).
                    directionEq(0).
                    readEq(false).
                    count();
            if (new_messages_count > 0)
            {
                if (new_messages_count > 99)
                {
                    unread_count.setText("+");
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
            unread_count.setText("");
            unread_count.setVisibility(View.INVISIBLE);
        }

        if (fl.TOX_CONNECTION_real == 0)
        {
            f_status_icon.setImageResource(R.drawable.circle_red);
        }
        else
        {
            f_status_icon.setImageResource(R.drawable.circle_green);
        }

        if ((fl.TOX_CONNECTION_real == 0) || (fl.TOX_USER_STATUS == 0))
        {
            f_user_status_icon.setVisibility(View.GONE);
        }
        else if (fl.TOX_USER_STATUS == 1)
        {
            // AWAY - Material Orange
            f_user_status_icon.setVisibility(View.VISIBLE);
            f_user_status_icon.setImageDrawable(new IconicsDrawable(context).icon(GoogleMaterial.Icon.gmd_fiber_manual_record).color(Color.parseColor("#FF9800")).sizeDp(12));
        }
        else
        {
            // BUSY - Material Red
            f_user_status_icon.setVisibility(View.VISIBLE);
            f_user_status_icon.setImageDrawable(new IconicsDrawable(context).icon(GoogleMaterial.Icon.gmd_fiber_manual_record).color(Color.parseColor("#F44336")).sizeDp(12));
        }
    }
}
