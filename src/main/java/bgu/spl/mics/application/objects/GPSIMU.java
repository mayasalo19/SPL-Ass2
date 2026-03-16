package bgu.spl.mics.application.objects;

import java.util.List;

/**
 * Represents the robot's GPS and IMU system.
 * Provides information about the robot's position and movement.
 */
public class GPSIMU {
    private int currentTick = 0;
    private STATUS status = STATUS.UP;
    private List<Pose> poseList;

    public GPSIMU(List<Pose> poseList) {
        this.poseList = poseList;
    }

    public void setStatus(STATUS status) { this.status = status; }

    public void setCurrentTick(int tick) { this.currentTick = tick; }

    public Pose getCurrentPose() { return poseList.get(currentTick-1); } //-1 because the list starts at time 1.

    public int getTotalPoses() { return poseList.size(); }
}
