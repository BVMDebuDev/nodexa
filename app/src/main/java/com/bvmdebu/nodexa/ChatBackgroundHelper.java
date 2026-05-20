package com.bvmdebu.nodexa;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import androidx.core.content.ContextCompat;

final class ChatBackgroundHelper
{
    private static final String PREF_CHAT_BACKGROUND_PATH = "chat_background_path";
    private static final String CHAT_BACKGROUND_FILENAME = "chat_background_image";

    private ChatBackgroundHelper()
    {
    }

    static void applyChatBackground(Activity activity, View rootView)
    {
        if ((activity == null) || (rootView == null))
        {
            return;
        }

        try
        {
            SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(activity.getApplicationContext());
            String imagePath = settings.getString(PREF_CHAT_BACKGROUND_PATH, "");

            if ((imagePath != null) && (imagePath.length() > 0))
            {
                File imageFile = new File(imagePath);
                if (imageFile.exists())
                {
                    Bitmap bitmap = decodeForScreen(activity, imagePath);
                    if (bitmap != null)
                    {
                        BitmapDrawable drawable = new BitmapDrawable(activity.getResources(),
                                                                     blurForBackdrop(activity, bitmap));
                        drawable.setGravity(Gravity.FILL);
                        drawable.setDither(true);
                        rootView.setBackground(drawable);
                        return;
                    }
                }
            }
        }
        catch (Exception ignored)
        {
        }

        rootView.setBackground(ContextCompat.getDrawable(activity, R.drawable.main_window_background));
    }

    static boolean saveCustomBackground(Context context, Uri imageUri)
    {
        if ((context == null) || (imageUri == null))
        {
            return false;
        }

        File destination = new File(context.getFilesDir(), CHAT_BACKGROUND_FILENAME);

        try (InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
             OutputStream outputStream = new FileOutputStream(destination))
        {
            if (inputStream == null)
            {
                return false;
            }

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1)
            {
                outputStream.write(buffer, 0, bytesRead);
            }

            PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext()).
                    edit().
                    putString(PREF_CHAT_BACKGROUND_PATH, destination.getAbsolutePath()).
                    apply();
            return true;
        }
        catch (Exception ignored)
        {
            return false;
        }
    }

    static void clearCustomBackground(Context context)
    {
        if (context == null)
        {
            return;
        }

        try
        {
            File imageFile = new File(context.getFilesDir(), CHAT_BACKGROUND_FILENAME);
            if (imageFile.exists())
            {
                imageFile.delete();
            }
        }
        catch (Exception ignored)
        {
        }

        PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext()).
                edit().
                remove(PREF_CHAT_BACKGROUND_PATH).
                apply();
    }

    static boolean hasCustomBackground(Context context)
    {
        if (context == null)
        {
            return false;
        }

        String imagePath = PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext()).
                getString(PREF_CHAT_BACKGROUND_PATH, "");
        return (imagePath != null) && (imagePath.length() > 0) && new File(imagePath).exists();
    }

    private static Bitmap decodeForScreen(Activity activity, String imagePath)
    {
        BitmapFactory.Options boundsOptions = new BitmapFactory.Options();
        boundsOptions.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(imagePath, boundsOptions);

        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int targetSize = Math.max(metrics.widthPixels, metrics.heightPixels);
        int sampleSize = 1;

        while ((boundsOptions.outWidth / sampleSize > targetSize) ||
               (boundsOptions.outHeight / sampleSize > targetSize))
        {
            sampleSize *= 2;
        }

        BitmapFactory.Options decodeOptions = new BitmapFactory.Options();
        decodeOptions.inSampleSize = Math.max(1, sampleSize);
        return BitmapFactory.decodeFile(imagePath, decodeOptions);
    }

    private static Bitmap blurForBackdrop(Context context, Bitmap bitmap)
    {
        if ((context == null) || (bitmap == null))
        {
            return bitmap;
        }

        Bitmap source = bitmap;
        try
        {
            int maxSide = Math.max(bitmap.getWidth(), bitmap.getHeight());
            if (maxSide > 520)
            {
                float scale = 520f / maxSide;
                source = Bitmap.createScaledBitmap(bitmap, Math.max(1, Math.round(bitmap.getWidth() * scale)),
                                                   Math.max(1, Math.round(bitmap.getHeight() * scale)), true);
            }

            Bitmap output = source.copy(Bitmap.Config.ARGB_8888, true);
            RenderScript renderScript = RenderScript.create(context.getApplicationContext());
            Allocation input = Allocation.createFromBitmap(renderScript, output);
            Allocation result = Allocation.createTyped(renderScript, input.getType());
            ScriptIntrinsicBlur blur = ScriptIntrinsicBlur.create(renderScript, Element.U8_4(renderScript));
            blur.setRadius(18f);
            blur.setInput(input);
            blur.forEach(result);
            result.copyTo(output);

            input.destroy();
            result.destroy();
            blur.destroy();
            renderScript.destroy();
            return output;
        }
        catch (Exception ignored)
        {
            return source;
        }
    }
}
