package com.kerumitbsl.taskorganiser.datacontainers;

import io.realm.RealmObject;

public class TimeCounterDataContainer extends RealmObject {
    public String nameOfCounter;
    public boolean paused;
    public long remainTime;
    public long summaryTime;
    public long time;
}

