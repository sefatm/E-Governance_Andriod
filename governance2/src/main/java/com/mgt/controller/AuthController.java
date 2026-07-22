package com.mgt.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.mgt.model.AppUser;
import com.mgt.security.JwtUtil;           // ← NEW
import com.mgt.service.PasswordResetService;
import com.mgt.service.UserService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired UserService userService;
    @Autowired PasswordResetService passwordResetService;
    @Autowired JwtUtil jwtUtil;             // ← NEW

    private static final String UPLOAD_DIR = "src/main/resources/uploads/";

    // ── REGISTER ────────────────────────────────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<Object> register(@RequestBody AppUser user) {
        if (user.getName() == null || user.getName().isBlank())
            return bad("Name required");
        if (user.getEmail() == null || user.getEmail().isBlank())
            return bad("Email required");
        if (user.getPassword() == null || user.getPassword().length() < 6)
            return bad("Password must be at least 6 characters");

        String error = userService.register(user);
        if (error != null) return bad(error);
        return ok("Registration successful");
    }

    // ── LOGIN ────────────────────────────────────────────────────────────────
    // FIX: "token_" + id এর পরিবর্তে real JWT token return করছে
    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody Map<String, String> body) {
        String email    = body.get("email");
        String password = body.get("password");

        if (email == null || password == null)
            return bad("Email & password required");

        AppUser user = userService.findByEmail(email);
        if (user == null)                                return unauthorized("Invalid credentials");
        if ("Pending".equalsIgnoreCase(user.getStatus()))   return forbidden("Account pending");
        if ("Inactive".equalsIgnoreCase(user.getStatus()))  return forbidden("Account inactive");

        AppUser loginUser = userService.login(email, password);
        if (loginUser == null) return unauthorized("Invalid credentials");

        // ── Access Token (2 hours) + Refresh Token (7 days) ──────────────
        String accessToken  = jwtUtil.generateAccessToken(
            loginUser.getId(), loginUser.getEmail(), loginUser.getRole());
        String refreshToken = jwtUtil.generateRefreshToken(
            loginUser.getId(), loginUser.getEmail());

        return ResponseEntity.ok(Map.of(
            "id",           loginUser.getId(),
            "name",         loginUser.getName(),
            "email",        loginUser.getEmail(),
            "role",         loginUser.getRole(),
            "status",       loginUser.getStatus(),
            "photoUrl",     loginUser.getPhotoUrl() == null ? "" : loginUser.getPhotoUrl(),
            "token",        accessToken,
            "refreshToken", refreshToken,
            "expiresIn",    jwtUtil.getAccessExpiryMs() / 1000   // seconds
        ));
    }

    // ── REFRESH TOKEN ────────────────────────────────────────────────────────
    @PostMapping("/refresh")
    public ResponseEntity<Object> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank())
            return bad("Refresh token required.");

        if (!jwtUtil.isRefreshTokenValid(refreshToken))
            return ResponseEntity.status(401).body(Map.of(
                "code", "REFRESH_EXPIRED",
                "message", "Refresh token expired. Please login again."));

        int userId = jwtUtil.getUserIdFromRefresh(refreshToken);
        AppUser user = userService.getById(userId);
        if (user == null)                                   return unauthorized("User not found.");
        if ("Inactive".equalsIgnoreCase(user.getStatus())) return forbidden("Account inactive.");
        if ("Pending".equalsIgnoreCase(user.getStatus()))  return forbidden("Account pending.");

        String newAccessToken  = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());

        return ResponseEntity.ok(Map.of(
            "token",        newAccessToken,
            "refreshToken", newRefreshToken,
            "expiresIn",    jwtUtil.getAccessExpiryMs() / 1000
        ));
    }

    // ── FORGOT PASSWORD: Send OTP ────────────────────────────────────────────
    @PostMapping("/forgot-password/send-otp")
    public ResponseEntity<Object> sendOtp(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.isBlank()) return bad("Email required");
        passwordResetService.sendOtp(email);
        return ok("OTP sent to email");
    }

 // ── FORGOT PASSWORD: Verify OTP
    @PostMapping("/forgot-password/verify-otp")
    public ResponseEntity<Object> verifyOtp(@RequestBody Map<String, String> body) {

        String email = body.get("email");
        String otp = body.get("otp");

        if (email == null || otp == null) {
            return bad("Email and OTP required");
        }

        String error = passwordResetService.verifyOtp(email, otp);

        if (error != null) {
            return bad(error);
        }

        return ok("OTP verified");
    }

    // ── RESET PASSWORD ───────────────────────────────────────────────────────
    @PostMapping("/reset-password")
    public ResponseEntity<Object> resetPassword(@RequestBody Map<String, String> body) {
        String token    = body.get("token");
        String password = body.get("password");
        if (token == null || password == null) return bad("Token and password required");
        if (password.length() < 6) return bad("Password must be at least 6 characters");
        passwordResetService.resetPassword(token, password);
        return ok("Password reset successful");
    }

    // ── FORGOT PASSWORD: Reset using OTP (mobile app flow) ───────────────────
    // email + otp (verified in previous step) + newPassword
    @PostMapping("/forgot-password/reset")
    public ResponseEntity<Object> resetWithOtp(@RequestBody Map<String, String> body) {
        String email       = body.get("email");
        String otp         = body.get("otp");
        String newPassword = body.get("newPassword");

        if (email == null || otp == null || newPassword == null)
            return bad("Email, OTP and newPassword required");
        if (newPassword.length() < 6)
            return bad("Password must be at least 6 characters");

        String error = passwordResetService.resetWithOtp(email, otp, newPassword);
        if (error != null) return bad(error);
        return ok("Password reset successful");
    }

    // ── UPLOAD PHOTO ─────────────────────────────────────────────────────────
    @PostMapping(value = "/upload-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Object> uploadPhoto(@RequestParam("file") MultipartFile file,
                                              @RequestParam("userId") int userId) {
        Set<String> allowed = Set.of("image/jpeg", "image/png", "image/jpg", "image/webp");
        if (!allowed.contains(file.getContentType()))
            return bad("Only JPG/PNG/WEBP images allowed");

        try {
            Files.createDirectories(Paths.get(UPLOAD_DIR));
            String filename  = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path   targetPath = Paths.get(UPLOAD_DIR + filename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            String photoUrl = "uploads/" + filename;
            userService.updatePhoto(userId, photoUrl);
            return ResponseEntity.ok(Map.of("photoUrl", photoUrl));
        } catch (IOException e) {
            return bad("File upload failed: " + e.getMessage());
        }
    }
    
    @GetMapping("/profile/{id}")
    public ResponseEntity<?> getProfile(@PathVariable int id) {

        AppUser user = userService.getById(id);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(user);
    }

    // ── UPDATE PROFILE (name + email) ─────────────────────────────────────────
    @PutMapping("/update-profile")
    public ResponseEntity<Object> updateProfile(@RequestBody Map<String, Object> body) {
        Object idObj = body.get("id");
        if (idObj == null) return bad("User id required");
        int id = Integer.parseInt(idObj.toString());

        String name  = body.get("name")  != null ? body.get("name").toString().trim()  : null;
        String email = body.get("email") != null ? body.get("email").toString().trim() : null;

        if (name == null || name.isBlank())   return bad("Name required");
        if (email == null || email.isBlank()) return bad("Email required");

        AppUser existing = userService.getById(id);
        if (existing == null) return ResponseEntity.notFound().build();

        // If email changed, make sure the new one isn't already taken by someone else
        if (!email.equalsIgnoreCase(existing.getEmail())) {
            AppUser other = userService.findByEmail(email);
            if (other != null && other.getId() != id) {
                return bad("Email already in use");
            }
        }

        userService.updateProfile(id, name, email);
        AppUser updated = userService.getById(id);
        return ResponseEntity.ok(updated);
    }

    // ── CHANGE PASSWORD (logged-in user, verifies current password) ───────────
    @PostMapping("/change-password")
    public ResponseEntity<Object> changePassword(@RequestBody Map<String, Object> body) {
        Object idObj = body.get("id");
        if (idObj == null) return bad("User id required");
        int id = Integer.parseInt(idObj.toString());

        String currentPassword = body.get("currentPassword") != null ? body.get("currentPassword").toString() : null;
        String newPassword     = body.get("newPassword")     != null ? body.get("newPassword").toString()     : null;

        if (currentPassword == null || currentPassword.isBlank()) return bad("Current password required");
        if (newPassword == null || newPassword.length() < 6) return bad("New password must be at least 6 characters");

        AppUser user = userService.getById(id);
        if (user == null) return ResponseEntity.notFound().build();

        if (!userService.verifyPassword(currentPassword, user.getPassword())) {
            return unauthorized("Current password is incorrect");
        }

        userService.changePassword(id, newPassword);
        return ok("Password changed successfully");
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────
    private ResponseEntity<Object> ok(String msg) {
        return ResponseEntity.ok(Map.of("message", msg));
    }
    private ResponseEntity<Object> bad(String msg) {
        return ResponseEntity.badRequest().body(Map.of("message", msg));
    }
    private ResponseEntity<Object> unauthorized(String msg) {
        return ResponseEntity.status(401).body(Map.of("message", msg));
    }
    private ResponseEntity<Object> forbidden(String msg) {
        return ResponseEntity.status(403).body(Map.of("message", msg));
    }
}
