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

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.Priority;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.luseen.autolinklibrary.AutoLinkMode;
import com.luseen.autolinklibrary.EmojiTextViewLinks;
import com.mikepenz.google_material_typeface_library.GoogleMaterial;
import com.mikepenz.iconics.IconicsDrawable;
import com.bvmdebu.sorm.FileDB;
import com.bvmdebu.sorm.Message;

import java.net.URLConnection;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import info.guardianproject.iocipher.File;

import static com.bvmdebu.nodexa.HelperFiletransfer.check_if_incoming_file_was_exported;
import static com.bvmdebu.nodexa.HelperFiletransfer.open_local_file;
import static com.bvmdebu.nodexa.HelperFiletransfer.open_vfs_file_as_temp;
import static com.bvmdebu.nodexa.HelperFiletransfer.share_local_file;
import static com.bvmdebu.nodexa.HelperGeneric.dp2px;
import static com.bvmdebu.nodexa.HelperGeneric.copy_vfs_file_to_real_file;
import static com.bvmdebu.nodexa.HelperGeneric.long_date_time_format;
import static com.bvmdebu.nodexa.MainActivity.PREF__compact_chatlist;
import static com.bvmdebu.nodexa.MainActivity.PREF__global_font_size;
import static com.bvmdebu.nodexa.MainActivity.SD_CARD_FILES_EXPORT_DIR;
import static com.bvmdebu.nodexa.MainActivity.SD_CARD_TMP_DIR;
import static com.bvmdebu.nodexa.MainActivity.VFS_ENCRYPT;
import static com.bvmdebu.nodexa.MainActivity.selected_messages;
import static com.bvmdebu.nodexa.MessageListActivity.onClick_message_helper;
import static com.bvmdebu.nodexa.MessageListActivity.onLongClick_message_helper;
import static com.bvmdebu.nodexa.NodexaGlobals.MESSAGE_AVATAR_HEIGHT_COMPACT_LAYOUT;
import static com.bvmdebu.nodexa.NodexaGlobals.MESSAGE_AVATAR_HEIGHT_NORMAL_LAYOUT;
import static com.bvmdebu.nodexa.NodexaGlobals.MESSAGE_TEXT_SIZE;
import static com.bvmdebu.nodexa.NodexaGlobals.MESSAGE_TEXT_SIZE_FT_NORMAL;
import static com.bvmdebu.nodexa.ToxVars.TOX_FILE_KIND.TOX_FILE_KIND_FTV2;
import static com.bvmdebu.nodexa.NodexaToxService.orma;

public class MessageListHolder_file_incoming_state_cancel extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener
{
    private static final String TAG = "Ndx.MessageListHolder";

    private Message message_;
    private Context context;

    View button_ok;
    View button_cancel;
    com.daimajia.numberprogressbar.NumberProgressBar ft_progressbar;
    ViewGroup ft_preview_container;
    ViewGroup ft_export_button_container;
    ViewGroup ft_buttons_container;
    ImageButton ft_preview_image;
    ImageButton ft_export_button;
    ImageButton ft_share_button;
    EmojiTextViewLinks textView;
    ImageView imageView;
    de.hdodenhof.circleimageview.CircleImageView img_avatar;
    TextView date_time;
    ViewGroup layout_message_container;
    ViewGroup rounded_bg_container;
    boolean is_selected = false;
    TextView message_text_date_string;
    ViewGroup message_text_date;
    me.jagar.chatvoiceplayerlibrary.vVoicePlayerView ft_audio_player;

    public MessageListHolder_file_incoming_state_cancel(View itemView, Context c)
    {
        super(itemView);

        // Log.i(TAG, "MessageListHolder");

        this.context = c;

        button_ok = itemView.findViewById(R.id.ft_button_ok);
        button_cancel = itemView.findViewById(R.id.ft_button_cancel);
        ft_progressbar = (com.daimajia.numberprogressbar.NumberProgressBar) itemView.findViewById(R.id.ft_progressbar);
        ft_preview_container = (ViewGroup) itemView.findViewById(R.id.ft_preview_container);
        ft_buttons_container = (ViewGroup) itemView.findViewById(R.id.ft_buttons_container);
        ft_preview_image = (ImageButton) itemView.findViewById(R.id.ft_preview_image);
        rounded_bg_container = (ViewGroup) itemView.findViewById(R.id.ft_incoming_rounded_bg);
        textView = (EmojiTextViewLinks) itemView.findViewById(R.id.m_text);
        imageView = (ImageView) itemView.findViewById(R.id.m_icon);
        img_avatar = findIncomingAvatarView(itemView);
        date_time = (TextView) itemView.findViewById(R.id.date_time);
        layout_message_container = (ViewGroup) itemView.findViewById(R.id.layout_message_container);
        message_text_date_string = (TextView) itemView.findViewById(R.id.message_text_date_string);
        message_text_date = (ViewGroup) itemView.findViewById(R.id.message_text_date);
        ft_export_button_container = (ViewGroup) itemView.findViewById(R.id.ft_export_button_container);
        ft_export_button = (ImageButton) itemView.findViewById(R.id.ft_export_button);
        ft_share_button = (ImageButton) itemView.findViewById(R.id.ft_share_button);
        ft_audio_player = itemView.findViewById(R.id.ft_audio_player);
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

    @SuppressLint("ClickableViewAccessibility")
    public void bindMessageList(Message m)
    {
        // Log.i(TAG, "bindMessageList");

        if (m == null)
        {
            // TODO: should never be null!!
            // only afer a crash
            m = new Message();
        }

        message_ = m;

        FileAttachmentUiHelper.hideGenericFileBar(itemView);
        ft_audio_player.setVisibility(View.GONE);
        ft_preview_image.getLayoutParams().height = (int)dp2px(150);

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

        is_selected = false;
        if (selected_messages.isEmpty())
        {
            is_selected = false;
        }
        else
        {
            is_selected = selected_messages.contains(m.id);
        }

        if (is_selected)
        {
            layout_message_container.setBackgroundColor(Color.GRAY);
        }
        else
        {
            layout_message_container.setBackgroundColor(Color.TRANSPARENT);
        }

        // ft_preview_container.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.FILL_PARENT, 150));
        // ft_preview_image.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.FILL_PARENT, 150));

        int attachment_preview_size = PREF__compact_chatlist ? 180 : 220;
        resize_viewgroup(ft_preview_container, attachment_preview_size);
        resize_view(ft_preview_image, attachment_preview_size);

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


        itemView.setOnClickListener(this);
        itemView.setOnLongClickListener(this);

        layout_message_container.setOnClickListener(onclick_listener);
        layout_message_container.setOnLongClickListener(onlongclick_listener);

        date_time.setText(long_date_time_format(m.rcvd_timestamp));

        final Message message = m;

        textView.addAutoLinkMode(AutoLinkMode.MODE_URL, AutoLinkMode.MODE_EMAIL, AutoLinkMode.MODE_HASHTAG,
                                 AutoLinkMode.MODE_MENTION);

        button_ok.setVisibility(View.GONE);
        button_cancel.setVisibility(View.GONE);
        ft_progressbar.setVisibility(View.GONE);
        ft_buttons_container.setVisibility(View.GONE);
        textView.setVisibility(View.VISIBLE);
        imageView.setVisibility(View.VISIBLE);

        final Message message2 = message;

        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, MESSAGE_TEXT_SIZE[PREF__global_font_size]);

        final boolean hasAttachmentPath = (message.filename_fullpath != null) && (message.filename_fullpath.length() > 0);

        if ((message.filedb_id == -1) && (!hasAttachmentPath))
        {
            textView.setAutoLinkText("" + message.text + "\n *canceled*");
            if (MESSAGE_TEXT_SIZE[PREF__global_font_size] > MESSAGE_TEXT_SIZE_FT_NORMAL)
            {
                textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, MESSAGE_TEXT_SIZE_FT_NORMAL);
            }

            ft_preview_image.setImageDrawable(null);
            ft_preview_container.setVisibility(View.GONE);
            ft_preview_image.setVisibility(View.GONE);
            ft_export_button_container.setVisibility(View.GONE);
            ft_export_button.setVisibility(View.GONE);
            ft_share_button.setVisibility(View.GONE);
        }
        else
        {
            textView.setAutoLinkText("" + message.text + "\n OK");
            if (MESSAGE_TEXT_SIZE[PREF__global_font_size] > MESSAGE_TEXT_SIZE_FT_NORMAL)
            {
                textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, MESSAGE_TEXT_SIZE_FT_NORMAL);
            }

            String export_filename_with_path = check_if_incoming_file_was_exported(message2);

            boolean is_image = false;
            boolean is_video = false;
            boolean is_audio = false;
            boolean is_generic_file = false;
            String mimeType = FileAttachmentUiHelper.guessMimeType(message.filename_fullpath);
            is_image = FileAttachmentUiHelper.isImageMime(mimeType);
            is_video = FileAttachmentUiHelper.isVideoMime(mimeType);
            is_audio = FileAttachmentUiHelper.isAudioMime(mimeType);

            // Log.i(TAG, "getView:033:STATE:CANCEL:OK:is_image=" + is_image);

            if (is_image)
            {

                //                final Drawable d3 = new IconicsDrawable(this.context).
                //                        icon(GoogleMaterial.Icon.gmd_photo).
                //                        backgroundColor(Color.TRANSPARENT).
                //                        color(Color.parseColor("#AA000000")).sizeDp(50);

                // ft_preview_image.setImageDrawable(d3);
                ft_preview_image.setImageResource(R.drawable.round_loading_animation);
                // final ImageButton ft_preview_image_ = ft_preview_image;

                if (PREF__compact_chatlist)
                {
                    textView.setVisibility(View.GONE);
                    imageView.setVisibility(View.GONE);
                }
                else
                {
                    textView.setVisibility(View.VISIBLE);
                    textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, MESSAGE_TEXT_SIZE[PREF__global_font_size]);
                }

                if (VFS_ENCRYPT)
                {
                    ft_preview_image.setOnTouchListener(new View.OnTouchListener()
                    {
                        @Override
                        public boolean onTouch(View v, MotionEvent event)
                        {
                            if (event.getAction() == MotionEvent.ACTION_UP)
                            {
                                try
                                {
                                    Intent intent = new Intent(v.getContext(), ImageviewerActivity.class);
                                    intent.putExtra("image_filename", message2.filename_fullpath);
                                    v.getContext().startActivity(intent);
                                }
                                catch (Exception e)
                                {
                                    e.printStackTrace();
                                    Log.i(TAG, "open_attachment_intent:EE:" + e.getMessage());
                                }
                            }
                            else
                            {
                            }
                            return true;
                        }
                    });


                    info.guardianproject.iocipher.File f2 = new info.guardianproject.iocipher.File(
                            message2.filename_fullpath);
                    try
                    {
                        // Log.i(TAG, "glide:img:001");

                        final RequestOptions glide_options = new RequestOptions().fitCenter().optionalTransform(
                                new RoundedCorners((int) dp2px(20)));
                        // apply(glide_options).

                        // loadImageFromUri(context, Uri.fromFile(new File(message2.filename_fullpath)), ft_preview_image,
                        //                  true);
                        Glide.
                                with(context).
                                load(f2).
                                diskCacheStrategy(DiskCacheStrategy.RESOURCE).
                                skipMemoryCache(false).
                                priority(Priority.LOW).
                                placeholder(R.drawable.round_loading_animation).
                                into(ft_preview_image);
                        // Log.i(TAG, "glide:img:002");

                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
	                    }
	                }
                else
                {
                    ft_preview_image.setOnTouchListener(new View.OnTouchListener()
                    {
                        @Override
                        public boolean onTouch(View v, MotionEvent event)
                        {
                            if (event.getAction() == MotionEvent.ACTION_UP)
                            {
                                try
                                {
                                    Intent intent = new Intent(v.getContext(), ImageviewerActivity_SD.class);
                                    intent.putExtra("image_filename", message2.filename_fullpath);
                                    v.getContext().startActivity(intent);
                                }
                                catch (Exception e)
                                {
                                    e.printStackTrace();
                                    Log.i(TAG, "open_attachment_intent:EE:" + e.getMessage());
                                }
                            }
                            return true;
                        }
                    });

                    java.io.File f2 = new java.io.File(message2.filename_fullpath);
                    try
                    {
                        Glide.
                                with(context).
                                load(f2).
                                diskCacheStrategy(DiskCacheStrategy.RESOURCE).
                                skipMemoryCache(false).
                                priority(Priority.LOW).
                                placeholder(R.drawable.round_loading_animation).
                                into(ft_preview_image);
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                }
            }
            else if (is_video)  // ---- a video ----
            {
                try
                {
                    final Drawable d4 = new IconicsDrawable(context).
                            icon(GoogleMaterial.Icon.gmd_ondemand_video).
                            backgroundColor(Color.TRANSPARENT).
                            color(Color.WHITE).sizeDp(50);

                    int video_preview_size = PREF__compact_chatlist ? 180 : 220;
                    resize_view(ft_preview_image, video_preview_size);

                    try
                    {
                        Object preview_source;
                        if (export_filename_with_path != null)
                        {
                            preview_source = new java.io.File(export_filename_with_path);
                        }
                        else if (VFS_ENCRYPT)
                        {
                            info.guardianproject.iocipher.File vfsFile =
                                    new info.guardianproject.iocipher.File(message2.filename_fullpath);
                            String tempName = copy_vfs_file_to_real_file(vfsFile.getParent(), vfsFile.getName(),
                                                                         SD_CARD_TMP_DIR, "_thumb");
                            preview_source = (tempName == null) ? vfsFile : new java.io.File(SD_CARD_TMP_DIR + "/" +
                                                                                              tempName);
                        }
                        else
                        {
                            preview_source = new java.io.File(message2.filename_fullpath);
                        }

                        Glide.
                                with(context).
                                load(preview_source).
                                diskCacheStrategy(DiskCacheStrategy.RESOURCE).
                                skipMemoryCache(false).
                                priority(Priority.LOW).
                                placeholder(R.drawable.round_loading_animation).
                                error(d4).
                                into(ft_preview_image);
                    }
                    catch (Exception e)
                    {
                        Glide.
                                with(context).
                                load(d4).
                                diskCacheStrategy(DiskCacheStrategy.NONE).
                                skipMemoryCache(false).
                                priority(Priority.LOW).
                                into(ft_preview_image);
                    }

                    ft_preview_image.setOnTouchListener(new View.OnTouchListener()
                    {
                        @Override
                        public boolean onTouch(View v, MotionEvent event)
                        {
                            if (event.getAction() == MotionEvent.ACTION_UP)
                            {
                                Intent intent = new Intent(v.getContext(), VideoViewerActivity.class);
                                if (export_filename_with_path != null)
                                {
                                    intent.putExtra("video_filename", export_filename_with_path);
                                }
                                else
                                {
                                    intent.putExtra("video_filename", message2.filename_fullpath);
                                    intent.putExtra("vfs_video", VFS_ENCRYPT ? "1" : "0");
                                }
                                v.getContext().startActivity(intent);
                            }
                            return true;
                        }
                    });
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
            else if (is_audio) // ---- an audio file ----
            {
                if (PREF__compact_chatlist)
                {
                    textView.setVisibility(View.GONE);
                    imageView.setVisibility(View.GONE);
                }

                ft_progressbar.setVisibility(View.GONE);
                ft_buttons_container.setVisibility(View.GONE);
                button_ok.setVisibility(View.GONE);
                button_cancel.setVisibility(View.GONE);

                ft_preview_container.setVisibility(View.VISIBLE);
                ft_preview_image.setVisibility(View.GONE);

                ft_audio_player.setVisibility(View.VISIBLE);

                resize_viewgroup(ft_preview_container, 55);
                resize_view(ft_preview_image, 1);

                ft_audio_player.refreshPlayer(message2.filename_fullpath);
                ft_audio_player.refreshVisualizer();
            }
            else // ---- not an image or a video ----
            {
                is_generic_file = true;
                String displayName = FileAttachmentUiHelper.fileNameFromPath(message2.filename_fullpath);
                long fileSize = -1;
                try
                {
                    FileDB file_ = (FileDB) orma.selectFromFileDB().idEq(message2.filedb_id).get(0);
                    displayName = file_.file_name;
                    fileSize = file_.filesize;
                }
                catch (Exception ignored)
                {
                }
                FileAttachmentUiHelper.showGenericFileBar(itemView, ft_preview_image, ft_preview_container,
                                                          message2.filename_fullpath, displayName, fileSize,
                                                          new View.OnClickListener()
                                                          {
                                                              @Override
                                                              public void onClick(View v)
                                                              {
                                                                  open_incoming_generic_file(message2,
                                                                                             export_filename_with_path,
                                                                                             v.getContext());
                                                              }
                                                          });
            }

            ft_export_button_container.setVisibility(View.GONE);
            ft_export_button.setVisibility(View.GONE);
            ft_share_button.setVisibility(View.GONE);

            if (export_filename_with_path == null)
            {
                ft_export_button.setImageResource(android.R.drawable.ic_menu_save);
            }
            else
            {
                ft_export_button.setImageResource(android.R.drawable.ic_menu_set_as);
                ft_share_button.setVisibility(View.GONE);
            }

            ft_export_button.setOnTouchListener(new View.OnTouchListener()
            {
                @Override
                public boolean onTouch(View v, MotionEvent event)
                {
                    if (event.getAction() == MotionEvent.ACTION_UP)
                    {
                        try
                        {
                            new AlertDialog.Builder(v.getContext()).setIcon(R.mipmap.ic_launcher).
                                    setTitle("Save file to Downloads?").
                                    setCancelable(true).
                                    setNeutralButton("Save", new DialogInterface.OnClickListener()
                                    {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which)
                                        {
                                            final int view_position_in_adapter = getAbsoluteAdapterPosition();
                                            final RecyclerView.Adapter<? extends RecyclerView.ViewHolder> adapter = getBindingAdapter();

                                            getBindingAdapter().notifyItemChanged(1);

                                            try
                                            {
                                                final String export_filename =
                                                        SD_CARD_FILES_EXPORT_DIR + "/" + message2.tox_friendpubkey +
                                                        "/";
                                                final FileDB file_ = (FileDB) orma.selectFromFileDB().idEq(
                                                        message2.filedb_id).get(0);
                                                ProgressDialog progressDialog2 = null;

                                                try
                                                {
                                                    progressDialog2 = ProgressDialog.show(v.getContext(), "",
                                                                                          "saving file ...");
                                                    progressDialog2.setCanceledOnTouchOutside(false);
                                                    progressDialog2.setOnCancelListener(
                                                            new DialogInterface.OnCancelListener()
                                                            {
                                                                @Override
                                                                public void onCancel(DialogInterface dialog)
                                                                {
                                                                }
                                                            });
                                                }
                                                catch (Exception e3)
                                                {
                                                    e3.printStackTrace();
                                                    Log.i(TAG, "save_selected_messages:EE1:" + e3.getMessage());
                                                }

                                                new MainActivity.save_selected_message_custom_asynchtask(v.getContext(),
                                                                                                         progressDialog2,
                                                                                                         file_,
                                                                                                         export_filename,
                                                                                                         adapter,
                                                                                                         view_position_in_adapter,
                                                                                                         v).execute();
                                            }
                                            catch (Exception e)
                                            {
                                            }
                                        }
                                    }).
                                    setNegativeButton("Cancel", new DialogInterface.OnClickListener()
                                    {
                                        public void onClick(DialogInterface dialog, int id)
                                        {
                                        }
                                    }).
                                    show();
                        }
                        catch (Exception e)
                        {
                        }
                    }
                    return true;
                }
            });

            ft_share_button.setOnTouchListener(new View.OnTouchListener()
            {
                @Override
                public boolean onTouch(View v, MotionEvent event)
                {
                    if (event.getAction() == MotionEvent.ACTION_UP)
                    {
                        try
                        {
                            try_to_share_file(message2, export_filename_with_path, v.getContext());
                        }
                        catch (Exception ignored)
                        {
                        }
                    }
                    return true;
                }
            });

            ft_preview_container.setVisibility(is_audio ? View.VISIBLE : View.GONE);
            ft_preview_image.setVisibility((is_audio || is_generic_file) ? View.GONE : View.VISIBLE);
        }

        int avatar_size = PREF__compact_chatlist ?
                MESSAGE_AVATAR_HEIGHT_COMPACT_LAYOUT[PREF__global_font_size] :
                MESSAGE_AVATAR_HEIGHT_NORMAL_LAYOUT[PREF__global_font_size];
        HelperGeneric.fill_friend_avatar_icon(m, context, img_avatar, avatar_size);
        HelperGeneric.set_avatar_img_height_in_chat(img_avatar);
    }

    public void try_to_share_file(Message message2, String export_filename_with_path, final Context c)
    {
        if (export_filename_with_path != null)
        {
            share_local_file(export_filename_with_path, c);
        }
    }

    public void try_to_open_file(Message message2, String export_filename_with_path)
    {
        if (export_filename_with_path != null)
        {
            ft_preview_image.setOnTouchListener(new View.OnTouchListener()
            {
                @Override
                public boolean onTouch(View v, MotionEvent event)
                {
                    if (event.getAction() == MotionEvent.ACTION_UP)
                    {
                        open_incoming_generic_file(message2, export_filename_with_path, v.getContext());
                    }
                    return true;
                }
            });
        }
    }

    private void open_incoming_generic_file(Message message2, String export_filename_with_path, Context c)
    {
        if (export_filename_with_path != null)
        {
            open_local_file(export_filename_with_path, c);
        }
        else if (VFS_ENCRYPT)
        {
            open_vfs_file_as_temp(message2.filename_fullpath, c);
        }
        else
        {
            open_local_file(message2.filename_fullpath, c);
        }
    }

    @Override
    public void onClick(View v)
    {
        //  Log.i(TAG, "onClick");
    }

    void DetachedFromWindow(boolean release)
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
        {
            // since we need MediaDataSource which is only available on Android M and higher
            ft_audio_player.onPause();
            if (release)
            {
                ft_audio_player.onStop();
            }
        }
    }

    @Override
    public boolean onLongClick(final View v)
    {
        MessageListActivity.long_click_message_return res = onLongClick_message_helper(context, v, is_selected,
                                                                                       message_);
        is_selected = res.is_selected;
        return res.ret_value;
    }

    private View.OnClickListener onclick_listener = new View.OnClickListener()
    {
        @Override
        public void onClick(final View v)
        {
            is_selected = onClick_message_helper(v, is_selected, message_);
        }
    };

    private View.OnLongClickListener onlongclick_listener = new View.OnLongClickListener()
    {
        @Override
        public boolean onLongClick(final View v)
        {
            MessageListActivity.long_click_message_return res = onLongClick_message_helper(context, v, is_selected,
                                                                                           message_);
            is_selected = res.is_selected;
            return res.ret_value;
        }
    };

    private void resize_viewgroup(ViewGroup vg, int height_in_dp)
    {
        try
        {
            float pixels = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, height_in_dp,
                                                     vg.getResources().getDisplayMetrics());
            LinearLayout.LayoutParams params3 = (LinearLayout.LayoutParams) vg.getLayoutParams();
            if (params3.height != (int) pixels)
            {
                params3.height = (int) pixels;
                vg.setLayoutParams(params3);
            }
        }
        catch (Exception e)
        {
        }
    }

    private void resize_view(View vg, int height_in_dp)
    {
        try
        {
            float pixels = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, height_in_dp,
                                                     vg.getResources().getDisplayMetrics());
            LinearLayout.LayoutParams params3 = (LinearLayout.LayoutParams) vg.getLayoutParams();
            if (params3.height != (int) pixels)
            {
                params3.height = (int) pixels;
                vg.setLayoutParams(params3);
            }
        }
        catch (Exception e)
        {
        }
    }
}
