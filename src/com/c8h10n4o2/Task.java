package com.c8h10n4o2;

import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Task {

	private static volatile Task instance = null;
	private volatile ScheduledExecutorService executor = null;
	private Point location = null;
	private final Random random = new Random();
	private int minSeconds = 30;
	private int maxSeconds = 59;

	public static Task get() throws Exception {
		if (instance == null) {
			return build();
		}

		return instance;
	}

	private static Task build() throws Exception {
		if (instance == null) {
			synchronized (Task.class) {
				if (instance == null) {
					instance = new Task();
				}
			}
		}

		return instance;
	}

	public boolean alive() {
		ScheduledExecutorService current = executor;
		return current != null && !current.isShutdown() && !current.isTerminated();
	}

	public synchronized boolean start() throws Exception {
		if (alive()) {
			return true;
		}

		Robot robot = new Robot();

		ScheduledExecutorService service = Executors.newScheduledThreadPool(1);
		executor = service;
		runNext(service, robot, nextDelaySeconds());

		return true;
	}

	public synchronized void stop() throws Exception {
		ScheduledExecutorService current = executor;
		executor = null;
		if (current != null) {
			current.shutdownNow();
		}
	}

	private long nextDelaySeconds() {
		int span = (maxSeconds - minSeconds) + 1;
		return minSeconds + random.nextInt(span);
	}

	private void runNext(ScheduledExecutorService service, Robot robot, long delaySeconds) {
		if (service == null || service.isShutdown() || executor != service) {
			return;
		}

		service.schedule(() -> {
			try {
				Point currentLocation = MouseInfo.getPointerInfo().getLocation();

				if (location == null
						|| (location.getX() == currentLocation.getX() && location.getY() == currentLocation.getY())) {
					robot.setAutoDelay(40);

					robot.keyPress(KeyEvent.VK_CONTROL);
					robot.keyRelease(KeyEvent.VK_CONTROL);

					robot.mouseMove(random.nextInt(400), random.nextInt(400));
				}

				location = MouseInfo.getPointerInfo().getLocation();
			} catch (Throwable ex) {
				ex.printStackTrace();
			} finally {
				if (!service.isShutdown() && !service.isTerminated() && executor == service) {
					runNext(service, robot, nextDelaySeconds());
				}
			}
		}, delaySeconds, TimeUnit.SECONDS);
	}

}
