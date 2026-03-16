package bgu.spl.mics.application.objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This test class validates the functionality of the Camera class.
 * It ensures that detected objects are correctly prepared and errors
 * are properly handled based on time-stamped data.
 *
 * @author Student
 */
class CameraTest {

    private Camera camera;

    /**
     * Initializes a Camera object with a predefined list of stamped detected objects.
     * This setup ensures a consistent starting state for all tests.
     */
    @BeforeEach
    void setUp() {
        List<StampedDetectedObjects> detectedObjectsList = Arrays.asList(
                new StampedDetectedObjects(1, Arrays.asList(
                        new DetectedObject("1", "Chair"),
                        new DetectedObject("2", "Television")
                )),
                new StampedDetectedObjects(2, Arrays.asList(
                        new DetectedObject("3", "Wall"),
                        new DetectedObject("4", "Table")
                )),
                new StampedDetectedObjects(3, Arrays.asList(
                        new DetectedObject("ERROR", "Sensor Malfunction")
                ))
        );

        camera = new Camera(1, 1, detectedObjectsList);
    }

    /**
     * Tests the preparation of data for sending by validating the retrieval
     * of detected objects at a specific timestamp and updating the last detected objects.
     *
     * @pre: The camera contains a valid list of stamped detected objects.
     * @post: Detected objects at a valid timestamp are correctly retrieved and updated.
     */
    @Test
    void testPrepareDataForSending() {
        // Simulate data retrieval for a valid timestamp
        StampedDetectedObjects detectedObjectsAtTime2 = camera.getDetectedObjects(2);
        assertNotNull(detectedObjectsAtTime2, "Detected objects should not be null for a valid time.");

        // Validate the retrieved objects
        List<DetectedObject> detectedObjects = detectedObjectsAtTime2.getDetectedObjects();
        assertEquals(2, detectedObjects.size(), "There should be 2 detected objects at time 2.");

        // Check individual detected object properties
        DetectedObject wall = detectedObjects.get(0);
        DetectedObject table = detectedObjects.get(1);

        assertEquals("Wall", wall.getDescription(), "The first detected object should be a wall.");
        assertEquals("Table", table.getDescription(), "The second detected object should be a table.");

        // Update and verify the last detected objects
        camera.setLastDetectedObjects(detectedObjectsAtTime2);
        assertEquals(detectedObjectsAtTime2, camera.getLastDetectedObjects(), "Last detected objects should match the set value.");
    }

    /**
     * Tests the handling of error detection, including identifying errors at a specific timestamp,
     * retrieving error descriptions, and verifying timestamps without errors.
     *
     * @pre: The camera contains stamped detected objects, some of which represent errors.
     * @post: Errors are correctly identified, and error descriptions are accurately retrieved or null when no error exists.
     */
    @Test
    void testHandleErrorDetection() {
        // Check for an error at a specific timestamp
        boolean errorExistsAtTime3 = camera.errorAtTime(3);
        assertTrue(errorExistsAtTime3, "Error should be detected at time 3.");

        // Validate the error description retrieval
        String errorDescription = camera.getErrorDescriptionAtTime(3);
        assertNotNull(errorDescription, "Error description should not be null for a detected error.");
        assertEquals("Sensor Malfunction", errorDescription, "Error description should match the expected value.");

        // Check for no error at a valid timestamp
        boolean errorExistsAtTime2 = camera.errorAtTime(2);
        assertFalse(errorExistsAtTime2, "There should be no error detected at time 2.");

        // Validate error description when no error exists
        String noErrorDescription = camera.getErrorDescriptionAtTime(2);
        assertNull(noErrorDescription, "Error description should be null for a time with no error.");
    }
}
