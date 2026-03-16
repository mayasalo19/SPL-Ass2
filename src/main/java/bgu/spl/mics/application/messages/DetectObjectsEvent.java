package bgu.spl.mics.application.messages;
import bgu.spl.mics.Event;
import bgu.spl.mics.application.objects.StampedDetectedObjects;

import java.util.List;

public class DetectObjectsEvent implements Event<Boolean> {
    private StampedDetectedObjects stampedDetectedObjects;
    private int timeSent;

    public DetectObjectsEvent(StampedDetectedObjects stampedDetectedObjects, int timeSent) {
        this.stampedDetectedObjects = stampedDetectedObjects;
        this.timeSent = timeSent;
    }

    public StampedDetectedObjects getStampedDetectedObjects() { return stampedDetectedObjects; }


}
