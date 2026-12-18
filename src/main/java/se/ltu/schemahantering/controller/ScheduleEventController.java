
package se.ltu.schemahantering.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import se.ltu.schemahantering.model.ScheduleEvent;
import se.ltu.schemahantering.service.ScheduleService;
import se.ltu.schemahantering.service.CanvasService.CanvasAccount;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleEventController {

    private final ScheduleService scheduleService;

    public ScheduleEventController(
            ScheduleService scheduleService) {

        this.scheduleService = scheduleService;
    }

    // Hämtar anslutet Canvas-konto
    @GetMapping("/canvas/account")
    public CanvasAccount getCanvasAccount() {

        return scheduleService.getCanvasAccount();
    }

    // Överför markerade schemahändelser
    @PostMapping(
        value = "/canvas",
        consumes = "application/json"
    )
    public TransferResult transferEventsToCanvas(
            @RequestBody TransferRequest request) {

        if (request.events() == null ||
                request.events().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Inga schemahändelser har valts."
            );
        }

        // Identifierar användaren automatiskt
        CanvasAccount account =
                scheduleService.getCanvasAccount();

        // Använder användarens personliga kalender
        String contextCode = "user_" + account.id();

        int successful = 0;

        List<String> errors = new ArrayList<>();

        for (ScheduleEvent event : request.events()) {

            try {

                if (event == null ||
                        event.getTitle() == null ||
                        event.getTitle().isBlank()) {

                    throw new IllegalArgumentException(
                            "Händelsen saknar titel."
                    );
                }

                scheduleService.transferEventToCanvas(
                        event,
                        contextCode
                );

                successful++;

            } catch (Exception e) {

                errors.add(
                        "Händelse " +
                        (successful + errors.size() + 1) +
                        " kunde inte överföras."
                );
            }
        }

        return new TransferResult(
                successful,
                errors.size(),
                errors
        );
    }

    // Resultat från överföringen
    public record TransferResult(
            int successful,
            int failed,
            List<String> errors) {
    }

    // Tar endast emot schemahändelser från frontend
    public record TransferRequest(
            List<ScheduleEvent> events) {
    }
}
