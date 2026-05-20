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

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.l4digital.fastscroll.FastScroller;
import com.bvmdebu.sorm.ConferenceDB;
import com.bvmdebu.sorm.FriendList;
import com.bvmdebu.sorm.GroupDB;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import androidx.recyclerview.widget.RecyclerView;

import static com.bvmdebu.nodexa.CombinedFriendsAndConferences.COMBINED_IS_CONFERENCE;
import static com.bvmdebu.nodexa.CombinedFriendsAndConferences.COMBINED_IS_FRIEND;
import static com.bvmdebu.nodexa.CombinedFriendsAndConferences.COMBINED_IS_GROUP;
import static com.bvmdebu.nodexa.MainActivity.PREF__compact_friendlist;
import static com.bvmdebu.nodexa.NodexaToxService.orma;

public class FriendlistAdapter extends RecyclerView.Adapter implements FastScroller.SectionIndexer
{
    private static final String TAG = "Ndx.FriendlistAdapter";
    private static final int ITEM_IS_SECTION_HEADER = 2001;
    private static final int SECTION_UNREAD = 1;
    private static final int SECTION_CHATS = 2;

    private final List<CombinedFriendsAndConferences> friendlistitems;
    private final List<DisplayItem> displayItems = new ArrayList<>();
    private Context context;

    public FriendlistAdapter(Context context, List<CombinedFriendsAndConferences> items)
    {
        // Log.i(TAG, "FriendlistAdapter");

        this.friendlistitems = items;
        this.context = context;
        rebuildDisplayItems();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType)
    {
        // Log.i(TAG, "onCreateViewHolder");

        View view = null;
        switch (viewType)
        {
            case ITEM_IS_SECTION_HEADER:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_list_section_header, parent,
                                                                        false);
                return new SectionHeaderHolder(view);

            case CombinedFriendsAndConferences_model.ITEM_IS_FRIEND:
                if (PREF__compact_friendlist)
                {
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_list_entry_compact, parent,
                                                                            false);
                }
                else
                {
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_list_entry, parent, false);
                }
                return new FriendListHolder(view, this.context);

            case CombinedFriendsAndConferences_model.ITEM_IS_GROUP:
                if (PREF__compact_friendlist)
                {
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_list_conf_entry_compact,
                                                                            parent, false);
                }
                else
                {
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_list_conf_entry, parent,
                                                                            false);
                }
                return new GroupListHolder(view, this.context);

            case CombinedFriendsAndConferences_model.ITEM_IS_CONFERENCE:
                if (PREF__compact_friendlist)
                {
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_list_conf_entry_compact,
                                                                            parent, false);
                }
                else
                {
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_list_conf_entry, parent,
                                                                            false);
                }
                return new ConferenceListHolder(view, this.context);
        }

        // TODO: should never get here!?
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_list_entry, parent, false);
        return new FriendListHolder(view, this.context);
    }

    @Override
    public int getItemViewType(int position)
    {
        DisplayItem display_item = this.displayItems.get(position);
        if (display_item.isHeader())
        {
            return ITEM_IS_SECTION_HEADER;
        }

        CombinedFriendsAndConferences my_item = display_item.item;

        if (my_item.is_friend == COMBINED_IS_FRIEND)
        {
            return CombinedFriendsAndConferences_model.ITEM_IS_FRIEND;
        }
        else if (my_item.is_friend == COMBINED_IS_GROUP)
        {
            return CombinedFriendsAndConferences_model.ITEM_IS_GROUP;
        }
        else // is conference
        {
            return CombinedFriendsAndConferences_model.ITEM_IS_CONFERENCE;
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position)
    {
        // Log.i(TAG, "onBindViewHolder:position=" + position);

        try
        {
            DisplayItem display_item = this.displayItems.get(position);
            if (display_item.isHeader())
            {
                ((SectionHeaderHolder) holder).bind(display_item.section);
                return;
            }

            CombinedFriendsAndConferences fl2 = display_item.item;
            // Log.i(TAG, "onBindViewHolder:fl2=" + fl2);

            int type = getItemViewType(position);
            // Log.i(TAG, "onBindViewHolder:type=" + type);

            switch (type)
            {
                case CombinedFriendsAndConferences_model.ITEM_IS_FRIEND:
                    // Log.i(TAG, "onBindViewHolder:ITEM_IS_FRIEND");
                    ((FriendListHolder) holder).bindFriendList(fl2.friend_item);
                    break;
                case CombinedFriendsAndConferences_model.ITEM_IS_CONFERENCE:
                    // Log.i(TAG, "onBindViewHolder:ITEM_IS_CONFERENCE");
                    ((ConferenceListHolder) holder).bindFriendList(fl2.conference_item);
                    break;
                case CombinedFriendsAndConferences_model.ITEM_IS_GROUP:
                    // Log.i(TAG, "onBindViewHolder:ITEM_IS_GROUP");
                    ((GroupListHolder) holder).bindFriendList(fl2.group_item);
                    break;
            }
        }
        catch (Exception e)
        {
            Log.i(TAG, "onBindViewHolder:EE1:" + e.getMessage());
            e.printStackTrace();
            if (holder instanceof FriendListHolder)
            {
                ((FriendListHolder) holder).bindFriendList(null);
            }
        }
    }

    @Override
    public int getItemCount()
    {
        if (this.friendlistitems != null)
        {
            return this.displayItems.size();
        }
        else
        {
            return 0;
        }
    }

    public void add_item(CombinedFriendsAndConferences new_item)
    {
        // Log.i(TAG, "add_item:" + new_item + ":" + this.friendlistitems.size());

        if ((new_item == null) || (new_item.is_friend != COMBINED_IS_FRIEND))
        {
            return;
        }

        try
        {
            this.friendlistitems.add(new_item);
            rebuildDisplayItems();
            // TODO: use "notifyItemInserted" !!
            this.notifyDataSetChanged();
            // Log.i(TAG, "add_item:002:" + this.friendlistitems.size());
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Log.i(TAG, "add_item:EE:" + e.getMessage());
        }
    }

    public void clear_items()
    {
        this.friendlistitems.clear();
        rebuildDisplayItems();
        this.notifyDataSetChanged();
    }

    public boolean update_item(CombinedFriendsAndConferences new_item_combined, int is_friend)
    {
        // Log.i(TAG, "update_item:" + new_item);
        boolean found_item = false;

        if ((new_item_combined == null) || (is_friend != COMBINED_IS_FRIEND))
        {
            return false;
        }

        try
        {
            Iterator it = this.friendlistitems.iterator();
            while (it.hasNext())
            {
                CombinedFriendsAndConferences f_combined = (CombinedFriendsAndConferences) it.next();

                if (is_friend == COMBINED_IS_FRIEND)
                {
                    if (f_combined.is_friend == COMBINED_IS_FRIEND)
                    {
                        FriendList f = f_combined.friend_item;
                        FriendList new_item = new_item_combined.friend_item;

                        if (f.tox_public_key_string.compareTo(new_item.tox_public_key_string) == 0)
                        {
                            found_item = true;
                            int pos = this.friendlistitems.indexOf(f_combined);
                            this.friendlistitems.set(pos, new_item_combined);
                            rebuildDisplayItems();
                            this.notifyDataSetChanged();
                            break;
                        }
                    }
                }
                else if (is_friend == COMBINED_IS_GROUP)
                {
                    if (f_combined.is_friend == COMBINED_IS_GROUP)
                    {
                        GroupDB f = f_combined.group_item;
                        GroupDB new_item = new_item_combined.group_item;

                        if (f.group_identifier.compareTo(new_item.group_identifier) == 0)
                        {
                            found_item = true;
                            int pos = this.friendlistitems.indexOf(f_combined);
                            this.friendlistitems.set(pos, new_item_combined);
                            rebuildDisplayItems();
                            this.notifyDataSetChanged();
                            break;
                        }
                    }
                }
                else // is conference
                {
                    if (f_combined.is_friend == COMBINED_IS_CONFERENCE)
                    {
                        ConferenceDB f = f_combined.conference_item;
                        ConferenceDB new_item = new_item_combined.conference_item;

                        if (f.conference_identifier.compareTo(new_item.conference_identifier) == 0)
                        {
                            found_item = true;
                            int pos = this.friendlistitems.indexOf(f_combined);
                            this.friendlistitems.set(pos, new_item_combined);
                            rebuildDisplayItems();
                            this.notifyDataSetChanged();
                            break;
                        }
                    }
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Log.i(TAG, "update_item:EE:" + e.getMessage());
        }

        return found_item;
    }

    @Override
    public String getSectionText(int position)
    {
        // set fastscroller bluble text
        return " ";
    }

    private void rebuildDisplayItems()
    {
        displayItems.clear();
        if ((friendlistitems == null) || friendlistitems.isEmpty())
        {
            return;
        }

        List<CombinedFriendsAndConferences> unreadItems = new ArrayList<>();
        List<CombinedFriendsAndConferences> readItems = new ArrayList<>();
        for (CombinedFriendsAndConferences item : friendlistitems)
        {
            if (hasUnreadMessages(item))
            {
                unreadItems.add(item);
            }
            else
            {
                readItems.add(item);
            }
        }

        if (!unreadItems.isEmpty())
        {
            sortPinnedFirst(unreadItems);
            displayItems.add(DisplayItem.header(SECTION_UNREAD));
            for (CombinedFriendsAndConferences item : unreadItems)
            {
                displayItems.add(DisplayItem.row(item));
            }
        }

        if (!readItems.isEmpty())
        {
            sortPinnedFirst(readItems);
            if (!unreadItems.isEmpty())
            {
                displayItems.add(DisplayItem.header(SECTION_CHATS));
            }
            for (CombinedFriendsAndConferences item : readItems)
            {
                displayItems.add(DisplayItem.row(item));
            }
        }
    }

    private boolean hasUnreadMessages(CombinedFriendsAndConferences item)
    {
        return getUnreadMessagesCount(item) > 0;
    }

    private int getUnreadMessagesCount(CombinedFriendsAndConferences item)
    {
        try
        {
            if ((orma == null) || (item == null))
            {
                return 0;
            }

            if ((item.is_friend == COMBINED_IS_FRIEND) && (item.friend_item != null))
            {
                return orma.selectFromMessage().
                        tox_friendpubkeyEq(item.friend_item.tox_public_key_string).
                        directionEq(0).
                        readEq(false).
                        count();
            }
        }
        catch (Exception e)
        {
            Log.i(TAG, "getUnreadMessagesCount:EE:" + e.getMessage());
        }

        return 0;
    }

    private void sortPinnedFirst(List<CombinedFriendsAndConferences> items)
    {
        Collections.sort(items, new Comparator<CombinedFriendsAndConferences>()
        {
            @Override
            public int compare(CombinedFriendsAndConferences left, CombinedFriendsAndConferences right)
            {
                boolean leftPinned = ChatListPinHelper.isPinned(context, left);
                boolean rightPinned = ChatListPinHelper.isPinned(context, right);
                if (leftPinned == rightPinned)
                {
                    return 0;
                }

                return leftPinned ? -1 : 1;
            }
        });
    }

    private static class DisplayItem
    {
        final int section;
        final CombinedFriendsAndConferences item;

        private DisplayItem(int section, CombinedFriendsAndConferences item)
        {
            this.section = section;
            this.item = item;
        }

        static DisplayItem header(int section)
        {
            return new DisplayItem(section, null);
        }

        static DisplayItem row(CombinedFriendsAndConferences item)
        {
            return new DisplayItem(0, item);
        }

        boolean isHeader()
        {
            return item == null;
        }
    }

    private class SectionHeaderHolder extends RecyclerView.ViewHolder
    {
        private final TextView title;

        SectionHeaderHolder(View itemView)
        {
            super(itemView);
            title = itemView.findViewById(R.id.friend_list_section_title);
        }

        void bind(int section)
        {
            if (section == SECTION_UNREAD)
            {
                title.setText(R.string.chatlist_section_unread);
            }
            else
            {
                title.setText(R.string.chatlist_section_chats);
            }
        }
    }
}
