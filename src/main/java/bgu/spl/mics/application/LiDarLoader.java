package bgu.spl.mics.application;

import bgu.spl.mics.application.objects.LiDarWorkerTracker;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class LiDarLoader{
    public List<LiDarWorkerTracker> loadLiDars(List<Configuration.LiDarWorkerTrackerConfig> configs){
        List<LiDarWorkerTracker> LiDars = new ArrayList<LiDarWorkerTracker>();
        for (Configuration.LiDarWorkerTrackerConfig liDarWorkerTrackerConfig : configs){
            LiDars.add(new LiDarWorkerTracker(liDarWorkerTrackerConfig.getId(), liDarWorkerTrackerConfig.getFrequency()));
        }
        return LiDars;
    }
}
