const pptxgen = require("pptxgenjs");

const pres = new pptxgen();
pres.layout = "LAYOUT_16x9";
pres.title = "InsureNext360 - Insurance Administration Platform";

// Color palette: Midnight Executive / Ocean
const C = {
  darkNavy:   "0D1B2A",  // slide background dark
  navy:       "1B3A5C",  // header band
  blue:       "1565C0",  // accent
  lightBlue:  "90CAF9",  // light accent
  iceBlue:    "CADCFC",  // subtle bg
  white:      "FFFFFF",
  offWhite:   "F0F4FA",
  muted:      "90A4AE",
  teal:       "00897B",
  amber:      "FFB300",
  headerBg:   "0D2B4E",
};

const makeShadow = () => ({ type: "outer", blur: 8, offset: 3, angle: 135, color: "000000", opacity: 0.18 });

// ─── SLIDE 1: Title ───────────────────────────────────────────────────────────
{
  const sl = pres.addSlide();
  sl.background = { color: C.darkNavy };

  // Top accent bar
  sl.addShape(pres.shapes.RECTANGLE, { x: 0, y: 0, w: 10, h: 0.08, fill: { color: C.lightBlue }, line: { color: C.lightBlue } });

  // Left bold stripe
  sl.addShape(pres.shapes.RECTANGLE, { x: 0, y: 0.08, w: 0.22, h: 5.545, fill: { color: C.blue }, line: { color: C.blue } });

  // Center card
  sl.addShape(pres.shapes.RECTANGLE, {
    x: 1.2, y: 1.2, w: 7.6, h: 3.2,
    fill: { color: C.navy }, line: { color: C.lightBlue, pt: 1.2 },
    shadow: makeShadow(),
  });

  sl.addText("InsureNext360", {
    x: 1.4, y: 1.55, w: 7.2, h: 0.9,
    fontSize: 44, bold: true, color: C.white, fontFace: "Calibri", align: "center", margin: 0,
  });
  sl.addText("Insurance Administration Platform", {
    x: 1.4, y: 2.5, w: 7.2, h: 0.5,
    fontSize: 18, color: C.lightBlue, fontFace: "Calibri", align: "center", margin: 0,
  });
  sl.addText("Microservices · React · Spring Boot · MySQL", {
    x: 1.4, y: 3.1, w: 7.2, h: 0.35,
    fontSize: 12, color: C.muted, fontFace: "Calibri", align: "center", margin: 0,
  });

  // Bottom tag
  sl.addText("Full-Stack Insurance Management Solution", {
    x: 0.3, y: 5.15, w: 9.4, h: 0.3,
    fontSize: 10, color: C.muted, fontFace: "Calibri", align: "center", margin: 0,
  });
  sl.addShape(pres.shapes.RECTANGLE, { x: 0, y: 5.545, w: 10, h: 0.08, fill: { color: C.blue }, line: { color: C.blue } });
}

// helper: add header bar + title to content slides
function addHeader(sl, title) {
  sl.background = { color: C.offWhite };
  sl.addShape(pres.shapes.RECTANGLE, { x: 0, y: 0, w: 10, h: 0.72, fill: { color: C.headerBg }, line: { color: C.headerBg } });
  sl.addShape(pres.shapes.RECTANGLE, { x: 0, y: 0.72, w: 10, h: 0.06, fill: { color: C.blue }, line: { color: C.blue } });
  sl.addText(title, { x: 0.35, y: 0.1, w: 9.3, h: 0.52, fontSize: 22, bold: true, color: C.white, fontFace: "Calibri", align: "left", margin: 0 });
  // bottom bar
  sl.addShape(pres.shapes.RECTANGLE, { x: 0, y: 5.545, w: 10, h: 0.08, fill: { color: C.headerBg }, line: { color: C.headerBg } });
}

// ─── SLIDE 2: Project Overview ────────────────────────────────────────────────
{
  const sl = pres.addSlide();
  addHeader(sl, "Project Overview");

  // Left text panel
  sl.addShape(pres.shapes.RECTANGLE, { x: 0.3, y: 0.95, w: 5.6, h: 4.4, fill: { color: C.white }, line: { color: "D0DBE8", pt: 1 }, shadow: makeShadow() });
  sl.addText("What is InsureNext360?", { x: 0.55, y: 1.1, w: 5.1, h: 0.38, fontSize: 15, bold: true, color: C.blue, fontFace: "Calibri", margin: 0 });
  sl.addText([
    { text: "InsureNext360 is a full-stack Insurance Administration Platform built with a Spring Boot microservices backend and a React 18 frontend.", options: { breakLine: true } },
    { text: " ", options: { breakLine: true } },
    { text: "It enables end-to-end management of insurance operations including customer onboarding, KYC verification, policy lifecycle management, claims processing, payments, notifications, and compliance reporting.", options: { breakLine: true } },
  ], { x: 0.55, y: 1.55, w: 5.1, h: 3.6, fontSize: 13, color: C.darkNavy, fontFace: "Calibri", align: "left", valign: "top", margin: 0 });

  // Right highlights
  const highlights = [
    { label: "9", desc: "Microservices" },
    { label: "6", desc: "User Roles" },
    { label: "7", desc: "Core Modules" },
  ];
  highlights.forEach((h, i) => {
    const y = 1.1 + i * 1.4;
    sl.addShape(pres.shapes.RECTANGLE, { x: 6.2, y, w: 3.2, h: 1.15, fill: { color: C.navy }, line: { color: C.blue, pt: 1 }, shadow: makeShadow() });
    sl.addText(h.label, { x: 6.2, y: y + 0.05, w: 3.2, h: 0.62, fontSize: 36, bold: true, color: C.lightBlue, fontFace: "Calibri", align: "center", margin: 0 });
    sl.addText(h.desc, { x: 6.2, y: y + 0.65, w: 3.2, h: 0.35, fontSize: 13, color: C.white, fontFace: "Calibri", align: "center", margin: 0 });
  });
}

// ─── SLIDE 3: Tech Stack ──────────────────────────────────────────────────────
{
  const sl = pres.addSlide();
  addHeader(sl, "Tech Stack");

  const cols = [
    {
      label: "Backend", x: 0.3, color: C.navy,
      items: ["Java 17", "Spring Boot", "Spring Security", "Spring Cloud (Eureka, API Gateway)", "JWT Authentication", "Maven 3.8+", "MySQL 8.0"],
    },
    {
      label: "Frontend", x: 3.55, color: "1B4E3A",
      items: ["React 18", "React Router v6", "Axios (HTTP client)", "Recharts (charts)", "Lucide React (icons)", "React Hot Toast", "date-fns"],
    },
    {
      label: "Infrastructure", x: 6.8, color: "3A1B4E",
      items: ["Docker & docker-compose", "Eureka Service Discovery", "API Gateway (Port 8080)", "MySQL (separate DB per service)", "Gmail SMTP (notifications)"],
    },
  ];

  cols.forEach(col => {
    sl.addShape(pres.shapes.RECTANGLE, { x: col.x, y: 0.9, w: 3.1, h: 4.5, fill: { color: col.color }, line: { color: col.color }, shadow: makeShadow() });
    sl.addShape(pres.shapes.RECTANGLE, { x: col.x, y: 0.9, w: 3.1, h: 0.46, fill: { color: C.blue }, line: { color: C.blue } });
    sl.addText(col.label, { x: col.x, y: 0.93, w: 3.1, h: 0.4, fontSize: 15, bold: true, color: C.white, fontFace: "Calibri", align: "center", margin: 0 });

    const items = col.items.map((t, idx) => ({
      text: t,
      options: { bullet: true, breakLine: idx < col.items.length - 1, fontSize: 12, color: C.white, fontFace: "Calibri" },
    }));
    sl.addText(items, { x: col.x + 0.15, y: 1.45, w: 2.9, h: 3.8, margin: 0, valign: "top" });
  });
}

// ─── SLIDE 4: System Architecture ────────────────────────────────────────────
{
  const sl = pres.addSlide();
  addHeader(sl, "System Architecture");

  // API Gateway box top-center
  sl.addShape(pres.shapes.RECTANGLE, { x: 3.5, y: 0.92, w: 3.0, h: 0.82, fill: { color: C.blue }, line: { color: C.lightBlue, pt: 1.2 }, shadow: makeShadow() });
  sl.addText("API Gateway\nPort: 8080 | JWT Validation + Routing", { x: 3.5, y: 0.92, w: 3.0, h: 0.82, fontSize: 11, bold: true, color: C.white, fontFace: "Calibri", align: "center", valign: "middle", margin: 0 });

  // Eureka server
  sl.addShape(pres.shapes.RECTANGLE, { x: 7.2, y: 0.92, w: 2.5, h: 0.82, fill: { color: C.teal }, line: { color: C.teal }, shadow: makeShadow() });
  sl.addText("Eureka Server\nPort: 8761 | Service Discovery", { x: 7.2, y: 0.92, w: 2.5, h: 0.82, fontSize: 10, bold: true, color: C.white, fontFace: "Calibri", align: "center", valign: "middle", margin: 0 });

  // Arrow down from gateway
  sl.addShape(pres.shapes.LINE, { x: 5.0, y: 1.74, w: 0, h: 0.4, line: { color: C.lightBlue, width: 2 } });

  // Services row
  const services = [
    { name: "Auth Service", port: "8081" },
    { name: "Customer Service", port: "8082" },
    { name: "Policy Service", port: "8083" },
    { name: "Claims Service", port: "8084" },
    { name: "Payment Service", port: "8085" },
    { name: "Notification Service", port: "8086" },
    { name: "Compliance Service", port: "8087" },
  ];

  const startX = 0.3;
  const boxW = 1.32;
  const gap = 0.06;
  const rowY = 2.3;

  // Horizontal line connecting all services
  sl.addShape(pres.shapes.LINE, { x: startX + boxW / 2, y: 2.18, w: (boxW + gap) * 6 + 0.0, h: 0, line: { color: C.lightBlue, width: 2 } });

  services.forEach((svc, i) => {
    const x = startX + i * (boxW + gap);
    // Vertical drop line
    sl.addShape(pres.shapes.LINE, { x: x + boxW / 2, y: 2.14, w: 0, h: 0.16, line: { color: C.lightBlue, width: 2 } });
    // Service box
    sl.addShape(pres.shapes.RECTANGLE, { x, y: rowY, w: boxW, h: 0.82, fill: { color: C.navy }, line: { color: C.blue, pt: 1 }, shadow: makeShadow() });
    sl.addText(`${svc.name}\n:${svc.port}`, { x, y: rowY, w: boxW, h: 0.82, fontSize: 10, color: C.white, fontFace: "Calibri", align: "center", valign: "middle", bold: false, margin: 0 });

    // DB box below
    sl.addShape(pres.shapes.RECTANGLE, { x, y: rowY + 0.96, w: boxW, h: 0.55, fill: { color: "1A3A4A" }, line: { color: C.muted, pt: 1 } });
    sl.addText("MySQL DB", { x, y: rowY + 0.96, w: boxW, h: 0.55, fontSize: 9, color: C.muted, fontFace: "Calibri", align: "center", valign: "middle", margin: 0 });

    // Line to DB
    sl.addShape(pres.shapes.LINE, { x: x + boxW / 2, y: rowY + 0.82, w: 0, h: 0.14, line: { color: C.muted, width: 1 } });
  });

  // Note
  sl.addText("Each service has its own dedicated MySQL database. All client requests route through the API Gateway.", {
    x: 0.3, y: 5.0, w: 9.4, h: 0.35, fontSize: 10, color: C.muted, fontFace: "Calibri", align: "center", margin: 0,
  });
}

// ─── SLIDE 5: Microservices Breakdown ─────────────────────────────────────────
{
  const sl = pres.addSlide();
  addHeader(sl, "Microservices Breakdown");

  const rows = [
    [{ text: "Service", options: { bold: true, color: C.white, fill: { color: C.blue } } },
     { text: "Port", options: { bold: true, color: C.white, fill: { color: C.blue } } },
     { text: "Database", options: { bold: true, color: C.white, fill: { color: C.blue } } },
     { text: "Responsibility", options: { bold: true, color: C.white, fill: { color: C.blue } } }],
    ["eureka-server", "8761", "—", "Service discovery & registry"],
    ["api-gateway", "8080", "—", "JWT validation, routing, load balancing"],
    ["auth-service", "8081", "insurenext360_auth", "Login, register, role management, audit logs"],
    ["customer-service", "8082", "insurenext360_customer", "Customer profiles, KYC document upload & verification"],
    ["policy-service", "8083", "insurenext360_policy", "Policy creation, renewal, cancellation"],
    ["claims-service", "8084", "insurenext360_claims", "Claim submission, adjudication, settlements"],
    ["payment-service", "8085", "insurenext360_payment", "Invoices, payments, refunds"],
    ["notification-service", "8086", "insurenext360_notification", "Email notifications via Gmail SMTP, retry"],
    ["compliance-service", "8087", "insurenext360_compliance", "Compliance reports by type, audit access"],
  ];

  const tableData = rows.map((r, i) => {
    if (i === 0) return r;
    const fill = { color: i % 2 === 0 ? "EAF0FB" : C.white };
    return r.map(cell => ({ text: cell, options: { fill, color: C.darkNavy, fontSize: 11 } }));
  });

  sl.addTable(tableData, {
    x: 0.25, y: 0.9, w: 9.5, h: 4.5,
    border: { pt: 0.5, color: "C5D5EA" },
    colW: [1.8, 0.7, 2.5, 4.5],
    fontSize: 11, fontFace: "Calibri",
  });
}

// ─── SLIDE 6: User Roles & Access ─────────────────────────────────────────────
{
  const sl = pres.addSlide();
  addHeader(sl, "User Roles & Access");

  const roles = [
    { role: "ADMIN", color: "1565C0", perm: "Full access · appoints staff (Agent, Adjuster, Underwriter, Compliance Officer) · no self-register" },
    { role: "AGENT", color: "00695C", perm: "Manage customers · create & manage policies · assist with claims" },
    { role: "POLICYHOLDER", color: "4527A0", perm: "View own policies · submit claims · view payment history" },
    { role: "CLAIMS_ADJUSTER", color: "6A1B9A", perm: "Review & adjudicate claims · upload documents · create settlements" },
    { role: "UNDERWRITER", color: "00838F", perm: "Approve policies · assess risk · manage policy approval workflow" },
    { role: "COMPLIANCE_OFFICER", color: "BF360C", perm: "View audit logs · generate compliance reports · monitor by type" },
  ];

  roles.forEach((r, i) => {
    const col = i < 3 ? 0 : 1;
    const row = i % 3;
    const x = col === 0 ? 0.3 : 5.2;
    const y = 0.92 + row * 1.5;

    sl.addShape(pres.shapes.RECTANGLE, { x, y, w: 4.6, h: 1.28, fill: { color: C.white }, line: { color: "D0DBE8", pt: 1 }, shadow: makeShadow() });
    sl.addShape(pres.shapes.RECTANGLE, { x, y, w: 0.18, h: 1.28, fill: { color: r.color }, line: { color: r.color } });
    sl.addText(r.role, { x: x + 0.26, y: y + 0.08, w: 4.2, h: 0.32, fontSize: 13, bold: true, color: r.color, fontFace: "Calibri", margin: 0 });
    sl.addText(r.perm, { x: x + 0.26, y: y + 0.42, w: 4.2, h: 0.78, fontSize: 11, color: C.darkNavy, fontFace: "Calibri", valign: "top", margin: 0 });
  });
}

// ─── SLIDE 7: Key Modules ─────────────────────────────────────────────────────
{
  const sl = pres.addSlide();
  addHeader(sl, "Key Modules");

  const modules = [
    { name: "Auth & Users", color: C.blue, items: "Login / Register · Admin appoints staff · Audit logs · JWT tokens" },
    { name: "Customer & KYC", color: C.teal, items: "Profile CRUD · KYC document upload · KYC status management" },
    { name: "Policy", color: "6A1B9A", items: "Policy types · Create / Update / Renew / Cancel policies" },
    { name: "Claims", color: "BF360C", items: "Submit claims · Upload documents · Adjuster review · Settlements" },
    { name: "Payments", color: "827717", items: "Invoice creation · Payment processing · Refunds · History" },
    { name: "Notifications", color: "00695C", items: "Email via Gmail SMTP · Retry failed emails · User notification feed" },
    { name: "Compliance", color: "37474F", items: "Generate reports · Filter by type · Update report status" },
  ];

  const positions = [
    { x: 0.3, y: 0.92 }, { x: 3.55, y: 0.92 }, { x: 6.8, y: 0.92 },
    { x: 0.3, y: 2.85 }, { x: 3.55, y: 2.85 }, { x: 6.8, y: 2.85 },
    { x: 0.3, y: 4.1 },
  ];

  modules.forEach((m, i) => {
    const { x, y } = positions[i];
    const w = i === 6 ? 9.4 : 3.1;
    sl.addShape(pres.shapes.RECTANGLE, { x, y, w, h: 1.72, fill: { color: C.white }, line: { color: "D0DBE8", pt: 1 }, shadow: makeShadow() });
    sl.addShape(pres.shapes.RECTANGLE, { x, y, w, h: 0.38, fill: { color: m.color }, line: { color: m.color } });
    sl.addText(m.name, { x: x + 0.1, y: y + 0.04, w: w - 0.15, h: 0.3, fontSize: 13, bold: true, color: C.white, fontFace: "Calibri", margin: 0 });
    sl.addText(m.items, { x: x + 0.1, y: y + 0.44, w: w - 0.15, h: 1.2, fontSize: 11, color: C.darkNavy, fontFace: "Calibri", valign: "top", margin: 0 });
  });
}

// ─── SLIDE 8: Frontend Dashboards ────────────────────────────────────────────
{
  const sl = pres.addSlide();
  addHeader(sl, "Frontend Dashboards");

  // Left: architecture note
  sl.addShape(pres.shapes.RECTANGLE, { x: 0.3, y: 0.92, w: 3.6, h: 4.5, fill: { color: C.navy }, line: { color: C.blue, pt: 1 }, shadow: makeShadow() });
  sl.addText("Architecture", { x: 0.4, y: 1.0, w: 3.4, h: 0.36, fontSize: 14, bold: true, color: C.lightBlue, fontFace: "Calibri", margin: 0 });
  sl.addText([
    { text: "React 18 SPA with role-based routing via DashboardRouter.", options: { breakLine: true } },
    { text: " ", options: { breakLine: true } },
    { text: "Each role lands on a dedicated dashboard after login. Shared pages (Policies, Claims, Payments, etc.) are filtered by role context.", options: { breakLine: true } },
    { text: " ", options: { breakLine: true } },
    { text: "Libraries used:", options: { bold: true, breakLine: true } },
    { text: "Recharts · Axios · Lucide React · React Hot Toast · date-fns", options: { breakLine: true } },
  ], { x: 0.4, y: 1.42, w: 3.4, h: 3.8, fontSize: 12, color: C.white, fontFace: "Calibri", valign: "top", margin: 0 });

  // Right: dashboard cards
  const dashboards = [
    { name: "Admin Dashboard", pages: "Users, Audit Logs, Full System Access" },
    { name: "Agent Dashboard", pages: "Customers, Policies, Claims Assist" },
    { name: "Policyholder Dashboard", pages: "My Policies, Submit Claims, Payments" },
    { name: "Claims Adjuster Dashboard", pages: "Claim Review, Settlements, Documents" },
    { name: "Underwriter Dashboard", pages: "Policy Approval, Risk Assessment" },
  ];

  dashboards.forEach((d, i) => {
    const y = 0.92 + i * 0.88;
    sl.addShape(pres.shapes.RECTANGLE, { x: 4.2, y, w: 5.5, h: 0.78, fill: { color: C.white }, line: { color: "D0DBE8", pt: 1 }, shadow: makeShadow() });
    sl.addShape(pres.shapes.RECTANGLE, { x: 4.2, y, w: 0.16, h: 0.78, fill: { color: C.blue }, line: { color: C.blue } });
    sl.addText(d.name, { x: 4.44, y: y + 0.04, w: 5.1, h: 0.3, fontSize: 12, bold: true, color: C.blue, fontFace: "Calibri", margin: 0 });
    sl.addText(d.pages, { x: 4.44, y: y + 0.36, w: 5.1, h: 0.32, fontSize: 10.5, color: C.darkNavy, fontFace: "Calibri", margin: 0 });
  });
}

// ─── SLIDE 9: Security Design ────────────────────────────────────────────────
{
  const sl = pres.addSlide();
  addHeader(sl, "Security Design");

  const sections = [
    {
      title: "JWT Authentication", color: C.blue, x: 0.3, y: 0.92, w: 4.5, h: 2.0,
      points: [
        "Bearer token returned on login/register",
        "All protected endpoints require: Authorization: Bearer <token>",
        "JwtAuthenticationFilter in each microservice",
        "Token validated at API Gateway before routing",
      ],
    },
    {
      title: "Role-Based Access Control", color: C.teal, x: 5.2, y: 0.92, w: 4.5, h: 2.0,
      points: [
        "6 distinct roles: ADMIN, AGENT, POLICYHOLDER, CLAIMS_ADJUSTER, UNDERWRITER, COMPLIANCE_OFFICER",
        "SecurityConfig per service enforces role permissions",
        "Admin cannot self-register (seeded on startup)",
        "Policyholder is the only self-registerable role",
      ],
    },
    {
      title: "API Gateway Security", color: "6A1B9A", x: 0.3, y: 3.1, w: 4.5, h: 2.0,
      points: [
        "Single entry point (Port 8080) for all client requests",
        "JWT validation before forwarding to services",
        "Centralized routing and load balancing",
        "Unauthorized requests rejected at gateway",
      ],
    },
    {
      title: "Service-Level Security", color: "BF360C", x: 5.2, y: 3.1, w: 4.5, h: 2.0,
      points: [
        "Each microservice has its own SecurityConfig",
        "GlobalExceptionHandler for consistent error responses",
        "KYC verification workflow for customer onboarding",
        "Audit logs maintained for compliance tracking",
      ],
    },
  ];

  sections.forEach(s => {
    sl.addShape(pres.shapes.RECTANGLE, { x: s.x, y: s.y, w: s.w, h: s.h, fill: { color: C.white }, line: { color: "D0DBE8", pt: 1 }, shadow: makeShadow() });
    sl.addShape(pres.shapes.RECTANGLE, { x: s.x, y: s.y, w: s.w, h: 0.38, fill: { color: s.color }, line: { color: s.color } });
    sl.addText(s.title, { x: s.x + 0.1, y: s.y + 0.04, w: s.w - 0.15, h: 0.3, fontSize: 13, bold: true, color: C.white, fontFace: "Calibri", margin: 0 });
    const items = s.points.map((p, idx) => ({ text: p, options: { bullet: true, breakLine: idx < s.points.length - 1, fontSize: 11, color: C.darkNavy, fontFace: "Calibri" } }));
    sl.addText(items, { x: s.x + 0.1, y: s.y + 0.44, w: s.w - 0.15, h: 1.5, valign: "top", margin: 0 });
  });
}

// ─── SLIDE 10: Thank You ──────────────────────────────────────────────────────
{
  const sl = pres.addSlide();
  sl.background = { color: C.darkNavy };

  sl.addShape(pres.shapes.RECTANGLE, { x: 0, y: 0, w: 10, h: 0.08, fill: { color: C.blue }, line: { color: C.blue } });
  sl.addShape(pres.shapes.RECTANGLE, { x: 0, y: 5.545, w: 10, h: 0.08, fill: { color: C.lightBlue }, line: { color: C.lightBlue } });

  sl.addShape(pres.shapes.RECTANGLE, { x: 2.0, y: 1.2, w: 6.0, h: 3.2, fill: { color: C.navy }, line: { color: C.lightBlue, pt: 1.2 }, shadow: makeShadow() });

  sl.addText("Thank You", { x: 2.0, y: 1.5, w: 6.0, h: 0.9, fontSize: 42, bold: true, color: C.white, fontFace: "Calibri", align: "center", margin: 0 });
  sl.addText("Questions & Discussion", { x: 2.0, y: 2.5, w: 6.0, h: 0.45, fontSize: 18, color: C.lightBlue, fontFace: "Calibri", align: "center", margin: 0 });
  sl.addText("InsureNext360 — Insurance Administration Platform", { x: 2.0, y: 3.1, w: 6.0, h: 0.32, fontSize: 12, color: C.muted, fontFace: "Calibri", align: "center", margin: 0 });

  sl.addText("Built with Spring Boot · React 18 · MySQL · Spring Cloud", {
    x: 0.5, y: 5.1, w: 9.0, h: 0.28, fontSize: 10, color: C.muted, fontFace: "Calibri", align: "center", margin: 0,
  });
}

pres.writeFile({ fileName: "C:\\Users\\2484879\\Downloads\\Insurenext\\InsureNext360_Presentation.pptx" })
  .then(() => console.log("✅ Presentation saved successfully."))
  .catch(err => console.error("❌ Error:", err));
