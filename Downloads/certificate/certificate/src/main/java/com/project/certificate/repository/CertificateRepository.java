package com.project.certificate.repository;


import com.project.certificate.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CertificateRepository extends JpaRepository<Certificate, Integer> {

    @Query("SELECT c FROM Certificate c WHERE LOWER(REPLACE(c.certificateId, ' ', '')) = LOWER(REPLACE(:certificateId, ' ', ''))")
    List<Certificate> findByCertificateIdRelaxed(@Param("certificateId") String certificateId);

    @Query("SELECT c FROM Certificate c WHERE LOWER(REPLACE(c.certificateId, ' ', '')) = LOWER(REPLACE(:certificateId, ' ', '')) ORDER BY c.id DESC")
    List<Certificate> findByCertificateIdRelaxedOrderByIdDesc(@Param("certificateId") String certificateId);

    @Query("SELECT c FROM Certificate c WHERE LOWER(REPLACE(c.enrollmentNo, ' ', '')) = LOWER(REPLACE(:enrollmentNo, ' ', ''))")
    List<Certificate> findByEnrollmentNoRelaxed(@Param("enrollmentNo") String enrollmentNo);

    @Query("SELECT c FROM Certificate c WHERE LOWER(REPLACE(c.enrollmentNo, ' ', '')) = LOWER(REPLACE(:enrollmentNo, ' ', '')) ORDER BY c.id DESC")
    List<Certificate> findByEnrollmentNoRelaxedOrderByIdDesc(@Param("enrollmentNo") String enrollmentNo);
}
