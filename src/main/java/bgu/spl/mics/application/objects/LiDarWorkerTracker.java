package bgu.spl.mics.application.objects;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LiDarWorkerTracker is responsible for managing a LiDAR worker.
 * It processes DetectObjectsEvents and generates TrackedObjectsEvents by using data from the LiDarDataBase.
 * Each worker tracks objects and sends observations to the FusionSlam service.
 */
public class LiDarWorkerTracker {
    private final int id;
    private final int frequency;
    private STATUS status;
    private List<TrackedObject> lastTrackedObjects;
    //adding map field to track all the trackedObjects we have after receiving DetectedObjectEvent
    private final ConcurrentHashMap<Integer, List<TrackedObject>> trackedObjectsMap = new ConcurrentHashMap<>();


    public LiDarWorkerTracker(int id, int frequency) {
        this.id = id;
        this.frequency = frequency;
        this.status = STATUS.UP;
        this.lastTrackedObjects = new ArrayList<TrackedObject>();
    }

    public int getId() { return id;}

    public void setStatus(STATUS status) {
        this.status = status;
    }

    public ConcurrentHashMap<Integer, List<TrackedObject>> getTrackedObjectsMap() { return trackedObjectsMap; }

    public int getFrequency() { return frequency; }

    public void setLastTrackedObjects(List<TrackedObject> lastTrackedObjects) {
        this.lastTrackedObjects = lastTrackedObjects; }

    public List<TrackedObject> getLastTrackedObjects() { return lastTrackedObjects; }




}
