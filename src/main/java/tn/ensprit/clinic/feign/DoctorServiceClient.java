package tn.ensprit.clinic.feign;

import tn.ensprit.clinic.dto.DoctorDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Feign Client to communicate with MS2 - Doctors Service
 * This client discovers the service via Eureka and makes HTTP calls
 */
@FeignClient(name = "ms2-doctors")
public interface DoctorServiceClient {

    /**
     * Get all available doctors
     */
    @GetMapping("/api/v1/doctors")
    List<DoctorDTO> getAllDoctors();

    /**
     * Get doctor by ID with availability information
     */
    @GetMapping("/api/v1/doctors/{id}")
    DoctorDTO getDoctorById(@PathVariable("id") Long doctorId);

    /**
     * Get doctors by specialization
     */
    @GetMapping("/api/v1/doctors/specialization/{specialization}")
    List<DoctorDTO> getDoctorsBySpecialization(@PathVariable("specialization") String specialization);

    /**
     * Check if doctor is available on a specific date
     */
    @GetMapping("/api/v1/doctors/{id}/availability")
    DoctorDTO checkDoctorAvailability(@PathVariable("id") Long doctorId);
}