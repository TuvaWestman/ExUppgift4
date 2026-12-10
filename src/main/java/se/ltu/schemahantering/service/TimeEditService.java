/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package se.ltu.schemahantering.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TimeEditService {

    private final RestTemplate restTemplate;

    public TimeEditService() {
        this.restTemplate = new RestTemplate();
    }

    public String getSchedule() {

        String url = "TimeEdit url ska vara här";

        return restTemplate.getForObject(url, String.class);
    }
}