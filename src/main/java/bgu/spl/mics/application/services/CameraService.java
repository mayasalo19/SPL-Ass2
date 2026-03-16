package bgu.spl.mics.application.services;

import bgu.spl.mics.MicroService;
import bgu.spl.mics.application.messages.*;
import bgu.spl.mics.application.objects.*;

import java.util.concurrent.CountDownLatch;

/**
 * CameraService is responsible for processing data from the camera and
 * sending DetectObjectsEvents to LiDAR workers.
 * 
 * This service interacts with the Camera object to detect objects and updates
 * the system's StatisticalFolder upon sending its observations.
 */
public class CameraService extends MicroService {
    private final Camera camera;
    private final CountDownLatch latch;
    /**
     * Constructor for CameraService.
     *
     * @param camera The Camera object that this service will use to detect objects.
     */
    public CameraService(Camera camera, CountDownLatch latch) {
        super("Camera " + camera.getId());
        this.camera = camera;
        this.latch = latch;
    }

    /**
     * Initializes the CameraService.
     * Registers the service to handle TickBroadcasts and sets up callbacks for sending
     * DetectObjectsEvents.
     */
    @Override
    protected void initialize() {
        sendBroadcast(new ObjectExistsEvent());

        subscribeBroadcast(TickBroadcast.class, TickBroadcast->{
            int tick = TickBroadcast.getTick();
            int relevantTime = tick - camera.getFrequency();
            //first check if there's an error at this time
            if (camera.errorAtTime(tick)){
                //when detecting an error, gather the info relevant and send a crashed broadcast
                String error = camera.getErrorDescriptionAtTime(tick);
                String faultySensor = getName();
                StampedDetectedObjects lastFrames = camera.getLastDetectedObjects();

                sendBroadcast(new CrashedBroadcast(error, faultySensor, tick));
            }
            //if there's no error-proceed
            else {
                //getting the stampedDetectedObjects at time tick-camera frequency
                StampedDetectedObjects stampedDetectedObjects = camera.getDetectedObjects(relevantTime);
                if (stampedDetectedObjects != null) {
                    //if it exists and there's no error, send new event, and add to statisticalFolder.
                    StatisticalFolder.getInstance().updateNumDetectedObjects(stampedDetectedObjects.detectedObjectCount());
                    sendEvent(new DetectObjectsEvent(stampedDetectedObjects, relevantTime));
                    camera.setLastDetectedObjects(stampedDetectedObjects);
                    ErrorDetails.getInstance().updateLastCamerasFrame(getName(), camera.getLastDetectedObjects());
                }
                //if this was the last event the camera had to sent, send ObjectFinished.
                if (camera.getFinishTime() == relevantTime) {
                    sendBroadcast(new ObjectFinishedEvent(tick)); //here want to send *current time*
                }
            }
        });

        subscribeBroadcast(CrashedBroadcast.class, t-> {
            camera.setStatus(STATUS.ERROR);
            terminate();
        });
        subscribeBroadcast(TerminatedBroadcast.class, t-> {
            camera.setStatus(STATUS.DOWN);
            terminate();
        });
        latch.countDown();
    }
}
