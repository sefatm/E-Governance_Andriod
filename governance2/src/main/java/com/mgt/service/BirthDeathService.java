package com.mgt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mgt.dao.BirthDeathDAO;
import com.mgt.model.BirthDeathCertificate;

@Service
public class BirthDeathService {

    @Autowired
    BirthDeathDAO birthDeathDAO;

    @Autowired
    ApplicationEmailNotifier emailNotifier;

    public void create(BirthDeathCertificate birthDeath) {
        BirthDeathCertificate saved = birthDeathDAO.save(birthDeath);

        String certNo = generateCertificateNo(saved.getType(), saved.getId());
        saved.setCertificateNo(certNo);
        birthDeathDAO.save(saved);

        // আবেদন জমার notification
        String contact = saved.getEmail() != null ? saved.getEmail() : saved.getContact();
        String serviceName = "Birth".equalsIgnoreCase(saved.getType()) ? "জন্ম নিবন্ধন সনদ" : "মৃত্যু নিবন্ধন সনদ";
        emailNotifier.sendApplicationReceived(
                contact,
                saved.getApplicantName() != null ? saved.getApplicantName() : "আবেদনকারী",
                serviceName,
                certNo
        );
    }

    private String generateCertificateNo(String type, int id) {
        String year   = String.valueOf(java.time.Year.now().getValue());
        String prefix = type.equalsIgnoreCase("Birth") ? "BIRTH" : "DEATH";
        return prefix + "-" + year + "-" + String.format("%05d", id);
    }

    public List<BirthDeathCertificate> getall() {
        return birthDeathDAO.getall();
    }

    public void updateStatus(int id, String status) {
        birthDeathDAO.updateStatus(id, status);

        // Approve / Reject notification
        BirthDeathCertificate cert = birthDeathDAO.findById(id);
        if (cert != null) {
            String contact = cert.getEmail() != null ? cert.getEmail() : cert.getContact();
            String serviceName = "Birth".equalsIgnoreCase(cert.getType()) ? "জন্ম নিবন্ধন সনদ" : "মৃত্যু নিবন্ধন সনদ";
            emailNotifier.sendStatusUpdate(
                    contact,
                    cert.getApplicantName() != null ? cert.getApplicantName() : "আবেদনকারী",
                    serviceName,
                    cert.getCertificateNo(),
                    status,
                    null
            );
        }
    }

    public BirthDeathCertificate getById(int id) {
        return birthDeathDAO.findById(id);
    }
}
