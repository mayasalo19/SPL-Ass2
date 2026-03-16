package bgu.spl.mics.application;

import com.google.gson.Gson;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Configuration {
    private Cameras Cameras;
    private LiDarWorkers LiDarWorkers;
    private String poseJsonFile;
    private int TickTime;
    private int Duration;

    public static Configuration parseConfiguration(String filePath) {
        try (FileReader reader = new FileReader(filePath)) {
            // Read the configuration file
            Configuration config = new Gson().fromJson(reader, Configuration.class);

            // Get the directory where the config file is located
            String configDir = new java.io.File(filePath).getParent();

            // Resolve relative paths to absolute paths
            if (config.Cameras != null) {
                config.Cameras.camera_datas_path = resolveRelativePath(configDir, config.Cameras.camera_datas_path);
            }
            if (config.LiDarWorkers != null) {
                config.LiDarWorkers.lidars_data_path = resolveRelativePath(configDir, config.LiDarWorkers.lidars_data_path);
            }
            if (config.poseJsonFile != null) {
                config.poseJsonFile = resolveRelativePath(configDir, config.poseJsonFile);
            }

            return config;
        }
        catch (IOException e) {
            return null;
        }
    }

    public List<CameraConfig> getCamerasConfig() {
        return Cameras.CamerasConfigurations;
    }

    public String getCameraDataPath() {
        return Cameras.camera_datas_path;
    }

    public List<LiDarWorkerTrackerConfig> getLidarsConfig() {
        return LiDarWorkers.LidarConfigurations;
    }

    public String getLiDarsDataPath() {
        return LiDarWorkers.lidars_data_path;
    }

    public String getPoseDataPath() {
        return poseJsonFile;
    }

    public int getTickTime() {
        return TickTime;
    }

    public int getDuration() {
        return Duration;
    }

    public static class CameraConfig {
        private int id;
        private int frequency;
        private String camera_key;

        public int getId() { return id; }
        public int getFrequency() { return frequency; }
        public String getCamera_key() { return camera_key; }
    }

    public static class LiDarWorkerTrackerConfig {
        private int id;
        private int frequency;

        public int getId() { return id; }
        public int getFrequency() { return frequency; }
    }

    public static class Cameras{
        private List<CameraConfig> CamerasConfigurations;
        private String camera_datas_path;
    }

    public static class LiDarWorkers{
        private List<LiDarWorkerTrackerConfig> LidarConfigurations;
        private String lidars_data_path;
    }

    public static String resolveRelativePath(String baseDir, String relativePath) {
        Path basePath = Paths.get(baseDir).toAbsolutePath().normalize();
        Path resolvedPath = basePath.resolve(relativePath).normalize();
        return resolvedPath.toString();
    }
}
