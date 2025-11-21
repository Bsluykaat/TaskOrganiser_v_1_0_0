package com.kerumitbsl.taskorganiser.datacontainers;

import io.realm.RealmList;
import io.realm.RealmObject;

public class SimpleTaskFragmentDataContainer extends RealmObject {
    public byte typeOfTask;
    public int countOfDates;
    public RealmList<ImplementationDateDataContainer> dates;
    public Long dateOfCreation;
    public RealmList<Long> datesOfChanges;
    public String description;
    public int identificator;
    public String name;
    public String pathOfVoiceRecord;
    public RealmList<String> photoPaths;
    public RealmList<SoundDataContainer> sounds;
    public RealmList<SubtaskDataContainer> subtasks;
    public RealmList<String> links;
    public RealmList<FileDataContainer> files;
    public RealmList<String> telNumbers;
    public RealmList<String> coordinates;

}

