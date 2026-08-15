package com.triage.github;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class GitHubSseService {

    private static final Logger log = LoggerFactory.getLogger(GitHubSseService.class);

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L); // Infinite timeout for active SSE stream
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((e) -> emitters.remove(emitter));

        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data(Map.of("message", "Connected to BugBalance Real-Time SSE Stream")));
            log.info("[GitHub SSE] Client connected. Total active subscribers: {}", emitters.size());
        } catch (IOException e) {
            emitters.remove(emitter);
        }

        return emitter;
    }

    @Scheduled(fixedRate = 15000)
    public void sendHeartbeatPing() {
        if (emitters.isEmpty()) return;
        broadcastEvent("ping", Map.of("timestamp", System.currentTimeMillis()));
    }

    public void broadcastEvent(String eventName, Object data) {
        if (emitters.isEmpty()) return;

        List<SseEmitter> deadEmitters = new CopyOnWriteArrayList<>();

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name(eventName)
                        .data(data));
            } catch (Exception e) {
                deadEmitters.add(emitter);
            }
        }

        emitters.removeAll(deadEmitters);
        log.info("[GitHub SSE] Broadcasting event '{}' | Active clients: {}", eventName, emitters.size());
    }

    public int getActiveSubscriberCount() {
        return emitters.size();
    }
}
