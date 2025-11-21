package com.kerumitbsl.taskorganiser.datacontainers.numCountersChangesContainers;

import io.realm.RealmList;
import io.realm.RealmObject;

public class NumCounterChangesBundle extends RealmObject {
    public RealmList<NumCounterSingleChange> singleChanges;
    public String description;
    public long date;
}
