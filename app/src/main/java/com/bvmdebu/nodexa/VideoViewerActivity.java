/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2017 BVMDebu <bvmdebu@bvmdebu.cc>
 */

package com.bvmdebu.nodexa;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.VideoView;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

import androidx.appcompat.app.AppCompatActivity;
import androidx.documentfile.provider.DocumentFile;

import static com.bvmdebu.nodexa.HelperGeneric.copy_vfs_file_to_real_file;
import static com.bvmdebu.nodexa.HelperGeneric.get_fileExt;
import static com.bvmdebu.nodexa.MainActivity.SD_CARD_TMP_DIR;

public class VideoViewerActivity extends NodexaAppCompatActivity
{
    private String tempVideoPath = null;
    private String videoPath = null;
    private Uri videoUri = null;
    private boolean isVfsVideo = false;
    private boolean isStorageFrameworkVideo = false;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_viewer);

        VideoView videoView = findViewById(R.id.video_viewer_video);
        ProgressBar progressBar = findViewById(R.id.video_viewer_progress);
        ImageButton closeButton = findViewById(R.id.video_viewer_close);
        ImageButton saveButton = findViewById(R.id.video_viewer_save);

        videoPath = getIntent().getStringExtra("video_filename");
        isVfsVideo = "1".equals(getIntent().getStringExtra("vfs_video"));
        isStorageFrameworkVideo = "1".equals(getIntent().getStringExtra("storage_frame_work"));

        closeButton.setOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> saveVideoToDownloads());

        try
        {
            if (isStorageFrameworkVideo)
            {
                videoUri = Uri.parse(videoPath);
                videoView.setVideoURI(videoUri);
            }
            else if (isVfsVideo)
            {
                info.guardianproject.iocipher.File vfsFile = new info.guardianproject.iocipher.File(videoPath);
                String ext = get_fileExt(vfsFile.getName());
                String suffix = (ext == null || ext.length() < 1) ? "_video" : "_video." + ext;
                String tempName = copy_vfs_file_to_real_file(vfsFile.getParent(), vfsFile.getName(), SD_CARD_TMP_DIR,
                                                             suffix);
                if (tempName == null)
                {
                    throw new IllegalStateException("Could not prepare video");
                }
                tempVideoPath = SD_CARD_TMP_DIR + "/" + tempName;
                videoView.setVideoPath(tempVideoPath);
            }
            else
            {
                videoView.setVideoPath(videoPath);
            }

            MediaController controller = new MediaController(this);
            controller.setAnchorView(videoView);
            videoView.setMediaController(controller);
            videoView.setOnPreparedListener(mp -> {
                progressBar.setVisibility(View.GONE);
                videoView.start();
                controller.show();
            });
            videoView.setOnErrorListener((mp, what, extra) -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Could not play video", Toast.LENGTH_SHORT).show();
                return true;
            });
        }
        catch (Exception e)
        {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Could not open video", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveVideoToDownloads()
    {
        InputStream inputStream = null;
        try
        {
            String fileName = "nodexa_video";
            if (isStorageFrameworkVideo)
            {
                inputStream = getContentResolver().openInputStream(videoUri);
                DocumentFile documentFile = DocumentFile.fromSingleUri(this, videoUri);
                if ((documentFile != null) && (documentFile.getName() != null))
                {
                    fileName = documentFile.getName();
                }
            }
            else if (isVfsVideo)
            {
                info.guardianproject.iocipher.File file = new info.guardianproject.iocipher.File(videoPath);
                String saved = HelperGeneric.export_vfs_file_to_downloads(this, file.getParent(), file.getName(),
                                                                          file.getName());
                Toast.makeText(this, "Saved to " + ((saved == null) ? "Downloads/Nodexa/" + file.getName() : saved),
                               Toast.LENGTH_SHORT).show();
                return;
            }
            else
            {
                File file = new File(videoPath);
                inputStream = new FileInputStream(file);
                fileName = file.getName();
            }

            String saved = HelperGeneric.write_stream_to_downloads(this, inputStream, fileName);
            Toast.makeText(this, "Saved to " + ((saved == null) ? "Downloads/Nodexa/" + fileName : saved),
                           Toast.LENGTH_SHORT).show();
        }
        catch (Exception e)
        {
            Toast.makeText(this, "Could not save video", Toast.LENGTH_SHORT).show();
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
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        try
        {
            if (tempVideoPath != null)
            {
                new File(tempVideoPath).delete();
            }
        }
        catch (Exception ignored)
        {
        }
    }
}
