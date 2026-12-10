/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package se.ltu.schemahantering.service;

package se.ltu.scheduleintegration.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class CanvasService {

    private final RestTemplate restTemplate;

    public CanvasService() {
        this.restTemplate = new RestTemplate();
    }

    public String createCalendarEvent(String canvasUrl,
                                      String accessToken,
                                      String title,
                                      String startAt,
                                      String endAt,
                                      String description,
                                      String location) {

        String url = canvasUrl + "/api/v1/calendar_events";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
            {
                "calendar_event": {
                    "title": "%s",
                    "start_at": "%s",
                    "end_at": "%s",
                    "description": "%s",
                    "location_name": "%s"
                }
            }
            """.formatted(title, startAt, endAt, description, location);

        HttpEntity<String> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                request,
                String.class
        );

        return response.getBody();
    }
}
