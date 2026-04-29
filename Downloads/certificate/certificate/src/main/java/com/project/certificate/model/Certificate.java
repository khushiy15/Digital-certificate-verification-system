package com.project.certificate.model;


import jakarta.persistence.*;

@Entity
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "certificate_id", unique = true)
    private String certificateId;

    @Column(name = "name")
    private String name;

    @Column(name = "enrollment_no")
    private String enrollmentNo;

    @Column(name = "date")
    private String date;

    @Column(name = "grade")
    private String grade;

    @Column(name = "semester")
    private String semester;

    @Column(name = "sgpa")
    private String sgpa;

    @Column(name = "cgpa")
    private String cgpa;

    @Column(name = "result_status")
    private String resultStatus;

    @Column(name = "document_type")
    private String documentType;

    @Column(name = "document_number")
    private String documentNumber;

    @Column(name = "date_of_birth")
    private String dateOfBirth;

    @Column(name = "father_name")
    private String fatherName;

    @Column(name = "address", length = 1000)
    private String address;

    @Column(name = "nationality")
    private String nationality;

    @Column(name = "expiry_date")
    private String expiryDate;

    @Column(name = "template_aspect_ratio")
    private Double templateAspectRatio;

    @Column(name = "template_layout_markers", length = 1000)
    private String templateLayoutMarkers;

    // Getter & Setter

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCertificateId() {
        return certificateId;
    }

    public void setCertificateId(String certificateId) {
        this.certificateId = (certificateId != null) ? certificateId.trim() : null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = (name != null) ? name.trim() : null;
    }

    public String getEnrollmentNo() {
        return enrollmentNo;
    }

    public void setEnrollmentNo(String enrollmentNo) {
        this.enrollmentNo = (enrollmentNo != null) ? enrollmentNo.trim() : null;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = (date != null) ? date.trim() : null;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = (grade != null) ? grade.trim() : null;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = (semester != null) ? semester.trim() : null;
    }

    public String getSgpa() {
        return sgpa;
    }

    public void setSgpa(String sgpa) {
        this.sgpa = (sgpa != null) ? sgpa.trim() : null;
    }

    public String getCgpa() {
        return cgpa;
    }

    public void setCgpa(String cgpa) {
        this.cgpa = (cgpa != null) ? cgpa.trim() : null;
    }

    public String getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(String resultStatus) {
        this.resultStatus = (resultStatus != null) ? resultStatus.trim() : null;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = (documentType != null) ? documentType.trim() : null;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = (documentNumber != null) ? documentNumber.trim() : null;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = (dateOfBirth != null) ? dateOfBirth.trim() : null;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = (fatherName != null) ? fatherName.trim() : null;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = (address != null) ? address.trim() : null;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = (nationality != null) ? nationality.trim() : null;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = (expiryDate != null) ? expiryDate.trim() : null;
    }

    public Double getTemplateAspectRatio() {
        return templateAspectRatio;
    }

    public void setTemplateAspectRatio(Double templateAspectRatio) {
        this.templateAspectRatio = templateAspectRatio;
    }

    public String getTemplateLayoutMarkers() {
        return templateLayoutMarkers;
    }

    public void setTemplateLayoutMarkers(String templateLayoutMarkers) {
        this.templateLayoutMarkers = (templateLayoutMarkers != null) ? templateLayoutMarkers.trim() : null;
    }
}
