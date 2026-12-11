/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package se.ltu.schemahantering.controller;




import org.springframework.web.bind.annotation.*;
import se.ltu.schemahantering.service.ScheduleService;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("/timeedit")
    public String getSchedule() {
        return scheduleService.getScheduleFromTimeEdit();
    }
}

