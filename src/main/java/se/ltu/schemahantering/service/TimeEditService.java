/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package se.ltu.schemahantering.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import se.ltu.schemahantering.model.ScheduleEvent;

import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class TimeEditService {

    private final RestTemplate restTemplate;

    public TimeEditService() {
        this.restTemplate = new RestTemplate();
    }

    // Hämtar rå kalenderdata från TimeEdit
    public String getSchedule(String url) {
        return restTemplate.getForObject(url, String.class);
    }

    // Omvandlar kalenderdata till ScheduleEvent-objekt
    public List<ScheduleEvent> getScheduleEvents(String url) {

        List<ScheduleEvent> events = new ArrayList<>();

        try {

            String rawSchedule = getSchedule(url);

            CalendarBuilder builder = new CalendarBuilder();

            Calendar calendar = builder.build(
                    new StringReader(rawSchedule)
            );

            for (var component : calendar.getComponents()) {

                if (component instanceof VEvent event) {

                    if (event.getSummary() == null
                            || event.getSummary().getValue().isBlank()) {
                        continue;
                    }

                    if (event.getDateTimeStart() == null
                            || event.getDateTimeEnd() == null) {
                        continue;
                    }

                    String title = event.getSummary().getValue();

                    String startAt = event.getDateTimeStart()
                            .getDate().toString();

                    String endAt = event.getDateTimeEnd()
                            .getDate().toString();

                    String description = event.getDescription() != null
                            ? event.getDescription().getValue() : "";

                    String location = event.getLocation() != null
                            ? event.getLocation().getValue() : "";

                    events.add(new ScheduleEvent(
                            title,
                            startAt,
                            endAt,
                            description,
                            location
                    ));
                }
            }

        } catch (Exception e) {

            throw new RuntimeException(
                    "Kunde inte läsa schemat från TimeEdit", e
            );
        }

        return events;
    }
}