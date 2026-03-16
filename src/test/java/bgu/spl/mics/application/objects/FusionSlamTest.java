package bgu.spl.mics.application.objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This test class validates the functionality of the FusionSlam class.
 * It ensures that tracked objects are correctly transformed into landmarks,
 * and that existing landmarks are updated when duplicate tracked objects are processed.
 *
 * @author Student
 */
class FusionSlamTest {

    private FusionSlam fusionSlam;

    /**
     * Sets up a clean instance of FusionSlam before each test.
     * Clears any existing landmarks and poses to ensure test independence.
     */
    @BeforeEach
    void setUp() {
        fusionSlam = FusionSlam.getInstance();
        fusionSlam.getLandmarks().clear();
        fusionSlam.getPoses().clear();
    }

    /**
     * Test the transformation of TrackedObjects into Landmarks and their addition to FusionSlam.
     *
     * @pre: FusionSlam contains no landmarks.
     * @post: Two landmarks are added to FusionSlam, matching the input tracked objects.
     */
    @Test
    void testTrackedObjectsToLandmarksTransformation() {
        // Create mock tracked objects with coordinates
        List<TrackedObject> trackedObjects = Arrays.asList(
                new TrackedObject("1", 1, "Table", Arrays.asList(
                        new CloudPoint(1.0, 1.0),
                        new CloudPoint(2.0, 2.0)
                )),
                new TrackedObject("2", 1, "Wall", Arrays.asList(
                        new CloudPoint(3.0, 3.0),
                        new CloudPoint(4.0, 4.0)
                ))
        );

        // Create a pose for coordinate transformation
        Pose currentPose = new Pose(5.0f, 5.0f, 45.0f, 1);

        // Perform the transformation
        fusionSlam.trackedToLandMark(trackedObjects, currentPose);

        // Verify the number of landmarks added
        List<LandMark> landmarks = fusionSlam.getLandmarks();
        assertEquals(2, landmarks.size(), "Two landmarks should have been added.");

        // Verify individual landmarks
        LandMark tableLandmark = landmarks.stream().filter(l -> l.getId().equals("1")).findFirst().orElse(null);
        assertNotNull(tableLandmark, "Table landmark should exist.");
        assertEquals("Table", tableLandmark.getDescription(), "Table landmark description should match.");
        assertEquals(2, tableLandmark.getCoordinates().size(), "Table landmark should have correct number of coordinates.");

        LandMark wallLandmark = landmarks.stream().filter(l -> l.getId().equals("2")).findFirst().orElse(null);
        assertNotNull(wallLandmark, "Wall landmark should exist.");
        assertEquals("Wall", wallLandmark.getDescription(), "Wall landmark description should match.");
        assertEquals(2, wallLandmark.getCoordinates().size(), "Wall landmark should have correct number of coordinates.");
    }

    /**
     * Test updating an existing Landmark when a TrackedObject with the same ID appears again.
     *
     * @pre: A landmark with the same ID as the tracked object already exists in FusionSlam.
     * @post: The existing landmark is updated with new coordinates and pose information.
     */
    @Test
    void testDuplicateLandmarkUpdate() {
        // Create initial tracked object and pose
        TrackedObject trackedObject = new TrackedObject("1", 1, "Table", Arrays.asList(
                new CloudPoint(1.0, 1.0),
                new CloudPoint(2.0, 2.0)
        ));
        Pose initialPose = new Pose(5.0f, 5.0f, 0.0f, 1);
        fusionSlam.trackedToLandMark(Collections.singletonList(trackedObject), initialPose);

        // Create new tracked object with the same ID and new coordinates
        TrackedObject updatedTrackedObject = new TrackedObject("1", 2, "Table", Arrays.asList(
                new CloudPoint(3.0, 3.0),
                new CloudPoint(4.0, 4.0)
        ));
        Pose updatedPose = new Pose(6.0f, 6.0f, 45.0f, 2);
        fusionSlam.trackedToLandMark(Collections.singletonList(updatedTrackedObject), updatedPose);

        // Verify that the landmark was updated
        LandMark tableLandmark = fusionSlam.getLandmarks().get(0);

        // Compute expected coordinates
        // First coordinate update: Average of first trackedObject's first point and updatedTrackedObject's first point
        double initialTransformedX = 5.0 + (1.0 * Math.cos(Math.toRadians(0)) - 1.0 * Math.sin(Math.toRadians(0)));
        double initialTransformedY = 5.0 + (1.0 * Math.sin(Math.toRadians(0)) + 1.0 * Math.cos(Math.toRadians(0)));

        double updatedTransformedX = 6.0 + (3.0 * Math.cos(Math.toRadians(45)) - 3.0 * Math.sin(Math.toRadians(45)));
        double updatedTransformedY = 6.0 + (3.0 * Math.sin(Math.toRadians(45)) + 3.0 * Math.cos(Math.toRadians(45)));

        double finalX = (initialTransformedX + updatedTransformedX) / 2;
        double finalY = (initialTransformedY + updatedTransformedY) / 2;

        // Verify updated coordinates
        CloudPoint updatedPoint = tableLandmark.getCoordinates().get(0);
        assertEquals(finalX, updatedPoint.getX(), 0.01, "Updated X coordinate should match.");
        assertEquals(finalY, updatedPoint.getY(), 0.01, "Updated Y coordinate should match.");
    }
}
