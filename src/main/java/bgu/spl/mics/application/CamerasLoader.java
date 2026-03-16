package bgu.spl.mics.application;

import bgu.spl.mics.application.objects.Camera;
import bgu.spl.mics.application.objects.DetectedObject;
import bgu.spl.mics.application.objects.StampedDetectedObjects;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CamerasLoader{
    public List<Camera> loadCameras(String path, List<Configuration.CameraConfig> configs) {
        List<Camera> cameras = new ArrayList<Camera>();
        try (FileReader reader = new FileReader(path)) {
            Gson gson = new Gson();
            // If the JSON file is an object instead of an array, parse it accordingly
            JsonObject rootObject = gson.fromJson(reader, JsonObject.class);

            for (Configuration.CameraConfig config : configs) {
                // Get the JsonArray corresponding to the camera key
                JsonArray cameraDataArray = rootObject.getAsJsonArray(config.getCamera_key());

                if (cameraDataArray != null) {
                    List<StampedDetectedObjects> stampedDetectedObjectsList = new ArrayList<>();

                    for (JsonElement element : cameraDataArray) {
                        JsonObject entry = element.getAsJsonObject();

                        // Extract time and detected objects
                        int time = entry.get("time").getAsInt();
                        JsonArray detectedObjectsArray = entry.getAsJsonArray("detectedObjects");

                        List<DetectedObject> detectedObjects = new ArrayList<>();
                        for (JsonElement objElement : detectedObjectsArray) {
                            DetectedObject detectedObject = gson.fromJson(objElement, DetectedObject.class);
                            detectedObjects.add(detectedObject);
                        }

                        stampedDetectedObjectsList.add(new StampedDetectedObjects(time, detectedObjects));
                    }

                    // Create and add the camera
                    cameras.add(new Camera(config.getId(), config.getFrequency(), stampedDetectedObjectsList));
                }
            }
        } catch (IOException e) {
            return null;
        }

        return cameras;
    }

    private static class DetectedObjectsEntry {
        private int time;
        private List<DetectedObject> objects;
    }
}
