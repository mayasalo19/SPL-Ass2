package bgu.spl.mics.application.services;
import bgu.spl.mics.MicroService;
import bgu.spl.mics.application.messages.*;
import bgu.spl.mics.application.objects.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * FusionSlamService integrates data from multiple sensors to build and update
 * the robot's global map.
 *
 * This service receives TrackedObjectsEvents from LiDAR workers and PoseEvents from the PoseService,
 * transforming and updating the map with new landmarks.
 */
public class FusionSlamService extends MicroService {
    private final FusionSlam fusionSlam;
    private final CountDownLatch latch;

    /**
     * Constructor for FusionSlamService.
     *
     * @param fusionSlam The FusionSLAM object responsible for managing the global map.
     */
    public FusionSlamService(FusionSlam fusionSlam, CountDownLatch latch) {
        super("Fusion Slam");
        this.fusionSlam = fusionSlam;
        this.latch = latch;
    }

    /**
     * Initializes the FusionSlamService.
     * Registers the service to handle TrackedObjectsEvents, PoseEvents, and TickBroadcasts,
     * and sets up callbacks for updating the global map.
     */
    @Override
    protected void initialize() {
        //sub to poseEvent, callback - adding given pose to poses.
        subscribeEvent(PoseEvent.class, PoseEvent-> {
            //sync here to make sure later poses list has the current pose when receiving Tracked objects.
            fusionSlam.addPose(PoseEvent.getPose());
        });

        subscribeBroadcast(TickBroadcast.class, TickBroadcast->{
            //if we got to duration-create the output file.
            if (!TickBroadcast.isActive()){
                fusionSlam.finish();
                StatisticalFolder.getInstance().setSystemRunTime(TickBroadcast.getTick());
                fusionSlam.createOutputFile();
            }

        });
        //sub to TrackedObjectsEvent - callback - add/update landmarks.
        subscribeEvent(TrackedObjectsEvent.class, TrackedObjectsEvent ->{
            int detectionTime = TrackedObjectsEvent.getTime();
            //if we don't have corrent pose, send the event back and deal with it when we do get the currebt pose.
            if (fusionSlam.getPoses().size() < detectionTime){
                sendEvent(TrackedObjectsEvent);
                return;
            }
            Pose currentPose = fusionSlam.getPose(detectionTime);
            fusionSlam.trackedToLandMark(TrackedObjectsEvent.getTrackedObjects(), currentPose);

        });

        subscribeBroadcast(ObjectExistsEvent.class, ObjectExistsEvent ->{
            fusionSlam.increaseNumOfObjects();
        });

        subscribeBroadcast(ObjectFinishedEvent.class, ObjectFinishedEvent ->{
            fusionSlam.increaseNumOfFinishers();
            if(fusionSlam.getNumOfObjects() == fusionSlam.getNumOfFinishers()){
                fusionSlam.finish();
                StatisticalFolder.getInstance().setSystemRunTime(ObjectFinishedEvent.getTime());
                fusionSlam.createOutputFile();
                sendBroadcast(new TerminatedBroadcast(ObjectFinishedEvent.getTime()));
                terminate();
            }
        });

        subscribeBroadcast(TerminatedBroadcast.class, TerminatedBroadcast-> {
            if (!fusionSlam.isFinished()){
                fusionSlam.finish();
                StatisticalFolder.getInstance().setSystemRunTime(TerminatedBroadcast.getTime());
                fusionSlam.createOutputFile();
            }
            terminate();
        });
        subscribeBroadcast(CrashedBroadcast.class, CrashedBroadcast-> {
            String error = CrashedBroadcast.getError();
            String faultySensor = CrashedBroadcast.getFaultySensor();
            List<Pose> poses = fusionSlam.getPoses();

            ErrorDetails.getInstance().setError(error);
            ErrorDetails.getInstance().setFaultySensor(faultySensor);
            ErrorDetails.getInstance().setPoses(poses);
            StatisticalFolder.getInstance().setSystemRunTime(CrashedBroadcast.getTime());
            fusionSlam.createCrashedOutputFile(ErrorDetails.getInstance());
            terminate();
        });
        latch.countDown();
    }
}