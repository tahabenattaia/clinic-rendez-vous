package tn.ensprit.clinic.repository;

import tn.ensprit.clinic.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Find appointments by patient ID
    List<Appointment> findByPatientIdAndIsActiveTrue(Long patientId);

    // Find appointments by doctor ID
    List<Appointment> findByDoctorIdAndIsActiveTrue(Long doctorId);

    // Find appointments by status
    List<Appointment> findByStatusAndIsActiveTrue(Appointment.AppointmentStatus status);

    // Find appointments for a specific doctor on a date
    @Query(value = "SELECT * FROM appointments a WHERE a.doctor_id = :doctorId AND " +
            "DATE(a.appointment_date) = CURDATE() AND a.is_active = true", nativeQuery = true)
    List<Appointment> findTodayAppointmentsByDoctor(@Param("doctorId") Long doctorId);

    // Find available slots (appointments with CANCELLED status for re-booking)
    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND " +
            "a.appointmentDate >= :startDate AND a.appointmentDate <= :endDate AND " +
            "a.status != 'CONFIRMED' AND a.isActive = true")
    List<Appointment> findAvailableSlots(@Param("doctorId") Long doctorId,
                                         @Param("startDate") LocalDateTime startDate,
                                         @Param("endDate") LocalDateTime endDate);

    // Check for conflicting appointments
    @Query("SELECT COUNT(a) > 0 FROM Appointment a WHERE a.doctorId = :doctorId AND " +
            "a.appointmentDate = :appointmentDate AND a.status = 'CONFIRMED'")
    boolean existsConfirmedAppointment(@Param("doctorId") Long doctorId,
                                       @Param("appointmentDate") LocalDateTime appointmentDate);

    // Find all appointments for a doctor in a date range
    List<Appointment> findByDoctorIdAndAppointmentDateBetweenAndIsActiveTrue(
            Long doctorId,
            LocalDateTime startDate,
            LocalDateTime endDate);

    // Find all appointments for a patient in a date range
    List<Appointment> findByPatientIdAndAppointmentDateBetweenAndIsActiveTrue(
            Long patientId,
            LocalDateTime startDate,
            LocalDateTime endDate);

    // Find appointment by ID with active filter
    Optional<Appointment> findByIdAndIsActiveTrue(Long id);
}