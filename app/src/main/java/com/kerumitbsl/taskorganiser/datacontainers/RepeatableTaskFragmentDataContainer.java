package com.kerumitbsl.taskorganiser.datacontainers;

import com.kerumitbsl.taskorganiser.datacontainers.SoundDataContainer;
import com.kerumitbsl.taskorganiser.datacontainers.SubtaskDataContainer;
import io.realm.RealmList;
import io.realm.RealmObject;

public class RepeatableTaskFragmentDataContainer extends RealmObject{
    public String description;
    public int identificator;
    public String name;
    public long patternCycle;
    public RealmList<Long> patternPositions;
    public RealmList<String> photoPaths;
    public RealmList<SoundDataContainer> sounds;
    public RealmList<SubtaskDataContainer> subtasks;
    public RealmList<String> links;
    public RealmList<FileDataContainer> files;
    public RealmList<String> telNumbers;
    public RealmList<String> coordinates;
}

