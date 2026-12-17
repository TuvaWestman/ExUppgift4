package se.ltu.schemahantering.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import se.ltu.schemahantering.model.ScheduleEvent;
import se.ltu.schemahantering.service.ScheduleService;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleEventController {

    private final ScheduleService scheduleService;

    public ScheduleEventController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping("/canvas")
    public TransferResult transferEventsToCanvas(
            @RequestBody TransferRequest request) {

        if (request.getEvents() == null ||
                request.getEvents().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Inga schemahändelser har valts."
            );
        }

        if (request.getAccessToken() == null ||
                request.getAccessToken().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Canvas-token saknas."
            );
        }

        int successful = 0;
        List<String> errors = new ArrayList<>();

        for (ScheduleEvent event : request.getEvents()) {
            try {
                scheduleService.transferEventToCanvas(
                        event,
                        request.getCanvasUrl(),
                        request.getAccessToken(),
                        request.getContextCode()
                );
                successful++;

            } catch (Exception e) {
                errors.add(
                        event.getTitle() + ": " + e.getMessage()
                );
            }
        }

        return new TransferResult(
                successful,
                errors.size(),
                errors
        );
    }

    public static class TransferResult {
        private int successful;
        private int failed;
        private List<String> errors;

        public TransferResult(int successful, int failed,
                              List<String> errors) {
            this.successful = successful;
            this.failed = failed;
            this.errors = errors;
        }

        public int getSuccessful() {
            return successful;
        }

        public int getFailed() {
            return failed;
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    public static class TransferRequest {
        private List<ScheduleEvent> events;
        private String canvasUrl;
        private String accessToken;
        private String contextCode;

        public List<ScheduleEvent> getEvents() {
            return events;
        }

        public void setEvents(List<ScheduleEvent> events) {
            this.events = events;
        }

        public String getCanvasUrl() {
            return canvasUrl;
        }

        public void setCanvasUrl(String canvasUrl) {
            this.canvasUrl = canvasUrl;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        public String getContextCode() {
            return contextCode;
        }

        public void setContextCode(String contextCode) {
            this.contextCode = contextCode;
        }
    }
}
