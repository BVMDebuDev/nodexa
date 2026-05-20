package com.bvmdebu.nodexa;

import android.content.Context;
import android.content.SharedPreferences;

import com.bvmdebu.sorm.ConferenceDB;
import com.bvmdebu.sorm.FriendList;
import com.bvmdebu.sorm.GroupDB;

import java.util.HashSet;
import java.util.Set;

import static com.bvmdebu.nodexa.CombinedFriendsAndConferences.COMBINED_IS_CONFERENCE;
import static com.bvmdebu.nodexa.CombinedFriendsAndConferences.COMBINED_IS_FRIEND;
import static com.bvmdebu.nodexa.CombinedFriendsAndConferences.COMBINED_IS_GROUP;

class ChatListPinHelper
{
    private static final String PREFS_NAME = "chat_list_pins";
    private static final String KEY_PINNED_GROUPS = "pinned_groups";
    private static final String KEY_PINNED_CONFERENCES = "pinned_conferences";

    static boolean isPinned(Context context, CombinedFriendsAndConferences item)
    {
        if (item == null)
        {
            return false;
        }

        if ((item.is_friend == COMBINED_IS_FRIEND) && (item.friend_item != null))
        {
            return isFriendPinned(item.friend_item);
        }
        else if ((item.is_friend == COMBINED_IS_GROUP) && (item.group_item != null))
        {
            return isGroupPinned(context, item.group_item.group_identifier);
        }
        else if ((item.is_friend == COMBINED_IS_CONFERENCE) && (item.conference_item != null))
        {
            return isConferencePinned(context, item.conference_item.conference_identifier);
        }

        return false;
    }

    static boolean isFriendPinned(FriendList friend)
    {
        return (friend != null) && (friend.sort >= 1000);
    }

    static boolean isGroupPinned(Context context, String groupIdentifier)
    {
        return getPinnedSet(context, KEY_PINNED_GROUPS).contains(normalize(groupIdentifier));
    }

    static void setGroupPinned(Context context, String groupIdentifier, boolean pinned)
    {
        setPinned(context, KEY_PINNED_GROUPS, groupIdentifier, pinned);
    }

    static boolean isConferencePinned(Context context, String conferenceIdentifier)
    {
        return getPinnedSet(context, KEY_PINNED_CONFERENCES).contains(normalize(conferenceIdentifier));
    }

    static void setConferencePinned(Context context, String conferenceIdentifier, boolean pinned)
    {
        setPinned(context, KEY_PINNED_CONFERENCES, conferenceIdentifier, pinned);
    }

    private static void setPinned(Context context, String key, String id, boolean pinned)
    {
        String normalizedId = normalize(id);
        if ((context == null) || (normalizedId.length() == 0))
        {
            return;
        }

        Set<String> pinnedIds = getPinnedSet(context, key);
        if (pinned)
        {
            pinnedIds.add(normalizedId);
        }
        else
        {
            pinnedIds.remove(normalizedId);
        }

        getPrefs(context).edit().putStringSet(key, pinnedIds).apply();
    }

    private static Set<String> getPinnedSet(Context context, String key)
    {
        if (context == null)
        {
            return new HashSet<>();
        }

        return new HashSet<>(getPrefs(context).getStringSet(key, new HashSet<>()));
    }

    private static SharedPreferences getPrefs(Context context)
    {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String normalize(String id)
    {
        if (id == null)
        {
            return "";
        }

        return id.toLowerCase();
    }
}
