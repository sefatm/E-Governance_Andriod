package com.mgt.controller;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import com.mgt.model.HoldingNewRegistration;
import com.mgt.service.HoldingNewRegistrationPdfService;
import com.mgt.service.HoldingNewService;

@RestController
@RequestMapping(value = "/api/holding-new-registration")
@CrossOrigin(origins = "http://localhost:4200")
public class HoldingNewController {

    @Autowired 
    HoldingNewService hnService;
    
    @Autowired 
    HoldingNewRegistrationPdfService pdfService;

    @PostMapping("/create")
    public ResponseEntity<Object> create(@RequestBody HoldingNewRegistration holding) {
        try {
            hnService.create(holding);
            return ResponseEntity.ok(Map.of("message", "Application submitted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/getall")
    public ResponseEntity<List<HoldingNewRegistration>> getall() {
        return ResponseEntity.ok(hnService.getall());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable int id) {
        HoldingNewRegistration h = hnService.getById(id);
        if (h == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(h);
    }

    @PutMapping("/status/{id}")
    public ResponseEntity<Object> updateStatus(@PathVariable int id, @RequestBody Map<String, String> body) {
        hnService.updateStatus(id, body.get("status"));
        return ResponseEntity.ok(Map.of("message", "Status updated"));
    }

    @PutMapping("/location/{id}")
    public ResponseEntity<Object> updateLocation(@PathVariable int id, @RequestBody Map<String, Double> body) {
        Double lat = body.get("latitude");
        Double lng = body.get("longitude");
        if (lat == null || lng == null)
            return ResponseEntity.badRequest().body(Map.of("message", "latitude and longitude required"));
        hnService.updateLocation(id, lat, lng);
        return ResponseEntity.ok(Map.of("message", "Location saved successfully"));
    }
    
    @PostMapping(value = "/upload/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Object> uploadDocuments(@PathVariable int id,
            @RequestParam(value = "nidFile",   required = false) MultipartFile nidFile,
            @RequestParam(value = "deedFile",  required = false) MultipartFile deedFile,
            @RequestParam(value = "photo",     required = false) MultipartFile photo) {
        try {
            HoldingNewRegistration h = hnService.getById(id);
            if (h == null) return ResponseEntity.notFound().build();

            Path uploadPath = Paths.get("src/main/resources/uploads").toAbsolutePath();
            Files.createDirectories(uploadPath);

            if (nidFile != null && !nidFile.isEmpty()) {
                String fn = "hold_nid_" + UUID.randomUUID() + getExt(nidFile);
                Files.copy(nidFile.getInputStream(), uploadPath.resolve(fn), StandardCopyOption.REPLACE_EXISTING);
                h.setNidFileUrl("uploads/" + fn);
            }
            if (deedFile != null && !deedFile.isEmpty()) {
                String fn = "hold_deed_" + UUID.randomUUID() + getExt(deedFile);
                Files.copy(deedFile.getInputStream(), uploadPath.resolve(fn), StandardCopyOption.REPLACE_EXISTING);
                h.setDeedFileUrl("uploads/" + fn);
            }
            if (photo != null && !photo.isEmpty()) {
                String fn = "hold_photo_" + UUID.randomUUID() + getExt(photo);
                Files.copy(photo.getInputStream(), uploadPath.resolve(fn), StandardCopyOption.REPLACE_EXISTING);
                h.setPhotoUrl("uploads/" + fn);
            }

            hnService.update(h);
            return ResponseEntity.ok(Map.of("message", "Documents uploaded successfully"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Upload failed: " + e.getMessage()));
        }
    }

    private String getExt(MultipartFile f) {
        String name = f.getOriginalFilename();
        return (name != null && name.contains(".")) ? name.substring(name.lastIndexOf('.')) : ".jpg";
    }

    @GetMapping("/generate-pdf/{id}")
    public ResponseEntity<byte[]> generatePdf(@PathVariable int id) {
        HoldingNewRegistration holding = hnService.getById(id);
        if (holding == null) return ResponseEntity.notFound().build();
        byte[] pdf = pdfService.generateCertificate(holding);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"holding-certificate-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
