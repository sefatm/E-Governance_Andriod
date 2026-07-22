package com.mgt.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.mgt.dao.TradeLicenseDAO;
import com.mgt.model.BusinessCategory;
import com.mgt.model.TradeLicenseApply;

@Service
public class TradeLicenseService {

    @Autowired private TradeLicenseDAO tradelicenseDAO;

    /**
     * ⚠️ KEY FIX: EmailService সরাসরি inject করা বাদ দেওয়া হয়েছে।
     * EmailService @Async method গুলো same bean থেকে private method হিসেবে
     * call করলে Spring proxy bypass হয় — @Async কাজ করে না।
     *
     * Solution: TradeLicenseEmailService আলাদা @Service এ রাখা হয়েছে।
     * এতে Spring proxy সঠিকভাবে @Async handle করতে পারে।
     */
    @Autowired private TradeLicenseEmailService tradeLicenseEmailService;

    private static final DateTimeFormatter DATE_FMT            = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final double            FINE_RATE_PER_MONTH = 0.05;
    private static final double            MAX_FINE_RATE       = 0.50;

    // ─── Create ──────────────────────────────────────────────────────────────
    public TradeLicenseApply create(TradeLicenseApply trade) {

        if (!BusinessCategory.isValid(trade.getBusinessType())) {
            throw new RuntimeException(
                "'" + trade.getBusinessType() + "' একটি অনুমোদিত Business Category নয়।");
        }

        if (tradelicenseDAO.existsByNidAndActiveStatus(trade.getNid())) {
            throw new RuntimeException(
                "এই NID দিয়ে ইতোমধ্যে একটি Pending বা Approved Trade License আবেদন রয়েছে।");
        }

        // Email sanitize
        if (trade.getEmail() != null) {
            trade.setEmail(trade.getEmail().replaceAll("[;,\\s]+$", "").trim());
            if (trade.getEmail().isBlank()) trade.setEmail(null);
        }

        trade.setLicenseNumber(generateLicenseNumber());
        trade.setStatus("Pending");
        TradeLicenseApply saved = tradelicenseDAO.save(trade);

        // ✅ FIX: আলাদা @Service এ call — @Async সঠিকভাবে কাজ করবে
        tradeLicenseEmailService.sendApplyReceived(saved);

        return saved;
    }

    // ─── Read ─────────────────────────────────────────────────────────────────
    public List<TradeLicenseApply> getAll()  { return tradelicenseDAO.getall(); }
    public TradeLicenseApply getById(int id) { return tradelicenseDAO.getById(id); }

    // ─── Update Status ────────────────────────────────────────────────────────
    public void updateStatus(int id, String status) {
        tradelicenseDAO.updateStatus(id, status);

        TradeLicenseApply trade = tradelicenseDAO.getById(id);
        if (trade == null) return;

        if ("Approved".equalsIgnoreCase(status)) {
            int years = trade.getLicensePeriod() != null ? trade.getLicensePeriod() : 1;
            LocalDate expiry = LocalDate.now().plusYears(years);
            tradelicenseDAO.setExpiryDate(id, expiry);
            trade.setExpiryDate(expiry);
            // ✅ FIX: আলাদা bean এ call
            tradeLicenseEmailService.sendApproved(trade, expiry);

        } else if ("Rejected".equalsIgnoreCase(status)) {
            tradeLicenseEmailService.sendRejected(trade);
        }
    }

    // ─── Verify ───────────────────────────────────────────────────────────────
    public TradeLicenseApply verify(String licenseNumber, String dateOfBirth) {
        TradeLicenseApply trade = tradelicenseDAO.findByLicenseNumber(licenseNumber);
        if (trade == null) throw new RuntimeException("License পাওয়া যায়নি: " + licenseNumber);
        if (!dateOfBirth.equals(trade.getDateOfBirth())) throw new RuntimeException("জন্ম তারিখ মিলছে না।");
        return trade;
    }

    // ─── Late Fine ────────────────────────────────────────────────────────────
    public double calculateAndSaveLateFine(TradeLicenseApply trade) {
        if (trade.getExpiryDate() == null) return 0.0;
        LocalDate today = LocalDate.now();
        if (!today.isAfter(trade.getExpiryDate())) return 0.0;
        long monthsLate = java.time.temporal.ChronoUnit.MONTHS.between(trade.getExpiryDate(), today);
        if (monthsLate <= 0) return 0.0;
        double baseTax  = trade.getTax() != null ? trade.getTax() : 0.0;
        double fineRate = Math.min(monthsLate * FINE_RATE_PER_MONTH, MAX_FINE_RATE);
        double fine     = Math.round(baseTax * fineRate);
        if (fine > 0) tradelicenseDAO.updateLateFine(trade.getId(), fine, "Pending");
        return fine;
    }

    // ─── Schedulers ───────────────────────────────────────────────────────────
    @Scheduled(cron = "0 0 9 * * *")
    public void send60DayRenewalReminder() {
        for (TradeLicenseApply t : tradelicenseDAO.getExpiringIn60DaysNotReminded()) {
            tradeLicenseEmailService.sendRenewalReminder(t, 60);
            tradelicenseDAO.markReminder60Sent(t.getId());
        }
    }

    @Scheduled(cron = "0 5 9 * * *")
    public void send30DayRenewalReminder() {
        for (TradeLicenseApply t : tradelicenseDAO.getExpiringIn30DaysNotReminded()) {
            tradeLicenseEmailService.sendRenewalReminder(t, 30);
            tradelicenseDAO.markReminder30Sent(t.getId());
        }
    }

    private String generateLicenseNumber() {
        int year   = LocalDate.now().getYear();
        int random = (int)(Math.random() * 90000) + 10000;
        return "TL-" + year + "-" + random;
    }
}
