package bgu.spl.mics.application.messages;

import bgu.spl.mics.Broadcast;

public class CrashedBroadcast implements Broadcast {
    private final String error;
    private final String faultySensor;
    private int time;

    public CrashedBroadcast(String error, String faultySensor, int time) {
        this.error = error;
        this.faultySensor = faultySensor;
        this.time = time;
    }

    public String getError() { return error; }
    public String getFaultySensor() { return faultySensor; }
    public int getTime() { return time; }
}
