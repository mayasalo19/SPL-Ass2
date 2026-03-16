package bgu.spl.mics.application.objects;

import java.util.List;

/**
 * Represents objects detected by the camera at a specific timestamp.
 * Includes the time of detection and a list of detected objects.
 */
public class StampedDetectedObjects {
    private final int time;
    private final List<DetectedObject> detectedObjects;

    public StampedDetectedObjects(int time, List<DetectedObject> detectedObjects) {
        this.time = time;
        this.detectedObjects = detectedObjects;
    }

    public int getTime() {
        return time;
    }

    public int detectedObjectCount() {
        return detectedObjects.size();
    }

    public List<DetectedObject> getDetectedObjects() { return detectedObjects; }

    public boolean errorExists() {
        for (DetectedObject detectedObject : detectedObjects) {
            if (detectedObject.errorId()) return true;
        }
        return false;
    }
}
