package com.project.certificate.controller;

import com.project.certificate.model.Certificate;
import com.project.certificate.service.CertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class HomeController {
    @Autowired
    private CertificateService service;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/download/{certificateId}")
    public ResponseEntity<byte[]> download(@PathVariable String certificateId) {
        try {
            Certificate cert = service.verifyCertificate(certificateId);
            if (cert == null) return ResponseEntity.notFound().build();

            byte[] pdfBytes = service.generateCertificatePDF(cert);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Certificate_" + certificateId + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/add")
    public String addPage() {
        return "add";
    }

    @PostMapping("/verify")
    public String verify(@RequestParam(required = false) String enrollmentNo,
                        @RequestParam(required = false, defaultValue = "result") String category,
                        @RequestParam("file") MultipartFile file, 
                        Model model) {

        try {
            String requestedEnrollmentNo = enrollmentNo == null ? "" : enrollmentNo.trim();
            Certificate cert = null;
            
            if (!requestedEnrollmentNo.isEmpty()) {
                cert = service.verifyCertificate(requestedEnrollmentNo);
            }

            if (cert == null && !file.isEmpty()) {
                // Use generic identifier extraction based on category
                String extractedId = service.extractIdentifier(file, category);
                if (extractedId != null) {
                    cert = service.verifyCertificate(extractedId);
                    if (cert != null) {
                        requestedEnrollmentNo = extractedId;
                        model.addAttribute("detectedEnrollmentNo", extractedId);
                    }
                }
            }

            if (cert != null) {
                // Pass cert ID for download link
                model.addAttribute("certId", cert.getCertificateId());

                // Security Check: Database Integrity Hashing
                if (!service.isDatabaseIntegrityIntact(cert)) {
                    service.logVerification(requestedEnrollmentNo, "TAMPERED", 0);
                    model.addAttribute("message", "Database Tampering Alert: Certificate record has been illegally modified!");
                    model.addAttribute("status", "tampered");
                    return "result";
                }

                if (file.isEmpty()) {
                    model.addAttribute("message", "Certificate ID found, but please upload a file.");
                    model.addAttribute("status", "warning");
                } else {
                    CertificateService.ValidationResult validationResult = service.detectFraud(file, cert);
                    model.addAttribute("confidenceScore", validationResult.getConfidenceScore());
                    
                    if (validationResult.isHighRisk()) {
                        service.logVerification(requestedEnrollmentNo, "TAMPERED", validationResult.getConfidenceScore());
                        model.addAttribute("message", "High Risk: Tampered Document");
                        model.addAttribute("status", "tampered");
                        model.addAttribute("metadataSummary", validationResult.getMetadataSummary());
                        model.addAttribute("riskReasons", validationResult.getRiskReasons());
                        model.addAttribute("detectedAspectRatio", validationResult.getDetectedAspectRatio());
                        model.addAttribute("expectedAspectRatio", validationResult.getExpectedAspectRatio());
                        model.addAttribute("regexStatus", validationResult.getRegexStatus());
                        return "result";
                    }

                    if (validationResult.isTampered()) {
                        service.logVerification(requestedEnrollmentNo, "TAMPERED", validationResult.getConfidenceScore());
                        model.addAttribute("message", "Tampered Document Alert: This file's digital signature does not match our records!");
                        model.addAttribute("status", "tampered");
                        model.addAttribute("metadataSummary", validationResult.getMetadataSummary());
                        model.addAttribute("riskReasons", validationResult.getRiskReasons());
                        model.addAttribute("detectedAspectRatio", validationResult.getDetectedAspectRatio());
                        model.addAttribute("expectedAspectRatio", validationResult.getExpectedAspectRatio());
                        model.addAttribute("regexStatus", validationResult.getRegexStatus());
                        return "result";
                    }

                    if (!validationResult.isFraud()) {
                        service.logVerification(requestedEnrollmentNo, "SUCCESS", validationResult.getConfidenceScore());
                        model.addAttribute("message", "Right document. Successfully verified for " + cert.getName() + ".");
                        model.addAttribute("status", "valid");
                        model.addAttribute("cert", cert);
                    } else {
                        service.logVerification(requestedEnrollmentNo, "FRAUD", validationResult.getConfidenceScore());
                        
                        // Custom message based on category for failures
                        String failureMessage = "Wrong document detected. The uploaded file does not match this certificate.";
                        if ("pan".equalsIgnoreCase(category)) {
                            failureMessage = "PAN Verification Failed: The uploaded document does not match the PAN record for " + cert.getName() + ".";
                        }
                        
                        model.addAttribute("message", failureMessage);
                        model.addAttribute("status", "fraud");
                        model.addAttribute("mismatchedFields", validationResult.getMismatchedFields());
                        model.addAttribute("cert", cert);
                        model.addAttribute("extractedId", validationResult.getExtractedCertificateId());
                        model.addAttribute("extractedName", validationResult.getExtractedName());
                        model.addAttribute("extractedEnrollment", validationResult.getExtractedEnrollmentNo());
                        model.addAttribute("extractedDocumentType", validationResult.getExtractedDocumentType());
                        model.addAttribute("extractedDocumentNumber", validationResult.getExtractedDocumentNumber());
                        model.addAttribute("extractedDateOfBirth", validationResult.getExtractedDateOfBirth());
                        model.addAttribute("extractedFatherName", validationResult.getExtractedFatherName());
                        model.addAttribute("extractedAddress", validationResult.getExtractedAddress());
                        model.addAttribute("extractedNationality", validationResult.getExtractedNationality());
                        model.addAttribute("extractedExpiryDate", validationResult.getExtractedExpiryDate());
                        model.addAttribute("extractedSemester", validationResult.getExtractedSemester());
                        model.addAttribute("extractedSgpa", validationResult.getExtractedSgpa());
                        model.addAttribute("extractedCgpa", validationResult.getExtractedCgpa());
                        model.addAttribute("extractedResultStatus", validationResult.getExtractedResultStatus());
                        model.addAttribute("extractedGrade", validationResult.getExtractedGrade());
                        model.addAttribute("extractedDate", validationResult.getExtractedDate());
                        model.addAttribute("metadataSummary", validationResult.getMetadataSummary());
                        model.addAttribute("riskReasons", validationResult.getRiskReasons());
                        model.addAttribute("detectedAspectRatio", validationResult.getDetectedAspectRatio());
                        model.addAttribute("expectedAspectRatio", validationResult.getExpectedAspectRatio());
                        model.addAttribute("regexStatus", validationResult.getRegexStatus());
                    }
                }
            } else {
                // If not in database, attempt Stateless Verification for any supported category
                if (!"result".equalsIgnoreCase(category)) {
                    CertificateService.ValidationResult validationResult = service.verifyStateless(file, category);
                    model.addAttribute("confidenceScore", validationResult.getConfidenceScore());
                    
                    if (validationResult.isHighRisk() || validationResult.isFraud()) {
                        model.addAttribute("message", "FRAUD ALERT: Invalid or Manipulated " + category.toUpperCase() + " Document!");
                        model.addAttribute("status", "fraud");
                        model.addAttribute("metadataSummary", validationResult.getMetadataSummary());
                        model.addAttribute("riskReasons", validationResult.getRiskReasons());
                    } else {
                        // Dynamic professional messages based on category
                        String successMessage = "Verification Successful: Valid " + category.toUpperCase() + " Document confirmed.";
                        if ("aadhaar".equalsIgnoreCase(category)) {
                            successMessage = "Identity Authentication Successful: Aadhaar details verified with secure vault.";
                        } else if ("pan".equalsIgnoreCase(category)) {
                            successMessage = "Tax Identity Confirmed: Permanent Account Number details authenticated.";
                        } else if ("result".equalsIgnoreCase(category)) {
                            successMessage = "Academic Verification Complete: LNCT University records matched successfully.";
                        } else if ("dl".equalsIgnoreCase(category)) {
                            successMessage = "Licence Authenticated: Driving credentials confirmed via RTO database markers.";
                        } else if ("voter".equalsIgnoreCase(category)) {
                            successMessage = "Elector Verified: EPIC/Voter ID details successfully authenticated.";
                        }

                        model.addAttribute("message", successMessage);
                        model.addAttribute("status", "valid");
                        model.addAttribute("category", category.toLowerCase()); // For UI theme logic
                        model.addAttribute("metadataSummary", validationResult.getMetadataSummary());
                        model.addAttribute("riskReasons", validationResult.getRiskReasons());
                        model.addAttribute("extractedId", validationResult.getExtractedEnrollmentNo());
                        
                        // Fix for Download 404: Auto-save a temporary record for the stateless verified document
                        String verifiedId = validationResult.getExtractedEnrollmentNo();
                        Certificate tempCert = new Certificate();
                        tempCert.setEnrollmentNo(verifiedId);
                        tempCert.setCertificateId(verifiedId);
                        tempCert.setName("Verified User (" + category.toUpperCase() + ")");
                        tempCert.setDocumentType(category.toUpperCase());
                        tempCert.setDate(java.time.LocalDate.now().toString());
                        tempCert.setResultStatus("VERIFIED");
                        service.saveCertificate(tempCert);
                        
                        model.addAttribute("certId", verifiedId); 
                    }
                    return "result";
                }

                service.logVerification(requestedEnrollmentNo, "NOT_FOUND", 0);
                String notFoundMessage = "Invalid Enrollment No: No record found. Please add the result first or upload a PDF that contains a saved enrollment number.";
                model.addAttribute("message", notFoundMessage);
                model.addAttribute("status", "invalid");
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("message", e.getMessage());
            model.addAttribute("status", "error");
        } catch (Throwable t) {
            model.addAttribute("message", "Critical Error during verification: " + t.getMessage());
            model.addAttribute("status", "error");
            t.printStackTrace(); // Optional but helpful for server logs
        }
        return "result";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false, defaultValue = "") String certificateId,
                       @RequestParam(required = false, defaultValue = "Result") String documentType,
                       @RequestParam String name,
                       @RequestParam String enrollmentNo,
                       @RequestParam(required = false, defaultValue = "") String documentNumber,
                       @RequestParam(required = false, defaultValue = "") String dateOfBirth,
                       @RequestParam(required = false, defaultValue = "") String fatherName,
                       @RequestParam(required = false, defaultValue = "") String address,
                       @RequestParam(required = false, defaultValue = "") String nationality,
                       @RequestParam(required = false, defaultValue = "") String expiryDate,
                       @RequestParam(required = false, defaultValue = "") String semester,
                       @RequestParam(required = false, defaultValue = "") String sgpa,
                       @RequestParam(required = false, defaultValue = "") String cgpa,
                       @RequestParam(required = false, defaultValue = "") String resultStatus,
                       @RequestParam(required = false, defaultValue = "") String date,
                       @RequestParam(required = false, defaultValue = "") String grade,
                       Model model) {

        Certificate cert = new Certificate();
        cert.setCertificateId(certificateId);
        cert.setDocumentType(documentType);
        cert.setName(name);
        cert.setEnrollmentNo(enrollmentNo);
        cert.setDocumentNumber(documentNumber);
        cert.setDateOfBirth(dateOfBirth);
        cert.setFatherName(fatherName);
        cert.setAddress(address);
        cert.setNationality(nationality);
        cert.setExpiryDate(expiryDate);
        cert.setSemester(semester);
        cert.setSgpa(sgpa);
        cert.setCgpa(cgpa);
        cert.setResultStatus(resultStatus);
        cert.setDate(date);
        cert.setGrade(grade);

        service.saveCertificate(cert);

        try {
            // Generate QR Code containing the verification URL
            String verificationUrl = "http://localhost:8080/verify/scan/" + enrollmentNo;
            String qrCodeBase64 = service.generateQRCode(verificationUrl);
            
            model.addAttribute("cert", cert);
            model.addAttribute("qrCode", qrCodeBase64);
            return "view-certificate"; // Show the "generated" certificate with QR
        } catch (Exception e) {
            return "redirect:/add";
        }
    }

    // Mobile-friendly instant verification page via QR Scan
    @GetMapping("/verify/scan/{enrollmentNo}")
    public String scanVerify(@PathVariable String enrollmentNo, Model model) {
        Certificate cert = service.verifyCertificate(enrollmentNo);
        if (cert != null) {
            model.addAttribute("cert", cert);
            model.addAttribute("status", "valid");
            model.addAttribute("message", "Instant Verification Successful: This is a genuine certificate issued to " + cert.getName());
        } else {
            model.addAttribute("status", "invalid");
            model.addAttribute("message", "Fraud Alert: This QR code points to a non-existent record!");
        }
        return "scan-result";
    }
}