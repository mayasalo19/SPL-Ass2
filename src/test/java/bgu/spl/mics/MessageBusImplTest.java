package bgu.spl.mics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This test class validates the functionality of the MessageBusImpl class.
 * It ensures correct behavior for event subscription, event completion,
 * and round-robin message distribution among subscribers.
 *
 */
class MessageBusImplTest {

    private MessageBusImpl messageBus;
    private MicroService sender;
    private MicroService receiver1;
    private MicroService receiver2;

    /**
     * Sets up the test environment by initializing the MessageBusImpl instance
     * and registering the necessary MicroServices.
     */
    @BeforeEach
    void setUp() {
        messageBus = MessageBusImpl.getInstance();

        sender = new MicroService("Sender") {
            @Override
            protected void initialize() {}
        };

        receiver1 = new MicroService("Receiver1") {
            @Override
            protected void initialize() {}
        };

        receiver2 = new MicroService("Receiver2") {
            @Override
            protected void initialize() {}
        };

        messageBus.register(sender);
        messageBus.register(receiver1);
        messageBus.register(receiver2);
    }

    /**
     * Validates the ability of the MessageBus to handle multiple subscribers
     * for the same event type.
     *
     * @pre: At least two MicroServices subscribed to the same event type.
     * @post: Events are distributed to subscribers in the order they are sent.
     */
    @Test
    void testMultipleEventSubscribers() throws InterruptedException {
        class TestEvent implements Event<String> {}

        // Subscribe multiple receivers to the same event type
        messageBus.subscribeEvent(TestEvent.class, receiver1);
        messageBus.subscribeEvent(TestEvent.class, receiver2);

        // Send an event and ensure it is received by the first subscriber
        Event<String> event = new TestEvent();
        messageBus.sendEvent(event);

        Message received1 = messageBus.awaitMessage(receiver1);
        assertEquals(event, received1, "Receiver1 should get the event.");

        // Send another event and ensure it is received by the second subscriber
        Event<String> anotherEvent = new TestEvent();
        messageBus.sendEvent(anotherEvent);

        Message received2 = messageBus.awaitMessage(receiver2);
        assertEquals(anotherEvent, received2, "Receiver2 should get the next event.");
    }

    /**
     * Tests the order and correctness of event completion.
     * Ensures that completed events resolve their respective Futures.
     *
     * @pre: Events are sent, and subscribers complete them with results.
     * @post: Futures associated with the events are marked as completed,
     *        and their results are retrievable.
     */
    @Test
    void testEventCompletionOrder() throws InterruptedException {
        class TestEvent implements Event<String> {}
        // Subscribe a receiver to the event type
        messageBus.subscribeEvent(TestEvent.class, receiver1);
        // Send multiple events
        Event<String> event1 = new TestEvent();
        Event<String> event2 = new TestEvent();
        Future<String> future1 = messageBus.sendEvent(event1);
        Future<String> future2 = messageBus.sendEvent(event2);
        // Complete the events with results
        messageBus.complete(event1, "Result1");
        messageBus.complete(event2, "Result2");
        // Assert that the Futures are completed and the results are correct
        assertTrue(future1.isDone(), "First future should be marked as completed.");
        assertTrue(future2.isDone(), "Second future should be marked as completed.");
        assertEquals("Result1", future1.get(1, TimeUnit.SECONDS), "Future1 result should match.");
        assertEquals("Result2", future2.get(1, TimeUnit.SECONDS), "Future2 result should match.");
    }

    /**
     * Tests round-robin distribution of events among multiple subscribers.
     * Ensures that events are distributed fairly to all subscribers.
     *
     * @pre: Multiple MicroServices subscribed to the same event type.
     * @post: Events are delivered to subscribers in a round-robin order.
     */
    @Test
    void testRoundRobinEventDistribution() throws InterruptedException {
        class TestEvent implements Event<String> {
        }

        // Subscribe multiple receivers to the same event type
        messageBus.subscribeEvent(TestEvent.class, receiver1);
        messageBus.subscribeEvent(TestEvent.class, receiver2);

        // Send multiple events
        int numberOfEvents = 6; // Total number of events to send
        Event<String>[] events = new Event[numberOfEvents];
        for (int i = 0; i < numberOfEvents; i++) {
            events[i] = new TestEvent();
            messageBus.sendEvent(events[i]);
        }

        // Assert that events are distributed in round-robin order
        for (int i = 0; i < numberOfEvents; i++) {
            Message received = (i % 2 == 0) ? messageBus.awaitMessage(receiver1) : messageBus.awaitMessage(receiver2);
            assertEquals(events[i], received,
                    "Receiver" + ((i % 2) + 1) + " should get event " + (i + 1) + " in round-robin order.");
        }
        //if round-robin accusers, odd events should be received by receiver1 and even events should be received by receiver2
    }
}
