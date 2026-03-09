package com.ytt.sports.controller;

import com.ytt.sports.entity.Timeslot;
import com.ytt.sports.service.TimeslotService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/timeslots")
public class TimeslotController {
    private final TimeslotService timeslotService;

    public TimeslotController(TimeslotService timeslotService) {
        this.timeslotService = timeslotService;
    }

    @GetMapping("/available/{courtId}")
    public List<Timeslot> available(@PathVariable Long courtId, @RequestParam String date) {
        return timeslotService.listAvailable(courtId, LocalDate.parse(date));
    }

    @GetMapping("/calendar/{courtId}")
    public java.util.Map<String, String> calendar(@PathVariable Long courtId,
            @RequestParam(defaultValue = "14") int days) {
        java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
        java.time.LocalDate today = java.time.LocalDate.now();
        for (int i = 0; i < days; i++) {
            java.time.LocalDate d = today.plusDays(i);
            java.util.List<Timeslot> list = timeslotService
                    .list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Timeslot>()
                            .eq(Timeslot::getCourtId, courtId).eq(Timeslot::getDate, d));
            String status = list.isEmpty() ? "UNAVAILABLE"
                    : (list.stream().anyMatch(t -> t.getStatus() != null && t.getStatus() == 1) ? "AVAILABLE" : "FULL");
            out.put(d.toString(), status);
        }
        return out;
    }

    @GetMapping("/{id}")
    public Timeslot get(@PathVariable Long id) {
        return timeslotService.getById(id);
    }

    @PostMapping
    public Timeslot create(@RequestBody Timeslot t) {
        timeslotService.save(t);
        return t;
    }

    @PutMapping("/{id}")
    public Timeslot update(@PathVariable Long id, @RequestBody Timeslot t) {
        t.setId(id);
        timeslotService.updateById(t);
        return t;
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        timeslotService.removeById(id);
    }
}
