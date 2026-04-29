package com.project.certificate.controller;

import com.project.certificate.service.CertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CertificateService service;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Map<String, Long> stats = service.getAnalytics();
        
        model.addAttribute("totalIssued", stats.getOrDefault("totalIssued", 0L));
        model.addAttribute("successCount", stats.getOrDefault("SUCCESS", 0L));
        model.addAttribute("fraudCount", stats.getOrDefault("FRAUD", 0L));
        model.addAttribute("tamperedCount", stats.getOrDefault("TAMPERED", 0L));
        model.addAttribute("notFoundCount", stats.getOrDefault("NOT_FOUND", 0L));
        model.addAttribute("recentLogs", service.getRecentLogs());
        model.addAttribute("allCertificates", service.getAllCertificates());
        
        return "dashboard";
    }

    @GetMapping("/delete/{certificateId}")
    public String delete(@PathVariable String certificateId) {
        service.deleteCertificate(certificateId);
        return "redirect:/admin/dashboard";
    }
}