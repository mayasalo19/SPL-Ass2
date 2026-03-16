package bgu.spl.mics.application.objects;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the fusion of sensor data for simultaneous localization and mapping (SLAM).
 * Combines data from multiple sensors (e.g., LiDAR, camera) to build and update a global map.
 * Implements the Singleton pattern to ensure a single instance of FusionSlam exists.
 */
public class FusionSlam {
    // Singleton instance holder
    private static class FusionSlamHolder {
        private static final FusionSlam instance = new FusionSlam();
    }

    private final List<LandMark> landmarks = new ArrayList<>();
    private final List<Pose> Poses = new ArrayList<>();
    private int numOfObjects = 0;
    private int numOfFinishers = 0;
    private boolean finished = false;
    private String inputFile;

    public static FusionSlam getInstance() {
        return FusionSlamHolder.instance;
    }

    public void addPose(Pose pose) {
        Poses.add(pose);
    }

    public void addLandMark(LandMark landMark) {
        landmarks.add(landMark);
    }

    public List<LandMark> getLandmarks() {
        return landmarks;
    }

    public List<Pose> getPoses() {
        return Poses;
    }

    public LandMark getLandmarkByID(String id) {
        for (LandMark landmark : landmarks) {
            if (landmark.getId().equals(id)) {
                return landmark;
            }
        }
        return null;
    }

    public void createOutputFile() {
        OutputFile outputFile = new OutputFile(StatisticalFolder.getInstance(), landmarks);
        outputFile.createOutputFile(inputFile);
    }

    public void createCrashedOutputFile(ErrorDetails errorDetails) {
        OutputFile outputFile = new OutputFile(StatisticalFolder.getInstance(), errorDetails);
        outputFile.createOutputFile(inputFile);
    }

    public void increaseNumOfObjects() {
        numOfObjects += 1;
    }

    public void increaseNumOfFinishers() {
        numOfFinishers += 1;
    }

    public int getNumOfObjects() {
        return numOfObjects;
    }

    public int getNumOfFinishers() {
        return numOfFinishers;
    }

    public boolean isFinished() {
        return finished;
    }

    public void finish() {
        finished = true;
    }

    public void setInputFile(String inputFile) {
        this.inputFile = inputFile;
    }

    public void trackedToLandMark(List<TrackedObject> trackedObjects, Pose currentPose) {
        synchronized (landmarks) {
            for (TrackedObject trackedObject : trackedObjects) {
                List<CloudPoint> globalCloudPoints = localToGlobal(trackedObject, currentPose);
                LandMark landMark = getLandmarkByID(trackedObject.getId());
                if (landMark != null)
                    //if already exists update the curr landmark's coords.
                    landMark.updateCoordinates(globalCloudPoints);
                else {
                    //if not exists create and add new landmark
                    addLandMark(new LandMark(trackedObject.getId(), trackedObject.getDescription(), globalCloudPoints));
                    //add that we added landmark.
                    StatisticalFolder.getInstance().updateNumLandmarks(1);
                }
            }
        }
    }

    public List<CloudPoint> localToGlobal(TrackedObject trackedObject, Pose currentPose) {
        List<CloudPoint> globalCloudPoints = new ArrayList<>();
        for (CloudPoint point : trackedObject.getCoordinates()) {
            //defining new points according to the formula
            double yawRadians = Math.toRadians(currentPose.getYaw());
            double globalX = point.getX() * Math.cos(yawRadians) - point.getY() * Math.sin(yawRadians) + currentPose.getX();
            double globalY = point.getX() * Math.sin(yawRadians) + point.getY() * Math.cos(yawRadians) + currentPose.getY();
            globalCloudPoints.add(new CloudPoint(globalX, globalY));
        }
        return globalCloudPoints;
    }

    public Pose getPose(int time){
        return Poses.get(time-1);
    }
}
