package com.ytt.sports.controller;

import com.ytt.sports.entity.Court;
import com.ytt.sports.service.CourtService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courts")
public class CourtController {
    private final CourtService courtService;

    public CourtController(CourtService courtService) {
        this.courtService = courtService;
    }

    @GetMapping("/by-venue/{venueId}")
    public List<Court> listByVenue(@PathVariable Long venueId) {
        return courtService.listByVenue(venueId);
    }

    @GetMapping("/{id}")
    public Court get(@PathVariable Long id) { return courtService.getById(id); }

    @PostMapping
    public Court create(@RequestBody Court c) {
        courtService.save(c);
        return c;
    }

    @PutMapping("/{id}")
    public Court update(@PathVariable Long id, @RequestBody Court c) {
        c.setId(id);
        courtService.updateById(c);
        return c;
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        courtService.removeById(id);
    }
}
