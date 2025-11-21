package com.kerumitbsl.taskorganiser.datacontainers.numCountersChangesContainers;

import io.realm.RealmList;
import io.realm.RealmObject;

public class NumCounterDailyChanges extends RealmObject {
    public RealmList<NumCounterChangesBundle> changesBundle;
    public String description;
    public long date;
}
