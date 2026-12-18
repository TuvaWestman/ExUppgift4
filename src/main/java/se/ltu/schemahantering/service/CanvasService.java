package se.ltu.schemahantering.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class CanvasService {

    private final RestTemplate restTemplate;

    public CanvasService() {
        this.restTemplate = new RestTemplate();
    }

    public String createCalendarEvent(
            String canvasUrl,
            String accessToken,
            String contextCode,
            String title,
            String startAt,
            String endAt,
            String description,
            String location) {

        String url = canvasUrl + "/api/v1/calendar_events";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED
        );

        MultiValueMap<String, String> body =
                new LinkedMultiValueMap<>();

        body.add("calendar_event[context_code]", contextCode);
        body.add("calendar_event[title]", title);
        body.add("calendar_event[start_at]", startAt);
        body.add("calendar_event[end_at]", endAt);
        body.add("calendar_event[description]", description);
        body.add("calendar_event[location_name]", location);
        body.add("calendar_event[time_zone_edited]", "Europe/Stockholm");

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                request,
                String.class
        );

        return response.getBody();
        
        
    }
    
    // Hämtar information om användaren som token tillhör
public CanvasAccount getAccount(
        String canvasUrl,
        String accessToken) {

    String url = canvasUrl + "/api/v1/users/self/profile";

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(accessToken);

    HttpEntity<Void> request = new HttpEntity<>(headers);

    ResponseEntity<Map> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            request,
            Map.class
    );

    Map<?, ?> profile = response.getBody();

    if (profile == null
            || profile.get("id") == null
            || profile.get("name") == null) {

        throw new IllegalStateException(
                "Kunde inte läsa Canvas-profilen."
        );
    }

    return new CanvasAccount(
            profile.get("id").toString(),
            profile.get("name").toString()
    );
}

// Representerar ett Canvas-konto
public record CanvasAccount(String id, String name) {
}
}
