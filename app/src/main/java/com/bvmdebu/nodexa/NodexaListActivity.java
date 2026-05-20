/**
 * [Nodexa], Java part of Tox Reference Implementation for Android
 * Copyright (C) 2017 BVMDebu <bvmdebu@bvmdebu.cc>
 */

package com.bvmdebu.nodexa;

import android.app.ListActivity;
import android.content.Context;

public class NodexaListActivity extends ListActivity
{
    @Override
    protected void attachBaseContext(Context newBase)
    {
        super.attachBaseContext(NodexaContext.wrap(newBase));
    }
}
