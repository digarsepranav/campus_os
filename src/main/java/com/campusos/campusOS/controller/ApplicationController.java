package com.campusos.campusOS.controller;

import com.campusos.campusOS.dto.ApplicationRequestDTO;
import com.campusos.campusOS.dto.ApplicationResponseDTO;
import com.campusos.campusOS.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ApplicationController {
    private final ApplicationService applicationService;

    @PostMapping("/api/applications/apply")
    public ResponseEntity<ApplicationResponseDTO> apply(@Valid @RequestBody ApplicationRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.application(dto.getStudentId(), dto.getJobId()));
    }

    @GetMapping("/api/applications/{id}")
    public ResponseEntity<ApplicationResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.applicationById(id));
    }

    @GetMapping("/api/applications/student/{studentId}")
    public ResponseEntity<Page<ApplicationResponseDTO>> findByStudentId(@PathVariable Long studentId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String direction) {
        //1
        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        //2
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Size must be between 1 and 100");
        }

        // 3
        if (!List.of("id", "appliedAt", "applicationStatus").contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sorting field");
        }

        // 4
        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException("Invalid sorting direction");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.valueOf(direction.toUpperCase()), sortBy));
        return ResponseEntity.ok(applicationService.applicationByStudentId(studentId, pageable));
    }




    @GetMapping("/api/applications/job/{jobId}")
    public ResponseEntity<Page<ApplicationResponseDTO>> getByJobId(@PathVariable Long jobId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String direction) {
        //1
        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        //2
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Size must be between 1 and 100");
        }

        // 3
        if (!List.of("id", "appliedAt", "applicationStatus").contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sorting field");
        }

        // 4
        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException("Invalid sorting direction");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.valueOf(direction.toUpperCase()), sortBy));
        return ResponseEntity.ok(applicationService.applicationByJobId(jobId, pageable));
    }

    @PatchMapping("/api/applications/{applicationId}/withdraw")
    public ResponseEntity<ApplicationResponseDTO> withdraw(@PathVariable Long applicationId) {
        return ResponseEntity.ok(applicationService.withdrawApplication(applicationId));
    }
}
