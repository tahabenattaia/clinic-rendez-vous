package tn.ensprit.clinic.dto;

import tn.ensprit.clinic.entity.Appointment;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDTO {

    private Long id;
    private Long patientId;
    private String patientName;
    private String patientEmail;
    private Long doctorId;
    private String doctorName;
    private LocalDateTime appointmentDate;
    private Integer durationMinutes;
    private String status;
    private String reason;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AppointmentDTO fromEntity(Appointment appointment) {
        return AppointmentDTO.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatientId())
                .patientName(appointment.getPatientName())
                .patientEmail(appointment.getPatientEmail())
                .doctorId(appointment.getDoctorId())
                .doctorName(appointment.getDoctorName())
                .appointmentDate(appointment.getAppointmentDate())
                .durationMinutes(appointment.getDurationMinutes())
                .status(appointment.getStatus().toString())
                .reason(appointment.getReason())
                .notes(appointment.getNotes())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .build();
    }

    public Appointment toEntity() {
        return Appointment.builder()
                .id(this.id)
                .patientId(this.patientId)
                .patientName(this.patientName)
                .patientEmail(this.patientEmail)
                .doctorId(this.doctorId)
                .doctorName(this.doctorName)
                .appointmentDate(this.appointmentDate)
                .durationMinutes(this.durationMinutes)
                .status(this.status != null ? Appointment.AppointmentStatus.valueOf(this.status) : Appointment.AppointmentStatus.PENDING)
                .reason(this.reason)
                .notes(this.notes)
                .build();
    }
}