package com.bvmdebu.nodexa;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.ContextThemeWrapper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.bvmdebu.sorm.ConferenceDB;
import com.bvmdebu.sorm.FriendList;
import com.bvmdebu.sorm.GroupDB;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;

import static com.bvmdebu.nodexa.HelperGeneric.display_toast;
import static com.bvmdebu.nodexa.HelperGeneric.update_savedata_file_wrapper;
import static com.bvmdebu.nodexa.HelperGroup.tox_group_by_groupid__wrapper;
import static com.bvmdebu.nodexa.MainActivity.tox_group_peer_get_name;
import static com.bvmdebu.nodexa.MainActivity.tox_group_self_get_peer_id;
import static com.bvmdebu.nodexa.MainActivity.tox_group_self_set_name;

final class ChatHeaderMenuHelper
{
    private ChatHeaderMenuHelper()
    {
    }

    static void showFriendMenu(final Activity activity, final View anchor, final long friendnum,
                               final Runnable searchAction)
    {
        if ((activity == null) || (anchor == null))
        {
            return;
        }

        final String friendPubkey = HelperFriend.tox_friend_get_public_key__wrapper(friendnum);
        if ((friendPubkey == null) || (friendPubkey.length() == 0))
        {
            return;
        }

        FriendList friend = null;
        try
        {
            friend = NodexaToxService.orma.selectFromFriendList().
                    tox_public_key_stringEq(friendPubkey).toList().get(0);
        }
        catch (Exception ignored)
        {
        }

        final FriendList currentFriend = friend;
        PopupMenu menu = createMenu(anchor);
        addSearchItem(menu.getMenu());
        menu.inflate(R.menu.menu_friendlist_item);
        prepareFriendMenu(menu, currentFriend, friendPubkey);
        menu.setOnMenuItemClickListener(item -> handleFriendMenuItem(activity, item, friendPubkey, currentFriend,
                                                                     searchAction));
        menu.show();
    }

    static void showGroupMenu(final Activity activity, final View anchor, final String groupId,
                              final Runnable searchAction)
    {
        if ((activity == null) || (anchor == null) || (groupId == null) || groupId.equals("-1"))
        {
            return;
        }

        GroupDB group = null;
        try
        {
            group = NodexaToxService.orma.selectFromGroupDB().group_identifierEq(groupId).toList().get(0);
        }
        catch (Exception ignored)
        {
        }

        final GroupDB currentGroup = group;
        PopupMenu menu = createMenu(anchor);
        addSearchItem(menu.getMenu());
        menu.inflate(R.menu.menu_grouplist_item);
        prepareGroupMenu(menu, activity, currentGroup, groupId);
        menu.setOnMenuItemClickListener(item -> handleGroupMenuItem(activity, item, groupId, currentGroup,
                                                                    searchAction));
        menu.show();
    }

    static void showConferenceMenu(final Activity activity, final View anchor, final String conferenceId,
                                   final Runnable searchAction)
    {
        if ((activity == null) || (anchor == null) || (conferenceId == null) || conferenceId.equals("-1"))
        {
            return;
        }

        ConferenceDB conference = null;
        try
        {
            conference = NodexaToxService.orma.selectFromConferenceDB().
                    conference_identifierEq(conferenceId).toList().get(0);
        }
        catch (Exception ignored)
        {
        }

        final ConferenceDB currentConference = conference;
        PopupMenu menu = createMenu(anchor);
        addSearchItem(menu.getMenu());
        menu.inflate(R.menu.menu_conferencelist_item);
        prepareConferenceMenu(menu, activity, currentConference, conferenceId);
        menu.setOnMenuItemClickListener(item -> handleConferenceMenuItem(activity, item, conferenceId,
                                                                         currentConference, searchAction));
        menu.show();
    }

    private static PopupMenu createMenu(View anchor)
    {
        return new PopupMenu(new ContextThemeWrapper(anchor.getContext(), R.style.GlassPopupMenuTheme), anchor);
    }

    private static void addSearchItem(Menu menu)
    {
        menu.add(0, R.id.item_search_chat, 0, R.string.chat_menu_search);
    }

    private static boolean handleFriendMenuItem(final Activity activity, MenuItem item, final String friendPubkey,
                                                FriendList friend, Runnable searchAction)
    {
        int id = item.getItemId();
        if (id == R.id.item_search_chat)
        {
            runSearch(searchAction);
        }
        else if (id == R.id.item_info)
        {
            Intent intent = new Intent(activity, FriendInfoActivity.class);
            intent.putExtra("friend_pubkey", friendPubkey);
            activity.startActivity(intent);
        }
        else if (id == R.id.item_pin)
        {
            int newSort = ((friend != null) && (friend.sort >= 1000)) ? 0 : 1000;
            NodexaToxService.orma.updateFriendList().tox_public_key_stringEq(friendPubkey).sort(newSort).execute();
            HelperFriend.add_all_friends_clear_wrapper(0);
        }
        else if (id == R.id.item_mute)
        {
            boolean currentSilent = (friend != null) && friend.notification_silent;
            NodexaToxService.orma.updateFriendList().tox_public_key_stringEq(friendPubkey).
                    notification_silent(!currentSilent).execute();
            HelperFriend.add_all_friends_clear_wrapper(0);
        }
        else if (id == R.id.item_clear_chat)
        {
            ProtectedActionHelper.confirmAndAuthenticate(activity, "Clear Chat?",
                    "Clear all messages in this chat? This cannot be undone.",
                    () -> HelperFriend.delete_friend_all_messages(friendPubkey));
        }
        else if (id == R.id.item_block)
        {
            if (HelperFriend.is_blocked_friend(friendPubkey))
            {
                HelperFriend.unblock_friend(friendPubkey);
            }
            else
            {
                HelperFriend.block_friend(friendPubkey);
            }
            HelperFriend.add_all_friends_clear_wrapper(0);
        }
        else if (id == R.id.item_delete)
        {
            showDeleteFriendDialog(activity, friendPubkey);
        }
        return true;
    }

    private static boolean handleGroupMenuItem(final Activity activity, MenuItem item, final String groupId,
                                               GroupDB group, Runnable searchAction)
    {
        int id = item.getItemId();
        if (id == R.id.item_search_chat)
        {
            runSearch(searchAction);
        }
        else if (id == R.id.item_info)
        {
            Intent intent = new Intent(activity, GroupInfoActivity.class);
            intent.putExtra("group_id", groupId);
            activity.startActivity(intent);
        }
        else if (id == R.id.item_pin)
        {
            ChatListPinHelper.setGroupPinned(activity, groupId, !ChatListPinHelper.isGroupPinned(activity, groupId));
            HelperFriend.add_all_friends_clear_wrapper(0);
        }
        else if (id == R.id.item_mute)
        {
            boolean currentSilent = (group != null) && group.notification_silent;
            NodexaToxService.orma.updateGroupDB().group_identifierEq(groupId).
                    notification_silent(!currentSilent).execute();
            HelperFriend.add_all_friends_clear_wrapper(0);
        }
        else if (id == R.id.item_group_my_name)
        {
            showGroupMyNameDialog(activity, groupId);
        }
        else if (id == R.id.item_clear_chat)
        {
            ProtectedActionHelper.confirmAndAuthenticate(activity, "Clear Group Chat?",
                    "Clear all messages in this group chat? This cannot be undone.",
                    () -> HelperGroup.delete_group_all_messages(groupId));
        }
        else if (id == R.id.item_leave)
        {
            showLeaveGroupDialog(activity, groupId);
        }
        else if (id == R.id.item_delete)
        {
            showDeleteGroupDialog(activity, groupId);
        }
        return true;
    }

    private static void showGroupMyNameDialog(final Activity activity, final String groupId)
    {
        try
        {
            final long groupNum = tox_group_by_groupid__wrapper(groupId);
            String currentName = "";
            try
            {
                currentName = tox_group_peer_get_name(groupNum, tox_group_self_get_peer_id(groupNum));
            }
            catch (Exception ignored)
            {
            }
            final String currentNameFinal = currentName;

            final EditText input = new EditText(activity);
            input.setSingleLine(true);
            input.setText(currentName);
            input.setSelectAllOnFocus(true);
            input.setHint(R.string.layout___group_myname2);

            final int pad = (int) HelperGeneric.dp2px(20);
            LinearLayout container = new LinearLayout(activity);
            container.setPadding(pad, 0, pad, 0);
            container.addView(input, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                                                                   LinearLayout.LayoutParams.WRAP_CONTENT));

            new AlertDialog.Builder(activity).
                    setTitle(R.string.layout___group_myname2).
                    setView(container).
                    setNegativeButton(android.R.string.cancel, null).
                    setPositiveButton(android.R.string.ok, (dialog, which) ->
                    {
                        String newName = input.getText() == null ? "" : input.getText().toString().trim();
                        if (newName.length() < 1)
                        {
                            return;
                        }
                        if (newName.equals(currentNameFinal))
                        {
                            return;
                        }
                        try
                        {
                            int res = tox_group_self_set_name(groupNum, newName);
                            update_savedata_file_wrapper();
                            display_toast(res == 0 ? "Group name updated" : "Could not update group name", false, 0);
                        }
                        catch (Exception e)
                        {
                            display_toast("Could not update group name", false, 0);
                        }
                    }).
                    show();
        }
        catch (Exception e)
        {
            display_toast("Could not open group name editor", false, 0);
        }
    }

    private static boolean handleConferenceMenuItem(final Activity activity, MenuItem item, final String conferenceId,
                                                    ConferenceDB conference, Runnable searchAction)
    {
        int id = item.getItemId();
        if (id == R.id.item_search_chat)
        {
            runSearch(searchAction);
        }
        else if (id == R.id.item_info)
        {
            Intent intent = new Intent(activity, ConferenceInfoActivity.class);
            intent.putExtra("conf_id", conferenceId);
            activity.startActivity(intent);
        }
        else if (id == R.id.item_pin)
        {
            ChatListPinHelper.setConferencePinned(activity, conferenceId,
                                                  !ChatListPinHelper.isConferencePinned(activity, conferenceId));
            HelperFriend.add_all_friends_clear_wrapper(0);
        }
        else if (id == R.id.item_mute)
        {
            boolean currentSilent = (conference != null) && conference.notification_silent;
            NodexaToxService.orma.updateConferenceDB().conference_identifierEq(conferenceId).
                    notification_silent(!currentSilent).execute();
            HelperFriend.add_all_friends_clear_wrapper(0);
        }
        else if (id == R.id.item_clear_chat)
        {
            ProtectedActionHelper.confirmAndAuthenticate(activity, "Clear Conference Chat?",
                    "Clear all messages in this conference chat? This cannot be undone.",
                    () -> HelperConference.delete_conference_all_messages(conferenceId));
        }
        else if (id == R.id.item_leave)
        {
            showLeaveConferenceDialog(activity, conferenceId, conference);
        }
        else if (id == R.id.item_delete)
        {
            showDeleteConferenceDialog(activity, conferenceId, conference);
        }
        return true;
    }

    private static void prepareFriendMenu(PopupMenu menu, FriendList friend, String friendPubkey)
    {
        if (friend != null)
        {
            menu.getMenu().findItem(R.id.item_pin).setTitle(
                    ChatListPinHelper.isFriendPinned(friend) ?
                    R.string.layout___unpin_chat : R.string.layout___pin_chat);
            menu.getMenu().findItem(R.id.item_mute).setTitle(
                    friend.notification_silent ?
                    R.string.layout___unmute_notifications : R.string.layout___mute_notifications);
        }
        menu.getMenu().findItem(R.id.item_block).setTitle(
                HelperFriend.is_blocked_friend(friendPubkey) ?
                R.string.layout___unblock_friend : R.string.layout___block_friend);
    }

    private static void prepareGroupMenu(PopupMenu menu, Context context, GroupDB group, String groupId)
    {
        menu.getMenu().findItem(R.id.item_pin).setTitle(
                ChatListPinHelper.isGroupPinned(context, groupId) ?
                R.string.layout___unpin_chat : R.string.layout___pin_chat);
        menu.getMenu().findItem(R.id.item_mute).setTitle(
                ((group != null) && group.notification_silent) ?
                R.string.layout___unmute_notifications : R.string.layout___mute_notifications);
        MenuItem leaveItem = menu.getMenu().findItem(R.id.item_leave);
        if (leaveItem != null)
        {
            final boolean alreadyLeft = HelperGroup.is_group_we_left(groupId);
            leaveItem.setVisible(!alreadyLeft);
            leaveItem.setEnabled(!alreadyLeft && HelperGroup.can_leave_group_now(groupId));
        }
        MenuItem deleteItem = menu.getMenu().findItem(R.id.item_delete);
        if (deleteItem != null)
        {
            final boolean alreadyLeft = HelperGroup.is_group_we_left(groupId);
            deleteItem.setVisible(alreadyLeft);
            deleteItem.setEnabled(alreadyLeft);
        }
    }

    private static void prepareConferenceMenu(PopupMenu menu, Context context, ConferenceDB conference,
                                              String conferenceId)
    {
        menu.getMenu().findItem(R.id.item_pin).setTitle(
                ChatListPinHelper.isConferencePinned(context, conferenceId) ?
                R.string.layout___unpin_chat : R.string.layout___pin_chat);
        menu.getMenu().findItem(R.id.item_mute).setTitle(
                ((conference != null) && conference.notification_silent) ?
                R.string.layout___unmute_notifications : R.string.layout___mute_notifications);
        if ((conference != null) && ((conference.tox_conference_number == -1) || (!conference.conference_active)))
        {
            menu.getMenu().findItem(R.id.item_leave).setVisible(false);
        }
    }

    private static void showDeleteFriendDialog(final Activity activity, final String friendPubkey)
    {
        ProtectedActionHelper.confirmAndAuthenticate(activity, "Delete Friend?",
                "Delete this friend and all messages? This cannot be undone.",
                () -> {
                    long friendNumber = HelperFriend.tox_friend_by_public_key__wrapper(friendPubkey);
                    if (friendNumber != -1)
                    {
                        MainActivity.tox_friend_delete(friendNumber);
                    }
                    HelperFriend.delete_friend(friendPubkey);
                    HelperFriend.delete_friend_all_messages(friendPubkey);
                    HelperFriend.add_all_friends_clear_wrapper(0);
                    activity.finish();
                });
    }

    private static void showLeaveGroupDialog(final Activity activity, final String groupId)
    {
        if (!HelperGroup.can_leave_group_now(groupId))
        {
            HelperGeneric.display_toast(HelperGroup.group_leave_unavailable_message(activity), false, 0);
            return;
        }

        ProtectedActionHelper.confirmAndAuthenticate(activity, "Leave Group?",
                "Leave this group? Chat history will stay on this device.",
                () -> {
                    if (!HelperGroup.leave_group_now(groupId))
                    {
                        HelperGeneric.display_toast(HelperGroup.group_leave_unavailable_message(activity), false, 0);
                        return;
                    }
                    activity.finish();
                });
    }

    private static void showDeleteGroupDialog(final Activity activity, final String groupId)
    {
        if (!HelperGroup.is_group_we_left(groupId))
        {
            HelperGeneric.display_toast(activity.getString(R.string.group_delete_after_leave_only), false, 0);
            return;
        }

        ProtectedActionHelper.confirmAndAuthenticate(activity, "Delete Group?",
                "Delete this group including all messages and files? This cannot be undone.",
                () -> {
                    HelperGroup.delete_group_all_files(groupId);
                    HelperGroup.delete_group_all_messages(groupId);
                    HelperGroup.delete_group(groupId);
                    HelperFriend.add_all_friends_clear_wrapper(0);
                    activity.finish();
                });
    }

    private static void showLeaveConferenceDialog(final Activity activity, final String conferenceId,
                                                  ConferenceDB conference)
    {
        new AlertDialog.Builder(activity).
                setTitle("Leave Conference?").
                setMessage("Do you want to leave this Conference?").
                setNegativeButton("Cancel", null).
                setPositiveButton("Yes", (dialog, which) -> {
                    if ((conference != null) && (conference.tox_conference_number > -1) &&
                        conference.conference_active)
                    {
                        MainActivity.tox_conference_delete(conference.tox_conference_number);
                        MainActivity.cache_confid_confnum.clear();
                        HelperGeneric.update_savedata_file_wrapper();
                    }
                    HelperConference.set_conference_inactive(conferenceId);
                    HelperFriend.add_all_friends_clear_wrapper(0);
                    activity.finish();
                }).
                show();
    }

    private static void showDeleteConferenceDialog(final Activity activity, final String conferenceId,
                                                   ConferenceDB conference)
    {
        new AlertDialog.Builder(activity).
                setTitle("Delete Conference?").
                setMessage("Do you want to delete this Conference including all Messages?").
                setNegativeButton("Cancel", null).
                setPositiveButton("Yes", (dialog, which) -> {
                    if ((conference != null) && (conference.tox_conference_number > -1) &&
                        conference.conference_active)
                    {
                        MainActivity.tox_conference_delete(conference.tox_conference_number);
                        MainActivity.cache_confid_confnum.clear();
                        HelperGeneric.update_savedata_file_wrapper();
                    }
                    HelperConference.delete_conference_all_messages(conferenceId);
                    HelperConference.delete_conference(conferenceId);
                    HelperConference.set_conference_inactive(conferenceId);
                    HelperFriend.add_all_friends_clear_wrapper(0);
                    activity.finish();
                }).
                show();
    }

    private static void runSearch(Runnable searchAction)
    {
        if (searchAction != null)
        {
            searchAction.run();
        }
    }

}
