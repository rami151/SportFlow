package com.sportflow.athlete.controller;

import com.sportflow.athlete.dto.AthleteRequest;
import com.sportflow.athlete.dto.AthleteResponse;
import com.sportflow.athlete.service.AthleteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/athletes")
public class AthleteController {
    private final AthleteService service;

    public AthleteController(AthleteService service) {
        this.service = service;
    }

    @GetMapping
    public List<AthleteResponse> findAll(@RequestParam(required = false) Long clubId) {
        return service.findAll(clubId);
    }

    @GetMapping("/{id}")
    public AthleteResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AthleteResponse create(@Valid @RequestBody AthleteRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AthleteResponse update(@PathVariable Long id, @Valid @RequestBody AthleteRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
