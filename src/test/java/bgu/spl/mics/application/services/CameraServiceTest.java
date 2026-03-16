package bgu.spl.mics.application.services;

import bgu.spl.mics.application.messages.DetectObjectsEvent;
import bgu.spl.mics.application.objects.Camera;
import bgu.spl.mics.application.objects.DetectedObject;
import bgu.spl.mics.application.objects.StampedDetectedObjects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

class CameraServiceTest {

    private Camera camera;
    private CameraService cameraService;

    @BeforeEach
    void setUp() {
        // Mock data for Camera
        List<StampedDetectedObjects> detectedObjectsList = new ArrayList<>();
        List<DetectedObject> objectsAtTime1 = new ArrayList<>();
        objectsAtTime1.add(new DetectedObject("obj1", "Car"));
        objectsAtTime1.add(new DetectedObject("obj2", "Tree"));

        detectedObjectsList.add(new StampedDetectedObjects(1, objectsAtTime1));

        camera = new Camera(1, 2, detectedObjectsList);
        CountDownLatch othersLatch = new CountDownLatch(1);
        cameraService = new CameraService(camera, othersLatch);
    }

    @Test
    void prepareDataBeforeSending() {
        // Simulate data retrieval for time 1
        StampedDetectedObjects detectedObjects = camera.getDetectedObjects(1);

        assertNotNull(detectedObjects, "Detected objects at time 1 should not be null.");
        assertEquals(2, detectedObjects.getDetectedObjects().size(), "The number of detected objects is incorrect.");

        // Validate the prepared DetectObjectsEvent
        DetectObjectsEvent event = new DetectObjectsEvent(detectedObjects, 1);

        assertEquals(2, event.getStampedDetectedObjects().getDetectedObjects().size(), "Event detected objects size mismatch.");
        assertEquals("Car", event.getStampedDetectedObjects().getDetectedObjects().get(0).getDescription(), "First object's description mismatch.");
    }
}
