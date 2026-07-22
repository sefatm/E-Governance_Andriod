package com.mgt.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.mgt.dao.TradeLicenseDAO;
import com.mgt.dao.TradeRenewalDAO;
import com.mgt.model.TradeLicenseApply;
import com.mgt.model.TradeRenewal;

import java.util.List;

@Service
public class TradeRenewalService {

    @Autowired private TradeRenewalDAO     tradeRenewalDAO;
    @Autowired private TradeLicenseDAO     tradeLicenseDAO;
    @Autowired private TradeLicenseService tradeLicenseService;

    /**
     * ✅ FIX: email method গুলো এই same class এ @Async দিয়ে রাখা যাবে না।
     * TradeRenewalEmailService আলাদা bean এ রাখা হয়েছে।
     */
    @Autowired private TradeRenewalEmailService renewalEmailService;

    // ─── Create ───────────────────────────────────────────────────────────────
    public TradeRenewal create(TradeRenewal renewal) {
        renewal.setStatus("Pending");

        // Email sanitize
        if (renewal.getEmail() != null) {
            renewal.setEmail(renewal.getEmail().replaceAll("[;,\\s]+$", "").trim());
            if (renewal.getEmail().isBlank()) renewal.setEmail(null);
        }

        // Late fine check
        if (renewal.getOriginalLicense() != null) {
            TradeLicenseApply license = tradeLicenseDAO.getById(
                renewal.getOriginalLicense().getId()
            );
            if (license != null) {
                double fine = tradeLicenseService.calculateAndSaveLateFine(license);
                if (fine > 0) {
                    renewal.setLateFineAmount(fine);
                    renewal.setLateFineStatus("Pending");
                }
            }
        }

        TradeRenewal saved = tradeRenewalDAO.save(renewal);

        // ✅ FIX: আলাদা bean এ @Async call
        renewalEmailService.sendApplyReceived(saved);

        return saved;
    }

    // ─── Read ─────────────────────────────────────────────────────────────────
    public List<TradeRenewal> getAll()   { return tradeRenewalDAO.getall(); }
    public TradeRenewal getById(int id)  { return tradeRenewalDAO.getById(id); }

    // ─── Update Status ────────────────────────────────────────────────────────
    public void updateStatus(int id, String status) {
        tradeRenewalDAO.updateStatus(id, status);

        TradeRenewal renewal = tradeRenewalDAO.getById(id);
        if (renewal == null) return;

        if ("Approved".equalsIgnoreCase(status)) {
            if (renewal.getOriginalLicense() != null) {
                TradeLicenseApply license = tradeLicenseDAO.getById(
                    renewal.getOriginalLicense().getId()
                );
                if (license != null) {
                    LocalDate baseDate = license.getExpiryDate() != null
                        ? license.getExpiryDate() : LocalDate.now();
                    if (baseDate.isBefore(LocalDate.now())) baseDate = LocalDate.now();
                    LocalDate newExpiry = baseDate.plusYears(renewal.getRenewalPeriod());

                    tradeLicenseDAO.setExpiryDate(license.getId(), newExpiry);
                    license.setReminder30Sent(false);
                    license.setReminder60Sent(false);
                    license.setLateFineStatus("Paid");
                    tradeLicenseDAO.update(license);

                    // ✅ FIX: আলাদা bean এ call
                    renewalEmailService.sendApproved(renewal, newExpiry);
                }
            }
        } else if ("Rejected".equalsIgnoreCase(status)) {
            renewalEmailService.sendRejected(renewal);
        }
    }

    // ─── Verify ───────────────────────────────────────────────────────────────
    public TradeRenewal verifyByLicenseNumber(String licenseNumber) {
        TradeRenewal renewal = tradeRenewalDAO.findByLicenseNumber(licenseNumber);
        if (renewal == null)
            throw new RuntimeException("Renewal পাওয়া যায়নি: " + licenseNumber);
        return renewal;
    }
}
