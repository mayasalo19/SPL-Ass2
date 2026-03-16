package bgu.spl.mics.application;

import bgu.spl.mics.application.objects.*;
import bgu.spl.mics.application.services.*;

import java.io.File;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * The main entry point for the GurionRock Pro Max Ultra Over 9000 simulation.
 * <p>
 * This class initializes the system and starts the simulation by setting up
 * services, objects, and configurations.
 * </p>
 */
public class GurionRockRunner {
    /**
     * The main method of the simulation.
     * This method sets up the necessary components, parses configuration files,
     * initializes services, and starts the simulation.
     *
     * @param args Command-line arguments. The first argument is expected to be the path to the configuration file.
     */
    public static void main(String[] args) {
        String configFilePath = args[0];
        //Parse configuration file.
        Configuration config = Configuration.parseConfiguration(configFilePath);

        if (config == null) {
            System.out.println("No configuration file found");
            return;
        }

        //Initialize system components and services.
        //latches:
        CountDownLatch fusionLatch = new CountDownLatch(1);
        CountDownLatch lidarLatch = new CountDownLatch(config.getLidarsConfig().size());
        CountDownLatch othersLatch = new CountDownLatch(config.getCamerasConfig().size());

        //cameras:
        CamerasLoader camerasLoader = new CamerasLoader();
        List<Camera> cameras = camerasLoader.loadCameras(config.getCameraDataPath(), config.getCamerasConfig());
        List<CameraService> cameraServices = new ArrayList<CameraService>();
        for (Camera camera : cameras) {
            cameraServices.add(new CameraService(camera, othersLatch));
        }

        //LiDars:
        String liDarDBFile = config.getLiDarsDataPath();
        LiDarLoader liDarLoader = new LiDarLoader();
        List<LiDarWorkerTracker> liDars = liDarLoader.loadLiDars(config.getLidarsConfig());
        List<LiDarService> liDarServices = new ArrayList<>();
        for (LiDarWorkerTracker liDar : liDars) {
            liDarServices.add(new LiDarService(liDar, liDarDBFile, lidarLatch));
        }

        //poses:
        LoadPoses loadPoses = new LoadPoses();
        List<Pose> poses = loadPoses.loadPoses(config.getPoseDataPath());
        GPSIMU gpsimu = new GPSIMU(poses);
        PoseService poseService = new PoseService(gpsimu, othersLatch);

        //fusionSlam:
        FusionSlam fusionSlam = FusionSlam.getInstance();
        fusionSlam.setInputFile(configFilePath);
        FusionSlamService fusionSlamService = new FusionSlamService(fusionSlam, fusionLatch);

        //TimeService:
        TimeService timeService = new TimeService(config.getTickTime(), config.getDuration());


        //Start the simulation.
        new Thread(fusionSlamService).start();

        try {
            //wait for fusion to finish subs
            fusionLatch.await();

            for (CameraService cameraService : cameraServices) {
                new Thread(cameraService).start();
            }

            for (LiDarService liDarService : liDarServices) {
                new Thread(liDarService).start();
            }
            new Thread(poseService).start();
            //wait for everyone to subscribe before starting the clock
            lidarLatch.await();
            othersLatch.await();

            new Thread(timeService).start();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}