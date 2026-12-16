package be.saintluc.healthcare.healthtrackerpro.repository;

import be.saintluc.healthcare.healthtrackerpro.entity.Appointment;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.AppointmentStatus;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.AppointmentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientIdOrderByAppointmentDateDesc(Long patientId);

    List<Appointment> findByDoctorIdOrderByAppointmentDateAsc(Long doctorId);

    List<Appointment> findByStatus(AppointmentStatus status);

    List<Appointment> findByType(AppointmentType type);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND " +
            "a.appointmentDate BETWEEN :startDate AND :endDate " +
            "ORDER BY a.appointmentDate ASC")
    List<Appointment> findByDoctorIdAndDateRange(@Param("doctorId") Long doctorId,
                                                 @Param("startDate") LocalDateTime startDate,
                                                 @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId AND " +
            "a.appointmentDate BETWEEN :startDate AND :endDate " +
            "ORDER BY a.appointmentDate ASC")
    List<Appointment> findByPatientIdAndDateRange(@Param("patientId") Long patientId,
                                                  @Param("startDate") LocalDateTime startDate,
                                                  @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM Appointment a WHERE a.appointmentDate BETWEEN :startDate AND :endDate " +
            "AND a.status IN (:statuses) ORDER BY a.appointmentDate ASC")
    List<Appointment> findByDateRangeAndStatuses(@Param("startDate") LocalDateTime startDate,
                                                 @Param("endDate") LocalDateTime endDate,
                                                 @Param("statuses") List<AppointmentStatus> statuses);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND " +
            "a.appointmentDate BETWEEN :startTime AND :endTime")
    List<Appointment> findConflictingAppointments(@Param("doctorId") Long doctorId,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor.id = :doctorId AND " +
            "a.status = :status")
    Long countByDoctorIdAndStatus(@Param("doctorId") Long doctorId,
                                  @Param("status") AppointmentStatus status);

    @Query("SELECT a FROM Appointment a WHERE a.appointmentDate < :now AND " +
            "a.status IN ('SCHEDULED', 'CONFIRMED')")
    List<Appointment> findOverdueAppointments(@Param("now") LocalDateTime now);

    @Query("SELECT a FROM Appointment a WHERE " +
            "(LOWER(a.reason) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.patient.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.patient.user.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.doctor.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.doctor.lastName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Appointment> findBySearchTerm(@Param("search") String search, Pageable pageable);
}
