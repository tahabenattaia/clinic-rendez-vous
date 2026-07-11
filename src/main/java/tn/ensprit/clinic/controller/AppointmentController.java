package tn.ensprit.clinic.controller;

import tn.ensprit.clinic.dto.AppointmentDTO;
import tn.ensprit.clinic.dto.DoctorDTO;
import tn.ensprit.clinic.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * GET: Get all available doctors (public endpoint)
     */
    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorDTO>> getAvailableDoctors() {
        log.info("GET /doctors - Fetching available doctors");
        List<DoctorDTO> doctors = appointmentService.getAvailableDoctors();
        return ResponseEntity.ok(doctors);
    }

    /**
     * GET: Get doctor by ID
     */
    @GetMapping("/doctors/{doctorId}")
    public ResponseEntity<DoctorDTO> getDoctorById(@PathVariable Long doctorId) {
        log.info("GET /doctors/{} - Fetching doctor details", doctorId);
        DoctorDTO doctor = appointmentService.getDoctorById(doctorId);
        return ResponseEntity.ok(doctor);
    }

    /**
     * GET: Get doctors by specialization
     */
    @GetMapping("/doctors/specialization/{specialization}")
    public ResponseEntity<List<DoctorDTO>> getDoctorsBySpecialization(
            @PathVariable String specialization) {
        log.info("GET /doctors/specialization/{} - Fetching doctors", specialization);
        List<DoctorDTO> doctors = appointmentService.getDoctorsBySpecialization(specialization);
        return ResponseEntity.ok(doctors);
    }

    /**
     * POST: Create a new appointment (PATIENT role required)
     */
    @PostMapping
    @PreAuthorize("hasRole('PATIENT') or hasRole('ADMIN')")
    public ResponseEntity<AppointmentDTO> createAppointment(
            @RequestBody AppointmentDTO appointmentDTO) {
        log.info("POST / - Creating new appointment for patient: {}", appointmentDTO.getPatientId());

        try {
            AppointmentDTO createdAppointment = appointmentService.createAppointment(appointmentDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdAppointment);
        } catch (RuntimeException e) {
            log.error("Error creating appointment", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * GET: Get appointment by ID
     */
    @GetMapping("/{appointmentId}")
    public ResponseEntity<AppointmentDTO> getAppointmentById(@PathVariable Long appointmentId) {
        log.info("GET /{} - Fetching appointment details", appointmentId);

        try {
            AppointmentDTO appointment = appointmentService.getAppointmentById(appointmentId);
            return ResponseEntity.ok(appointment);
        } catch (RuntimeException e) {
            log.error("Appointment not found: {}", appointmentId);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * GET: Get all appointments for a patient
     */
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasRole('PATIENT') or hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentDTO>> getPatientAppointments(
            @PathVariable Long patientId) {
        log.info("GET /patient/{} - Fetching patient appointments", patientId);
        List<AppointmentDTO> appointments = appointmentService.getPatientAppointments(patientId);
        return ResponseEntity.ok(appointments);
    }

    /**
     * GET: Get all appointments for a doctor
     */
    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentDTO>> getDoctorAppointments(
            @PathVariable Long doctorId) {
        log.info("GET /doctor/{} - Fetching doctor appointments", doctorId);
        List<AppointmentDTO> appointments = appointmentService.getDoctorAppointments(doctorId);
        return ResponseEntity.ok(appointments);
    }

    /**
     * GET: Get today's appointments for a doctor
     */
    @GetMapping("/doctor/{doctorId}/today")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentDTO>> getTodayAppointments(
            @PathVariable Long doctorId) {
        log.info("GET /doctor/{}/today - Fetching today appointments", doctorId);
        List<AppointmentDTO> appointments = appointmentService.getTodayAppointments(doctorId);
        return ResponseEntity.ok(appointments);
    }

    /**
     * GET: Get appointments in a date range
     */
    @GetMapping("/doctor/{doctorId}/range")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentDTO>> getAppointmentsInRange(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("GET /doctor/{}/range - Fetching appointments between {} and {}",
                doctorId, startDate, endDate);
        List<AppointmentDTO> appointments = appointmentService.getAppointmentsInRange(doctorId, startDate, endDate);
        return ResponseEntity.ok(appointments);
    }

    /**
     * GET: Get appointments by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentDTO>> getAppointmentsByStatus(
            @PathVariable String status) {
        log.info("GET /status/{} - Fetching appointments", status);

        try {
            List<AppointmentDTO> appointments = appointmentService.getAppointmentsByStatus(status);
            return ResponseEntity.ok(appointments);
        } catch (IllegalArgumentException e) {
            log.error("Invalid status: {}", status);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * PUT: Update appointment status
     */
    @PutMapping("/{appointmentId}/status")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public ResponseEntity<AppointmentDTO> updateAppointmentStatus(
            @PathVariable Long appointmentId,
            @RequestParam String status) {
        log.info("PUT /{}/status - Updating status to: {}", appointmentId, status);

        try {
            AppointmentDTO updatedAppointment = appointmentService.updateAppointmentStatus(appointmentId, status);
            return ResponseEntity.ok(updatedAppointment);
        } catch (RuntimeException e) {
            log.error("Error updating appointment status", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * PUT: Update entire appointment
     */
    @PutMapping("/{appointmentId}")
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR') or hasRole('ADMIN')")
    public ResponseEntity<AppointmentDTO> updateAppointment(
            @PathVariable Long appointmentId,
            @RequestBody AppointmentDTO appointmentDTO) {
        log.info("PUT /{} - Updating appointment", appointmentId);

        try {
            AppointmentDTO updatedAppointment = appointmentService.updateAppointment(appointmentId, appointmentDTO);
            return ResponseEntity.ok(updatedAppointment);
        } catch (RuntimeException e) {
            log.error("Error updating appointment", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * DELETE: Cancel appointment (soft delete)
     */
    @DeleteMapping("/{appointmentId}")
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR') or hasRole('ADMIN')")
    public ResponseEntity<Void> cancelAppointment(@PathVariable Long appointmentId) {
        log.info("DELETE /{} - Cancelling appointment", appointmentId);

        try {
            appointmentService.cancelAppointment(appointmentId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error cancelling appointment", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("MS3 Rendez-vous service is running");
    }
}