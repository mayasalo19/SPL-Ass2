package bgu.spl.mics.application.objects;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Holds statistical information about the system's operation.
 * This class aggregates metrics such as the runtime of the system,
 * the number of objects detected and tracked, and the number of landmarks identified.
 */
public class StatisticalFolder {
    private static class SingletonHolder {
        private static final StatisticalFolder instance = new StatisticalFolder();
    }
    private AtomicInteger systemRunTime = new AtomicInteger(0);
    private AtomicInteger numDetectedObjects = new AtomicInteger(0);
    private AtomicInteger numTrackedObjects = new AtomicInteger(0);
    private AtomicInteger numLandmarks = new AtomicInteger(0);

    public void updateNumDetectedObjects(int increment) {
        numDetectedObjects.addAndGet(increment);
    }

    public void updateNumTrackedObjects(int increment) {
        numTrackedObjects.addAndGet(increment);
    }

    public void updateNumLandmarks(int increment) {
        numLandmarks.addAndGet(increment);
    }

    public void setSystemRunTime(int time){
        systemRunTime.set(time);
    }

    public static StatisticalFolder getInstance() {
        return SingletonHolder.instance;
    }
}