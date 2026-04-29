package com.project.certificate.model;

import jakarta.persistence.*;

@Entity
public class CertificateHash {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String certificateId;
    private String secureHash;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCertificateId() { return certificateId; }
    public void setCertificateId(String certificateId) { this.certificateId = certificateId; }

    public String getSecureHash() { return secureHash; }
    public void setSecureHash(String secureHash) { this.secureHash = secureHash; }
}