package com.mgt.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.mgt.dao.VotingCenterDAO;
import com.mgt.dao.VotingZoneDAO;
import com.mgt.model.VoterRegistration;
import com.mgt.model.VotingCenter;
import com.mgt.model.VotingZone;
import com.mgt.service.VoterRegistrationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/voter")
// FIX: wildcard "*" এর বদলে নির্দিষ্ট origin — CORS attack প্রতিরোধ
// Production-এ এখানে actual domain দিন
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class VoterRegistrationController {

    @Autowired private VoterRegistrationService voterService;
    @Autowired private VotingZoneDAO             zoneDAO;
    @Autowired private VotingCenterDAO           centerDAO;

    // ── Register (authenticated citizen) ─────────────────────────────────────
    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Object> create(@RequestBody Map<String, Object> body) {
        try {
            VoterRegistration voter = new VoterRegistration();
            voter.setName(            str(body, "name"));
            voter.setDob(             str(body, "dob"));
            voter.setGender(          str(body, "gender"));
            voter.setFatherName(      str(body, "fatherName"));
            voter.setMotherName(      str(body, "motherName"));
            voter.setNid(             str(body, "nid"));
            voter.setMobile(          str(body, "mobile"));
            voter.setEmail(           str(body, "email"));
            voter.setDistrict(        str(body, "district"));
            voter.setUpazila(         str(body, "upazila"));
            voter.setArea(            str(body, "area"));
            voter.setAddress(         str(body, "address"));
            voter.setElectionType(    str(body, "electionType"));
            voter.setRegistrationDate(str(body, "registrationDate"));

            Integer zoneId = intVal(body, "zoneId");
            if (zoneId != null) {
                VotingZone zone = zoneDAO.findById(zoneId)
                        .orElseThrow(() -> new RuntimeException("Zone not found: " + zoneId));
                voter.setZone(zone);
            }

            Integer centerId = intVal(body, "centerId");
            if (centerId != null) {
                VotingCenter center = centerDAO.findById(centerId)
                        .orElseThrow(() -> new RuntimeException("Center not found: " + centerId));
                voter.setCenter(center);
            }

            return ResponseEntity.ok(voterService.save(voter));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── Get All (Admin only) ──────────────────────────────────────────────────
    @GetMapping("/getall")
    @PreAuthorize("hasAnyAuthority('ROLE_Super_Admin','ROLE_Admin_Municipal_Officer','ROLE_ElectionOfficer')")
    public ResponseEntity<List<VoterRegistration>> getAll() {
        return ResponseEntity.ok(voterService.getAll());
    }

    // ── Approve (Admin only) ──────────────────────────────────────────────────
    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_Super_Admin','ROLE_Admin_Municipal_Officer','ROLE_ElectionOfficer')")
    public ResponseEntity<Object> approve(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(voterService.approve(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── Reject (Admin only) ───────────────────────────────────────────────────
    @PutMapping("/reject/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_Super_Admin','ROLE_Admin_Municipal_Officer','ROLE_ElectionOfficer')")
    public ResponseEntity<Object> reject(@PathVariable Integer id,
                                         @RequestBody Map<String, String> body) {
        try {
            String reason = body.get("reason");
            if (reason == null || reason.isBlank())
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Rejection-এর কারণ দেওয়া আবশ্যক।"));
            return ResponseEntity.ok(voterService.reject(id, reason));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── Delete (Admin only) ───────────────────────────────────────────────────
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_Super_Admin','ROLE_Admin_Municipal_Officer')")
    public ResponseEntity<Object> delete(@PathVariable Integer id) {
        try {
            voterService.delete(id);
            return ResponseEntity.ok("Deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── Verify (PUBLIC — voter login করে না) ─────────────────────────────────
    @PostMapping("/verify")
    public ResponseEntity<Object> verify(@RequestBody Map<String, String> body) {
        try {
            VoterRegistration voter = voterService.verify(body.get("nid"), body.get("dob"));
            return ResponseEntity.ok(Map.of(
                    "voterId", voter.getId(),
                    "name",    voter.getName(),
                    "email",   voter.getEmail() != null ? voter.getEmail() : "",
                    "message", "Verification Successful"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── Has Voted ─────────────────────────────────────────────────────────────
    @GetMapping("/has-voted/{voterId}/{electionId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Boolean> hasVoted(@PathVariable Integer voterId,
                                             @PathVariable Integer electionId) {
        return ResponseEntity.ok(voterService.hasVoted(voterId, electionId));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private String str(Map<String, Object> body, String key) {
        Object v = body.get(key);
        return v != null ? v.toString() : null;
    }
    private Integer intVal(Map<String, Object> body, String key) {
        Object v = body.get(key);
        if (v == null) return null;
        if (v instanceof Integer) return (Integer) v;
        try { return Integer.parseInt(v.toString()); }
        catch (NumberFormatException e) { return null; }
    }
}
