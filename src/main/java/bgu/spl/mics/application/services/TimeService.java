package bgu.spl.mics.application.services;

import bgu.spl.mics.MicroService;
import bgu.spl.mics.application.messages.CrashedBroadcast;
import bgu.spl.mics.application.messages.TerminatedBroadcast;
import bgu.spl.mics.application.messages.TickBroadcast;
import bgu.spl.mics.application.objects.FusionSlam;

/**
 * TimeService acts as the global timer for the system, broadcasting TickBroadcast messages
 * at regular intervals and controlling the simulation's duration.
 */
public class TimeService extends MicroService {
    private final int ticktime;
    private final int duration;

    /**
     * Constructor for TimeService.
     *
     * @param TickTime  The duration of each tick in milliseconds.
     * @param Duration  The total number of ticks before the service terminates.
     */
    public TimeService(int TickTime, int Duration) {
        super("Time Service");
        this.ticktime = TickTime;
        this.duration = Duration;
    }

    /**
     * Initializes the TimeService.
     * Starts broadcasting TickBroadcast messages and terminates after the specified duration.
     */
    @Override
    protected void initialize() {

        subscribeBroadcast(TerminatedBroadcast.class, t-> terminate());
        subscribeBroadcast(CrashedBroadcast.class, t-> terminate());

        subscribeBroadcast(TickBroadcast.class, TickBroadcast->{
            if (!FusionSlam.getInstance().isFinished()) {
                int tick = TickBroadcast.getTick() + 1;
                if (tick == duration) {
                    sendBroadcast((new TickBroadcast(duration, false)));
                    sendBroadcast(new TerminatedBroadcast(tick));
                    terminate();
                } else {
                    try {
                        sendBroadcast(new TickBroadcast(tick));
                        Thread.sleep(ticktime * 1000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });

        //sending first tick
        try {
            sendBroadcast(new TickBroadcast(1));
            Thread.sleep(ticktime);
        }
        catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
