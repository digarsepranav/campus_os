package com.campusos.campusOS.service;

import com.campusos.campusOS.dto.ApplicationResponseDTO;
import com.campusos.campusOS.entity.Application;
import com.campusos.campusOS.entity.Job;
import com.campusos.campusOS.entity.Student;
import com.campusos.campusOS.enums.ApplicationStatus;
import com.campusos.campusOS.exception.*;
import com.campusos.campusOS.repository.ApplicationRepository;
import com.campusos.campusOS.repository.JobRepository;
import com.campusos.campusOS.repository.StudentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final EligibilityService eligibilityService;

    @Transactional
    public ApplicationResponseDTO application(Long studentId, Long jobId) {
        Student student = studentRepository.findById(studentId).orElseThrow(
                () -> new StudentNotFoundException("No student with this ID exist")
        );

        Job job = jobRepository.findById(jobId).orElseThrow(
                () -> new JobNotFoundException("No job with this ID exist")
        );

        if (applicationRepository.existsByStudent_IdAndJob_Id(studentId, jobId)) {
            throw new DuplicateApplicationException(
                    "Student has already applied for this job"
            );
        }
        boolean eligibility = eligibilityService.checkEligibility(jobId, studentId).isEligible();
        if (!eligibility) {
            throw new IneligibleStudentException("You are not eligible for this Job");
        }
        Application application = new Application();
        application.setStudent(student);
        application.setJob(job);
        application.setApplicationStatus(ApplicationStatus.APPLIED);

        Application saved = applicationRepository.save(application);

        ApplicationResponseDTO dto = new ApplicationResponseDTO();
        dto.setApplicationId(saved.getId());
        dto.setStatus(saved.getApplicationStatus());
        dto.setAppliedAt(saved.getAppliedAt());
        dto.setJobId(jobId);
        dto.setStudentId(studentId);

        return dto;
    }
    public ApplicationResponseDTO applicationById(Long id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(
                        () -> new ApplicationNotFoundException("No application with this ID")
                );

        ApplicationResponseDTO applicationResponseDTO =new ApplicationResponseDTO();
        applicationResponseDTO.setStudentId(application.getStudent().getId());
        applicationResponseDTO.setApplicationId(application.getId());
        applicationResponseDTO.setStatus(application.getApplicationStatus());
        applicationResponseDTO.setJobId(application.getJob().getId());
        applicationResponseDTO.setAppliedAt(application.getAppliedAt());
        return applicationResponseDTO;
    }

    public Page<ApplicationResponseDTO> applicationByStudentId(Long studentId, Pageable pageable) {
        studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException("No student with this ID exist"));
        Page<Application> applications = applicationRepository.findByStudent_Id(studentId, pageable);

        Page<ApplicationResponseDTO> response = applications.map(
                this :: mapToDTO
        );
        return response;
    }

    private ApplicationResponseDTO mapToDTO(Application application) {
        ApplicationResponseDTO dto = new ApplicationResponseDTO();
        dto.setStudentId(application.getStudent().getId());
        dto.setApplicationId(application.getId());
        dto.setStatus(application.getApplicationStatus());
        dto.setJobId(application.getJob().getId());
        dto.setAppliedAt(application.getAppliedAt());
        return dto;
    }

    public Page<ApplicationResponseDTO> applicationByJobId(Long jobId, Pageable pageable) {
        Job job = jobRepository.findById(jobId).orElseThrow(
                () -> new JobNotFoundException("No job with this ID exist")
        );

        Page<Application> applications = applicationRepository.findByJob_Id(jobId, pageable);
        Page<ApplicationResponseDTO> dto = applications.map(
                this :: mapToDTO
        );
        return dto;
    }

    public ApplicationResponseDTO withdrawApplication(Long id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(
                        () -> new ApplicationNotFoundException("No application for this ID")
                );

        if (application.getApplicationStatus() != ApplicationStatus.APPLIED) {
            throw new IllegalStateException("Only application that have been APPLIED can be withdrawn");
        }
        application.setApplicationStatus(ApplicationStatus.WITHDRAWN);
        return mapToDTO(application);
    }
}
