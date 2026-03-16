package bgu.spl.mics.application.messages;

import bgu.spl.mics.Broadcast;
import bgu.spl.mics.Event;

public class ObjectFinishedEvent implements Broadcast {
    private final int time;

    public ObjectFinishedEvent(int time) {
        this.time = time;
    }

    public int getTime() { return time; }
}
