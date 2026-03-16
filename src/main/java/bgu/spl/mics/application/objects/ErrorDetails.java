package bgu.spl.mics.application.objects;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ErrorDetails{
    private static class errorSingleton{
        private static ErrorDetails instance = new ErrorDetails();
    }
    private String error;
    private String faultySensor;
    private Map<String, StampedDetectedObjects> lastCamerasFrame = new ConcurrentHashMap<>();
    private Map<String, List<TrackedObject>> lastLiDarWorkerTrackersFrame = new ConcurrentHashMap<>();;
    private List<Pose> poses;

    public void setError(String error) { this.error = error; }
    public void setFaultySensor(String faultySensor) { this.faultySensor = faultySensor; }
    public void setPoses(List<Pose> poses) { this.poses = poses; }

    public void updateLastCamerasFrame(String serviceName, StampedDetectedObjects stampedDetectedObjects) {
        if (lastCamerasFrame.containsKey(serviceName)) {
            lastCamerasFrame.replace(serviceName, stampedDetectedObjects);
        }
        else{
            lastCamerasFrame.put(serviceName, stampedDetectedObjects);
        }
    }

    public void updateLastLiDarWorkerTrackersFrame(String serviceName, List<TrackedObject> trackedObjects) {
        if (lastLiDarWorkerTrackersFrame.containsKey(serviceName)) {
            lastLiDarWorkerTrackersFrame.replace(serviceName, trackedObjects);
        }
        else{
            lastLiDarWorkerTrackersFrame.put(serviceName, trackedObjects);
        }
    }
    public static ErrorDetails getInstance(){ return errorSingleton.instance; }
}
