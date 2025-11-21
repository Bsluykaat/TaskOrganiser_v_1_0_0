package com.kerumitbsl.taskorganiser.datacontainers;

import java.util.ArrayList;

import io.realm.RealmList;
import io.realm.RealmObject;

public class OrganiserApplicationData extends RealmObject {
    public RealmList<CounterFragmentDataContainer> allCounters;
    public RealmList<RepeatableTaskFragmentDataContainer> allRepeatableTasks;
    public RealmList<SimpleTaskFragmentDataContainer> allSimpleTasks;
    public RealmList<CounterFragmentDataContainer> donedCounters;
    public RealmList<RepeatableTaskFragmentDataContainer> donedRepeatableTasks;
    public RealmList<SimpleTaskFragmentDataContainer> donedSimpleTasks;
    public RealmList<CounterFragmentDataContainer> undonedCounters;
    public RealmList<RepeatableTaskFragmentDataContainer> undonedRepeatableTasks;
    public RealmList<SimpleTaskFragmentDataContainer> undonedSimpleTasks;
    public RealmList<CounterFragmentDataContainer> usableCounters;
    public RealmList<RepeatableTaskFragmentDataContainer> usableRepeatableTasks;
    public RealmList<SimpleTaskFragmentDataContainer> usableSimpleTasks;
    public RealmList<String> grantedRequests;
    public RealmList<String> viewedTips;
    public OrganiserApplicationSettings settings;
    public String OrganiserApplicationDataContainerIdentifier;
}

