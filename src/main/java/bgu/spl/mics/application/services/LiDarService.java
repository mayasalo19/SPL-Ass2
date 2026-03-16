package bgu.spl.mics.application.services;

import bgu.spl.mics.MicroService;
import bgu.spl.mics.application.messages.*;
import bgu.spl.mics.application.objects.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * LiDarService is responsible for processing data from the LiDAR sensor and
 * sending TrackedObjectsEvents to the FusionSLAM service.
 * 
 * This service interacts with the LiDarWorkerTracker object to retrieve and process
 * cloud point data and updates the system's StatisticalFolder upon sending its
 * observations.
 */
public class LiDarService extends MicroService {
    private final LiDarWorkerTracker LiDar;
    private final LiDarDataBase LiDarDB;
    private int currentTime = 0;
    private final CountDownLatch latch;

    /**
     * Constructor for LiDarService.
     *
     * @param LiDarWorkerTracker A LiDAR Tracker worker object that this service will use to process data.
     */
    public LiDarService(LiDarWorkerTracker LiDarWorkerTracker, String file_path, CountDownLatch latch) {
        super("LiDarService " + LiDarWorkerTracker.getId());
        this.LiDar = LiDarWorkerTracker;
        this.LiDarDB = LiDarDataBase.getInstance(file_path);
        this.latch = latch;
    }

    /**
     * Initializes the LiDarService.
     * Registers the service to handle DetectObjectsEvents and TickBroadcasts,
     * and sets up the necessary callbacks for processing data.
     */
    @Override
    protected void initialize() {
        sendBroadcast(new ObjectExistsEvent());

        subscribeBroadcast(TickBroadcast.class, TickBroadcast->{
            currentTime = TickBroadcast.getTick();
            int tick = TickBroadcast.getTick();
            int relevantTime = tick - LiDar.getFrequency();
            //check if we're getting error at relevant time
            if (LiDarDB.errorAtTime(tick)){
                //when detecting an error, gather relevant data and send crashedBroadcast
                String error = "connection to " + getName() + " is lost";
                String faultySensor = getName();
                List<TrackedObject> lastFrames = LiDar.getLastTrackedObjects();

                sendBroadcast(new CrashedBroadcast(error, faultySensor, tick));
            }
            //if there's no Error proceed (don't send a message at this time of there's an error).
            else {
                //get the tracked objects relevant to this time:
                List<TrackedObject> trackedObjects = LiDar.getTrackedObjectsMap().get(relevantTime);
                if (trackedObjects != null && !trackedObjects.isEmpty()) {
                    StatisticalFolder.getInstance().updateNumTrackedObjects(trackedObjects.size());
                    //send this new event and update last tracked objects.
                    sendEvent(new TrackedObjectsEvent(trackedObjects, relevantTime));
                    //when sending can remove them from the map.
                    LiDar.getTrackedObjectsMap().remove(relevantTime);
                    LiDar.setLastTrackedObjects(trackedObjects);
                    ErrorDetails.getInstance().updateLastLiDarWorkerTrackersFrame(getName(), LiDar.getLastTrackedObjects());
                }
                //if this was the last event it sent, send ObjectFinished
                if (LiDarDB.getFinishTime() == relevantTime) {
                    sendBroadcast(new ObjectFinishedEvent(tick));
                }
            }
        });

        subscribeEvent(DetectObjectsEvent.class, DOE->{
            int detectionTime = DOE.getStampedDetectedObjects().getTime();
            List<TrackedObject> trackedObjects = detectedToTracked(DOE);
            //if the map already has a key in this time, union the 2 lists,
            //to make sure we handle all trackedObjects at given time as needed.
            LiDar.getTrackedObjectsMap().compute(detectionTime , (key, existingTrackedObjects) ->{
                if (existingTrackedObjects != null) {
                    trackedObjects.addAll(existingTrackedObjects);
                }
                return trackedObjects;
            });

            //checking if we can already send the event - if so, remove from map to make sure Tick won't accidently send them twice.
            if (currentTime >= detectionTime + LiDar.getFrequency()) {
                StatisticalFolder.getInstance().updateNumTrackedObjects(trackedObjects.size());
                sendEvent(new TrackedObjectsEvent(trackedObjects, detectionTime));
                LiDar.getTrackedObjectsMap().remove(detectionTime);
                LiDar.setLastTrackedObjects(trackedObjects);
                ErrorDetails.getInstance().updateLastLiDarWorkerTrackersFrame(getName(), LiDar.getLastTrackedObjects());
            }

            //return true to camera service
            complete(DOE, true);
        });


        subscribeBroadcast(TerminatedBroadcast.class, t-> {
            LiDar.setStatus(STATUS.DOWN);
            terminate();
        });

        subscribeBroadcast(CrashedBroadcast.class, t-> {
            LiDar.setStatus(STATUS.ERROR);
            terminate();
        });
        latch.countDown();
    }

    //help method to process detectedEvent into a list of Tracked objects.
    private List<TrackedObject> detectedToTracked(DetectObjectsEvent DOE){
        StampedDetectedObjects SDO = DOE.getStampedDetectedObjects();
        int detectionTime = SDO.getTime();
        List<TrackedObject> trackedObjects = new ArrayList<TrackedObject>();
        for (DetectedObject object : SDO.getDetectedObjects()){
            String id = object.getId();
            String description = object.getDescription();
            List<CloudPoint> coordinates = LiDarDB.getCloudPoints(id, detectionTime);
            trackedObjects.add(new TrackedObject(id, detectionTime, description, coordinates));
        }
        return trackedObjects;
    }
}
