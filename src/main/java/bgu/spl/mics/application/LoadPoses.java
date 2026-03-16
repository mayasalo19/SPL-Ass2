package bgu.spl.mics.application;

import bgu.spl.mics.application.objects.Pose;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class LoadPoses {
    public List<Pose> loadPoses(String poseJsonFile){
        List<Pose> poses = new ArrayList<Pose>();
        try (FileReader reader = new FileReader(poseJsonFile)) {
            Gson gson = new Gson();
            List<PoseData> poseDataList = gson.fromJson(reader, new TypeToken<List<PoseData>>() {}.getType());

            // Convert PoseData to Pose objects
            for (PoseData poseData : poseDataList) {
                poses.add(new Pose(poseData.x, poseData.y, poseData.yaw, poseData.time));
            }
        } catch (Exception e) {
            return new ArrayList<>();  // Return an empty list in case of error.
        }
        return poses;
    }
    public static class PoseData{
        private float x;
        private float y;
        private float yaw;
        private int time;
    }
}
