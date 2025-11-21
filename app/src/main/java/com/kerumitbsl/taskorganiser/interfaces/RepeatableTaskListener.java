/*
 * Decompiled with CFR 0.0.
 * 
 * Could not load the following classes:
 *  com.example.organiserdraftapp.mainfragments.RepeatableTaskFragment
 *  java.lang.Object
 */
package com.kerumitbsl.taskorganiser.interfaces;

import com.kerumitbsl.taskorganiser.mainfragments.RepeatableTaskFragment;

public interface RepeatableTaskListener {
    public void createNewNotification(RepeatableTaskFragment repeatableTaskFragment);

    public void onDeleteTask(RepeatableTaskFragment repeatableTaskFragment);

    public void onDoneTask(RepeatableTaskFragment repeatableTaskFragment);

    public void onEditingTask(RepeatableTaskFragment repeatableTaskFragment);

    public void onUndoneTask(RepeatableTaskFragment repeatableTaskFragment);
}

