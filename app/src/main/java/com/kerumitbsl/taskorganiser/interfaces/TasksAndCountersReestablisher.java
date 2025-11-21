/*
 * Decompiled with CFR 0.0.
 * 
 * Could not load the following classes:
 *  android.view.View
 *  io.realm.RealmObject
 *  java.lang.Object
 */
package com.kerumitbsl.taskorganiser.interfaces;

import android.view.View;

import androidx.fragment.app.Fragment;

import io.realm.RealmObject;

public interface TasksAndCountersReestablisher {
    void onFullDeleteDataContainer(RealmObject realmObject, Fragment fragment, View view, byte index);
    void onRestoreDataContainer(RealmObject realmObject, Fragment fragment, View view, byte index);
}

