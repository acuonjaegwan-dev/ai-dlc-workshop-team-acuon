package com.tableorder.order.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@Slf4j
public class OrderSseService {

    private final Map<Long, CopyOnWriteArrayList<SseEmitter>> storeEmitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long storeId) {
        SseEmitter emitter = new SseEmitter(0L); // no timeout

        storeEmitters.computeIfAbsent(storeId, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> removeEmitter(storeId, emitter));
        emitter.onTimeout(() -> removeEmitter(storeId, emitter));
        emitter.onError(e -> removeEmitter(storeId, emitter));

        try {
            emitter.send(SseEmitter.event().name("connected").data("SSE connected for store " + storeId));
        } catch (IOException e) {
            log.error("Failed to send initial SSE event", e);
        }

        log.info("SSE subscriber added: storeId={}", storeId);
        return emitter;
    }

    public void publishEvent(Long storeId, String eventName, Object data) {
        var emitters = storeEmitters.get(storeId);
        if (emitters == null || emitters.isEmpty()) return;

        var deadEmitters = new CopyOnWriteArrayList<SseEmitter>();

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(data));
            } catch (IOException e) {
                deadEmitters.add(emitter);
            }
        }

        emitters.removeAll(deadEmitters);
    }

    private void removeEmitter(Long storeId, SseEmitter emitter) {
        var emitters = storeEmitters.get(storeId);
        if (emitters != null) {
            emitters.remove(emitter);
        }
    }
}
