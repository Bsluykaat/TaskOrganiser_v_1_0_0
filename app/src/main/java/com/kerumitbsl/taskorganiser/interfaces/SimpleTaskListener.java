/*
 * Decompiled with CFR 0.0.
 * 
 * Could not load the following classes:
 *  com.example.organiserdraftapp.mainfragments.SimpleTaskFragment
 *  java.lang.Object
 */
package com.kerumitbsl.taskorganiser.interfaces;

import com.kerumitbsl.taskorganiser.mainfragments.SimpleTaskFragment;

public interface SimpleTaskListener {
    public void createNewNotification(SimpleTaskFragment simpleTaskFragment);

    public void onDeleteTask(SimpleTaskFragment simpleTaskFragment);

    public void onDoneTask(SimpleTaskFragment simpleTaskFragment);

    public void onEditingTask(SimpleTaskFragment simpleTaskFragment);

    public void onUndoneTask(SimpleTaskFragment simpleTaskFragment);
}

