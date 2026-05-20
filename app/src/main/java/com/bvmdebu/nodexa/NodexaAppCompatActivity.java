/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2017 BVMDebu <bvmdebu@bvmdebu.cc>
 */

package com.bvmdebu.nodexa;

import android.content.Context;

import androidx.appcompat.app.AppCompatActivity;

public class NodexaAppCompatActivity extends AppCompatActivity
{
    @Override
    protected void attachBaseContext(Context newBase)
    {
        super.attachBaseContext(NodexaContext.wrap(newBase));
    }
}
