package com.example.demo.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.GradeComponent;
import com.example.demo.repository.GradeComponentRepository;

@RestController
@RequestMapping("/api/grade-components")
public class GradeComponentController {

    private final GradeComponentRepository repository;

    public GradeComponentController(GradeComponentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<GradeComponent> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<GradeComponent> get(@PathVariable UUID id) {
        Optional<GradeComponent> opt = repository.findById(id);
        return opt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<GradeComponent> create(@RequestBody GradeComponent payload) {
        payload.setId(null);
        GradeComponent saved = repository.save(payload);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GradeComponent> update(@PathVariable UUID id, @RequestBody GradeComponent payload) {
        return repository.findById(id).map(existing -> {
            existing.setCourseClassId(payload.getCourseClassId());
            existing.setComponentCode(payload.getComponentCode());
            existing.setComponentName(payload.getComponentName());
            existing.setWeightPercentage(payload.getWeightPercentage());
            existing.setMinScore(payload.getMinScore());
            existing.setMaxScore(payload.getMaxScore());
            existing.setIsRequired(payload.getIsRequired());
            existing.setInputOrder(payload.getInputOrder());
            existing.setIsActive(payload.getIsActive());
            existing.setUpdatedAt(payload.getUpdatedAt());
            existing.setUpdatedBy(payload.getUpdatedBy());
            existing.setDeletedAt(payload.getDeletedAt());
            existing.setDeletedBy(payload.getDeletedBy());
            GradeComponent saved = repository.save(existing);
            return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
