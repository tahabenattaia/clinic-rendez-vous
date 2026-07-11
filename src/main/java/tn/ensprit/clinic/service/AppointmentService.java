package tn.ensprit.clinic.service;

import tn.ensprit.clinic.dto.AppointmentDTO;
import tn.ensprit.clinic.dto.DoctorDTO;
import tn.ensprit.clinic.entity.Appointment;
import tn.ensprit.clinic.feign.DoctorServiceClient;
import tn.ensprit.clinic.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorServiceClient doctorServiceClient;

    /**
     * Get all doctors available for booking
     */
    public List<DoctorDTO> getAvailableDoctors() {
        try {
            log.info("Fetching available doctors from MS2");
            return doctorServiceClient.getAllDoctors();
        } catch (Exception e) {
            log.error("Error fetching doctors from MS2", e);
            throw new RuntimeException("Unable to fetch doctors at this moment");
        }
    }

    /**
     * Get doctor by ID
     */
    public DoctorDTO getDoctorById(Long doctorId) {
        try {
            log.info("Fetching doctor with ID: {}", doctorId);
            return doctorServiceClient.getDoctorById(doctorId);
        } catch (Exception e) {
            log.error("Error fetching doctor with ID: {}", doctorId, e);
            throw new RuntimeException("Doctor not found");
        }
    }

    /**
     * Get doctors by specialization
     */
    public List<DoctorDTO> getDoctorsBySpecialization(String specialization) {
        try {
            log.info("Fetching doctors with specialization: {}", specialization);
            return doctorServiceClient.getDoctorsBySpecialization(specialization);
        } catch (Exception e) {
            log.error("Error fetching doctors by specialization: {}", specialization, e);
            return List.of();
        }
    }

    /**
     * Create a new appointment
     */
    @Transactional
    public AppointmentDTO createAppointment(AppointmentDTO appointmentDTO) {
        log.info("Creating appointment for patient {} with doctor {}",
                appointmentDTO.getPatientId(), appointmentDTO.getDoctorId());

        // Enrich with the doctor's name when the doctors service (MS2) is reachable.
        // That service is optional in this deployment, so an unreachable/unknown
        // doctor must not block the booking.
        try {
            DoctorDTO doctor = getDoctorById(appointmentDTO.getDoctorId());
            appointmentDTO.setDoctorName(doctor.getName());
        } catch (Exception e) {
            log.warn("Doctor service unavailable, skipping doctor validation for doctor {}",
                    appointmentDTO.getDoctorId());
        }

        // Check for conflicting appointments
        if (appointmentRepository.existsConfirmedAppointment(
                appointmentDTO.getDoctorId(),
                appointmentDTO.getAppointmentDate())) {
            log.warn("Appointment slot already booked for doctor {} at {}",
                    appointmentDTO.getDoctorId(), appointmentDTO.getAppointmentDate());
            throw new RuntimeException("This appointment slot is already booked");
        }

        // Create appointment
        Appointment appointment = appointmentDTO.toEntity();
        appointment.setStatus(Appointment.AppointmentStatus.PENDING);
        appointment.setDurationMinutes(30); // Default duration

        Appointment savedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment created with ID: {}", savedAppointment.getId());

        return AppointmentDTO.fromEntity(savedAppointment);
    }

    /**
     * Get appointment by ID
     */
    public AppointmentDTO getAppointmentById(Long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdAndIsActiveTrue(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        return AppointmentDTO.fromEntity(appointment);
    }

    /**
     * Get all appointments for a patient
     */
    public List<AppointmentDTO> getPatientAppointments(Long patientId) {
        log.info("Fetching appointments for patient: {}", patientId);
        return appointmentRepository.findByPatientIdAndIsActiveTrue(patientId)
                .stream()
                .map(AppointmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get all appointments for a doctor
     */
    public List<AppointmentDTO> getDoctorAppointments(Long doctorId) {
        log.info("Fetching appointments for doctor: {}", doctorId);
        return appointmentRepository.findByDoctorIdAndIsActiveTrue(doctorId)
                .stream()
                .map(AppointmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get appointments by status
     */
    public List<AppointmentDTO> getAppointmentsByStatus(String status) {
        log.info("Fetching appointments with status: {}", status);
        Appointment.AppointmentStatus appointmentStatus = Appointment.AppointmentStatus.valueOf(status.toUpperCase());
        return appointmentRepository.findByStatusAndIsActiveTrue(appointmentStatus)
                .stream()
                .map(AppointmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update appointment status
     */
    @Transactional
    public AppointmentDTO updateAppointmentStatus(Long appointmentId, String status) {
        log.info("Updating appointment {} status to: {}", appointmentId, status);

        Appointment appointment = appointmentRepository.findByIdAndIsActiveTrue(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Appointment.AppointmentStatus newStatus = Appointment.AppointmentStatus.valueOf(status.toUpperCase());
        appointment.setStatus(newStatus);

        Appointment updatedAppointment = appointmentRepository.save(appointment);
        return AppointmentDTO.fromEntity(updatedAppointment);
    }

    /**
     * Update entire appointment
     */
    @Transactional
    public AppointmentDTO updateAppointment(Long appointmentId, AppointmentDTO appointmentDTO) {
        log.info("Updating appointment: {}", appointmentId);

        Appointment appointment = appointmentRepository.findByIdAndIsActiveTrue(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setReason(appointmentDTO.getReason());
        appointment.setNotes(appointmentDTO.getNotes());
        appointment.setAppointmentDate(appointmentDTO.getAppointmentDate());

        Appointment updatedAppointment = appointmentRepository.save(appointment);
        return AppointmentDTO.fromEntity(updatedAppointment);
    }

    /**
     * Cancel appointment (soft delete)
     */
    @Transactional
    public void cancelAppointment(Long appointmentId) {
        log.info("Cancelling appointment: {}", appointmentId);

        Appointment appointment = appointmentRepository.findByIdAndIsActiveTrue(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        appointment.setIsActive(false);
        appointmentRepository.save(appointment);

        log.info("Appointment cancelled: {}", appointmentId);
    }

    /**
     * Get today's appointments for a doctor
     */
    public List<AppointmentDTO> getTodayAppointments(Long doctorId) {
        log.info("Fetching today's appointments for doctor: {}", doctorId);
        return appointmentRepository.findTodayAppointmentsByDoctor(doctorId)
                .stream()
                .map(AppointmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get appointments in a date range
     */
    public List<AppointmentDTO> getAppointmentsInRange(Long doctorId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Fetching appointments for doctor {} between {} and {}", doctorId, startDate, endDate);
        return appointmentRepository.findByDoctorIdAndAppointmentDateBetweenAndIsActiveTrue(doctorId, startDate, endDate)
                .stream()
                .map(AppointmentDTO::fromEntity)
                .collect(Collectors.toList());
    }
}