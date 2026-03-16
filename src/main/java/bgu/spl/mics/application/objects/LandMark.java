package bgu.spl.mics.application.objects;

import java.util.List;

/**
 * Represents a landmark in the environment map.
 * Landmarks are identified and updated by the FusionSlam service.
 */
public class LandMark {
    private final String id;
    private final String description;
    private List<CloudPoint> coordinates;

    public LandMark(String id, String description, List<CloudPoint> coordinates) {
        this.id = id;
        this.description = description;
        this.coordinates = coordinates;
    }
    public List<CloudPoint> getCoordinates() { return coordinates; }
    public String getId() { return id; }

    public String getDescription() { return description;}


    //assuming otherCoordiantes is same size.
    public void updateCoordinates(List<CloudPoint> otherCoordinates) {
        for (int i = 0; i < Math.min(coordinates.size(), otherCoordinates.size()); i++) {
            CloudPoint thisPoint = coordinates.get(i);
            CloudPoint otherPoint = otherCoordinates.get(i);
            double thisX = thisPoint.getX();
            double thisY = thisPoint.getY();
            double otherX = otherPoint.getX();
            double otherY = otherPoint.getY();
            double newX = (thisX + otherX)/2;
            double newY = (thisY + otherY)/2;
            CloudPoint newPoint = new CloudPoint(newX, newY);
            coordinates.set(i, newPoint);
        }
        // Add remaining points if otherCoordinates has more elements
        if (otherCoordinates.size() > coordinates.size()) {
            for (int i = coordinates.size(); i < otherCoordinates.size(); i++) {
                coordinates.add(otherCoordinates.get(i));
            }
        }
    }
}
