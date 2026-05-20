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

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageButton;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.github.chrisbanes.photoview.PhotoView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

import static com.bvmdebu.nodexa.MainActivity.VFS_ENCRYPT;

public class ImageviewerActivity_SD extends NodexaAppCompatActivity
{
    private static final String TAG = "Ndx.ImageviewerActySD";

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_imageviewer);

        // TODO: bad!
        String image_filename = "/xx/xyz.png";
        String storage_frame_work = "0";

        try
        {
            storage_frame_work = getIntent().getStringExtra("storage_frame_work");
        }
        catch (Exception e)
        {
            e.getMessage();
        }

        if (storage_frame_work == null)
        {
            storage_frame_work = "0";
        }

        Uri uri = null;
        if (storage_frame_work.equals("1"))
        {
            uri = Uri.parse(getIntent().getStringExtra("image_filename"));
        }
        else
        {
            try
            {
                image_filename = getIntent().getStringExtra("image_filename");
                // Log.i(TAG, "onCreate:image_filename=" + image_filename);
            }
            catch (Exception e)
            {
                e.getMessage();
            }
        }

        final PhotoView photoView = (PhotoView) findViewById(R.id.big_image);
        ImageButton closeButton = (ImageButton) findViewById(R.id.image_viewer_close);
        ImageButton saveButton = (ImageButton) findViewById(R.id.image_viewer_save);
        photoView.setImageResource(R.drawable.round_loading_animation);

        final Handler imageviewer_handler = new Handler(getMainLooper());
        final Uri save_uri = uri;
        final String save_image_filename = image_filename;
        final String save_storage_frame_work = storage_frame_work;

        closeButton.setOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> {
            InputStream inputStream = null;
            try
            {
                String fileName;
                if (save_storage_frame_work.equals("1"))
                {
                    inputStream = getContentResolver().openInputStream(save_uri);
                    fileName = "nodexa_image";
                    try
                    {
                        androidx.documentfile.provider.DocumentFile documentFile =
                                androidx.documentfile.provider.DocumentFile.fromSingleUri(this, save_uri);
                        if ((documentFile != null) && (documentFile.getName() != null))
                        {
                            fileName = documentFile.getName();
                        }
                    }
                    catch (Exception ignored)
                    {
                    }
                }
                else
                {
                    File file = new File(save_image_filename);
                    inputStream = new FileInputStream(file);
                    fileName = file.getName();
                }

                String saved = HelperGeneric.write_stream_to_downloads(this, inputStream, fileName);
                if (saved == null)
                {
                    saved = "Downloads/Nodexa/" + fileName;
                }
                Toast.makeText(this, "Saved to " + saved, Toast.LENGTH_SHORT).show();
            }
            catch (Exception e)
            {
                Toast.makeText(this, "Could not save image", Toast.LENGTH_SHORT).show();
            }
            finally
            {
                try
                {
                    if (inputStream != null)
                    {
                        inputStream.close();
                    }
                }
                catch (Exception ignored)
                {
                }
            }
        });

        if (VFS_ENCRYPT)
        {
            if (storage_frame_work.equals("0"))
            {
                final String image_filename_ = image_filename;
                java.io.File f2 = new java.io.File(image_filename_);

                try
                {
                    RequestOptions req_options = new RequestOptions(); //.onlyRetrieveFromCache(true);

                    Glide.
                            with(this).
                            load(f2).
                            diskCacheStrategy(DiskCacheStrategy.RESOURCE).
                            skipMemoryCache(false).
                            apply(req_options).
                            placeholder(R.drawable.round_loading_animation).
                            into(photoView);
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
            else
            {
                try
                {
                    RequestOptions req_options = new RequestOptions(); //.onlyRetrieveFromCache(true);

                    Glide.
                            with(this).
                            load(uri).
                            diskCacheStrategy(DiskCacheStrategy.RESOURCE).
                            skipMemoryCache(false).
                            apply(req_options).
                            placeholder(R.drawable.round_loading_animation).
                            into(photoView);
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        }
    }
}
