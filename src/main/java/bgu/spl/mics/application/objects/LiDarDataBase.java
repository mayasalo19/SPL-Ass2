package bgu.spl.mics.application.objects;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * LiDarDataBase is a singleton class responsible for managing LiDAR data.
 * It provides access to cloud point data and other relevant information for tracked objects.
 */
public class LiDarDataBase {
    private final List<StampedCloudPoints> cloudPoints;
    private static LiDarDataBase instance = null;
    private int finishTime = 0;

    public LiDarDataBase(List<StampedCloudPoints> cloudPoints) {
        this.cloudPoints = cloudPoints;
        for (StampedCloudPoints cloudPoint : cloudPoints) {
            if(cloudPoint.getTime() > finishTime) {
                finishTime = cloudPoint.getTime();
            }
        }
    }

    public int getFinishTime() { return finishTime; }

    public List<CloudPoint> getCloudPoints(String id, int time) {
        for (StampedCloudPoints cloudPoint : cloudPoints) {
            if (cloudPoint.getId().equals(id) && cloudPoint.getTime() == time) {
                List<CloudPoint> result = new ArrayList<>();
                for (List<Double> list : cloudPoint.getCloudPoints()){
                    Double x = list.get(0);
                    Double y = list.get(1);
                    result.add(new CloudPoint(x,y));
                }
                return result;
            }
        }
        return null;
    }

    public boolean errorAtTime(int time) {
        for (StampedCloudPoints cloudPoint : cloudPoints) {
            if (cloudPoint.getTime() == time && cloudPoint.errorId()) return true;
        }
        return false;
    }

    /**
     * Returns the singleton instance of LiDarDataBase.
     *
     * @param filePath The path to the LiDAR data file.
     * @return The singleton instance of LiDarDataBase.
     */
    public static LiDarDataBase getInstance(String filePath) {
        if (instance == null) {
            synchronized (LiDarDataBase.class) {
                if (instance == null) {
                    instance = loadDataFromFile(filePath);
                }
            }
        }
        return instance;
    }

    public static LiDarDataBase loadDataFromFile(String filePath){
        try (FileReader fileReader = new FileReader(filePath);) {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<StampedCloudPoints>>() {}.getType();
            return new LiDarDataBase(gson.fromJson(fileReader, listType));
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

