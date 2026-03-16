# GurionRock Pro Max Ultra Over 9000 — Perception & Mapping Simulation

A concurrent, event-driven simulation of a vacuum robot's perception and mapping system, built in **Java 8**. The system integrates data from multiple sensors (Camera, LiDAR, GPS/IMU) through a custom microservice framework to perform Simultaneous Localization and Mapping (SLAM).

Developed as Assignment 2 for the SPL course at Ben-Gurion University.

---

## Overview

The system simulates a robot navigating through an environment, collecting sensor data, and building a map of landmarks. Each component runs on its own thread and communicates exclusively through a shared **MessageBus** using events and broadcasts.

**Sensors:**
- **Camera** — Detects objects (IDs and descriptions, no coordinates).
- **LiDAR** — Provides point-cloud coordinates for detected objects.
- **GPS/IMU** — Supplies the robot's pose (position + orientation) at each time tick.
- **Fusion-SLAM** — Combines all sensor data to build a global landmark map.

---

## Architecture

| Pattern | Usage |
|---|---|
| **MessageBus (Mediator)** | All inter-service communication goes through a singleton MessageBus |
| **Singleton** | `MessageBusImpl`, `FusionSlam`, `LiDarDataBase`, `StatisticalFolder` |
| **Future/Promise** | Events carry a `Future<T>` resolved when the handler completes |
| **Round-Robin Routing** | Events distributed among multiple subscribers in rotation |

**Concurrency:** `ConcurrentHashMap`, `LinkedBlockingQueue`, `CountDownLatch`, `AtomicInteger`, `synchronized` with `wait/notify`.

---

## Message Flow

```
  TimeService
      │
      ▼ TickBroadcast
 ┌────┴──────────────────────┐
 │            │               │
 ▼            ▼               ▼
Camera     PoseService    LiDarService
 │            │
 │ DetectObjectsEvent        │ PoseEvent
 └──────►  LiDarService      │
              │               │
              │ TrackedObjectsEvent
              └──────►  FusionSlamService
                              │
                              ▼
                     Landmarks (Global Map)
```

1. **TimeService** broadcasts a tick to all services.
2. **CameraService** sends `DetectObjectsEvent` to a LiDAR worker.
3. **LiDarService** enriches detections with cloud points and sends `TrackedObjectsEvent` to Fusion-SLAM.
4. **PoseService** sends the robot's current pose via `PoseEvent`.
5. **FusionSlamService** transforms coordinates into the global frame and updates the landmark map.

---

## Project Structure

```
src/main/java/bgu/spl/mics/
├── MessageBusImpl.java          # Thread-safe singleton message bus
├── MicroService.java            # Abstract base for all services
├── Future.java                  # Promise-based result holder
│
├── application/
│   ├── GurionRockRunner.java    # Main entry point
│   ├── messages/                # Events & Broadcasts
│   ├── objects/                 # Domain objects (Camera, Pose, LandMark, etc.)
│   └── services/                # TimeService, CameraService, LiDarService,
│                                  PoseService, FusionSlamService
│
└── example/                     # Framework usage example

src/test/java/                   # JUnit 5 unit tests
```

---

## Technologies

**Java 8** | **Maven** | **Gson** | **JUnit 5**
