/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2026 BVMDebu <bvmdebu@bvmdebu.cc>
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * version 2 as published by the Free Software Foundation.
 */

package com.bvmdebu.nodexa;

import android.content.Context;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;
import java.net.URLConnection;
import java.util.Locale;

import androidx.documentfile.provider.DocumentFile;

final class FileAttachmentUiHelper
{
    private FileAttachmentUiHelper()
    {
    }

    static void hideGenericFileBar(View root)
    {
        if (root == null)
        {
            return;
        }

        View bar = root.findViewById(R.id.ft_generic_file_bar);
        if (bar != null)
        {
            bar.setVisibility(View.GONE);
            bar.setOnClickListener(null);
        }
    }

    static void showGenericFileBar(View root, View legacyPreview, ViewGroup previewContainer, String filePath,
                                   String displayName, long fileSize, View.OnClickListener clickListener)
    {
        if (root == null)
        {
            return;
        }

        View bar = root.findViewById(R.id.ft_generic_file_bar);
        if (bar == null)
        {
            return;
        }

        if (legacyPreview != null)
        {
            legacyPreview.setVisibility(View.GONE);
        }
        if (previewContainer != null)
        {
            previewContainer.setVisibility(View.GONE);
        }

        String fileName = cleanDisplayName(displayName);
        if (fileName.length() == 0)
        {
            fileName = cleanDisplayName(fileNameFromPath(filePath));
        }
        if (fileName.length() == 0)
        {
            fileName = root.getContext().getString(R.string.file_attachment_unknown_name);
        }

        TextView nameView = bar.findViewById(R.id.ft_generic_file_name);
        TextView metaView = bar.findViewById(R.id.ft_generic_file_meta);

        if (nameView != null)
        {
            nameView.setText(fileName);
        }
        if (metaView != null)
        {
            metaView.setText(makeMeta(fileName, fileSize));
        }

        bar.setContentDescription(root.getContext().getString(R.string.file_attachment_open_with, fileName));
        bar.setOnClickListener(clickListener);
        bar.setVisibility(View.VISIBLE);
    }

    static String guessMimeType(String fileNameOrPath)
    {
        String mimeType = null;
        try
        {
            if (fileNameOrPath != null)
            {
                mimeType = URLConnection.guessContentTypeFromName(fileNameOrPath.toLowerCase(Locale.US));
            }
        }
        catch (Exception ignored)
        {
        }
        return mimeType;
    }

    static boolean isImageMime(String mimeType)
    {
        return (mimeType != null) && mimeType.startsWith("image/");
    }

    static boolean isAudioMime(String mimeType)
    {
        return (mimeType != null) && mimeType.startsWith("audio/");
    }

    static boolean isVideoMime(String mimeType)
    {
        return (mimeType != null) && mimeType.startsWith("video/");
    }

    static String fileNameFromPath(String path)
    {
        if ((path == null) || (path.length() == 0))
        {
            return "";
        }

        try
        {
            String lastSegment = Uri.parse(path).getLastPathSegment();
            if ((lastSegment != null) && (lastSegment.length() > 0))
            {
                return lastSegment;
            }
        }
        catch (Exception ignored)
        {
        }

        try
        {
            return new File(path).getName();
        }
        catch (Exception ignored)
        {
        }

        int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    static String fileNameFromStorageUri(Context context, String uriString)
    {
        try
        {
            DocumentFile documentFile = DocumentFile.fromSingleUri(context, Uri.parse(uriString));
            if ((documentFile != null) && (documentFile.getName() != null))
            {
                return documentFile.getName();
            }
        }
        catch (Exception ignored)
        {
        }
        return fileNameFromPath(uriString);
    }

    static long localFileSize(String path)
    {
        try
        {
            File file = new File(path);
            if (file.exists() && file.isFile())
            {
                return file.length();
            }
        }
        catch (Exception ignored)
        {
        }
        return -1;
    }

    private static String makeMeta(String fileName, long fileSize)
    {
        String extension = "";
        int dot = fileName.lastIndexOf('.');
        if ((dot >= 0) && (dot < fileName.length() - 1))
        {
            extension = fileName.substring(dot + 1).toUpperCase(Locale.US);
        }
        if (extension.length() == 0)
        {
            extension = "FILE";
        }

        if (fileSize > 0)
        {
            return extension + " · " + formatBytes(fileSize);
        }
        return extension;
    }

    private static String formatBytes(long bytes)
    {
        if (bytes < 1024)
        {
            return bytes + " B";
        }
        double value = bytes / 1024.0d;
        if (value < 1024.0d)
        {
            return String.format(Locale.US, "%.1f KB", value);
        }
        value = value / 1024.0d;
        if (value < 1024.0d)
        {
            return String.format(Locale.US, "%.1f MB", value);
        }
        return String.format(Locale.US, "%.1f GB", value / 1024.0d);
    }

    private static String cleanDisplayName(String value)
    {
        if (value == null)
        {
            return "";
        }
        return value.trim();
    }
}
