package bgu.spl.mics.application.services;

import bgu.spl.mics.MicroService;
import bgu.spl.mics.application.messages.CrashedBroadcast;
import bgu.spl.mics.application.messages.PoseEvent;
import bgu.spl.mics.application.messages.TerminatedBroadcast;
import bgu.spl.mics.application.messages.TickBroadcast;
import bgu.spl.mics.application.objects.FusionSlam;
import bgu.spl.mics.application.objects.GPSIMU;
import bgu.spl.mics.application.objects.STATUS;

import java.util.concurrent.CountDownLatch;

/**
 * PoseService is responsible for maintaining the robot's current pose (position and orientation)
 * and broadcasting PoseEvents at every tick.
 */
public class PoseService extends MicroService {
    private final GPSIMU gpsimu;
    private final CountDownLatch latch;

    /**
     * Constructor for PoseService.
     *
     * @param gpsimu The GPSIMU object that provides the robot's pose data.
     */
    public PoseService(GPSIMU gpsimu, CountDownLatch latch) {
        super("Pose Service");
        this.gpsimu = gpsimu;
        this.latch = latch;
    }

    /**
     * Initializes the PoseService.
     * Subscribes to TickBroadcast and sends PoseEvents at every tick based on the current pose.
     */
    @Override
    protected void initialize() {
        subscribeBroadcast(TickBroadcast.class, TickBroadcast->{
            int currentTick = TickBroadcast.getTick();
            if (currentTick < gpsimu.getTotalPoses()) {
                gpsimu.setCurrentTick(currentTick);
            }
            sendEvent(new PoseEvent(gpsimu.getCurrentPose()));
        });
        subscribeBroadcast(CrashedBroadcast.class, t->{
            gpsimu.setStatus(STATUS.ERROR);
            terminate();
        });

        subscribeBroadcast(CrashedBroadcast.class, CrashedBroadcast->{
            gpsimu.setStatus(STATUS.ERROR);
            terminate();
        });

        subscribeBroadcast(TerminatedBroadcast.class, TerminatedBroadcast->{
            gpsimu.setStatus(STATUS.DOWN);
            terminate();
        });


        latch.countDown();
    }


}
