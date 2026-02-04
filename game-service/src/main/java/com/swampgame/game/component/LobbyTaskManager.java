package com.swampgame.game.component;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@RequiredArgsConstructor
public class LobbyTaskManager {

    private final ThreadPoolTaskScheduler taskScheduler;
    private final ConcurrentHashMap<Long, ScheduledFuture<?>> lobbyTasks = new ConcurrentHashMap<>();

    public void scheduleRepeatedLobbyTask(Long lobbyId, Runnable task, int intervalSeconds) {
        stopLobbyTask(lobbyId);

        Runnable taskWrap = prepareTaskWrap(task, lobbyId);
        ScheduledFuture<?> future = taskScheduler.scheduleWithFixedDelay(taskWrap, Duration.ofSeconds(intervalSeconds));
        lobbyTasks.put(lobbyId, future);
        log.info("Scheduled repeatable task for lobby {} (interval = {} sec)", lobbyId, intervalSeconds);
    }

    public ScheduledFuture<?> scheduleOneTimeLobbyTask(Long lobbyId, Runnable task, int delaySeconds) {
        Runnable taskWrap = prepareTaskWrap(task, lobbyId);
        ScheduledFuture<?> future = taskScheduler.schedule(taskWrap, Instant.now().plusSeconds(delaySeconds));
        log.info("Delayed task for lobby {} (delay = {} sec)", lobbyId, delaySeconds);

        return future;
    }

    public void stopLobbyTask(Long lobbyId) {
        ScheduledFuture<?> future = lobbyTasks.remove(lobbyId);
        if (future != null) {
            future.cancel(false);
            log.info("Stopped task for lobby {}", lobbyId);
        }
    }

    @PreDestroy
    public void shutdown() {
        lobbyTasks.keySet().forEach(this::stopLobbyTask);
        log.info("All lobby tasks stopped");
    }

    private Runnable prepareTaskWrap(Runnable task, Long lobbyId) {
        Runnable taskWrap = () -> {
            // try {
                task.run();
            // } catch (Exception e) {
               // log.error("Task for lobby {} failed: {}", lobbyId, e.getMessage());
            //}
        };

        return taskWrap;
    }
}
