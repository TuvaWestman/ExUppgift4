
package se.ltu.schemahantering.service;

import org.springframework.stereotype.Service;
import se.ltu.schemahantering.model.ScheduleEvent;

@Service
public class ScheduleService {

    private final TimeEditService timeEditService;
    private final CanvasService canvasService;

    public ScheduleService(TimeEditService timeEditService,
                           CanvasService canvasService) {
        this.timeEditService = timeEditService;
        this.canvasService = canvasService;
    }

    public String getScheduleFromTimeEdit() {
        return timeEditService.getSchedule();
    }

    public String transferEventToCanvas(
            ScheduleEvent event,
            String canvasUrl,
            String accessToken) {

        return canvasService.createCalendarEvent(
                canvasUrl,
                accessToken,
                event.getTitle(),
                event.getStartAt(),
                event.getEndAt(),
                event.getDescription(),
                event.getLocation()
        );
    }
}
