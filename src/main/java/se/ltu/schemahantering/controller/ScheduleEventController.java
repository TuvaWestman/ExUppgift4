package se.ltu.schemahantering.controller;

import org.springframework.web.bind.annotation.*;
import se.ltu.schemahantering.model.ScheduleEvent;
import se.ltu.schemahantering.service.ScheduleService;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleEventController {

    private final ScheduleService scheduleService;

    public ScheduleEventController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping("/canvas")
    public String transferEventsToCanvas(
            @RequestBody TransferRequest request) {

        List<ScheduleEvent> events = request.getEvents();

        for (ScheduleEvent event : events) {
            scheduleService.transferEventToCanvas(
                    event,
                    request.getCanvasUrl(),
                    request.getAccessToken(),
                    request.getContextCode()
            );
        }

        return events.size() +
                " schemahändelser har skickats till Canvas.";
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
