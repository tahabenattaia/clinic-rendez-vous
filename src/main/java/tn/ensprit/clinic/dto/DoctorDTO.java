package tn.ensprit.clinic.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorDTO {
    //identifiers and personal information
    private Long id;
    private String name;
    private String specialization;
    private String email;
    private String phone;
    private String qualifications;
    private Boolean isAvailable;
    private List<DoctorAvailabilityDTO> availability;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DoctorAvailabilityDTO {
        private Long id;
        private String dayOfWeek;
        private String startTime;
        private String endTime;
        private Integer maxPatientsPerDay;
        private Integer currentPatients;
    }
}