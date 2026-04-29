package com.project.certificate.controller;

import com.project.certificate.model.Certificate;
import com.project.certificate.service.CertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CertificateController {

    @Autowired
    private CertificateService service;

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verify(
            @RequestParam(required = false) String enrollmentNo,
            @RequestParam(required = false, defaultValue = "result") String category,
            @RequestParam("file") MultipartFile file) {

        Map<String, Object> response = new HashMap<>();

        try {
            String requestedEnrollmentNo = enrollmentNo == null ? "" : enrollmentNo.trim();
            Certificate cert = null;

            if (file.isEmpty()) {
                response.put("status", "error");
                response.put("message", "Please upload a document to verify.");
                return ResponseEntity.ok(response);
            }

            if (!requestedEnrollmentNo.isEmpty()) {
                cert = service.verifyCertificate(requestedEnrollmentNo);
            }

            if (cert == null) {
                String extractedId = service.extractIdentifier(file, category);
                if (extractedId != null) {
                    cert = service.verifyCertificate(extractedId);
                    if (cert != null) {
                        requestedEnrollmentNo = extractedId;
                        response.put("detectedEnrollmentNo", extractedId);
                    }
                }
            }

            if (cert == null) {
                if ("pan".equalsIgnoreCase(category)) {
                    CertificateService.ValidationResult validationResult = service.verifyStateless(file, category);
                    response.put("status", validationResult.isFraud() ? "error" : "success");
                    response.put("message", validationResult.isFraud() ? "FRAUD ALERT: Invalid or Manipulated PAN Card Document!" : "Stateless Verification Successful: Valid PAN Card Document.");
                    response.put("confidenceScore", validationResult.getConfidenceScore());
                    response.put("riskReasons", validationResult.getRiskReasons());
                    response.put("metadataSummary", validationResult.getMetadataSummary());
                    if (!validationResult.isFraud()) {
                        response.put("detectedEnrollmentNo", validationResult.getExtractedEnrollmentNo());
                    }
                    return ResponseEntity.ok(response);
                }

                String message = "Enrollment number not found in database. Please add the result first or upload a PDF that contains a saved enrollment number.";
                response.put("status", "error");
                response.put("message", message);
                return ResponseEntity.ok(response);
            }

            // Security Check: Database Integrity Hashing
            if (!service.isDatabaseIntegrityIntact(cert)) {
                service.logVerification(requestedEnrollmentNo, "TAMPERED");
                response.put("status", "error");
                response.put("message", "Database Tampering Alert: Certificate record has been illegally modified!");
                return ResponseEntity.ok(response);
            }

            CertificateService.ValidationResult validationResult = service.detectFraud(file, cert);

            if (validationResult.isHighRisk()) {
                service.logVerification(requestedEnrollmentNo, "TAMPERED");
                response.put("status", "error");
                response.put("message", "High Risk: Tampered Document");
                response.put("metadataSummary", validationResult.getMetadataSummary());
                response.put("riskReasons", validationResult.getRiskReasons());
                response.put("detectedAspectRatio", validationResult.getDetectedAspectRatio());
                response.put("expectedAspectRatio", validationResult.getExpectedAspectRatio());
                response.put("regexStatus", validationResult.getRegexStatus());
            } else if (validationResult.isTampered()) {
                service.logVerification(requestedEnrollmentNo, "TAMPERED");
                response.put("status", "error");
                response.put("message", "Tampered document alert: the uploaded file does not match the secured certificate data.");
                response.put("metadataSummary", validationResult.getMetadataSummary());
                response.put("riskReasons", validationResult.getRiskReasons());
                response.put("detectedAspectRatio", validationResult.getDetectedAspectRatio());
                response.put("expectedAspectRatio", validationResult.getExpectedAspectRatio());
                response.put("regexStatus", validationResult.getRegexStatus());
            } else if (!validationResult.isFraud()) {
                service.logVerification(requestedEnrollmentNo, "SUCCESS");
                response.put("status", "success");
                response.put("message", "Right document. Content matches the database record for " + cert.getName() + ".");
            } else {
                service.logVerification(requestedEnrollmentNo, "FRAUD");
                response.put("status", "error");
                response.put("message", "Wrong document detected. Uploaded content does not match the certificate record.");
                response.put("mismatchedFields", validationResult.getMismatchedFields());
                response.put("metadataSummary", validationResult.getMetadataSummary());
                response.put("riskReasons", validationResult.getRiskReasons());
                response.put("detectedAspectRatio", validationResult.getDetectedAspectRatio());
                response.put("expectedAspectRatio", validationResult.getExpectedAspectRatio());
                response.put("regexStatus", validationResult.getRegexStatus());
            }

        } catch (IllegalArgumentException e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
        } catch (Throwable t) {
            response.put("status", "error");
            response.put("message", "Critical Error processing file: " + t.getMessage());
            t.printStackTrace();
        }

        return ResponseEntity.ok(response);
    }
}
