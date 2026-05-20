/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2026 BVMDebu <bvmdebu@bvmdebu.cc>
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * version 2 as published by the Free Software Foundation.
 */

package com.bvmdebu.nodexa;

import android.app.ProgressDialog;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import static com.bvmdebu.nodexa.CallingActivity.initializeScreenshotSecurity;
import static com.bvmdebu.nodexa.HelperGeneric.update_savedata_file_wrapper;
import static com.bvmdebu.nodexa.MainActivity.manually_log_out;
import static com.bvmdebu.nodexa.NodexaGlobals.PREF__DB_secrect_key__user_hash;

public class BackupActivity extends NodexaAppCompatActivity
{
    private static final String TAG = "Ndx.BackupActivity";
    private static final int REQUEST_CREATE_BACKUP = 6201;
    private static final int REQUEST_IMPORT_BACKUP = 6202;
    private static final int REQUEST_ENABLE_BIOMETRIC_AFTER_IMPORT = 6203;
    private static final String BACKUP_MANIFEST = "nodexa_backup_manifest.txt";
    private static final String ROOT_FILES = "files";
    private static final String ROOT_SHARED_PREFS = "shared_prefs";
    private static final String ROOT_DBS = "app_dbs";
    private static final String ROOT_VFS = "app_vfs";
    private static final String ROOT_PORTABLE_VFS = "portable_vfs_files";
    private static final String ROOT_EXTERNAL_FILES = "external_files";
    private static final String TOX_SAVEDATA_FILENAME = "savedata.tox";
    private static final byte[] ENCRYPTED_BACKUP_MAGIC = "NDXBK1".getBytes(StandardCharsets.US_ASCII);
    private static final int BACKUP_KDF_ITERATIONS = 150000;
    private static final int BACKUP_KEY_BITS = 256;
    private static final int BACKUP_SALT_BYTES = 16;
    private static final int BACKUP_GCM_IV_BYTES = 12;
    private static final int BACKUP_GCM_TAG_BITS = 128;
    private static final Set<String> DEVICE_SECURITY_PREF_KEYS = new HashSet<String>()
    {{
        add("PW_SET_SCREEN_DONE");
        add("DB_secrect_key");
        add("biometric_required");
        add("biometric_encrypted_hash");
        add("biometric_iv");
    }};

    private String pendingCreatePassword = "";
    private boolean setupImportMode = false;
    private boolean waitingForPostImportBiometric = false;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup);
        initializeScreenshotSecurity(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                finish();
            }
        });

        TextView title = findViewById(R.id.backup_title);
        TextView summary = findViewById(R.id.backup_summary);
        MaterialButton createButton = findViewById(R.id.button_create_backup);
        MaterialButton importButton = findViewById(R.id.button_import_backup);
        setupImportMode = getIntent().getBooleanExtra("setup_import", false);

        title.setText(R.string.backup_title);
        summary.setText(setupImportMode ? R.string.backup_setup_import_summary : R.string.backup_summary);

        if (setupImportMode)
        {
            createButton.setVisibility(View.GONE);
        }

        createButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                showCreateBackupPasswordDialog();
            }
        });

        importButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                launchImportBackupPicker();
            }
        });
    }

    private void launchCreateBackupPicker()
    {
        try
        {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/zip");
            intent.putExtra(Intent.EXTRA_TITLE, makeBackupFileName());
            startActivityForResult(intent, REQUEST_CREATE_BACKUP);
        }
        catch (Exception e)
        {
            Log.e(TAG, "launchCreateBackupPicker", e);
            Toast.makeText(this, R.string.backup_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void showCreateBackupPasswordDialog()
    {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_backup_password, null);
        TextView title = dialogView.findViewById(R.id.backup_password_title);
        TextView message = dialogView.findViewById(R.id.backup_password_message);
        com.google.android.material.textfield.TextInputEditText passwordView = dialogView.findViewById(
                R.id.backup_password);
        MaterialButton continueButton = dialogView.findViewById(R.id.button_backup_password_continue);
        MaterialButton skipButton = dialogView.findViewById(R.id.button_backup_password_skip);

        title.setText(R.string.backup_password_create_title);
        message.setText(R.string.backup_password_create_message);
        continueButton.setText(R.string.backup_password_continue);
        skipButton.setText(R.string.backup_password_skip);

        final AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        continueButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                pendingCreatePassword = passwordView.getText() == null ? "" : passwordView.getText().toString();
                dialog.dismiss();
                launchCreateBackupPicker();
            }
        });
        skipButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                pendingCreatePassword = "";
                dialog.dismiss();
                launchCreateBackupPicker();
            }
        });
        showGlassDialog(dialog);
    }

    private void launchImportBackupPicker()
    {
        try
        {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQUEST_IMPORT_BACKUP);
        }
        catch (Exception e)
        {
            Log.e(TAG, "launchImportBackupPicker", e);
            Toast.makeText(this, R.string.backup_error, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);

        if ((requestCode == REQUEST_ENABLE_BIOMETRIC_AFTER_IMPORT) && waitingForPostImportBiometric)
        {
            waitingForPostImportBiometric = false;
            showRestartRequiredDialog();
            return;
        }

        if ((resultCode != RESULT_OK) || (data == null) || (data.getData() == null))
        {
            return;
        }

        final Uri uri = data.getData();
        if (requestCode == REQUEST_CREATE_BACKUP)
        {
            new CreateBackupTask(this, uri, pendingCreatePassword).execute();
            pendingCreatePassword = "";
        }
        else if (requestCode == REQUEST_IMPORT_BACKUP)
        {
            if (isEncryptedBackup(this, uri))
            {
                showImportBackupPasswordDialog(uri);
            }
            else
            {
                confirmImport(uri, "");
            }
        }
    }

    private void showImportBackupPasswordDialog(final Uri uri)
    {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_backup_password, null);
        TextView title = dialogView.findViewById(R.id.backup_password_title);
        TextView message = dialogView.findViewById(R.id.backup_password_message);
        com.google.android.material.textfield.TextInputEditText passwordView = dialogView.findViewById(
                R.id.backup_password);
        MaterialButton continueButton = dialogView.findViewById(R.id.button_backup_password_continue);
        MaterialButton skipButton = dialogView.findViewById(R.id.button_backup_password_skip);

        title.setText(R.string.backup_password_import_title);
        message.setText(R.string.backup_password_import_message);
        continueButton.setText(R.string.backup_password_import_continue);
        skipButton.setVisibility(View.GONE);

        final AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        continueButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                String password = passwordView.getText() == null ? "" : passwordView.getText().toString();
                if (password.length() == 0)
                {
                    passwordView.setError(getString(R.string.backup_password_required));
                    passwordView.requestFocus();
                    return;
                }

                dialog.dismiss();
                confirmImport(uri, password);
            }
        });
        showGlassDialog(dialog);
    }

    private void confirmImport(final Uri uri, final String backupPassword)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.backup_import_confirm_title);
        builder.setMessage(R.string.backup_import_confirm_message);
        builder.setPositiveButton(R.string.backup_import_confirm_positive, new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialog, int which)
            {
                new ImportBackupTask(BackupActivity.this, uri, backupPassword).execute();
            }
        });
        builder.setNegativeButton(android.R.string.cancel, null);
        builder.show();
    }

    private static String makeBackupFileName()
    {
        String timestamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        return "Nodexa-backup-" + timestamp + ".ndxbak";
    }

    private static File getDataDirCompat(Context context)
    {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N)
        {
            return context.getDataDir();
        }
        return new File(context.getApplicationInfo().dataDir);
    }

    private static File getRootDirectory(Context context, String rootName)
    {
        if (ROOT_FILES.equals(rootName))
        {
            return context.getFilesDir();
        }
        if (ROOT_SHARED_PREFS.equals(rootName))
        {
            return new File(getDataDirCompat(context), ROOT_SHARED_PREFS);
        }
        if (ROOT_DBS.equals(rootName))
        {
            return context.getDir("dbs", MODE_PRIVATE);
        }
        if (ROOT_VFS.equals(rootName))
        {
            return context.getDir("vfs", MODE_PRIVATE);
        }
        if (ROOT_EXTERNAL_FILES.equals(rootName))
        {
            return context.getExternalFilesDir(null);
        }
        return null;
    }

    private static void addSourceDirectory(Context context, ZipOutputStream zip, String rootName) throws IOException
    {
        File source = getRootDirectory(context, rootName);
        if ((source == null) || !source.exists())
        {
            return;
        }
        addDirectory(zip, source, rootName + "/");
    }

    private static void addSharedPreferencesDirectory(Context context, ZipOutputStream zip) throws IOException
    {
        File source = getRootDirectory(context, ROOT_SHARED_PREFS);
        if ((source == null) || !source.exists())
        {
            return;
        }

        File sanitized = new File(context.getCacheDir(), "nodexa_backup_shared_prefs");
        deleteRecursively(sanitized);
        copySharedPreferencesSanitized(source, sanitized);
        addDirectory(zip, sanitized, ROOT_SHARED_PREFS + "/");
        deleteRecursively(sanitized);
    }

    private static void copySharedPreferencesSanitized(File source, File target) throws IOException
    {
        if (source.isDirectory())
        {
            if (!target.exists() && !target.mkdirs())
            {
                throw new IOException("Unable to create sanitized shared prefs directory");
            }

            File[] children = source.listFiles();
            if (children == null)
            {
                return;
            }

            for (File child : children)
            {
                copySharedPreferencesSanitized(child, new File(target, child.getName()));
            }
            return;
        }

        File parent = target.getParentFile();
        if ((parent != null) && !parent.exists() && !parent.mkdirs())
        {
            throw new IOException("Unable to create sanitized shared prefs parent");
        }

        if (!source.getName().endsWith(".xml"))
        {
            copyDirectory(source, target);
            return;
        }

        String data;
        try (InputStream inputStream = new FileInputStream(source))
        {
            data = new String(readAll(inputStream), StandardCharsets.UTF_8);
        }

        for (String key : DEVICE_SECURITY_PREF_KEYS)
        {
            data = data.replaceAll("(?s)\\s*<[^>]+\\sname=\"" + key + "\"[^>]*/>", "");
            data = data.replaceAll("(?s)\\s*<[^>]+\\sname=\"" + key + "\"[^>]*>.*?</[^>]+>", "");
        }

        try (OutputStream outputStream = new FileOutputStream(target))
        {
            outputStream.write(data.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void addPortableDatabase(Context context, ZipOutputStream zip) throws IOException
    {
        File source = new File(getRootDirectory(context, ROOT_DBS), MainActivity.MAIN_DB_NAME);
        if (!source.exists())
        {
            addSourceDirectory(context, zip, ROOT_DBS);
            return;
        }

        File tempDb = new File(context.getCacheDir(), "nodexa_backup_portable_main.db");
        deleteRecursively(tempDb);
        try
        {
            copyDirectory(source, tempDb);
            rekeyDatabaseFile(tempDb, getCurrentDeviceDatabaseKey(), "");
            addDirectory(zip, tempDb, ROOT_DBS + "/" + MainActivity.MAIN_DB_NAME);
        }
        catch (Exception e)
        {
            Log.e(TAG, "addPortableDatabase: using raw database fallback", e);
            addSourceDirectory(context, zip, ROOT_DBS);
        }
        finally
        {
            deleteRecursively(tempDb);
        }
    }

    private static boolean addPortableVfs(Context context, ZipOutputStream zip)
    {
        try
        {
            if ((NodexaToxService.vfs == null) || !NodexaToxService.vfs.isMounted())
            {
                return false;
            }

            addVfsDirectory(zip, new info.guardianproject.iocipher.File("/datadir"), ROOT_PORTABLE_VFS + "/datadir");
            addVfsDirectory(zip, new info.guardianproject.iocipher.File("/tempdir"), ROOT_PORTABLE_VFS + "/tempdir");
            return true;
        }
        catch (Exception e)
        {
            Log.e(TAG, "addPortableVfs", e);
            return false;
        }
    }

    private static void addVfsDirectory(ZipOutputStream zip, info.guardianproject.iocipher.File source,
                                        String entryPrefix) throws IOException
    {
        if ((source == null) || !source.exists())
        {
            return;
        }

        if (source.isDirectory())
        {
            info.guardianproject.iocipher.File[] children = source.listFiles();
            if ((children == null) || (children.length == 0))
            {
                zip.putNextEntry(new ZipEntry(entryPrefix + "/"));
                zip.closeEntry();
                return;
            }

            for (info.guardianproject.iocipher.File child : children)
            {
                addVfsDirectory(zip, child, entryPrefix + "/" + child.getName());
            }
            return;
        }

        zip.putNextEntry(new ZipEntry(entryPrefix));
        try (InputStream inputStream = new info.guardianproject.iocipher.FileInputStream(source))
        {
            copy(inputStream, zip);
        }
        zip.closeEntry();
    }

    private static void ensureToxIdentityReady(Context context) throws IOException
    {
        try
        {
            update_savedata_file_wrapper();
        }
        catch (Exception e)
        {
            Log.e(TAG, "Unable to flush Tox savedata before backup", e);
        }

        File toxSavedata = new File(context.getFilesDir(), TOX_SAVEDATA_FILENAME);
        if (!toxSavedata.exists() || toxSavedata.length() <= 0)
        {
            throw new IOException("Tox identity savedata is missing");
        }
    }

    private static void validateBackupHasToxIdentity(File restoreRoot) throws IOException
    {
        File toxSavedata = new File(new File(restoreRoot, ROOT_FILES), TOX_SAVEDATA_FILENAME);
        if (!toxSavedata.exists() || toxSavedata.length() <= 0)
        {
            throw new IOException("Backup does not contain Tox identity savedata");
        }
    }

    private static boolean hasPortableVfs(File restoreRoot)
    {
        File portableVfs = new File(restoreRoot, ROOT_PORTABLE_VFS);
        return portableVfs.exists() && portableVfs.isDirectory();
    }

    private static boolean hasRawVfs(File restoreRoot)
    {
        File rawVfs = new File(restoreRoot, ROOT_VFS);
        return rawVfs.exists() && rawVfs.isDirectory();
    }

    private static void prepareRestoredDatabaseForCurrentDevice(File restoreRoot)
    {
        File restoredDb = new File(new File(restoreRoot, ROOT_DBS), MainActivity.MAIN_DB_NAME);
        if (!restoredDb.exists())
        {
            return;
        }

        try
        {
            rekeyDatabaseFile(restoredDb, "", getCurrentDeviceDatabaseKey());
        }
        catch (Exception e)
        {
            Log.i(TAG, "prepareRestoredDatabaseForCurrentDevice: database was not portable/plain");
        }
    }

    private static void normalizeRestoredPendingOutgoingWork(Context context)
    {
        File restoredDb = new File(getRootDirectory(context, ROOT_DBS), MainActivity.MAIN_DB_NAME);
        if (!restoredDb.exists())
        {
            return;
        }

        final int textType = NodexaGlobals.Nodexa_MSG_TYPE.Nodexa_MSG_TYPE_TEXT.value;
        final int fileType = NodexaGlobals.Nodexa_MSG_TYPE.Nodexa_MSG_FILE.value;
        final int pausedState = ToxVars.TOX_FILE_CONTROL.TOX_FILE_CONTROL_PAUSE.value;
        final int cancelledState = ToxVars.TOX_FILE_CONTROL.TOX_FILE_CONTROL_CANCEL.value;

        try
        {
            Class.forName("org.sqlite.JDBC");
            try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + restoredDb.getAbsolutePath(), null,
                                                                     getCurrentDeviceDatabaseKey());
                 Statement statement = connection.createStatement())
            {
                statement.executeUpdate("PRAGMA journal_mode=DELETE");

                statement.executeUpdate(
                        "UPDATE Message SET resend_count=0, sent_push=0 " +
                        "WHERE direction=1 AND Nodexa_MESSAGE_TYPE=" + textType +
                        " AND read=0 AND (message_id<0 OR resend_count=0)");

                statement.executeUpdate(
                        "UPDATE Message SET ft_outgoing_queued=1, ft_outgoing_started=0, state=" + pausedState +
                        ", sent_push=0 WHERE direction=1 AND Nodexa_MESSAGE_TYPE=" + fileType +
                        " AND ft_outgoing_queued=1 AND state<>" + cancelledState);

                statement.executeUpdate(
                        "UPDATE Filetransfer SET file_number=-1, ft_outgoing_started=0, current_position=0, " +
                        "state=" + pausedState + ", fos_open=0, tox_file_id_hex='' WHERE id IN (" +
                        "SELECT filetransfer_id FROM Message WHERE direction=1 AND Nodexa_MESSAGE_TYPE=" + fileType +
                        " AND ft_outgoing_queued=1 AND state<>" + cancelledState + ")");

                statement.executeUpdate("PRAGMA wal_checkpoint(FULL)");
            }
        }
        catch (Exception e)
        {
            Log.e(TAG, "normalizeRestoredPendingOutgoingWork", e);
        }
    }

    private static void restorePortableVfs(Context context, File restoreRoot) throws IOException
    {
        File source = new File(restoreRoot, ROOT_PORTABLE_VFS);
        if (!source.exists())
        {
            return;
        }

        File vfsDir = getRootDirectory(context, ROOT_VFS);
        if (vfsDir == null)
        {
            return;
        }

        if (!vfsDir.exists() && !vfsDir.mkdirs())
        {
            throw new IOException("Unable to create VFS directory");
        }

        File vfsFile = new File(vfsDir, MainActivity.MAIN_VFS_NAME);
        try
        {
            info.guardianproject.iocipher.VirtualFileSystem vfs = info.guardianproject.iocipher.VirtualFileSystem.get();
            try
            {
                if (vfs.isMounted())
                {
                    vfs.unmount();
                }
            }
            catch (Exception ignored)
            {
            }

            deleteRecursively(vfsFile);
            vfs.createNewContainer(vfsFile.getAbsolutePath(), getCurrentDeviceDatabaseKey());
            vfs.mount(vfsFile.getAbsolutePath(), getCurrentDeviceDatabaseKey());
            importPortableVfsDirectory(source, "");
            vfs.unmount();
        }
        catch (Exception e)
        {
            throw new IOException("Unable to restore portable encrypted media store", e);
        }
    }

    private static void importPortableVfsDirectory(File source, String vfsPath) throws IOException
    {
        if (source.isDirectory())
        {
            String targetPath = vfsPath.length() == 0 ? "/" : vfsPath;
            info.guardianproject.iocipher.File targetDir = new info.guardianproject.iocipher.File(targetPath);
            targetDir.mkdirs();

            File[] children = source.listFiles();
            if (children == null)
            {
                return;
            }

            for (File child : children)
            {
                String childPath = ("/".equals(targetPath) ? "" : targetPath) + "/" + child.getName();
                importPortableVfsDirectory(child, childPath);
            }
            return;
        }

        info.guardianproject.iocipher.File target = new info.guardianproject.iocipher.File(vfsPath);
        info.guardianproject.iocipher.File parent = target.getParentFile();
        if (parent != null)
        {
            parent.mkdirs();
        }

        try (InputStream inputStream = new FileInputStream(source);
             OutputStream outputStream = new info.guardianproject.iocipher.FileOutputStream(target))
        {
            copy(inputStream, outputStream);
        }
    }

    private static boolean isEncryptedBackup(Context context, Uri uri)
    {
        try (InputStream inputStream = context.getContentResolver().openInputStream(uri))
        {
            if (inputStream == null)
            {
                return false;
            }

            byte[] header = new byte[ENCRYPTED_BACKUP_MAGIC.length];
            int read = inputStream.read(header);
            if (read != ENCRYPTED_BACKUP_MAGIC.length)
            {
                return false;
            }

            for (int i = 0; i < ENCRYPTED_BACKUP_MAGIC.length; i++)
            {
                if (header[i] != ENCRYPTED_BACKUP_MAGIC[i])
                {
                    return false;
                }
            }
            return true;
        }
        catch (Exception e)
        {
            Log.e(TAG, "isEncryptedBackup", e);
            return false;
        }
    }

    private static SecretKeySpec deriveBackupKey(char[] password, byte[] salt) throws Exception
    {
        SecretKeyFactory factory;
        try
        {
            factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        }
        catch (Exception ignored)
        {
            factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
        }

        KeySpec spec = new PBEKeySpec(password, salt, BACKUP_KDF_ITERATIONS, BACKUP_KEY_BITS);
        byte[] key = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(key, "AES");
    }

    private static void writeBackupFile(Context context, Uri destination, File plainZip, String password) throws Exception
    {
        OutputStream outputStream = context.getContentResolver().openOutputStream(destination, "w");
        if (outputStream == null)
        {
            throw new IOException("No output stream");
        }

        try (OutputStream out = outputStream)
        {
            if ((password == null) || (password.length() == 0))
            {
                try (InputStream inputStream = new FileInputStream(plainZip))
                {
                    copy(inputStream, out);
                }
                return;
            }

            byte[] salt = new byte[BACKUP_SALT_BYTES];
            byte[] iv = new byte[BACKUP_GCM_IV_BYTES];
            SecureRandom secureRandom = new SecureRandom();
            secureRandom.nextBytes(salt);
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, deriveBackupKey(password.toCharArray(), salt),
                        new GCMParameterSpec(BACKUP_GCM_TAG_BITS, iv));

            out.write(ENCRYPTED_BACKUP_MAGIC);
            out.write(salt);
            out.write(iv);
            try (CipherOutputStream cipherOutputStream = new CipherOutputStream(out, cipher);
                 InputStream inputStream = new FileInputStream(plainZip))
            {
                copy(inputStream, cipherOutputStream);
            }
        }
    }

    private static String getCurrentDeviceDatabaseKey()
    {
        if ((PREF__DB_secrect_key__user_hash != null) && (PREF__DB_secrect_key__user_hash.length() > 0))
        {
            return PREF__DB_secrect_key__user_hash;
        }
        return MainActivity.PREF__DB_secrect_key == null ? "" : MainActivity.PREF__DB_secrect_key;
    }

    private static void rekeyDatabaseFile(File databaseFile, String oldKey, String newKey) throws Exception
    {
        Class.forName("org.sqlite.JDBC");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath(), null,
                                                                 oldKey == null ? "" : oldKey);
             Statement statement = connection.createStatement())
        {
            statement.executeUpdate("PRAGMA journal_mode=DELETE");
            statement.executeUpdate("PRAGMA wal_checkpoint(FULL)");
            statement.executeUpdate("PRAGMA rekey = '" + escapeSqlLiteral(newKey == null ? "" : newKey) + "'");
        }
    }

    private static String escapeSqlLiteral(String value)
    {
        return value.replace("'", "''");
    }

    private static void addDirectory(ZipOutputStream zip, File source, String entryPrefix) throws IOException
    {
        if (source == null || !source.exists())
        {
            return;
        }

        if (source.isDirectory())
        {
            File[] children = source.listFiles();
            if (children == null || children.length == 0)
            {
                zip.putNextEntry(new ZipEntry(entryPrefix));
                zip.closeEntry();
                return;
            }

            for (File child : children)
            {
                addDirectory(zip, child, entryPrefix + child.getName() + (child.isDirectory() ? "/" : ""));
            }
            return;
        }

        ZipEntry entry = new ZipEntry(entryPrefix);
        entry.setTime(source.lastModified());
        zip.putNextEntry(entry);
        try (InputStream inputStream = new FileInputStream(source))
        {
            copy(inputStream, zip);
        }
        zip.closeEntry();
    }

    private static void unzipToDirectory(Context context, Uri uri, File destination, String password) throws IOException
    {
        String destinationPath = destination.getCanonicalPath() + File.separator;
        boolean hasManifest = false;

        InputStream rawInput = context.getContentResolver().openInputStream(uri);
        if (rawInput == null)
        {
            throw new IOException("No input stream");
        }

        InputStream backupInput = rawInput;
        if (isEncryptedBackup(context, uri))
        {
            if ((password == null) || (password.length() == 0))
            {
                rawInput.close();
                throw new IOException("Backup password required");
            }

            consumeExpected(rawInput, ENCRYPTED_BACKUP_MAGIC);
            byte[] salt = readExactly(rawInput, BACKUP_SALT_BYTES);
            byte[] iv = readExactly(rawInput, BACKUP_GCM_IV_BYTES);

            try
            {
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.DECRYPT_MODE, deriveBackupKey(password.toCharArray(), salt),
                            new GCMParameterSpec(BACKUP_GCM_TAG_BITS, iv));
                backupInput = new CipherInputStream(rawInput, cipher);
            }
            catch (Exception e)
            {
                rawInput.close();
                throw new IOException("Unable to decrypt backup", e);
            }
        }

        try (ZipInputStream zipInput = new ZipInputStream(backupInput))
        {
            ZipEntry entry;
            while ((entry = zipInput.getNextEntry()) != null)
            {
                File outputFile = new File(destination, entry.getName());
                String outputPath = outputFile.getCanonicalPath();
                if (!outputPath.startsWith(destinationPath))
                {
                    throw new IOException("Invalid backup path");
                }

                if (BACKUP_MANIFEST.equals(entry.getName()))
                {
                    hasManifest = true;
                }

                if (entry.isDirectory())
                {
                    if (!outputFile.exists() && !outputFile.mkdirs())
                    {
                        throw new IOException("Unable to create directory");
                    }
                }
                else
                {
                    File parent = outputFile.getParentFile();
                    if ((parent != null) && !parent.exists() && !parent.mkdirs())
                    {
                        throw new IOException("Unable to create parent directory");
                    }

                    try (OutputStream outputStream = new FileOutputStream(outputFile))
                    {
                        copy(zipInput, outputStream);
                    }
                }
                zipInput.closeEntry();
            }
        }

        if (!hasManifest)
        {
            throw new IOException("Backup manifest missing");
        }
    }

    private static void consumeExpected(InputStream inputStream, byte[] expected) throws IOException
    {
        byte[] actual = readExactly(inputStream, expected.length);
        for (int i = 0; i < expected.length; i++)
        {
            if (actual[i] != expected[i])
            {
                throw new IOException("Invalid encrypted backup header");
            }
        }
    }

    private static byte[] readExactly(InputStream inputStream, int length) throws IOException
    {
        byte[] data = new byte[length];
        int offset = 0;
        while (offset < length)
        {
            int read = inputStream.read(data, offset, length - offset);
            if (read == -1)
            {
                throw new IOException("Unexpected end of backup");
            }
            offset += read;
        }
        return data;
    }

    private static byte[] readAll(InputStream inputStream) throws IOException
    {
        java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
        copy(inputStream, outputStream);
        return outputStream.toByteArray();
    }

    private static void restoreDirectory(Context context, File restoreRoot, String rootName) throws IOException
    {
        File source = new File(restoreRoot, rootName);
        File target = getRootDirectory(context, rootName);
        if (target == null)
        {
            return;
        }

        if (!target.exists() && !target.mkdirs())
        {
            throw new IOException("Unable to create restore target");
        }

        if (!source.exists())
        {
            return;
        }

        copyDirectory(source, target);
    }

    private static void clearManagedDataRoots(Context context) throws IOException
    {
        clearRoot(context, ROOT_FILES);
        clearRoot(context, ROOT_SHARED_PREFS);
        clearRoot(context, ROOT_DBS);
        clearRoot(context, ROOT_VFS);
        clearRoot(context, ROOT_EXTERNAL_FILES);
    }

    private static void clearRoot(Context context, String rootName) throws IOException
    {
        File root = getRootDirectory(context, rootName);
        if (root == null)
        {
            return;
        }

        if (!root.exists() && !root.mkdirs())
        {
            throw new IOException("Unable to create clean import target");
        }

        deleteContents(root);
    }

    private static void disableRestoredBiometricUnlock(Context context)
    {
        try
        {
            PreferenceManager.getDefaultSharedPreferences(context).edit().
                    putBoolean("biometric_required", false).
                    remove("biometric_encrypted_hash").
                    remove("biometric_iv").
                    apply();
            BiometricHelper.clearBiometric(context);
        }
        catch (Exception e)
        {
            Log.e(TAG, "disableRestoredBiometricUnlock", e);
        }
    }

    private static DeviceSecuritySnapshot captureDeviceSecurity(Context context)
    {
        DeviceSecuritySnapshot snapshot = new DeviceSecuritySnapshot();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        snapshot.biometricRequired = prefs.getBoolean("biometric_required", false);
        snapshot.biometricEncryptedHash = prefs.getString("biometric_encrypted_hash", null);
        snapshot.biometricIv = prefs.getString("biometric_iv", null);
        return snapshot;
    }

    private static void restoreDeviceSecurity(Context context, DeviceSecuritySnapshot snapshot)
    {
        PreferenceManager.getDefaultSharedPreferences(context).edit().
                putBoolean("PW_SET_SCREEN_DONE", true).
                putBoolean("biometric_required", false).
                remove("biometric_encrypted_hash").
                remove("biometric_iv").
                remove("DB_secrect_key").
                apply();
        BiometricHelper.clearBiometric(context);
    }

    private static void copyDirectory(File source, File target) throws IOException
    {
        if (source.isDirectory())
        {
            if (!target.exists() && !target.mkdirs())
            {
                throw new IOException("Unable to create directory");
            }

            File[] children = source.listFiles();
            if (children == null)
            {
                return;
            }

            for (File child : children)
            {
                copyDirectory(child, new File(target, child.getName()));
            }
            return;
        }

        File parent = target.getParentFile();
        if ((parent != null) && !parent.exists() && !parent.mkdirs())
        {
            throw new IOException("Unable to create parent directory");
        }

        try (InputStream inputStream = new FileInputStream(source);
             OutputStream outputStream = new FileOutputStream(target))
        {
            copy(inputStream, outputStream);
        }
    }

    private static void deleteContents(File directory)
    {
        File[] children = directory.listFiles();
        if (children == null)
        {
            return;
        }

        for (File child : children)
        {
            deleteRecursively(child);
        }
    }

    private static void deleteRecursively(File file)
    {
        if (file == null || !file.exists())
        {
            return;
        }

        if (file.isDirectory())
        {
            deleteContents(file);
        }
        file.delete();
    }

    private static void copy(InputStream inputStream, OutputStream outputStream) throws IOException
    {
        byte[] buffer = new byte[8192];
        int read;
        while ((read = inputStream.read(buffer)) != -1)
        {
            outputStream.write(buffer, 0, read);
        }
    }

    private void showRestartRequiredDialog()
    {
        try
        {
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_backup_restart, null);
            MaterialButton restartButton = dialogView.findViewById(R.id.button_restart_now);
            TextView title = dialogView.findViewById(R.id.backup_restart_title);
            TextView message = dialogView.findViewById(R.id.backup_restart_message);

            title.setText(R.string.backup_restart_title);
            message.setText(R.string.backup_restart_message);

            final AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).setCancelable(false).create();
            restartButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    dialog.dismiss();
                    restartApp();
                }
            });

            dialog.setOnShowListener(new DialogInterface.OnShowListener()
            {
                @Override
                public void onShow(DialogInterface d)
                {
                    if (dialog.getWindow() != null)
                    {
                        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    }
                }
            });
            showGlassDialog(dialog);
        }
        catch (Exception e)
        {
            Log.e(TAG, "showRestartRequiredDialog", e);
            restartApp();
        }
    }

    private void showPostImportBiometricOffer()
    {
        if (!BiometricHelper.isBiometricAvailable(this) ||
            (PREF__DB_secrect_key__user_hash == null) ||
            (PREF__DB_secrect_key__user_hash.length() == 0))
        {
            showRestartRequiredDialog();
            return;
        }

        try
        {
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_backup_restart, null);
            MaterialButton enableButton = dialogView.findViewById(R.id.button_restart_now);
            MaterialButton notNowButton = dialogView.findViewById(R.id.button_backup_secondary);
            TextView title = dialogView.findViewById(R.id.backup_restart_title);
            TextView message = dialogView.findViewById(R.id.backup_restart_message);

            title.setText(R.string.backup_biometric_after_import_title);
            message.setText(R.string.backup_biometric_after_import_message);
            enableButton.setText(R.string.backup_biometric_after_import_enable);
            enableButton.setIconResource(R.drawable.ic_baseline_fingerprint_24);
            notNowButton.setText(R.string.backup_biometric_after_import_not_now);
            notNowButton.setVisibility(View.VISIBLE);

            final AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).setCancelable(false).create();
            enableButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    waitingForPostImportBiometric = true;
                    dialog.dismiss();
                    startActivityForResult(new Intent(BackupActivity.this, BiometricSettingsActivity.class),
                                           REQUEST_ENABLE_BIOMETRIC_AFTER_IMPORT);
                }
            });
            notNowButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    dialog.dismiss();
                    showRestartRequiredDialog();
                }
            });
            showGlassDialog(dialog);
        }
        catch (Exception e)
        {
            Log.e(TAG, "showPostImportBiometricOffer", e);
            showRestartRequiredDialog();
        }
    }

    private static void showGlassDialog(final AlertDialog dialog)
    {
        dialog.setOnShowListener(new DialogInterface.OnShowListener()
        {
            @Override
            public void onShow(DialogInterface d)
            {
                if (dialog.getWindow() != null)
                {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                }
            }
        });
        dialog.show();
    }

    private void restartApp()
    {
        try
        {
            PendingIntent pendingIntent = PendingIntent.getActivity(getBaseContext(), 0,
                                                                    new Intent(getApplicationContext(),
                                                                               StartMainActivityWrapper.class),
                                                                    PendingIntent.FLAG_CANCEL_CURRENT |
                                                                    PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null)
            {
                alarmManager.set(AlarmManager.RTC, System.currentTimeMillis() + 300, pendingIntent);
            }
        }
        catch (Exception e)
        {
            Log.e(TAG, "restartApp", e);
        }

        finishAffinity();
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }

    private static class CreateBackupTask extends AsyncTask<Void, Void, Boolean>
    {
        private final Context context;
        private final Uri destination;
        private final String password;
        private final ProgressDialog dialog;

        CreateBackupTask(Context context, Uri destination, String password)
        {
            this.context = context.getApplicationContext();
            this.destination = destination;
            this.password = password == null ? "" : password;
            this.dialog = new ProgressDialog(context);
        }

        @Override
        protected void onPreExecute()
        {
            dialog.setMessage(context.getString(R.string.backup_creating));
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected Boolean doInBackground(Void... params)
        {
            File tempZip = new File(context.getCacheDir(), "nodexa_backup_plain.zip");
            try
            {
                ensureToxIdentityReady(context);

                deleteRecursively(tempZip);
                try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(tempZip)))
                {
                    addSourceDirectory(context, zip, ROOT_FILES);
                    addSharedPreferencesDirectory(context, zip);
                    addPortableDatabase(context, zip);
                    boolean portableVfsAdded = addPortableVfs(context, zip);
                    if (!portableVfsAdded)
                    {
                        addSourceDirectory(context, zip, ROOT_VFS);
                    }
                    addSourceDirectory(context, zip, ROOT_EXTERNAL_FILES);

                    zip.putNextEntry(new ZipEntry(BACKUP_MANIFEST));
                    String manifest = "Nodexa backup\ncreated=" + System.currentTimeMillis() +
                                      "\nformat=3\ntox_savedata=true\nencrypted=" + (password.length() > 0) +
                                      "\ndevice_security=false\nportable_db=true\nportable_vfs=" +
                                      portableVfsAdded + "\npending_outgoing_queue=true\n";
                    zip.write(manifest.getBytes("UTF-8"));
                    zip.closeEntry();
                }

                manually_log_out();
                Thread.sleep(400);
                writeBackupFile(context, destination, tempZip, password);
                deleteRecursively(tempZip);
                return true;
            }
            catch (Exception e)
            {
                Log.e(TAG, "CreateBackupTask", e);
                deleteRecursively(tempZip);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean result)
        {
            if (dialog.isShowing())
            {
                dialog.dismiss();
            }
            Toast.makeText(context, result ? R.string.backup_created : R.string.backup_error, Toast.LENGTH_LONG).show();
        }
    }

    private static class DeviceSecuritySnapshot
    {
        boolean biometricRequired;
        String biometricEncryptedHash;
        String biometricIv;
    }

    private static class ImportBackupTask extends AsyncTask<Void, Void, Boolean>
    {
        private final BackupActivity activity;
        private final Context context;
        private final Uri source;
        private final String password;
        private final DeviceSecuritySnapshot deviceSecuritySnapshot;
        private final ProgressDialog dialog;

        ImportBackupTask(BackupActivity activity, Uri source, String password)
        {
            this.activity = activity;
            this.context = activity.getApplicationContext();
            this.source = source;
            this.password = password == null ? "" : password;
            this.deviceSecuritySnapshot = captureDeviceSecurity(this.context);
            this.dialog = new ProgressDialog(activity);
        }

        @Override
        protected void onPreExecute()
        {
            dialog.setMessage(context.getString(R.string.backup_importing));
            dialog.setCancelable(false);
            dialog.show();
            manually_log_out();
        }

        @Override
        protected Boolean doInBackground(Void... params)
        {
            File restoreRoot = new File(context.getCacheDir(), "nodexa_restore_backup");
            try
            {
                Thread.sleep(600);
                deleteRecursively(restoreRoot);
                if (!restoreRoot.mkdirs())
                {
                    throw new IOException("Unable to create restore directory");
                }

                unzipToDirectory(context, source, restoreRoot, password);
                validateBackupHasToxIdentity(restoreRoot);
                prepareRestoredDatabaseForCurrentDevice(restoreRoot);
                boolean hasPortableVfs = hasPortableVfs(restoreRoot);
                clearManagedDataRoots(context);
                restoreDirectory(context, restoreRoot, ROOT_FILES);
                restoreDirectory(context, restoreRoot, ROOT_SHARED_PREFS);
                restoreDirectory(context, restoreRoot, ROOT_DBS);
                if (hasPortableVfs)
                {
                    try
                    {
                        restorePortableVfs(context, restoreRoot);
                    }
                    catch (IOException e)
                    {
                        if (!hasRawVfs(restoreRoot))
                        {
                            throw e;
                        }
                        Log.e(TAG, "ImportBackupTask: portable VFS failed, using raw VFS fallback", e);
                        restoreDirectory(context, restoreRoot, ROOT_VFS);
                    }
                }
                else
                {
                    restoreDirectory(context, restoreRoot, ROOT_VFS);
                }
                restoreDirectory(context, restoreRoot, ROOT_EXTERNAL_FILES);
                normalizeRestoredPendingOutgoingWork(context);
                restoreDeviceSecurity(context, deviceSecuritySnapshot);
                deleteRecursively(restoreRoot);
                return true;
            }
            catch (Exception e)
            {
                Log.e(TAG, "ImportBackupTask", e);
                deleteRecursively(restoreRoot);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean result)
        {
            if (dialog.isShowing())
            {
                dialog.dismiss();
            }

            if (result)
            {
                activity.showPostImportBiometricOffer();
            }
            else
            {
                Toast.makeText(activity, R.string.backup_error, Toast.LENGTH_LONG).show();
            }
        }
    }
}
