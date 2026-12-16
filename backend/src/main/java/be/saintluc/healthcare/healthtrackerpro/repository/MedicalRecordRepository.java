package be.saintluc.healthcare.healthtrackerpro.repository;

import be.saintluc.healthcare.healthtrackerpro.entity.MedicalRecord;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.Priority;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    List<MedicalRecord> findByPatientIdOrderByConsultationDateDesc(Long patientId);

    Page<MedicalRecord> findByPatientId(Long patientId, Pageable pageable);

    List<MedicalRecord> findByDoctorIdOrderByConsultationDateDesc(Long doctorId);

    List<MedicalRecord> findByRecordType(RecordType recordType);

    List<MedicalRecord> findByPriority(Priority priority);

    @Query("SELECT mr FROM MedicalRecord mr WHERE mr.patient.id = :patientId AND " +
            "mr.consultationDate BETWEEN :startDate AND :endDate " +
            "ORDER BY mr.consultationDate DESC")
    List<MedicalRecord> findByPatientIdAndDateRange(@Param("patientId") Long patientId,
                                                    @Param("startDate") LocalDateTime startDate,
                                                    @Param("endDate") LocalDateTime endDate);

    @Query("SELECT mr FROM MedicalRecord mr WHERE " +
            "(LOWER(mr.diagnosis) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(mr.symptoms) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(mr.treatment) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<MedicalRecord> findBySearchTerm(@Param("search") String search, Pageable pageable);

    @Query("SELECT COUNT(mr) FROM MedicalRecord mr WHERE mr.doctor.id = :doctorId")
    Long countByDoctorId(@Param("doctorId") Long doctorId);

    @Query("SELECT mr FROM MedicalRecord mr WHERE mr.followUpDate IS NOT NULL AND " +
            "mr.followUpDate BETWEEN :startDate AND :endDate")
    List<MedicalRecord> findUpcomingFollowUps(@Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);
}
