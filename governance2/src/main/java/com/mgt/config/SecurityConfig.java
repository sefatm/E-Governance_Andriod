package com.mgt.config;

import com.mgt.security.JwtAuthFilter;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * ════════════════════════════════════════════════════════════════════
 *  ROLE MAPPING (DB role string → Spring Security ROLE_ prefix)
 *
 *  DB role string                   Spring authority
 *  ────────────────────────────────────────────────────────────────
 *  "Super Admin"                 →  ROLE_Super_Admin
 *  "Admin / Municipal Officer"   →  ROLE_Admin___Municipal_Officer
 *  "Department Officer"          →  ROLE_Department_Officer
 *  "Project Officer"             →  ROLE_Project_Officer
 *  "Health / Sanitation Officer" →  ROLE_Health___Sanitation_Officer
 *  "Auditor / Accountant"        →  ROLE_Auditor___Accountant
 *  "ElectionOfficer"             →  ROLE_ElectionOfficer
 *  "Citizen"                     →  ROLE_Citizen
 *
 *  JwtAuthFilter.normalizeRole() করে এই mapping।
 *
 *  NOTE: hasAnyAuthority() ব্যবহার করা হয়েছে (hasAnyRole() নয়)।
 *        কারণ authority string-এ ROLE_ prefix explicitly আছে।
 *        hasAnyRole() internally ROLE_ যোগ করে — double prefix হয়ে যায়।
 * ════════════════════════════════════════════════════════════════════
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // @PreAuthorize controller-এ ব্যবহারের জন্য
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    // ── Shorthand role constants ─────────────────────────────────────────
    // normalizeRole() output: non-alphanumeric→"_", consecutive "_"→single "_"
    // "Super Admin"                 → Super_Admin
    // "Admin / Municipal Officer"   → Admin_Municipal_Officer
    // "Health / Sanitation Officer" → Health_Sanitation_Officer
    // "Auditor / Accountant"        → Auditor_Accountant
    private static final String SUPER        = "ROLE_Super_Admin";
    private static final String ADMIN        = "ROLE_Admin_Municipal_Officer";
    private static final String DEPT         = "ROLE_Department_Officer";
    private static final String PROJECT      = "ROLE_Project_Officer";
    private static final String HEALTH       = "ROLE_Health_Sanitation_Officer";
    private static final String ACCOUNTANT   = "ROLE_Auditor_Accountant";
    private static final String ELECTION     = "ROLE_ElectionOfficer";
    private static final String CITIZEN      = "ROLE_Citizen";

    // ── Role groups ──────────────────────────────────────────────────────
    /** Super Admin + Admin */
    private static final String[] ADMIN_UP   = { SUPER, ADMIN };
    /** Any staff role */
    private static final String[] ALL_STAFF  = { SUPER, ADMIN, DEPT, PROJECT, HEALTH, ACCOUNTANT, ELECTION };
    /** Finance access */
    private static final String[] FINANCE    = { SUPER, ADMIN, ACCOUNTANT };
    /** Infrastructure/project management */
    private static final String[] INFRA      = { SUPER, ADMIN, DEPT, PROJECT };
    /** Health & sanitation management */
    private static final String[] HEALTH_MGMT= { SUPER, ADMIN, HEALTH };
    /** Social card admin */
    private static final String[] SOCIAL     = { SUPER, ADMIN, DEPT };
    /** Election management */
    private static final String[] ELECTION_MGMT = { SUPER, ADMIN, ELECTION };
    /** Everyone including citizens */
    private static final String[] EVERYONE   = { SUPER, ADMIN, DEPT, PROJECT, HEALTH, ACCOUNTANT, ELECTION, CITIZEN };

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

                // ── 1. Preflight ────────────────────────────────────────
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // ── 2. Public — no token needed ─────────────────────────
                .requestMatchers(
                    "/api/auth/login",
                    "/api/auth/register",
                    "/api/auth/refresh",
                    "/api/auth/forgot-password/**",
                    "/api/auth/reset-password/**",
                    "/api/notice/active",
                    "/uploads/**",
                    "/api/voter/verify",
                    "/api/farmer/g2p/callback"
                ).permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/auth/profile/**").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/citizen/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/family-card/apply").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/family-card/check/**").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/tradeLicense/certificate/**").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/trade-renewal/certificate/**").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/family/generate-pdf/**").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/epi/generate-pdf/**").permitAll()
                // ── Citizen self-service: register child, check by card, view schedule (public, like family-card) ─
                .requestMatchers(HttpMethod.POST, "/api/epi/register").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/epi/check/*", "/api/epi/schedule/*").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/holding-new-registration/generate-pdf/**").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/ownership-transfer/generate-pdf/**").permitAll()

                // ── 3. USER/ROLES management — Admin only ────────────────
                .requestMatchers("/api/users/**").hasAnyAuthority(SUPER, ADMIN)

                // ── 4. System Settings — Admin only ──────────────────────
                .requestMatchers("/api/settings/**").hasAnyAuthority(SUPER, ADMIN)

                // ── 5. Audit Logs — Super Admin only ─────────────────────
                .requestMatchers("/api/auditlog/**").hasAuthority(SUPER)
                .requestMatchers("/api/audit/**").hasAnyAuthority(SUPER, ADMIN, ELECTION)

                // ── 6. Notice management — Admin only (public read above) ─
                .requestMatchers(HttpMethod.POST,   "/api/notice/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.PUT,    "/api/notice/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.DELETE, "/api/notice/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.GET,    "/api/notice/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)

                // ── 7. Tax Assessment — Finance roles ────────────────────
                .requestMatchers(HttpMethod.GET, "/api/tax-assessment/getall").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers("/api/tax-assessment/**").hasAnyAuthority(SUPER,ADMIN,ACCOUNTANT)

                // ── 8. Tax Payment — all staff + citizen ─────────────────
                .requestMatchers(HttpMethod.POST, "/api/tax-payment/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/tax-payment/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/tax-due/**").hasAnyAuthority(SUPER,ADMIN,ACCOUNTANT)
                .requestMatchers("/api/tax-collection-report/**").hasAnyAuthority(SUPER,ADMIN,ACCOUNTANT)

                // ── 9. Trade License — mixed ──────────────────────────────
                .requestMatchers(HttpMethod.POST, "/api/tradeLicense/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/tradeLicense/getall").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/tradeLicense/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT,  "/api/tradeLicense/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.DELETE,"/api/tradeLicense/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.POST, "/api/trade-renewal/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/trade-renewal/getall").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.PUT,  "/api/trade-renewal/**").hasAnyAuthority(SUPER,ADMIN)

                // ── 10. Infrastructure — mixed ────────────────────────────
                .requestMatchers(HttpMethod.POST, "/api/road/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/road/getall").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers(HttpMethod.PUT,  "/api/road/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers(HttpMethod.POST, "/api/drainage/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/drainage/getall").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers(HttpMethod.PUT,  "/api/drainage/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers(HttpMethod.POST, "/api/street-light/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/street-light/getall").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers(HttpMethod.PUT,  "/api/street-light/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers(HttpMethod.POST, "/api/construction/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/construction/getall").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers(HttpMethod.PUT,  "/api/construction/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)

                // ── 11. Health — mixed ────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/health-notice/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.POST,"/api/health-notice/**").hasAnyAuthority(SUPER,ADMIN,HEALTH)
                .requestMatchers(HttpMethod.GET, "/api/health-center/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.POST,"/api/health-center/**").hasAnyAuthority(SUPER,ADMIN,HEALTH)
                .requestMatchers("/api/sanitation/**").hasAnyAuthority(SUPER,ADMIN,HEALTH)
                .requestMatchers(HttpMethod.POST,"/api/epi/**").hasAnyAuthority(SUPER,ADMIN,HEALTH)
                .requestMatchers(HttpMethod.GET, "/api/epi/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT, "/api/epi/**").hasAnyAuthority(SUPER,ADMIN,HEALTH)

                // ── 12. Complaint ─────────────────────────────────────────
                // singular: /api/complaint/** (form submissions)
                .requestMatchers(HttpMethod.POST, "/api/complaint/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/complaint/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT,  "/api/complaint/**").hasAnyAuthority(SUPER,ADMIN)
                // plural: /api/complaints/** (dashboard uses this)
                .requestMatchers(HttpMethod.POST, "/api/complaints/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/complaints/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT,  "/api/complaints/**").hasAnyAuthority(SUPER,ADMIN)

                // ── 13. Ward — Admin only ─────────────────────────────────
                .requestMatchers("/api/ward/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers("/api/zone-center/**").hasAnyAuthority(SUPER,ADMIN)

                // ── 14. Project ───────────────────────────────────────────
                .requestMatchers(HttpMethod.GET,  "/api/project-list/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.POST, "/api/project-list/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers(HttpMethod.PUT,  "/api/project-list/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers("/api/project-budget/**").hasAnyAuthority(SUPER,ADMIN,ACCOUNTANT)

                // ── 15. Water ─────────────────────────────────────────────
                .requestMatchers(HttpMethod.POST, "/api/water-connection/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/water-connection/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT,  "/api/water-connection/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers("/api/water-bill/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)

                // ── 16. Waste Management ──────────────────────────────────
                .requestMatchers(HttpMethod.GET,  "/api/garbage-schedule/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.POST, "/api/garbage-schedule/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.PUT,  "/api/garbage-schedule/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.POST, "/api/pickup-request/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/pickup-request/**").hasAnyAuthority(SUPER,ADMIN)

                // ── 17. Payment ───────────────────────────────────────────
                .requestMatchers(HttpMethod.POST, "/api/payment/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/payment/getall").hasAnyAuthority(SUPER,ADMIN,ACCOUNTANT)
                .requestMatchers(HttpMethod.GET,  "/api/payment/user/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT,  "/api/payment/**").hasAnyAuthority(SUPER,ADMIN,ACCOUNTANT)

                // ── 18. Communication ─────────────────────────────────────
                .requestMatchers(HttpMethod.POST, "/api/notification/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.GET,  "/api/notification/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.POST, "/api/feedback/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET,  "/api/feedback/**").hasAnyAuthority(SUPER,ADMIN)

                // ── 19. Social Cards ──────────────────────────────────────
                .requestMatchers(HttpMethod.GET,  "/api/family-card/getall").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.GET,  "/api/family-card/status/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT,  "/api/family-card/status/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.DELETE,"/api/family-card/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.GET,  "/api/family-card/download/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)

                .requestMatchers(HttpMethod.GET,  "/api/farmer-card/getall").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.PUT,  "/api/farmer-card/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.DELETE,"/api/farmer-card/**").hasAnyAuthority(SUPER,ADMIN,DEPT)

                .requestMatchers(HttpMethod.GET,  "/api/lpg-card/getall").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.PUT,  "/api/lpg-card/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.DELETE,"/api/lpg-card/**").hasAnyAuthority(SUPER,ADMIN,DEPT)

                // /api/vgd/card/** — controller path
                .requestMatchers(HttpMethod.GET,  "/api/vgd/card/getall").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.PUT,  "/api/vgd/card/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.DELETE,"/api/vgd/card/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                // /api/vgd-card/** — dashboard service uses this path
                .requestMatchers(HttpMethod.GET,  "/api/vgd-card/getall").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.PUT,  "/api/vgd-card/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.DELETE,"/api/vgd-card/**").hasAnyAuthority(SUPER,ADMIN,DEPT)

                // TCB / Farmer / LPG / VGD distribution — Social admin only
                .requestMatchers("/api/tcb/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.POST,"/api/farmer/distribute").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.GET, "/api/farmer/subsidy-history/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.GET, "/api/farmer/cycle-summary/**").hasAnyAuthority(SUPER,ADMIN,DEPT)
                .requestMatchers(HttpMethod.GET, "/api/farmer/g2p/batches").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.POST,"/api/farmer/g2p/batch").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.PUT, "/api/farmer/g2p/batch/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/farmer/g2p/batch/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers("/api/vgd/**").hasAnyAuthority(SUPER,ADMIN,DEPT)

                // ── 20. E-Tender ──────────────────────────────────────────
                // ── Public tender browsing (list, detail, open, bid count/lowest) ──
                .requestMatchers(HttpMethod.GET, "/api/etender/notice/open", "/api/etender/notice/getall", "/api/etender/notice/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/etender/bid/count/*", "/api/etender/bid/lowest/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/etender/notice/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.POST,"/api/etender/notice/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.PUT, "/api/etender/notice/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.DELETE,"/api/etender/notice/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers(HttpMethod.POST,"/api/etender/bid/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET, "/api/etender/bid/getall").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET, "/api/etender/bid/mine").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT, "/api/etender/bid/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers("/api/etender/award/**").hasAnyAuthority(SUPER,ADMIN)
                .requestMatchers("/api/vendor-blacklist/**").hasAnyAuthority(SUPER,ADMIN)

                // ── 21. E-Voting ──────────────────────────────────────────
                .requestMatchers(HttpMethod.POST,"/api/election/**").hasAnyAuthority(SUPER,ADMIN,ELECTION)
                .requestMatchers(HttpMethod.PUT, "/api/election/**").hasAnyAuthority(SUPER,ADMIN,ELECTION)
                .requestMatchers(HttpMethod.DELETE,"/api/election/**").hasAnyAuthority(SUPER,ADMIN,ELECTION)
                .requestMatchers(HttpMethod.GET, "/api/election/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.POST,"/api/voter/create").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET, "/api/voter/getall").hasAnyAuthority(SUPER,ADMIN,ELECTION)
                .requestMatchers(HttpMethod.PUT, "/api/voter/approve/**").hasAnyAuthority(SUPER,ADMIN,ELECTION)
                .requestMatchers(HttpMethod.PUT, "/api/voter/reject/**").hasAnyAuthority(SUPER,ADMIN,ELECTION)
                .requestMatchers(HttpMethod.DELETE,"/api/voter/delete/**").hasAnyAuthority(SUPER,ADMIN,ELECTION)
                .requestMatchers(HttpMethod.POST,"/api/nominee/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.GET, "/api/nominee/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT, "/api/nominee/approve/**").hasAnyAuthority(SUPER,ADMIN,ELECTION)
                .requestMatchers(HttpMethod.PUT, "/api/nominee/reject/**").hasAnyAuthority(SUPER,ADMIN,ELECTION)
                .requestMatchers("/api/vote/cast").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers("/api/vote/result/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers("/api/vote/analytics/**").hasAnyAuthority(SUPER,ADMIN,ELECTION)

                // ── 22. Report & Analytics ────────────────────────────────
                // সব GET report endpoint — authenticated সব role দেখতে পারবে
                .requestMatchers(HttpMethod.GET, "/api/report/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers("/api/gis/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)

                // ── Map API ───────────────────────────────────────────────
                .requestMatchers(HttpMethod.GET,  "/api/map/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT,HEALTH,ACCOUNTANT,ELECTION,CITIZEN)
                .requestMatchers(HttpMethod.PUT,  "/api/map/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)
                .requestMatchers(HttpMethod.POST, "/api/map/**").hasAnyAuthority(SUPER,ADMIN,DEPT,PROJECT)

                // ── 23. Catch-all — authenticated ─────────────────────────
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With", "Accept"));
        config.setExposedHeaders(List.of("Authorization", "X-Access-Token", "X-Refresh-Token"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
