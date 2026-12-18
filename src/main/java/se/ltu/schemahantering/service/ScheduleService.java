
package se.ltu.schemahantering.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClientException;

import se.ltu.schemahantering.model.ScheduleEvent;
import se.ltu.schemahantering.model.Course;
import se.ltu.schemahantering.service.CanvasService.CanvasAccount;

import java.util.List;

@Service
public class ScheduleService {

    private final TimeEditService timeEditService;
    private final CanvasService canvasService;
    private final CourseService courseService;

    @Value("${canvas.url}")
    private String canvasUrl;

    @Value("${canvas.access-token}")
    private String accessToken;

    public ScheduleService(TimeEditService timeEditService,
                           CanvasService canvasService,
                           CourseService courseService) {

        this.timeEditService = timeEditService;
        this.canvasService = canvasService;
        this.courseService = courseService;
    }

    // Hämtar schema från TimeEdit
    public List<ScheduleEvent> getScheduleFromTimeEdit(
            String courseCode) {

        Course course = courseService.getCourseByCode(courseCode);

        return timeEditService.getScheduleEvents(
                course.getTimeEditUrl()
        );
    }

    // Hämtar anslutet Canvas-konto
    public CanvasAccount getCanvasAccount() {

        if (accessToken == null || accessToken.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Canvas-token saknas."
            );
        }

        try {

            return canvasService.getAccount(
                    canvasUrl,
                    accessToken
            );

} catch (RestClientException | IllegalStateException e) {

    String error = e.getClass().getSimpleName();

    if (e instanceof
            org.springframework.web.client.RestClientResponseException ex) {

        error += " - Canvas HTTP-status: " + ex.getStatusCode();
    }

    throw new ResponseStatusException(
            HttpStatus.BAD_GATEWAY,
            error
    );
}
    }

    // Överför en schemahändelse till Canvas
    public String transferEventToCanvas(
            ScheduleEvent event,
            String contextCode) {

        return canvasService.createCalendarEvent(
                canvasUrl,
                accessToken,
                contextCode,
                event.getTitle(),
                event.getStartAt(),
                event.getEndAt(),
                event.getDescription(),
                event.getLocation()
        );
    }
}
