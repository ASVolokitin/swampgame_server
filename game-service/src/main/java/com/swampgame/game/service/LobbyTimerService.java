package com.swampgame.game.service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

@Service
public class LobbyTimerService {

    private static final String TIMER_MAP = "lobbyTimers";

    private final TaskScheduler taskScheduler;
    private final HazelcastInstance hazelcastInstance;

    private final Map<String, ScheduledFuture<?>> localTimers = new ConcurrentHashMap<>();

    public LobbyTimerService(TaskScheduler taskScheduler, HazelcastInstance hazelcastInstance) {
        this.taskScheduler = taskScheduler;
        this.hazelcastInstance = hazelcastInstance;
    }

    public void scheduleCountdown(String lobbyId, Instant fireAt, Runnable task) {
        cancelTimer(lobbyId);
        ScheduledFuture<?> future = taskScheduler.schedule(() -> {
            try {
                task.run();
            } finally {
                removeTimer(lobbyId);
            }
        }, fireAt);

        localTimers.put(lobbyId, future);
        distributedMap().put(lobbyId, fireAt.toEpochMilli());
    }

    public void scheduleDelay(String lobbyId, long delayMs, Runnable task) {
        scheduleCountdown(lobbyId, Instant.now().plusMillis(delayMs), task);
    }

    public void cancelTimer(String lobbyId) {
        ScheduledFuture<?> future = localTimers.remove(lobbyId);
        if (future != null) {
            future.cancel(false);
        }
        distributedMap().remove(lobbyId);
    }

    public boolean hasActiveTimer(String lobbyId) {
        return distributedMap().containsKey(lobbyId);
    }

    private void removeTimer(String lobbyId) {
        localTimers.remove(lobbyId);
        distributedMap().remove(lobbyId);
    }

    private IMap<String, Long> distributedMap() {
        return hazelcastInstance.getMap(TIMER_MAP);
    }
}