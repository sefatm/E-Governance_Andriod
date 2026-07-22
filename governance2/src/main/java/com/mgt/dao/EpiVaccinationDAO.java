package com.mgt.dao;

import com.mgt.model.EpiVaccination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface EpiVaccinationDAO extends JpaRepository<EpiVaccination, Integer> {

    List<EpiVaccination> findByChild_IdOrderByScheduledDateAsc(Integer childId);

    List<EpiVaccination> findByStatus(String status);

    @Query("SELECT v FROM EpiVaccination v WHERE v.scheduledDate BETWEEN :from AND :to AND v.status = 'Scheduled' ORDER BY v.scheduledDate ASC")
    List<EpiVaccination> findUpcoming(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT v FROM EpiVaccination v WHERE v.scheduledDate < :today AND v.status = 'Scheduled'")
    List<EpiVaccination> findMissed(@Param("today") LocalDate today);

    long countByStatus(String status);

    @Query("SELECT COUNT(v) FROM EpiVaccination v WHERE v.status = 'Scheduled' AND v.scheduledDate < :today")
    long countMissed(@Param("today") LocalDate today);

    @Query("SELECT v FROM EpiVaccination v WHERE v.child.id = :childId AND v.vaccineName = :name AND v.doseNo = :dose")
    List<EpiVaccination> findByChildAndVaccine(@Param("childId") Integer childId, @Param("name") String name, @Param("dose") String dose);
}
