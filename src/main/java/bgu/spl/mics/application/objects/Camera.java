package bgu.spl.mics.application.objects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a camera sensor on the robot.
 * Responsible for detecting objects in the environment.
 */
public class Camera {
    private final int id;
    private final int frequency;
    private STATUS status;
    private List<StampedDetectedObjects> detectedObjectsList;
    StampedDetectedObjects lastDetectedObjects = null;
    private int finishTime;

    public Camera(int id, int frequency, List<StampedDetectedObjects> detectedObjectsList) {
        this.id = id;
        this.frequency = frequency;
        this.status = STATUS.UP;
        this.detectedObjectsList = detectedObjectsList;
        finishTime = 0;
        for (StampedDetectedObjects detectedObjects : detectedObjectsList) {
            if (detectedObjects.getTime() > finishTime) {
                finishTime = detectedObjects.getTime();
            }
        }
    }

    public int getFrequency() { return frequency;}

    public int getId() { return id;}

    public StampedDetectedObjects getDetectedObjects(int time) {
        for (StampedDetectedObjects detectedObjects : detectedObjectsList) {
            if (detectedObjects.getTime() == time) {
                return detectedObjects;
            }
        }
        return null;
    }

    public void setStatus(STATUS status) {
        this.status = status;
    }

    public boolean errorAtTime(int time) {
        for (StampedDetectedObjects detectedObjects : detectedObjectsList) {
            if (detectedObjects.getTime() == time && detectedObjects.errorExists()) {
                return true;
            }
        }
        return false;
    }

    public int getFinishTime() { return finishTime; }

    public void setLastDetectedObjects(StampedDetectedObjects lastDetectedObjects) {
        this.lastDetectedObjects = lastDetectedObjects;
    }

    public StampedDetectedObjects getLastDetectedObjects() { return lastDetectedObjects; }

    //here assume already checked error at this time
    public String getErrorDescriptionAtTime(int time) {
        for (StampedDetectedObjects detectedObjects : detectedObjectsList) {
            if (detectedObjects.getTime() == time) {
                for (DetectedObject detectedObject : detectedObjects.getDetectedObjects()) {
                    if (Objects.equals(detectedObject.getId(), "ERROR"))
                        return detectedObject.getDescription();
                }
            }
        }
        return null;
    }
}
