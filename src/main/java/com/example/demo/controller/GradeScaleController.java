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

import com.example.demo.model.GradeScale;
import com.example.demo.repository.GradeScaleRepository;

@RestController
@RequestMapping("/api/grade-scales")
public class GradeScaleController {

    private final GradeScaleRepository repository;

    public GradeScaleController(GradeScaleRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<GradeScale> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<GradeScale> get(@PathVariable UUID id) {
        Optional<GradeScale> opt = repository.findById(id);
        return opt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<GradeScale> create(@RequestBody GradeScale payload) {
        payload.setId(null);
        GradeScale saved = repository.save(payload);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GradeScale> update(@PathVariable UUID id, @RequestBody GradeScale payload) {
        return repository.findById(id).map(existing -> {
            existing.setScaleCode(payload.getScaleCode());
            existing.setMinScore(payload.getMinScore());
            existing.setMaxScore(payload.getMaxScore());
            existing.setLetterGrade(payload.getLetterGrade());
            existing.setGpaValue(payload.getGpaValue());
            existing.setIsPass(payload.getIsPass());
            existing.setIsActive(payload.getIsActive());
            existing.setUpdatedAt(payload.getUpdatedAt());
            existing.setUpdatedBy(payload.getUpdatedBy());
            existing.setDeletedAt(payload.getDeletedAt());
            existing.setDeletedBy(payload.getDeletedBy());
            GradeScale saved = repository.save(existing);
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
