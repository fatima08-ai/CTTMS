import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.Consumer;

public class BackendEngine {

    public static final String VERSION = "3.0.0";

    public enum AttackType {
        DDOS("DDoS — Distributed Denial of Service",
            "Floods target with massive traffic volume from distributed botnet nodes to exhaust bandwidth and crash services.",
            9),
        MITM("MITM — Man-in-the-Middle",
            "Intercepts network traffic between two parties by poisoning ARP tables and forging TLS certificates.",
            7),
        SQL_INJECTION("SQLi — SQL Injection",
            "Injects malicious SQL payloads into unsanitized input fields to extract, modify, or destroy database records.",
            8),
        RANSOMWARE("Ransomware Execution",
            "Encrypts the victim's filesystem using AES-256 and demands cryptocurrency payment for the decryption key.",
            10),
        PHISHING("Phishing Vector",
            "Sends convincing spoofed emails with fraudulent links to harvest credentials from unsuspecting users.",
            6),
        BRUTE_FORCE("Brute Force Credential Stuffing",
            "Automates dictionary-based password attempts against authentication endpoints at high velocity.",
            7);

        public final String displayName;
        public final String description;
        public final int defaultSeverity;

        AttackType(String displayName, String description, int defaultSeverity) {
            this.displayName = displayName;
            this.description = description;
            this.defaultSeverity = defaultSeverity;
        }
    }

    public enum UserRole { ADMIN, ANALYST, TRAINEE }

    public static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) { return input; }
    }

    public static String timestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
    }

    public static abstract class User {
        protected String userId;
        protected String username;
        protected String passwordHash;
        protected UserRole role;
        protected boolean loggedIn;
        protected String email;
        protected long lastLogin;
        protected int loginCount;

        public User(String userId, String username, String passwordHash, UserRole role, String email) {
            this.userId = userId;
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
            this.loggedIn = false;
            this.email = email;
            this.loginCount = 0;
        }

        public boolean login(String user, String pass) {
            if (this.username.equals(user) && this.passwordHash.equals(sha256(pass))) {
                this.loggedIn = true;
                this.lastLogin = System.currentTimeMillis();
                this.loginCount++;
                return true;
            }
            return false;
        }

        public void logout() { this.loggedIn = false; }
        public String getUserId()    { return userId; }
        public String getUsername()  { return username; }
        public UserRole getRole()    { return role; }
        public boolean isLoggedIn()  { return loggedIn; }
        public String getEmail()     { return email; }
        public long getLastLogin()   { return lastLogin; }
        public int getLoginCount()   { return loginCount; }
        public abstract String getRoleDescription();
        public abstract String[] getPermissions();
    }

    public static class Admin extends User {
        private final String adminToken;
        private boolean maintenanceMode;

        public Admin(String userId, String username, String passwordHash, String email) {
            super(userId, username, passwordHash, UserRole.ADMIN, email);
            this.adminToken = sha256(userId + username).substring(0, 16).toUpperCase();
        }

        public void configureFirewallRules(Firewall fw, String rule) { fw.addRule(rule); }
        public List<String> clearLogs(SecurityLog log) { return log.clearAndArchive(); }
        public String getAdminToken()          { return adminToken; }
        public boolean isMaintenanceMode()     { return maintenanceMode; }
        public void setMaintenanceMode(boolean m) { this.maintenanceMode = m; }

        @Override public String getRoleDescription() {
            return "Full system administrator. Manages users, firewall rules, IDS configuration, logs, and all platform settings.";
        }
        @Override public String[] getPermissions() {
            return new String[]{"SIMULATE_ATTACKS","VIEW_LOGS","CLEAR_LOGS","MANAGE_USERS","CONFIGURE_FIREWALL","MANAGE_IDS","VIEW_REPORTS","SYSTEM_ADMIN","EXPORT_DATA","DELETE_USERS"};
        }
    }

    public static class SecurityAnalyst extends User {
        private String classificationLevel;
        private int reportsGenerated;

        public SecurityAnalyst(String userId, String username, String passwordHash, String email, String level) {
            super(userId, username, passwordHash, UserRole.ANALYST, email);
            this.classificationLevel = level;
        }

        public List<String> analyzeThreats(SecurityLog log) { return log.readLogs(); }

        public String generateSecurityReport(SecurityLog log, List<AttackResult> history) {
            List<String> entries = log.readLogs();
            reportsGenerated++;
            StringBuilder r = new StringBuilder();
            r.append("╔══════════════════════════════════════════════════════════════╗\n");
            r.append("║           CTTMS SECURITY COMPLIANCE REPORT v" + VERSION + "          ║\n");
            r.append("╚══════════════════════════════════════════════════════════════╝\n\n");
            r.append("  Analyst     : ").append(username.toUpperCase()).append("\n");
            r.append("  Clearance   : ").append(classificationLevel).append("\n");
            r.append("  Generated   : ").append(timestamp()).append("\n");
            r.append("  Report #    : ").append(reportsGenerated).append("\n\n");
            r.append("── LOG SUMMARY ─────────────────────────────────────────────────\n");
            long critical = entries.stream().filter(e -> e.contains("[CRITICAL]")).count();
            long warnings = entries.stream().filter(e -> e.contains("[WARNING]")).count();
            long info     = entries.stream().filter(e -> e.contains("[INFO]")).count();
            r.append(String.format("  CRITICAL : %d\n  WARNING  : %d\n  INFO     : %d\n  TOTAL    : %d\n\n", critical, warnings, info, entries.size()));
            r.append("── SIMULATION HISTORY ──────────────────────────────────────────\n");
            if (history.isEmpty()) {
                r.append("  No simulations recorded in this session.\n\n");
            } else {
                long breaches = history.stream().filter(h -> h.breached).count();
                long blocked  = history.size() - breaches;
                r.append(String.format("  Total Simulations : %d\n  Breaches          : %d\n  Neutralized       : %d\n  Breach Rate       : %.1f%%\n\n",
                    history.size(), breaches, blocked, history.size() > 0 ? (breaches * 100.0 / history.size()) : 0));
                r.append("  Attack Breakdown:\n");
                Map<String, long[]> typeStats = new LinkedHashMap<>();
                for (AttackResult ar : history) {
                    typeStats.computeIfAbsent(ar.attackType, k -> new long[2]);
                    typeStats.get(ar.attackType)[0]++;
                    if (ar.breached) typeStats.get(ar.attackType)[1]++;
                }
                for (Map.Entry<String, long[]> e : typeStats.entrySet()) {
                    r.append(String.format("    %-40s %d runs, %d breaches\n", e.getKey(), e.getValue()[0], e.getValue()[1]));
                }
                r.append("\n");
            }
            r.append("── RECENT LOG EVENTS ───────────────────────────────────────────\n");
            int show = Math.min(entries.size(), 30);
            for (int i = entries.size() - show; i < entries.size(); i++) r.append("  ").append(entries.get(i)).append("\n");
            r.append("\n── RECOMMENDATIONS ─────────────────────────────────────────────\n");
            if (critical > 0) r.append("  [!] CRITICAL events detected. Immediate review required.\n");
            if (history.stream().anyMatch(h -> h.breached)) r.append("  [!] Breaches recorded. Patch identified weak points immediately.\n");
            r.append("  [*] Conduct phishing awareness training quarterly.\n");
            r.append("  [*] Enforce MFA on all privileged accounts.\n");
            r.append("  [*] Review firewall rules for signature coverage gaps.\n");
            r.append("\n╔══════════════════════════════════════════════════════════════╗\n");
            r.append("║                    END OF REPORT                             ║\n");
            r.append("╚══════════════════════════════════════════════════════════════╝\n");
            return r.toString();
        }

        public String getClassificationLevel() { return classificationLevel; }
        public int getReportsGenerated()        { return reportsGenerated; }

        @Override public String getRoleDescription() {
            return "Security analyst with threat monitoring, log inspection, simulation access, and compliance reporting.";
        }
        @Override public String[] getPermissions() {
            return new String[]{"SIMULATE_ATTACKS","VIEW_LOGS","VIEW_REPORTS","ANALYZE_THREATS","EXPORT_DATA"};
        }
    }

    public static class Trainee extends User {
        private int simulationsRun;
        private int quizScore;

        public Trainee(String userId, String username, String passwordHash, String email) {
            super(userId, username, passwordHash, UserRole.TRAINEE, email);
        }

        public void recordSimulation() { simulationsRun++; }
        public void setQuizScore(int s) { quizScore = s; }
        public int getSimulationsRun() { return simulationsRun; }
        public int getQuizScore()      { return quizScore; }

        @Override public String getRoleDescription() {
            return "Trainee with access to the attack simulation sandbox and educational learning modules.";
        }
        @Override public String[] getPermissions() {
            return new String[]{"SIMULATE_ATTACKS","VIEW_OWN_LOGS","LEARNING_MODULE"};
        }
    }

    public static class AttackResult {
        public final boolean breached;
        public final int finalHealth;
        public final int severityUsed;
        public final List<String> eventLog;
        public final List<String> strongPoints;
        public final List<String> weakPoints;
        public final String attackType;
        public final String summary;
        public final String timestamp;
        public final String initiator;

        public AttackResult(boolean breached, int finalHealth, int severityUsed, List<String> eventLog,
                            List<String> strongPoints, List<String> weakPoints,
                            String attackType, String summary, String initiator) {
            this.breached     = breached;
            this.finalHealth  = finalHealth;
            this.severityUsed = severityUsed;
            this.eventLog     = eventLog;
            this.strongPoints = strongPoints;
            this.weakPoints   = weakPoints;
            this.attackType   = attackType;
            this.summary      = summary;
            this.timestamp    = BackendEngine.timestamp();
            this.initiator    = initiator;
        }
    }

    public static abstract class Attack {
        protected String attackId;
        protected int severityLevel;
        protected long startTime;
        protected AttackType type;

        public Attack(String attackId, int severityLevel, AttackType type) {
            this.attackId      = attackId;
            this.severityLevel = severityLevel;
            this.startTime     = System.currentTimeMillis();
            this.type          = type;
        }

        public abstract AttackResult executeAttack(Firewall firewall, ThreatDetector detector, String initiator);

        public void logAttackDetails(SecurityLog log) {
            log.writeLog("INFO", "[" + type.displayName + "] ID=" + attackId + " Severity=" + severityLevel);
        }

        public String getAttackId()      { return attackId; }
        public int getSeverityLevel()    { return severityLevel; }
        public AttackType getType()      { return type; }
    }

    public static class DDoSAttack extends Attack {
        private final int packetVolume;
        private final String targetIp;

        public DDoSAttack(String id, int severity, int packetVolume, String targetIp) {
            super(id, severity, AttackType.DDOS);
            this.packetVolume = packetVolume;
            this.targetIp     = targetIp;
        }

        @Override
        public AttackResult executeAttack(Firewall firewall, ThreatDetector detector, String initiator) {
            List<String> events = new ArrayList<>();
            events.add("[INIT] DDoS botnet activated — " + packetVolume + " zombie nodes ready");
            events.add("[RECON] Target identified: " + targetIp + " (port 80/443)");
            events.add("[WAVE-1] UDP amplification flood — 12,500 pps via DNS reflectors");
            events.add("[WAVE-2] SYN flood launched — half-open connections saturating TCP queue");
            events.add("[WAVE-3] HTTP/2 layer-7 amplification via CDN mirror abuse");
            events.add("[WAVE-4] ICMP ping-of-death packets injected — fragmenting target stack");
            events.add("[FIREWALL] Rate limiter engaged — threshold 10,000 pps breached");
            events.add("[FIREWALL] BGP blackhole route announced for attacker ASN block");
            boolean blocked = firewall.filterTraffic("DDOS_FLOOD", severityLevel);
            if (!blocked) {
                events.add("[BREACH] Scrubbing center capacity exhausted — all traffic passed to host");
                events.add("[IMPACT] CPU utilization: 100% — service unresponsive");
                events.add("[IMPACT] Uptime monitor: 503 Service Unavailable — SLA VIOLATED");
                events.add("[C2] Attacker confirmed downtime — botnet standing down");
                detector.assessEvent("DDoS BREACH — Target: " + targetIp, severityLevel);
            } else {
                events.add("[MITIGATED] Anycast traffic scrubbing absorbed flood — clean traffic forwarded");
                events.add("[RECOVERY] Upstream ISP null-routed attack sources in 4 ASNs");
                events.add("[STATUS] Service availability maintained — 99.8% uptime preserved");
            }
            List<String> strong = Arrays.asList(
                "Anycast network routing reduces single-point exposure",
                "CDN-based traffic distribution operational",
                "Rate limiting rules active on edge routers",
                "BGP blackholing configured for extreme loads",
                "Upstream ISP DDoS scrubbing agreement active"
            );
            List<String> weak = Arrays.asList(
                "No dedicated volumetric DDoS mitigation appliance on-prem",
                "Bandwidth cap insufficient for 100Gbps+ floods",
                "UDP amplification vectors not filtered at ISP upstream",
                "No CAPTCHA or challenge-response on public endpoints",
                "Single ISP uplink — multi-homing not configured",
                "No automated failover to secondary data center"
            );
            int health = blocked ? 68 : 7;
            String summary = blocked
                ? "DDoS flood absorbed by upstream scrubbing. Rate limiting and BGP blackholing held. Recommend dedicated mitigation hardware and multi-homing for full resilience."
                : "CRITICAL BREACH: DDoS overwhelmed all defenses. Full service disruption achieved. Immediate ISP coordination and traffic diversion required.";
            return new AttackResult(!blocked, health, severityLevel, events, strong, weak, type.displayName, summary, initiator);
        }
    }

    public static class MITMAttack extends Attack {
        private final String targetNetwork;
        private final String victimIp;

        public MITMAttack(String id, int severity, String targetNetwork, String victimIp) {
            super(id, severity, AttackType.MITM);
            this.targetNetwork = targetNetwork;
            this.victimIp      = victimIp;
        }

        @Override
        public AttackResult executeAttack(Firewall firewall, ThreatDetector detector, String initiator) {
            List<String> events = new ArrayList<>();
            events.add("[RECON] Network scan completed — victim at " + victimIp + " on " + targetNetwork);
            events.add("[ARP-POISON] Gratuitous ARP broadcast: attacker MAC → gateway IP");
            events.add("[ARP-POISON] Victim " + victimIp + " ARP table poisoned — traffic rerouted");
            events.add("[INTERCEPT] Attacker now relaying all packets between victim and gateway");
            events.add("[TLS-STRIP] Downgrade attempted: HTTPS → HTTP on detected sessions");
            events.add("[CERT-FORGE] Rogue TLS certificate generated: CN=corp-internal-verify.net");
            events.add("[SESSION] Victim browser accepted forged cert — HSTS not enforced");
            events.add("[CAPTURE] Decrypting packet stream — extracting plaintext credentials");
            events.add("[IDS] Anomalous ARP reply frequency detected on switch port 0/14");
            boolean blocked = firewall.filterTraffic("MITM_ARP_SPOOF", severityLevel);
            if (!blocked) {
                events.add("[BREACH] Username + password captured in plaintext from HTTP session");
                events.add("[BREACH] Session token cloned — attacker authenticated as victim");
                events.add("[EXFIL] 14 credentials harvested — banking portal session active");
                detector.assessEvent("MITM BREACH — Network: " + targetNetwork, severityLevel);
            } else {
                events.add("[BLOCKED] Dynamic ARP inspection on switch dropped poisoned replies");
                events.add("[BLOCKED] HSTS enforcement rejected TLS downgrade — connection reset");
                events.add("[ALERT] SOC notified — rogue ARP source MAC quarantined at layer 2");
            }
            List<String> strong = Arrays.asList(
                "TLS 1.3 encryption on primary web services",
                "HSTS headers with 1-year max-age enforced",
                "Certificate pinning on mobile banking client",
                "Network segmentation limits blast radius"
            );
            List<String> weak = Arrays.asList(
                "No dynamic ARP inspection on internal managed switches",
                "Legacy HTTP endpoints still active on port 8080",
                "DNS over HTTPS not enforced for all clients",
                "No 802.1X port authentication on wired LAN",
                "Internal service mesh lacks mutual TLS",
                "No rogue AP / MITM detection on wireless"
            );
            int health = blocked ? 74 : 11;
            String summary = blocked
                ? "MITM intercept blocked by dynamic ARP inspection and HSTS enforcement. Legacy HTTP channels and internal switch ports remain high-risk."
                : "CRITICAL BREACH: Full session hijack achieved. All transit data compromised. Enforce DAI, mTLS, and rotate all exposed credentials immediately.";
            return new AttackResult(!blocked, health, severityLevel, events, strong, weak, type.displayName, summary, initiator);
        }
    }

    public static class SQLInjectionAttack extends Attack {
        private final String targetTable;
        private final String injectionPayload;

        public SQLInjectionAttack(String id, int severity, String table, String payload) {
            super(id, severity, AttackType.SQL_INJECTION);
            this.targetTable      = table;
            this.injectionPayload = payload;
        }

        @Override
        public AttackResult executeAttack(Firewall firewall, ThreatDetector detector, String initiator) {
            List<String> events = new ArrayList<>();
            events.add("[RECON] Web app fingerprinted — MySQL backend on Apache/2.4.51");
            events.add("[PROBE] Error-based injection: ' — response leaked DB version string");
            events.add("[PROBE] Tautology test: ' OR '1'='1 — login bypass evaluated");
            events.add("[INJECT] Payload: " + injectionPayload);
            events.add("[UNION] UNION SELECT attack extracting schema from information_schema");
            events.add("[BLIND] Time-delay blind injection: SLEEP(5) — confirmed async execution");
            events.add("[ENUM] Enumerating tables: users, orders, sessions, admin_credentials");
            events.add("[WAF] Web Application Firewall scanning SQL keyword patterns");
            boolean blocked = firewall.filterTraffic("SQLI_UNION_TAUTOLOGY", severityLevel);
            if (!blocked) {
                events.add("[BREACH] Parameterized query layer absent on /api/login endpoint");
                events.add("[DUMP] Table '" + targetTable + "' dumped — " + (500 + new Random().nextInt(9500)) + " records exfiltrated");
                events.add("[ESCALATION] Admin password hash cracked via rainbow table — full access");
                events.add("[PWNED] Database schema fully mapped — drop table commands possible");
                detector.assessEvent("SQLi BREACH — Table: " + targetTable, severityLevel);
            } else {
                events.add("[BLOCKED] Parameterized queries neutralized injection on primary endpoints");
                events.add("[WAF] OWASP CRS rule 942100 triggered — IP banned for 24 hours");
                events.add("[ALERT] SIEM correlation rule fired — DB admin notified");
            }
            List<String> strong = Arrays.asList(
                "Parameterized queries / prepared statements on main endpoints",
                "WAF with OWASP Core Rule Set v3.3 deployed",
                "DB user runs with minimal privilege grants (SELECT only on API schema)",
                "Error messages sanitized — no internal stack traces returned",
                "Input length validation on primary form fields"
            );
            List<String> weak = Arrays.asList(
                "Legacy admin panel uses string-concatenated raw queries",
                "No input validation on /api/search and /api/filter endpoints",
                "Stored procedures not enforced across all services",
                "Database backup volume accessible from application subnet",
                "No query rate anomaly detection on DB connection pool",
                "ORM used inconsistently — raw queries in 3 legacy modules"
            );
            int health = blocked ? 66 : 4;
            String summary = blocked
                ? "SQL injection neutralized by WAF and parameterized queries. Legacy admin panel using raw queries is the critical remaining exposure."
                : "CRITICAL BREACH: Database fully compromised. Patch all raw query endpoints, rotate DB credentials, and audit all data access logs immediately.";
            return new AttackResult(!blocked, health, severityLevel, events, strong, weak, type.displayName, summary, initiator);
        }
    }

    public static class RansomwareAttack extends Attack {
        private final String encryptionKeyId;
        private final int filesTargeted;

        public RansomwareAttack(String id, int severity, String keyId, int files) {
            super(id, severity, AttackType.RANSOMWARE);
            this.encryptionKeyId = keyId;
            this.filesTargeted   = files;
        }

        @Override
        public AttackResult executeAttack(Firewall firewall, ThreatDetector detector, String initiator) {
            List<String> events = new ArrayList<>();
            events.add("[DELIVERY] Ransomware dropper received via malicious macro in email attachment");
            events.add("[EXEC] Macro executed — dropper downloads payload from C2: 185.220.x.x");
            events.add("[PERSIST] Registry key added: HKCU\\Run\\WindowsUpdate = payload.exe");
            events.add("[RECON] Filesystem enumeration: targeting .docx .xlsx .pdf .db .bak .zip");
            events.add("[SHADOW] VSS deletion command executed: vssadmin delete shadows /all /quiet");
            events.add("[ENCRYPT] AES-256-CBC loop started — key ID: " + encryptionKeyId.substring(0, 8) + "...");
            events.add("[PROGRESS] " + (filesTargeted / 4) + " files encrypted and renamed .locked");
            events.add("[PROGRESS] " + (filesTargeted / 2) + " files encrypted — backup paths enumerated");
            events.add("[LATERAL] SMB shares mapped — spreading to network drives \\\\fileserver\\shared");
            events.add("[PROGRESS] " + (filesTargeted * 3 / 4) + " files encrypted — AV process list checked");
            events.add("[EDR] Behavioral heuristic: mass file rename/extension change detected");
            boolean blocked = firewall.filterTraffic("RANSOMWARE_EXECUTION", severityLevel);
            if (!blocked) {
                events.add("[BREACH] " + filesTargeted + " files encrypted — ransom note README_LOCKED.txt deployed");
                events.add("[C2-BEACON] Decryption key escrowed at attacker C2 — demand: 4.2 BTC (~$280,000)");
                events.add("[SPREAD] 6 additional network shares encrypted — domain controller targeted next");
                detector.assessEvent("RANSOMWARE BREACH — " + filesTargeted + " files encrypted", severityLevel);
            } else {
                events.add("[BLOCKED] EDR process kill: payload.exe terminated at " + (filesTargeted / 4) + " files");
                events.add("[RECOVERY] Volume shadow copies intact — initiating point-in-time restore");
                events.add("[QUARANTINE] Infected endpoint isolated from network — forensic imaging started");
                events.add("[ALERT] IR team paged — estimated recovery time: 2 hours from backup");
            }
            List<String> strong = Arrays.asList(
                "EDR with behavioral heuristics and automatic process kill",
                "Immutable air-gapped offline backups (RPO: 4 hours)",
                "Email attachment sandboxing and detonation before delivery",
                "SMB signing enforced — prevents unauthenticated lateral movement",
                "Application allowlisting blocks unknown executables"
            );
            List<String> weak = Arrays.asList(
                "Macro execution enabled by default in Microsoft Office suite",
                "No script-blocking policy (PowerShell, WScript unrestricted)",
                "Network shares with excessive write permissions for all users",
                "Backup restoration never tested — recovery time unknown",
                "User security awareness training outdated (>12 months)",
                "No egress filtering — C2 beacon reached external IP freely"
            );
            int health = blocked ? 52 : 2;
            String summary = blocked
                ? "Ransomware partially contained by EDR at early encryption stage. Backups intact. Restricted macro policy and egress filtering would prevent initial delivery."
                : "CATASTROPHIC BREACH: Full ransomware deployment with lateral spread. Immediately isolate all affected segments. Do not pay ransom — engage IR team and restore from backups.";
            return new AttackResult(!blocked, health, severityLevel, events, strong, weak, type.displayName, summary, initiator);
        }
    }

    public static class PhishingAttack extends Attack {
        private final String targetEmail;
        private final String spoofedDomain;

        public PhishingAttack(String id, int severity, String email, String domain) {
            super(id, severity, AttackType.PHISHING);
            this.targetEmail   = email;
            this.spoofedDomain = domain;
        }

        @Override
        public AttackResult executeAttack(Firewall firewall, ThreatDetector detector, String initiator) {
            List<String> events = new ArrayList<>();
            events.add("[OSINT] LinkedIn scraped — target: " + targetEmail + " identified as Finance Director");
            events.add("[CRAFT] Spear-phishing email crafted with personalized financial lure");
            events.add("[SPOOF] From: cfo@" + spoofedDomain + " (valid DKIM signature forged via lookalike domain)");
            events.add("[SUBJECT] 'URGENT: Q4 Wire Transfer Approval Required Before Close of Business'");
            events.add("[LURE] Body references real project names scraped from public LinkedIn posts");
            events.add("[PAYLOAD] Embedded link: https://" + spoofedDomain + "/secure-docs/approve?ref=Q4FIN");
            events.add("[DELIVER] Email bypassed spam filter — domain registered <24h ago not yet blacklisted");
            events.add("[TRACKING] Invisible tracking pixel loaded at 09:14 UTC — email opened confirmed");
            events.add("[CLICK] User clicked phishing link at 09:16 UTC — browser navigated to fake portal");
            events.add("[GATEWAY] Email security gateway re-scanning clicked URL (time-of-click analysis)");
            boolean blocked = firewall.filterTraffic("PHISHING_DOMAIN_SPOOF", severityLevel);
            if (!blocked) {
                events.add("[BREACH] Victim submitted credentials — username + password captured");
                events.add("[MFA-BYPASS] OTP intercept attempted via real-time phishing proxy (Evilginx)");
                events.add("[ACCOUNT] Attacker authenticated to Office 365 from 185.x.x.x within 47 seconds");
                events.add("[BEC] Business Email Compromise — forged wire transfer request sent internally");
                detector.assessEvent("PHISHING BREACH — Target: " + targetEmail, severityLevel);
            } else {
                events.add("[BLOCKED] Time-of-click URL rewriting flagged domain as phishing — page blocked");
                events.add("[ALERT] Security team notified via SIEM — user warned via out-of-band call");
                events.add("[TAKEDOWN] Phishing domain reported — registrar takedown request submitted");
            }
            List<String> strong = Arrays.asList(
                "Email gateway with time-of-click URL analysis",
                "DMARC/DKIM/SPF policies enforced on owned domains",
                "MFA on Office 365 / Google Workspace accounts",
                "Phishing simulation exercises conducted bi-annually"
            );
            List<String> weak = Arrays.asList(
                "MFA via SMS — vulnerable to real-time phishing proxy (Evilginx)",
                "No FIDO2/hardware token requirement for finance staff",
                "External email warning banners not implemented",
                "No link rewriting or URL detonation sandbox in email gateway",
                "New domain registration monitoring not active (<24h old domains slip through)",
                "Incident reporting culture weak — users rarely report suspicious emails"
            );
            int health = blocked ? 79 : 14;
            String summary = blocked
                ? "Phishing email blocked at time-of-click by URL sandbox. Domain blacklisting lagged by 24h — lookalike domain registration monitoring would close this gap. Upgrade MFA to FIDO2 hardware tokens for privileged users."
                : "CRITICAL BREACH: Credentials harvested and BEC initiated. Immediately reset credentials, revoke active sessions, notify finance of fraudulent transfer request, and file incident report.";
            return new AttackResult(!blocked, health, severityLevel, events, strong, weak, type.displayName, summary, initiator);
        }
    }

    public static class BruteForceAttack extends Attack {
        private final String targetAccount;
        private final int attemptThreshold;

        public BruteForceAttack(String id, int severity, String account, int threshold) {
            super(id, severity, AttackType.BRUTE_FORCE);
            this.targetAccount    = account;
            this.attemptThreshold = threshold;
        }

        @Override
        public AttackResult executeAttack(Firewall firewall, ThreatDetector detector, String initiator) {
            List<String> events = new ArrayList<>();
            events.add("[INIT] Credential stuffing engine started — target account: " + targetAccount);
            events.add("[SOURCE] Using 847M leaked credential pairs from HaveIBeenPwned corpus");
            events.add("[WORDLIST] Loading rockyou.txt (14.3M entries) + company-specific mutations");
            events.add("[ATTEMPT-001] " + targetAccount + ":password123  → 401 UNAUTHORIZED");
            events.add("[ATTEMPT-002] " + targetAccount + ":Welcome1!    → 401 UNAUTHORIZED");
            events.add("[ATTEMPT-003] " + targetAccount + ":Summer2024   → 401 UNAUTHORIZED");
            events.add("[ROTATE] Rotating source IPs via Tor exit nodes to evade rate limiting");
            events.add("[ATTEMPT-047] " + targetAccount + ":Qwerty@2024  → 401 UNAUTHORIZED");
            events.add("[FIREWALL] Burst threshold: " + attemptThreshold + " failures/min — rule evaluating");
            boolean blocked = firewall.filterTraffic("BRUTE_FORCE_AUTH", severityLevel);
            if (!blocked) {
                events.add("[ATTEMPT-247] " + targetAccount + ":Welcome1    → 200 OK — AUTHENTICATED");
                events.add("[BREACH] Session established — attacker inside authenticated portal");
                events.add("[ESCALATION] Account used to request password reset emails for other users");
                events.add("[PIVOT] Attacker pivoting to internal admin interface using session token");
                detector.assessEvent("BRUTE FORCE BREACH — Account: " + targetAccount, severityLevel);
            } else {
                events.add("[BLOCKED] Account locked after " + attemptThreshold + " failures — lockout: 30 minutes");
                events.add("[CAPTCHA] Challenge-response enforcement triggered on /api/auth endpoint");
                events.add("[GEOBLOCK] Anomalous Tor exit node IPs added to deny list");
                events.add("[ALERT] SOC analyst notified — burst authentication failure pattern detected");
            }
            List<String> strong = Arrays.asList(
                "Account lockout policy: " + attemptThreshold + " attempts then 30-minute lockout",
                "CAPTCHA deployed on public-facing login endpoint",
                "IP rate limiting on /api/auth (10 req/min per IP)",
                "Geo-blocking on high-risk anonymous network ranges (Tor/VPN)"
            );
            List<String> weak = Arrays.asList(
                "Legacy admin panel at /admin lacks rate limiting entirely",
                "Lockout applies per-IP but not per-account across distributed IPs",
                "Password complexity policy allows short passwords (<10 chars)",
                "No breach password check against HaveIBeenPwned API on login",
                "API token endpoints have no brute force protection",
                "No anomaly detection for slow-and-low distributed attempts"
            );
            int health = blocked ? 71 : 9;
            String summary = blocked
                ? "Brute force blocked by account lockout and CAPTCHA. Distributed slow-and-low attacks bypassing per-IP limits remain undetected. Implement per-account lockout and HIBP integration."
                : "CRITICAL BREACH: Credentials cracked via stuffing attack. Force immediate password reset for all accounts, audit active sessions, and implement MFA across all portals.";
            return new AttackResult(!blocked, health, severityLevel, events, strong, weak, type.displayName, summary, initiator);
        }
    }

    public static class Firewall {
        private final List<String> rules;
        private final Map<String, Integer> hitCounts;
        private int thresholdSeverity;
        private boolean enabled;
        private int packetsInspected;
        private int packetsBlocked;

        public Firewall(int thresholdSeverity) {
            this.rules              = new CopyOnWriteArrayList<>();
            this.hitCounts          = new ConcurrentHashMap<>();
            this.thresholdSeverity  = thresholdSeverity;
            this.enabled            = true;
            initDefaultRules();
        }

        private void initDefaultRules() {
            rules.add("BLOCK:DDOS_FLOOD:severity>7");
            rules.add("BLOCK:MITM_ARP_SPOOF:severity>6");
            rules.add("BLOCK:SQLI_UNION_TAUTOLOGY:severity>5");
            rules.add("BLOCK:RANSOMWARE_EXECUTION:severity>8");
            rules.add("BLOCK:PHISHING_DOMAIN_SPOOF:severity>4");
            rules.add("BLOCK:BRUTE_FORCE_AUTH:severity>3");
        }

        public boolean filterTraffic(String signature, int severity) {
            packetsInspected++;
            hitCounts.merge(signature, 1, Integer::sum);
            if (!enabled) return false;
            for (String rule : rules) {
                String[] parts = rule.split(":");
                if (parts.length >= 3 && parts[1].equals(signature)) {
                    int threshold = Integer.parseInt(parts[2].replace("severity>", ""));
                    if (severity > threshold) { packetsBlocked++; return false; }
                }
            }
            return severity <= thresholdSeverity;
        }

        public void addRule(String rule)          { rules.add(rule); }
        public void removeRule(int index)         { if (index >= 0 && index < rules.size()) rules.remove(index); }
        public List<String> getRules()            { return Collections.unmodifiableList(rules); }
        public Map<String, Integer> getHitCounts(){ return Collections.unmodifiableMap(hitCounts); }
        public int getThresholdSeverity()         { return thresholdSeverity; }
        public void setThresholdSeverity(int t)   { this.thresholdSeverity = t; }
        public boolean isEnabled()                { return enabled; }
        public void setEnabled(boolean e)         { this.enabled = e; }
        public int getPacketsInspected()          { return packetsInspected; }
        public int getPacketsBlocked()            { return packetsBlocked; }
    }

    public static class ThreatDetector {
        private final AtomicInteger alertCount;
        private final List<String> alertHistory;
        private Consumer<String> alertCallback;
        private boolean active;
        private String detectionMode;

        public ThreatDetector() {
            this.alertCount    = new AtomicInteger(0);
            this.alertHistory  = Collections.synchronizedList(new ArrayList<>());
            this.active        = true;
            this.detectionMode = "HEURISTIC";
        }

        public void setAlertCallback(Consumer<String> cb) { this.alertCallback = cb; }

        public void assessEvent(String desc, int severity) {
            if (!active) return;
            alertCount.incrementAndGet();
            String alert = "[" + timestamp() + "][THREAT-DETECTED] Severity=" + severity + " | " + desc;
            alertHistory.add(alert);
            if (alertCallback != null) alertCallback.accept(alert);
        }

        public int getAlertCount()                { return alertCount.get(); }
        public List<String> getAlertHistory()     { return Collections.unmodifiableList(alertHistory); }
        public void reset()                       { alertCount.set(0); alertHistory.clear(); }
        public boolean isActive()                 { return active; }
        public void setActive(boolean a)          { this.active = a; }
        public String getDetectionMode()          { return detectionMode; }
        public void setDetectionMode(String m)    { this.detectionMode = m; }
    }

    public static class SecurityLog {
        private final String logPath;
        private final List<String> inMemoryLog;
        private final Object lock = new Object();

        public SecurityLog(String logPath) {
            this.logPath      = logPath;
            this.inMemoryLog  = Collections.synchronizedList(new ArrayList<>());
        }

        public void writeLog(String level, String message) {
            String entry = "[" + timestamp() + "][" + level + "] " + message;
            synchronized (lock) {
                inMemoryLog.add(entry);
                try {
                    File f = new File(logPath);
                    f.getParentFile().mkdirs();
                    try (FileWriter fw = new FileWriter(f, true)) { fw.write(entry + System.lineSeparator()); }
                } catch (IOException ignored) {}
            }
        }

        public List<String> readLogs()    {
            synchronized (lock) { return new ArrayList<>(inMemoryLog); }
        }

        public List<String> clearAndArchive() {
            synchronized (lock) {
                List<String> archived = new ArrayList<>(inMemoryLog);
                inMemoryLog.clear();
                try { new FileWriter(new File(logPath), false).close(); } catch (IOException ignored) {}
                return archived;
            }
        }

        public int getLogCount()   { return inMemoryLog.size(); }
        public String getLogPath() { return logPath; }
    }

    public static class AuthenticationManager {
        private final Map<String, User> userRegistry;
        private final List<String> auditTrail;
        private User activeSession;

        public AuthenticationManager() {
            this.userRegistry = new LinkedHashMap<>();
            this.auditTrail   = Collections.synchronizedList(new ArrayList<>());
            seedDefaultUsers();
        }

        private void seedDefaultUsers() {
            userRegistry.put("admin",   new Admin("USR-001", "admin", sha256("Admin@2024"), "admin@cttms.internal"));
            userRegistry.put("analyst", new SecurityAnalyst("USR-002", "analyst", sha256("Analyst@2024"), "analyst@cttms.internal", "TOP_SECRET"));
            userRegistry.put("trainee", new Trainee("USR-003", "trainee", sha256("Train@2024"), "trainee@cttms.internal"));
        }

        public User authenticate(String username, String password) {
            User u = userRegistry.get(username.toLowerCase());
            if (u != null && u.login(username.toLowerCase(), password)) {
                activeSession = u;
                auditTrail.add("[" + timestamp() + "] LOGIN_SUCCESS user=" + username + " role=" + u.getRole());
                return u;
            }
            auditTrail.add("[" + timestamp() + "] LOGIN_FAILURE user=" + username);
            return null;
        }

        public void endSession() {
            if (activeSession != null) {
                auditTrail.add("[" + timestamp() + "] LOGOUT user=" + activeSession.getUsername());
                activeSession.logout();
            }
            activeSession = null;
        }

        public boolean registerUser(String username, String password, UserRole role, String email) {
            if (username == null || username.trim().isEmpty()) return false;
            if (userRegistry.containsKey(username.toLowerCase())) return false;
            if (password == null || password.length() < 8) return false;
            String id   = "USR-" + String.format("%03d", userRegistry.size() + 1);
            String hash = sha256(password);
            String mail = (email == null || email.isEmpty()) ? username.toLowerCase() + "@cttms.internal" : email;
            User u;
            switch (role) {
                case ADMIN:   u = new Admin(id, username.toLowerCase(), hash, mail); break;
                case ANALYST: u = new SecurityAnalyst(id, username.toLowerCase(), hash, mail, "CONFIDENTIAL"); break;
                default:      u = new Trainee(id, username.toLowerCase(), hash, mail); break;
            }
            userRegistry.put(username.toLowerCase(), u);
            auditTrail.add("[" + timestamp() + "] USER_CREATED id=" + id + " role=" + role);
            return true;
        }

        public boolean deleteUser(String username) {
            if (username.equals("admin")) return false;
            if (activeSession != null && activeSession.getUsername().equals(username)) return false;
            boolean removed = userRegistry.remove(username.toLowerCase()) != null;
            if (removed) auditTrail.add("[" + timestamp() + "] USER_DELETED username=" + username);
            return removed;
        }

        public boolean changePassword(String username, String oldPass, String newPass) {
            User u = userRegistry.get(username.toLowerCase());
            if (u == null) return false;
            if (!u.passwordHash.equals(sha256(oldPass))) return false;
            if (newPass == null || newPass.length() < 8) return false;
            u.passwordHash = sha256(newPass);
            auditTrail.add("[" + timestamp() + "] PASSWORD_CHANGED username=" + username);
            return true;
        }

        public User getActiveSession()         { return activeSession; }
        public Collection<User> getAllUsers()   { return userRegistry.values(); }
        public List<String> getAuditTrail()    { return Collections.unmodifiableList(auditTrail); }
        public int getUserCount()              { return userRegistry.size(); }
    }

    public static class SimulationController {
        private final Firewall firewall;
        private final ThreatDetector detector;
        private final SecurityLog securityLog;
        private final List<AttackResult> resultHistory;

        public SimulationController(Firewall firewall, ThreatDetector detector, SecurityLog securityLog) {
            this.firewall       = firewall;
            this.detector       = detector;
            this.securityLog    = securityLog;
            this.resultHistory  = Collections.synchronizedList(new ArrayList<>());
        }

        public Attack buildAttack(AttackType type, int severity) {
            String id  = type.name().substring(0, 2).toUpperCase() + "-" + (100 + new Random().nextInt(900));
            Random rnd = new Random();
            switch (type) {
                case DDOS:          return new DDoSAttack(id, severity, 50000 + rnd.nextInt(50000), "192.168." + rnd.nextInt(10) + "." + (rnd.nextInt(254) + 1));
                case MITM:          return new MITMAttack(id, severity, "10.0." + rnd.nextInt(5) + ".0/24", "10.0." + rnd.nextInt(5) + "." + (rnd.nextInt(200) + 10));
                case SQL_INJECTION: return new SQLInjectionAttack(id, severity, "users", "' OR '1'='1' UNION SELECT null,username,password,null FROM admin--");
                case RANSOMWARE:    return new RansomwareAttack(id, severity, sha256("KEY_" + id).substring(0, 16), 1800 + rnd.nextInt(3000));
                case PHISHING:      return new PhishingAttack(id, severity, "finance.director@corp.internal", "corp-internal-verify.net");
                case BRUTE_FORCE:   return new BruteForceAttack(id, severity, "admin_portal", 3);
                default:            throw new IllegalArgumentException("Unknown: " + type);
            }
        }

        public AttackResult simulate(AttackType type, int severity, String initiatorId) {
            securityLog.writeLog("INFO", "Simulation START: " + type.displayName + " | Severity=" + severity + " | By=" + initiatorId);
            Attack attack = buildAttack(type, severity);
            AttackResult result = attack.executeAttack(firewall, detector, initiatorId);
            attack.logAttackDetails(securityLog);
            securityLog.writeLog(result.breached ? "CRITICAL" : "WARNING",
                "Simulation END: " + type.displayName + " | Breached=" + result.breached + " | Health=" + result.finalHealth + "% | Severity=" + severity);
            resultHistory.add(result);
            return result;
        }

        public List<AttackResult> getResultHistory() { return Collections.unmodifiableList(resultHistory); }
        public Firewall getFirewall()                { return firewall; }
        public ThreatDetector getDetector()          { return detector; }
        public SecurityLog getSecurityLog()          { return securityLog; }
    }

    public static class SystemBootstrap {
        private final AuthenticationManager authManager;
        private final SimulationController simulationController;
        private final SecurityLog securityLog;

        public SystemBootstrap() {
            this.securityLog          = new SecurityLog("logs/security_audit.log");
            Firewall fw               = new Firewall(5);
            ThreatDetector det        = new ThreatDetector();
            this.authManager          = new AuthenticationManager();
            this.simulationController = new SimulationController(fw, det, securityLog);
            securityLog.writeLog("INFO", "CTTMS System v" + VERSION + " initialized — all subsystems online");
        }

        public AuthenticationManager getAuthManager()                { return authManager; }
        public SimulationController getSimulationController()        { return simulationController; }
        public SecurityLog getSecurityLog()                          { return securityLog; }
    }
}
