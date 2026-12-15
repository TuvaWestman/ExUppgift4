package se.ltu.schemahantering.service;

import org.springframework.stereotype.Service;
import se.ltu.schemahantering.model.ScheduleEvent;
import se.ltu.schemahantering.model.Course;

import java.util.List;

@Service
public class ScheduleService {

    private final TimeEditService timeEditService;
    private final CanvasService canvasService;
    private final CourseService courseService;

    public ScheduleService(TimeEditService timeEditService,
                           CanvasService canvasService,
                           CourseService courseService) {

        this.timeEditService = timeEditService;
        this.canvasService = canvasService;
        this.courseService = courseService;
    }

    public List<ScheduleEvent> getScheduleFromTimeEdit(
            String courseCode) {

        Course course = courseService.getCourseByCode(courseCode);

        return timeEditService.getScheduleEvents(
                course.getTimeEditUrl()
        );
    }

    public String transferEventToCanvas(
            ScheduleEvent event,
            String canvasUrl,
            String accessToken,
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
