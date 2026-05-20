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
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.mikepenz.fontawesome_typeface_library.FontAwesome;
import com.mikepenz.google_material_typeface_library.GoogleMaterial;
import com.mikepenz.iconics.IconicsDrawable;
import com.bvmdebu.sorm.Message;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import static com.bvmdebu.nodexa.HelperFiletransfer.get_filetransfer_filenum_from_id;
import static com.bvmdebu.nodexa.HelperFiletransfer.remove_vfs_ft_from_cache;
import static com.bvmdebu.nodexa.HelperFiletransfer.set_filetransfer_accepted_from_id;
import static com.bvmdebu.nodexa.HelperFiletransfer.set_filetransfer_state_from_id;
import static com.bvmdebu.nodexa.HelperFriend.tox_friend_by_public_key__wrapper;
import static com.bvmdebu.nodexa.HelperGeneric.long_date_time_format;
import static com.bvmdebu.nodexa.HelperGeneric.set_message_accepted_from_id;
import static com.bvmdebu.nodexa.HelperMessage.set_message_state_from_id;
import static com.bvmdebu.nodexa.HelperMessage.update_single_message_from_messge_id;
import static com.bvmdebu.nodexa.MainActivity.PREF__compact_chatlist;
import static com.bvmdebu.nodexa.MainActivity.PREF__global_font_size;
import static com.bvmdebu.nodexa.MainActivity.VFS_ENCRYPT;
import static com.bvmdebu.nodexa.NodexaGlobals.MESSAGE_AVATAR_HEIGHT_COMPACT_LAYOUT;
import static com.bvmdebu.nodexa.NodexaGlobals.MESSAGE_AVATAR_HEIGHT_NORMAL_LAYOUT;
import static com.bvmdebu.nodexa.MainActivity.tox_file_control;
import static com.bvmdebu.nodexa.ToxVars.TOX_FILE_CONTROL.TOX_FILE_CONTROL_CANCEL;
import static com.bvmdebu.nodexa.ToxVars.TOX_FILE_CONTROL.TOX_FILE_CONTROL_RESUME;
import static com.bvmdebu.nodexa.ToxVars.TOX_FILE_KIND.TOX_FILE_KIND_FTV2;
import static com.bvmdebu.nodexa.NodexaToxService.orma;

public class MessageListHolder_file_incoming_state_pause_not_yet_accepted extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener
{
    private static final String TAG = "Ndx.MessageListHolder";

    private Context context;
    private Message message_;
    boolean is_selected = false;

    View button_ok;
    View button_cancel;
    com.daimajia.numberprogressbar.NumberProgressBar ft_progressbar;
    ViewGroup ft_preview_container;
    ViewGroup ft_buttons_container;
    ImageButton ft_preview_image;
    TextView textView;
    de.hdodenhof.circleimageview.CircleImageView img_avatar;
    TextView date_time;
    TextView message_text_date_string;
    ViewGroup message_text_date;
    ViewGroup rounded_bg_container;

    public MessageListHolder_file_incoming_state_pause_not_yet_accepted(View itemView, Context c)
    {
        super(itemView);

        Log.i(TAG, "MessageListHolder");

        this.context = c;

        button_ok = itemView.findViewById(R.id.ft_button_ok);
        button_cancel = itemView.findViewById(R.id.ft_button_cancel);
        ft_progressbar = (com.daimajia.numberprogressbar.NumberProgressBar) itemView.findViewById(R.id.ft_progressbar);
        ft_preview_container = (ViewGroup) itemView.findViewById(R.id.ft_preview_container);
        ft_buttons_container = (ViewGroup) itemView.findViewById(R.id.ft_buttons_container);
        ft_preview_image = (ImageButton) itemView.findViewById(R.id.ft_preview_image);
        rounded_bg_container = (ViewGroup) itemView.findViewById(R.id.ft_incoming_rounded_bg);
        textView = (TextView) itemView.findViewById(R.id.m_text);
        img_avatar = findIncomingAvatarView(itemView);
        date_time = (TextView) itemView.findViewById(R.id.date_time);
        message_text_date_string = (TextView) itemView.findViewById(R.id.message_text_date_string);
        message_text_date = (ViewGroup) itemView.findViewById(R.id.message_text_date);
    }

    private de.hdodenhof.circleimageview.CircleImageView findIncomingAvatarView(View itemView)
    {
        de.hdodenhof.circleimageview.CircleImageView compactAvatar = itemView.findViewById(R.id.f_avatar_icon);
        if ((compactAvatar != null) && (compactAvatar.getLayoutParams() != null) &&
            (compactAvatar.getLayoutParams().width != 0))
        {
            return compactAvatar;
        }
        return itemView.findViewById(R.id.img_avatar);
    }

    public void bindMessageList(Message m)
    {
        // Log.i(TAG, "bindMessageList");

        if (m == null)
        {
            // TODO: should never be null!!
            // only afer a crash
            m = new Message();
        }

        date_time.setText(long_date_time_format(m.rcvd_timestamp));

        try
        {
            ft_preview_container.setVisibility(View.GONE);
        }
        catch (Exception e)
        {
        }

        message_ = m;
        is_selected = MainActivity.selected_messages.contains(m.id);
        itemView.setOnLongClickListener(this);
        rounded_bg_container.setOnLongClickListener(this);
        textView.setOnLongClickListener(this);

        final Message message = m;

        int drawable_id = R.drawable.bg_bubble_incoming;
        try
        {
            if (m.filetransfer_kind == TOX_FILE_KIND_FTV2.value)
            {
                drawable_id = R.drawable.bg_bubble_incoming;
            }

            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN)
            {
                rounded_bg_container.setBackgroundDrawable(ContextCompat.getDrawable(context, drawable_id));
            }
            else
            {
                rounded_bg_container.setBackground(ContextCompat.getDrawable(context, drawable_id));
            }
        }
        catch (Exception e)
        {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN)
            {
                rounded_bg_container.setBackgroundDrawable(ContextCompat.getDrawable(context, drawable_id));
            }
            else
            {
                rounded_bg_container.setBackground(ContextCompat.getDrawable(context, drawable_id));
            }
        }

        // --------- message date header (show only if different from previous message) ---------
        // --------- message date header (show only if different from previous message) ---------
        // --------- message date header (show only if different from previous message) ---------
        message_text_date.setVisibility(View.GONE);
        int my_position = this.getAdapterPosition();
        if (my_position != RecyclerView.NO_POSITION)
        {
            if (MainActivity.message_list_fragment != null)
            {
                if (MainActivity.message_list_fragment.adapter != null)
                {
                    if (my_position < 1)
                    {
                        message_text_date_string.setText(
                                MainActivity.message_list_fragment.adapter.getDateHeaderText(my_position));
                        message_text_date.setVisibility(View.VISIBLE);
                    }
                    else
                    {
                        if (!MainActivity.message_list_fragment.adapter.getDateHeaderText(my_position).equals(
                                MainActivity.message_list_fragment.adapter.getDateHeaderText(my_position - 1)))
                        {
                            message_text_date_string.setText(
                                    MainActivity.message_list_fragment.adapter.getDateHeaderText(my_position));
                            message_text_date.setVisibility(View.VISIBLE);
                        }
                    }
                }
            }
        }
        // --------- message date header (show only if different from previous message) ---------
        // --------- message date header (show only if different from previous message) ---------
        // --------- message date header (show only if different from previous message) ---------


        final Drawable d1 = new IconicsDrawable(context).
                icon(GoogleMaterial.Icon.gmd_check_circle).
                backgroundColor(Color.TRANSPARENT).
                color(Color.parseColor("#EF088A29")).sizeDp(50);

        if (button_ok instanceof ImageButton)
        {
            ((ImageButton) button_ok).setImageDrawable(d1);
        }
        else if (button_ok instanceof com.google.android.material.button.MaterialButton)
        {
            ((com.google.android.material.button.MaterialButton) button_ok).setIcon(d1);
        }

        final Drawable d2 = new IconicsDrawable(context).
                icon(GoogleMaterial.Icon.gmd_highlight_off).
                backgroundColor(Color.TRANSPARENT).
                color(Color.parseColor("#A0FF0000")).sizeDp(50);

        if (button_cancel instanceof ImageButton)
        {
            ((ImageButton) button_cancel).setImageDrawable(d2);
        }
        else if (button_cancel instanceof com.google.android.material.button.MaterialButton)
        {
            ((com.google.android.material.button.MaterialButton) button_cancel).setIcon(d2);
        }
        ft_buttons_container.setVisibility(View.VISIBLE);

        button_ok.setVisibility(View.VISIBLE);
        button_cancel.setVisibility(View.VISIBLE);

        // TODO: make text better
        textView.setText("" + message.text + "\n Accept File?");

        // ft_progressbar.setIndeterminate(true);
        ft_progressbar.setVisibility(View.VISIBLE);

        button_ok.setOnTouchListener(new View.OnTouchListener()
        {
            @Override
            public boolean onTouch(View v, MotionEvent event)
            {
                if (event.getAction() == MotionEvent.ACTION_DOWN)
                {
                    try
                    {
                        // accept FT
                        set_filetransfer_accepted_from_id(message.filetransfer_id);
                        set_filetransfer_state_from_id(message.filetransfer_id, TOX_FILE_CONTROL_RESUME.value);
                        set_message_accepted_from_id(message.id);
                        set_message_state_from_id(message.id, TOX_FILE_CONTROL_RESUME.value);
                        tox_file_control(tox_friend_by_public_key__wrapper(message.tox_friendpubkey),
                                         get_filetransfer_filenum_from_id(message.filetransfer_id),
                                         TOX_FILE_CONTROL_RESUME.value);

                        ft_progressbar.setProgress(0);
                        ft_progressbar.setMax(100);
                        // ft_progressbar.setIndeterminate(true);
                        ft_progressbar.setVisibility(View.VISIBLE);
                        button_ok.setVisibility(View.GONE);

                        // update message view
                        update_single_message_from_messge_id(message.id, true);

                        Log.i(TAG, "button_ok:OnTouch:009");
                    }
                    catch (Exception e)
                    {
                    }
                }
                else
                {
                }
                return true;
            }
        });


        button_cancel.setOnTouchListener(new View.OnTouchListener()
        {
            @Override
            public boolean onTouch(View v, MotionEvent event)
            {
                if (event.getAction() == MotionEvent.ACTION_DOWN)
                {
                    AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
                    builder.setTitle(
                            v.getContext().getString(R.string.MessageListHolder_file_incoming_cancel_ft_title));
                    builder.setMessage(
                            v.getContext().getString(R.string.MessageListHolder_file_incoming_cancel_ft_message));

                    builder.setNegativeButton(v.getContext().getString(R.string.MainActivity_no_button), null);
                    builder.setPositiveButton(v.getContext().getString(R.string.MainActivity_yes_button),
                                              new DialogInterface.OnClickListener()
                                              {
                                                  @Override
                                                  public void onClick(DialogInterface dialog, int which)
                                                  {
                                                      cancel_incoming_filetransfer(message);
                                                  }
                                              });

                    AlertDialog dialog = builder.create();
                    dialog.show();
                }
                else
                {
                }
                return true;
            }
        });

        int avatar_size = PREF__compact_chatlist ?
                MESSAGE_AVATAR_HEIGHT_COMPACT_LAYOUT[PREF__global_font_size] :
                MESSAGE_AVATAR_HEIGHT_NORMAL_LAYOUT[PREF__global_font_size];
        HelperGeneric.fill_friend_avatar_icon(m, context, img_avatar, avatar_size);
        HelperGeneric.set_avatar_img_height_in_chat(img_avatar);
    }

    private void cancel_incoming_filetransfer(final Message message)
    {
        try
        {
            // cancel FT
            Log.i(TAG, "button_cancel:OnTouch:001");
            // values.get(position).state = TOX_FILE_CONTROL_CANCEL.value;
            tox_file_control(tox_friend_by_public_key__wrapper(message.tox_friendpubkey),
                             get_filetransfer_filenum_from_id(message.filetransfer_id), TOX_FILE_CONTROL_CANCEL.value);
            set_filetransfer_state_from_id(message.filetransfer_id, TOX_FILE_CONTROL_CANCEL.value);
            set_message_state_from_id(message.id, TOX_FILE_CONTROL_CANCEL.value);
            HelperMessage.delete_cancelled_file_message_from_id(message.id);

            remove_vfs_ft_from_cache(message);

            button_ok.setVisibility(View.GONE);
            button_cancel.setVisibility(View.GONE);
            ft_progressbar.setVisibility(View.GONE);

            // update message view
            update_single_message_from_messge_id(message.id, true);
        }
        catch (Exception e)
        {
        }
    }

    @Override
    public void onClick(View v)
    {
        Log.i(TAG, "onClick");
        try
        {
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
        MessageListActivity.long_click_message_return res = MessageListActivity.onLongClick_message_helper(context, v,
                                                                                                            is_selected,
                                                                                                            message_);
        is_selected = res.is_selected;
        return res.ret_value;
    }
}
