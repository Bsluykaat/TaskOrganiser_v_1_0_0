package com.kerumitbsl.taskorganiser.datacontainers;

import com.kerumitbsl.taskorganiser.datacontainers.numCountersChangesContainers.NumCounterDailyChanges;

import io.realm.RealmList;
import io.realm.RealmObject;

public class NumCounterDataContainer extends RealmObject {
    public int anotherVariable;
    public int count;
    public String nameOfCounter;
    public int variable;
    public RealmList<NumCounterDailyChanges> dailyChanges;
}