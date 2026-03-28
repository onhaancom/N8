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
import com.example.demo.model.StudentSummary;
import com.example.demo.repository.GradeScaleRepository;
import com.example.demo.repository.StudentSummaryRepository;

@RestController
@RequestMapping("/api/student-summaries")
public class StudentSummaryController {

    private final StudentSummaryRepository repository;
    private final GradeScaleRepository gradeScaleRepository;

    public StudentSummaryController(StudentSummaryRepository repository, GradeScaleRepository gradeScaleRepository) {
        this.repository = repository;
        this.gradeScaleRepository = gradeScaleRepository;
    }

    @GetMapping
    public List<StudentSummary> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentSummary> get(@PathVariable UUID id) {
        Optional<StudentSummary> opt = repository.findById(id);
        return opt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<StudentSummary> create(@RequestBody StudentSummary payload) {
        payload.setId(null);
        if (payload.getScale() != null && payload.getScale().getId() != null) {
            Optional<GradeScale> scale = gradeScaleRepository.findById(payload.getScale().getId());
            scale.ifPresent(payload::setScale);
        }
        StudentSummary saved = repository.save(payload);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentSummary> update(@PathVariable UUID id, @RequestBody StudentSummary payload) {
        return repository.findById(id).map(existing -> {
            existing.setRegistrationId(payload.getRegistrationId());
            existing.setTotalScore(payload.getTotalScore());
            if (payload.getScale() != null && payload.getScale().getId() != null) {
                gradeScaleRepository.findById(payload.getScale().getId()).ifPresent(existing::setScale);
            }
            existing.setLetterGrade(payload.getLetterGrade());
            existing.setGpaValue(payload.getGpaValue());
            existing.setResult(payload.getResult());
            existing.setIsFinalized(payload.getIsFinalized());
            existing.setIsActive(payload.getIsActive());
            existing.setUpdatedAt(payload.getUpdatedAt());
            existing.setUpdatedBy(payload.getUpdatedBy());
            existing.setDeletedAt(payload.getDeletedAt());
            existing.setDeletedBy(payload.getDeletedBy());
            StudentSummary saved = repository.save(existing);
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
