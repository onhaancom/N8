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
import com.example.demo.model.StudentComponentGrade;
import com.example.demo.repository.GradeComponentRepository;
import com.example.demo.repository.StudentComponentGradeRepository;

@RestController
@RequestMapping("/api/student-component-grades")
public class StudentComponentGradeController {

    private final StudentComponentGradeRepository repository;
    private final GradeComponentRepository gradeComponentRepository;

    public StudentComponentGradeController(StudentComponentGradeRepository repository, GradeComponentRepository gradeComponentRepository) {
        this.repository = repository;
        this.gradeComponentRepository = gradeComponentRepository;
    }

    @GetMapping
    public List<StudentComponentGrade> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentComponentGrade> get(@PathVariable UUID id) {
        Optional<StudentComponentGrade> opt = repository.findById(id);
        return opt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<StudentComponentGrade> create(@RequestBody StudentComponentGrade payload) {
        payload.setId(null);
        if (payload.getComponent() != null && payload.getComponent().getId() != null) {
            Optional<GradeComponent> comp = gradeComponentRepository.findById(payload.getComponent().getId());
            comp.ifPresent(payload::setComponent);
        }
        StudentComponentGrade saved = repository.save(payload);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentComponentGrade> update(@PathVariable UUID id, @RequestBody StudentComponentGrade payload) {
        return repository.findById(id).map(existing -> {
            existing.setRegistrationId(payload.getRegistrationId());
            if (payload.getComponent() != null && payload.getComponent().getId() != null) {
                gradeComponentRepository.findById(payload.getComponent().getId()).ifPresent(existing::setComponent);
            }
            existing.setScore(payload.getScore());
            existing.setIsRetake(payload.getIsRetake());
            existing.setIsLocked(payload.getIsLocked());
            existing.setGradedAt(payload.getGradedAt());
            existing.setGradedBy(payload.getGradedBy());
            existing.setNote(payload.getNote());
            existing.setIsActive(payload.getIsActive());
            existing.setUpdatedAt(payload.getUpdatedAt());
            existing.setUpdatedBy(payload.getUpdatedBy());
            existing.setDeletedAt(payload.getDeletedAt());
            existing.setDeletedBy(payload.getDeletedBy());
            StudentComponentGrade saved = repository.save(existing);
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
