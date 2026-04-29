package com.project.certificate.repository;

import com.project.certificate.model.CertificateHash;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CertificateHashRepository extends JpaRepository<CertificateHash, Integer> {
    List<CertificateHash> findAllByCertificateIdOrderByIdDesc(String certificateId);
}
