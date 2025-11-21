package com.kerumitbsl.taskorganiser.datacontainers;

import io.realm.RealmList;
import io.realm.RealmObject;

public class CounterFragmentDataContainer extends RealmObject {
    public RealmList<TimeCounterDataContainer> dates;
    public String description;
    public String name;
    public RealmList<NumCounterDataContainer> nums;
    public Long dateOfCreation;
}

