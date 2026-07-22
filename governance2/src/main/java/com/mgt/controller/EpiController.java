package com.mgt.controller;

import com.mgt.dao.EpiVaccinationDAO;
import com.mgt.model.EpiChild;
import com.mgt.model.EpiVaccination;
import com.mgt.service.EpiCardPdfService;
import com.mgt.service.EpiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/epi")
@CrossOrigin(origins = "*")
public class EpiController {

    @Autowired EpiService         service;
    @Autowired EpiCardPdfService  pdfService;
    @Autowired EpiVaccinationDAO  vaccDAO;

    // ── Register child (status = Pending) ───────────────────
    @PostMapping("/register")
    public ResponseEntity<Object> register(@RequestBody EpiChild child) {
        try {
            return ResponseEntity.ok(service.register(child));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── Approve child (admin) → status = Approved + email ───
    @PutMapping("/approve/{id}")
    public ResponseEntity<Object> approve(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(service.approveChild(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── All children ─────────────────────────────────────────
    @GetMapping("/children")
    public List<EpiChild> getAllChildren() {
        return service.getAllChildren();
    }

    // ── Pending children ─────────────────────────────────────
    @GetMapping("/children/pending")
    public List<EpiChild> getPending() {
        return service.getPendingChildren();
    }

    // ── Search ───────────────────────────────────────────────
    @GetMapping("/children/search")
    public List<EpiChild> search(@RequestParam String q) {
        return service.search(q);
    }

    // ── Get child by ID ──────────────────────────────────────
    @GetMapping("/children/{id}")
    public ResponseEntity<Object> getChild(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(service.getChildById(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── Check by card no (public) ────────────────────────────
    @GetMapping("/check/{cardNo}")
    public ResponseEntity<Object> checkByCard(@PathVariable String cardNo) {
        return service.getByCardNo(cardNo)
                .map(c -> ResponseEntity.ok((Object) c))
                .orElse(ResponseEntity.notFound().build());
    }

    // ── Vaccination schedule ─────────────────────────────────
    @GetMapping("/schedule/{childId}")
    public List<Map<String, Object>> getSchedule(@PathVariable Integer childId) {
        return service.getVaccinationSchedule(childId);
    }

    // ── Generate EPI card PDF ────────────────────────────────
    @GetMapping("/generate-pdf/{childId}")
    public ResponseEntity<byte[]> generatePdf(@PathVariable Integer childId) {
        try {
            EpiChild child = service.getChildById(childId);
            List<EpiVaccination> vaccinations =
                vaccDAO.findByChild_IdOrderByScheduledDateAsc(childId);

            byte[] pdf = pdfService.generate(child, vaccinations);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"EPI-Card-" + child.getCardNo() + ".pdf\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ── Mark vaccine as given ────────────────────────────────
    @PutMapping("/vaccinate/{vaccId}")
    public ResponseEntity<Object> markGiven(@PathVariable Integer vaccId,
                                             @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(service.markGiven(vaccId, body));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── Mark as missed ───────────────────────────────────────
    @PutMapping("/missed/{vaccId}")
    public ResponseEntity<Object> markMissed(@PathVariable Integer vaccId) {
        try {
            return ResponseEntity.ok(service.markMissed(vaccId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── Dashboard stats ──────────────────────────────────────
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        return service.getDashboardStats();
    }

    // ── Upcoming (next 7 days) ───────────────────────────────
    @GetMapping("/upcoming")
    public List<Map<String, Object>> getUpcoming() {
        return service.getUpcomingVaccinations();
    }

    // ── Missed / overdue ─────────────────────────────────────
    @GetMapping("/missed")
    public List<Map<String, Object>> getMissed() {
        return service.getMissedVaccinations();
    }

    // ── Delete child ─────────────────────────────────────────
    @DeleteMapping("/children/{id}")
    public ResponseEntity<Object> delete(@PathVariable Integer id) {
        try {
            service.deleteChild(id);
            return ResponseEntity.ok(Map.of("message", "Deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
