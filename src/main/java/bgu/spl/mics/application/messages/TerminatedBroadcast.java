package bgu.spl.mics.application.messages;

import bgu.spl.mics.Broadcast;

public class TerminatedBroadcast implements Broadcast {
    private int time;

    public TerminatedBroadcast(int time) {
        this.time = time;
    }

    public int getTime() { return time; }
}
