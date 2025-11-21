/*
 * Decompiled with CFR 0.0.
 * 
 * Could not load the following classes:
 *  com.example.organiserdraftapp.mainfragments.CounterFragment
 *  java.lang.Object
 */
package com.kerumitbsl.taskorganiser.interfaces;

import com.kerumitbsl.taskorganiser.mainfragments.CounterFragment;

public interface CounterListener {
    public void onCounterDelete(CounterFragment counterFragment);

    public void onCounterDone(CounterFragment counterFragment);

    public void onCounterEdit(CounterFragment counterFragment);

    public void onCounterUnDone(CounterFragment counterFragment);
}

