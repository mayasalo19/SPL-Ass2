package bgu.spl.mics;
import bgu.spl.mics.application.messages.CrashedBroadcast;
import bgu.spl.mics.application.messages.TerminatedBroadcast;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.*;

/**
 * The {@link MessageBusImpl class is the implementation of the MessageBus interface.
 * Write your implementation here!
 * Only one public method (in addition to getters which can be public solely for unit testing) may be added to this class
 * All other methods and members you add the class must be private.
 */
public class MessageBusImpl implements MessageBus {
	//adding SingletonHolder class so MicroService can communicate with a singleton:
	private static class SingletonHolder {
		private static final MessageBusImpl instance = new MessageBusImpl();
	}
	//Concurrent will help thread safety.
	private final ConcurrentHashMap<MicroService, BlockingQueue<Message>> microServiceQueues = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<Class<? extends Event<?>>, Queue<MicroService>> eventsSubs = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<Class<? extends Broadcast>, List<MicroService>> broadcastsSubs = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<Event<?>, Future<?>> eventsFutures = new ConcurrentHashMap<>();


	@Override
	public <T> void subscribeEvent(Class<? extends Event<T>> type, MicroService m) {
		eventsSubs.computeIfAbsent(type, k-> new ConcurrentLinkedQueue<MicroService>());
		//using sync to avoid adding m twice.
		synchronized (eventsSubs.get(type)) {
			if (!eventsSubs.get(type).contains(m)){
				eventsSubs.get(type).add(m);
			}
		}
	}

	@Override
	public void subscribeBroadcast(Class<? extends Broadcast> type, MicroService m) {
		broadcastsSubs.computeIfAbsent(type, k-> new CopyOnWriteArrayList<>());
		synchronized (broadcastsSubs.get(type)) {
			if (!broadcastsSubs.get(type).contains(m)){
				broadcastsSubs.get(type).add(m);
			}
		}
	}

	@Override
	public <T> void complete(Event<T> e, T result) {
		//after resolving the result for future, can remove it from the hashMap.
		Future<T> future = (Future<T>) eventsFutures.remove(e);
		if (future != null) {
			future.resolve(result);
		}
	}

	@Override
	public void sendBroadcast(Broadcast b) {
		List<MicroService> subs = broadcastsSubs.get(b.getClass());
		if (subs != null) {
			for (MicroService sub : subs) {
				Queue<Message> queue = microServiceQueues.get(sub);
				if (queue != null) {
					//if sending terminated or crashed, each service will need to receive it next thing,
					//and other messages won't matter.
					if (b instanceof TerminatedBroadcast | b instanceof CrashedBroadcast) {
						queue.clear();
					}
					queue.offer(b);
				}
			}
		}

	}

	@Override
	public <T> Future<T> sendEvent(Event<T> e) {
		Queue<MicroService> subs = eventsSubs.get(e.getClass());
		//making sure eventSubs has e as a key/ if so it is not empty.
		if (subs == null || subs.isEmpty()) {
			return null;
		}

		//extracting the first MicroService in e's subs.
		MicroService sub;
		synchronized (subs) {
			//in order to maintain round-robin, lock this sub and remove and add m to the start of the q.
			sub = subs.poll();
			if (sub == null) {
				return null;
			}
			subs.offer(sub);
		}
		//adding e to sub's messages (if not null).
		Queue<Message> queue = microServiceQueues.get(sub);
		if (queue != null) {
			//create and add a future for Event e.
			Future<T> future = new Future<>();
			eventsFutures.put(e, future);
			//add the Event e to the corresponding queue.
			queue.offer(e);
			return future;
		}
		return null;
	}


	@Override
	public void register(MicroService m) {
		microServiceQueues.putIfAbsent(m, new LinkedBlockingQueue<>());
	}

	@Override
	public void unregister(MicroService m) {
		microServiceQueues.remove(m);
		synchronized (eventsSubs) { //syncing to avoid changes during iteration.
			eventsSubs.values().forEach(queue -> queue.remove(m));
		}
		synchronized (broadcastsSubs) {
			broadcastsSubs.values().forEach(queue -> queue.remove(m));
		}

	}

	@Override
	public Message awaitMessage(MicroService m) throws InterruptedException {
		BlockingQueue<Message> queue = microServiceQueues.get(m);
		if (queue == null) {
			throw new InterruptedException("no such microservice");
		}
		return queue.take(); //take will retrieve the element on the top, and wait if necessary
	}

	public static MessageBusImpl getInstance() {
		return SingletonHolder.instance;
	}
}
