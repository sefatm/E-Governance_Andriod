package com.mgt.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.mgt.model.CitizenCertificate;
import com.mgt.service.CitizenCertificatePdfService;
import com.mgt.service.CitizenService;

@RestController
@RequestMapping("/api/citizen")
@CrossOrigin(origins = "http://localhost:4200")
public class CitizenController {

    @Autowired
    CitizenService citizenService;

    @Autowired
    CitizenCertificatePdfService pdfService;

    //private static final String UPLOAD_DIR = "uploads/";
    private static final String UPLOAD_DIR = "src/main/resources/uploads/";

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Object> create(
            @RequestParam("name")             String name,
            @RequestParam("fatherName")       String fatherName,
            @RequestParam("motherName")       String motherName,
            @RequestParam("nid")              String nid,
            @RequestParam("dateOfBirth")      String dateOfBirth,
            @RequestParam("gender")           String gender,
            @RequestParam(value="bloodGroup",     required=false) String bloodGroup,
            @RequestParam(value="religion",       required=false) String religion,
            @RequestParam(value="maritalStatus",  required=false) String maritalStatus,
            @RequestParam(value="occupation",     required=false) String occupation,
            @RequestParam("contact")          String contact,
            @RequestParam(value="email",          required=false) String email,
            @RequestParam("address")          String address,
            @RequestParam(value="permanentAddress", required=false) String permanentAddress,
            @RequestParam("division")         String division,
            @RequestParam("district")         String district,
            @RequestParam("certificateType")  String certificateType,
            @RequestParam("purpose")          String purpose,
            @RequestParam("declaration")      String declaration,
            @RequestParam(value="photo",    required=false) MultipartFile photo,
            @RequestParam(value="nidFile",  required=false) MultipartFile nidFile
    ) {
        Path uploadPath = Paths.get(UPLOAD_DIR).toAbsolutePath();
        try { java.nio.file.Files.createDirectories(uploadPath); } catch (Exception ignored) {}

        String photoUrl   = null;
        String nidFileUrl = null;

        try {
            if (photo != null && !photo.isEmpty()) {
                String ext      = getExtension(photo.getOriginalFilename());
                String filename = "photo_" + UUID.randomUUID() + "." + ext;
                Files.copy(photo.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
                photoUrl = "uploads/" + filename;
            }

            if (nidFile != null && !nidFile.isEmpty()) {
                String ext      = getExtension(nidFile.getOriginalFilename());
                String filename = "nid_" + UUID.randomUUID() + "." + ext;
                Files.copy(nidFile.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
                nidFileUrl = "uploads/" + filename;
            }

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "File upload failed: " + e.getMessage()));
        }

        CitizenCertificate c = new CitizenCertificate();
        c.setName(name);
        c.setFatherName(fatherName);
        c.setMotherName(motherName);
        c.setNid(nid);
        c.setDateOfBirth(dateOfBirth);
        c.setGender(gender);
        c.setBloodGroup(bloodGroup);
        c.setReligion(religion);
        c.setMaritalStatus(maritalStatus);
        c.setOccupation(occupation);
        c.setContact(contact);
        c.setEmail(email);
        c.setAddress(address);
        c.setPermanentAddress(permanentAddress);
        c.setDivision(division);
        c.setDistrict(district);
        c.setCertificateType(certificateType);
        c.setPurpose(purpose);
        c.setDeclaration("true".equalsIgnoreCase(declaration));
        c.setPhotoUrl(photoUrl);
        c.setNidFileUrl(nidFileUrl);
        c.setStatus("Pending");
        c.setCreatedAt(LocalDateTime.now());

        String trackingNo = "CC-" + LocalDateTime.now().getYear()
                + "-" + String.format("%05d", (int)(Math.random() * 90000) + 10000);
        c.setCertificateNo(trackingNo);

        citizenService.create(c);

        return ResponseEntity.ok(Map.of(
            "message",    "Application submitted successfully",
            "trackingNo", trackingNo
        ));
    }

    @GetMapping("/getall")
    public List<CitizenCertificate> getAll() {
        return citizenService.getall();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable int id) {
        CitizenCertificate c = citizenService.getById(id);
        if (c == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(c);
    }

    @PutMapping("/status/{id}")
    public ResponseEntity<Object> updateStatus(@PathVariable int id, @RequestBody Map<String, String> body) {
        citizenService.updateStatus(id, body.get("status"));
        return ResponseEntity.ok(Map.of("message", "Status updated"));
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> download(@PathVariable int id) {
        CitizenCertificate c = citizenService.getById(id);
        if (c == null) return ResponseEntity.notFound().build();
        if (!"Approved".equalsIgnoreCase(c.getStatus()))
            return ResponseEntity.badRequest().build();

        byte[] pdf = pdfService.generateCitizenCertificate(c);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"CitizenCertificate_" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/generate-pdf/{id}")
    public ResponseEntity<byte[]> generatePdf(@PathVariable int id) {
        return download(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable int id) {
        citizenService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Deleted"));
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "bin";
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
    
}
