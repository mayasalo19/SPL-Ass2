package bgu.spl.mics.application.messages;

import bgu.spl.mics.Broadcast;

public class TickBroadcast implements Broadcast {
    private final int tick;
    private boolean active = true;

    public TickBroadcast(int tick) {
        this.tick = tick;
    }

    public TickBroadcast(int tick, boolean active) {
        this.tick = tick;
        this.active = active;
    }

    public int getTick() {
        return tick;
    }

    public boolean isActive() { return active; }
}
