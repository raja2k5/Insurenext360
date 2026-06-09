from reportlab.lib.pagesizes import A4
from reportlab.lib import colors
from reportlab.lib.units import cm
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle,
    HRFlowable, PageBreak, KeepTogether
)
from reportlab.lib.enums import TA_CENTER, TA_LEFT, TA_JUSTIFY
from reportlab.platypus import BaseDocTemplate, Frame, PageTemplate
from reportlab.pdfgen import canvas as rl_canvas
from reportlab.lib.colors import HexColor
import datetime

OUTPUT = r"C:\Users\2484879\Downloads\Insurenext\InsureNext360_Documentation.pdf"

# ─── Colour palette ───────────────────────────────────────────────────────────
PRIMARY   = HexColor("#395886")
SECONDARY = HexColor("#628ECB")
ACCENT    = HexColor("#F0F3FA")
DARK      = HexColor("#1E2A45")
MUTED     = HexColor("#546080")
WHITE     = colors.white
LIGHT_BG  = HexColor("#F7F9FE")
GREEN     = HexColor("#15803D")
ORANGE    = HexColor("#B45309")
RED       = HexColor("#B91C1C")
BORDER    = HexColor("#DCE5F2")

PAGE_W, PAGE_H = A4
MARGIN = 2.2 * cm

# ─── Header / Footer ──────────────────────────────────────────────────────────
def header_footer(canv, doc):
    canv.saveState()
    w, h = A4
    if doc.page > 1:
        # Top bar
        canv.setFillColor(PRIMARY)
        canv.rect(0, h - 1.1 * cm, w, 1.1 * cm, fill=1, stroke=0)
        canv.setFillColor(WHITE)
        canv.setFont("Helvetica-Bold", 8)
        canv.drawString(MARGIN, h - 0.7 * cm, "InsureNext360 — Enterprise Insurance Platform")
        canv.setFont("Helvetica", 8)
        canv.drawRightString(w - MARGIN, h - 0.7 * cm, "Project Documentation")
        # Bottom bar
        canv.setFillColor(ACCENT)
        canv.rect(0, 0, w, 0.9 * cm, fill=1, stroke=0)
        canv.setFillColor(MUTED)
        canv.setFont("Helvetica", 7.5)
        canv.drawString(MARGIN, 0.3 * cm, f"Generated {datetime.date.today().strftime('%B %d, %Y')} — Confidential")
        canv.drawRightString(w - MARGIN, 0.3 * cm, f"Page {doc.page}")
    canv.restoreState()

# ─── Styles ───────────────────────────────────────────────────────────────────
base = getSampleStyleSheet()

def S(name, **kw):
    return ParagraphStyle(name, **kw)

title_style = S("DocTitle",
    fontName="Helvetica-Bold", fontSize=32,
    textColor=WHITE, alignment=TA_CENTER, spaceAfter=6)

subtitle_style = S("DocSub",
    fontName="Helvetica", fontSize=14,
    textColor=HexColor("#BDD3F0"), alignment=TA_CENTER, spaceAfter=4)

cover_body = S("CoverBody",
    fontName="Helvetica", fontSize=10,
    textColor=HexColor("#C8D8F0"), alignment=TA_CENTER, spaceAfter=3)

h1 = S("H1",
    fontName="Helvetica-Bold", fontSize=18,
    textColor=PRIMARY, spaceBefore=18, spaceAfter=8,
    borderPadding=(0, 0, 4, 0))

h2 = S("H2",
    fontName="Helvetica-Bold", fontSize=13,
    textColor=DARK, spaceBefore=12, spaceAfter=5)

h3 = S("H3",
    fontName="Helvetica-Bold", fontSize=11,
    textColor=PRIMARY, spaceBefore=8, spaceAfter=4)

body = S("Body",
    fontName="Helvetica", fontSize=9.5,
    textColor=DARK, leading=15, spaceAfter=5,
    alignment=TA_JUSTIFY)

bullet = S("Bullet",
    fontName="Helvetica", fontSize=9.5,
    textColor=DARK, leading=14, spaceAfter=3,
    leftIndent=14, bulletIndent=4)

code = S("Code",
    fontName="Courier", fontSize=8.5,
    textColor=HexColor("#2D3A5A"),
    backColor=HexColor("#EEF2FA"),
    leading=12, spaceAfter=4, leftIndent=10,
    rightIndent=10, borderPadding=5)

caption = S("Caption",
    fontName="Helvetica-Oblique", fontSize=8,
    textColor=MUTED, alignment=TA_CENTER, spaceAfter=6)

label = S("Label",
    fontName="Helvetica-Bold", fontSize=8.5,
    textColor=PRIMARY)

note = S("Note",
    fontName="Helvetica-Oblique", fontSize=8.5,
    textColor=MUTED, spaceAfter=4)

# ─── Helper builders ──────────────────────────────────────────────────────────
def hr(color=BORDER, thickness=0.8):
    return HRFlowable(width="100%", thickness=thickness, color=color, spaceAfter=6, spaceBefore=2)

def section_title(text):
    return [Spacer(1, 0.1*cm), Paragraph(text, h1), hr(PRIMARY, 1.5)]

def sub_title(text):
    return [Paragraph(text, h2)]

def sub3(text):
    return [Paragraph(text, h3)]

def para(text):
    return Paragraph(text, body)

def bul(text):
    return Paragraph(f"<bullet>&bull;</bullet> {text}", bullet)

def sp(n=0.3):
    return Spacer(1, n * cm)

def styled_table(data, col_widths, header_bg=PRIMARY, stripe=True):
    t = Table(data, colWidths=col_widths, repeatRows=1)
    style = [
        ("BACKGROUND",   (0,0), (-1,0), header_bg),
        ("TEXTCOLOR",    (0,0), (-1,0), WHITE),
        ("FONTNAME",     (0,0), (-1,0), "Helvetica-Bold"),
        ("FONTSIZE",     (0,0), (-1,0), 8.5),
        ("ALIGN",        (0,0), (-1,0), "CENTER"),
        ("BOTTOMPADDING",(0,0), (-1,0), 7),
        ("TOPPADDING",   (0,0), (-1,0), 7),
        ("FONTNAME",     (0,1), (-1,-1), "Helvetica"),
        ("FONTSIZE",     (0,1), (-1,-1), 8.5),
        ("ALIGN",        (0,1), (-1,-1), "LEFT"),
        ("VALIGN",       (0,0), (-1,-1), "MIDDLE"),
        ("TOPPADDING",   (0,1), (-1,-1), 5),
        ("BOTTOMPADDING",(0,1), (-1,-1), 5),
        ("LEFTPADDING",  (0,0), (-1,-1), 8),
        ("RIGHTPADDING", (0,0), (-1,-1), 8),
        ("GRID",         (0,0), (-1,-1), 0.4, BORDER),
        ("ROWBACKGROUNDS",(0,1),(-1,-1), [WHITE, LIGHT_BG] if stripe else [WHITE]),
        ("ROUNDEDCORNERS", [3]),
    ]
    t.setStyle(TableStyle(style))
    return t

def info_box(text, bg=ACCENT, border=SECONDARY):
    data = [[Paragraph(text, S("IB", fontName="Helvetica", fontSize=9.5, textColor=DARK, leading=14))]]
    t = Table(data, colWidths=[PAGE_W - 2*MARGIN])
    t.setStyle(TableStyle([
        ("BACKGROUND",    (0,0), (-1,-1), bg),
        ("BOX",           (0,0), (-1,-1), 1, border),
        ("TOPPADDING",    (0,0), (-1,-1), 8),
        ("BOTTOMPADDING", (0,0), (-1,-1), 8),
        ("LEFTPADDING",   (0,0), (-1,-1), 12),
        ("RIGHTPADDING",  (0,0), (-1,-1), 12),
    ]))
    return t

# ─── Cover page ───────────────────────────────────────────────────────────────
def cover_page():
    elems = []
    # Blue background block drawn via a Table trick
    cover_data = [[""]]
    cover_table = Table(cover_data, colWidths=[PAGE_W - 2*MARGIN], rowHeights=[9*cm])
    cover_table.setStyle(TableStyle([
        ("BACKGROUND", (0,0), (-1,-1), PRIMARY),
        ("LEFTPADDING",  (0,0), (-1,-1), 0),
        ("RIGHTPADDING", (0,0), (-1,-1), 0),
    ]))
    elems.append(sp(1.5))
    elems.append(cover_table)
    elems.append(sp(-9.5))  # overlap text on top

    elems.append(sp(1.8))
    elems.append(Paragraph("InsureNext360", title_style))
    elems.append(Paragraph("Enterprise Insurance Platform", subtitle_style))
    elems.append(sp(0.3))
    elems.append(Paragraph("Full Project Documentation", cover_body))
    elems.append(sp(5.5))

    meta = [
        ["Version", "1.0"],
        ["Generated", datetime.date.today().strftime("%B %d, %Y")],
        ["Classification", "Confidential"],
        ["Architecture", "Microservices (Spring Boot + React)"],
    ]
    mt = Table(meta, colWidths=[4*cm, PAGE_W - 2*MARGIN - 4*cm])
    mt.setStyle(TableStyle([
        ("FONTNAME",     (0,0), (0,-1), "Helvetica-Bold"),
        ("FONTNAME",     (1,0), (1,-1), "Helvetica"),
        ("FONTSIZE",     (0,0), (-1,-1), 9.5),
        ("TEXTCOLOR",    (0,0), (-1,-1), DARK),
        ("ROWBACKGROUNDS",(0,0),(-1,-1), [WHITE, LIGHT_BG]),
        ("TOPPADDING",   (0,0), (-1,-1), 6),
        ("BOTTOMPADDING",(0,0), (-1,-1), 6),
        ("LEFTPADDING",  (0,0), (-1,-1), 10),
        ("GRID",         (0,0), (-1,-1), 0.4, BORDER),
    ]))
    elems.append(mt)
    elems.append(PageBreak())
    return elems

# ─── TOC page ─────────────────────────────────────────────────────────────────
def toc_page():
    elems = []
    elems += section_title("Table of Contents")
    toc = [
        ("1.", "Project Overview", "3"),
        ("2.", "System Architecture", "4"),
        ("3.", "Technology Stack", "5"),
        ("4.", "User Roles & Permissions", "6"),
        ("5.", "Frontend — Pages & Components", "7"),
        ("6.", "Backend Microservices", "9"),
        ("7.", "Database Schema", "14"),
        ("8.", "API Reference", "16"),
        ("9.", "Authentication & Security", "19"),
        ("10.", "Core Business Workflows", "21"),
        ("11.", "Notifications System", "24"),
        ("12.", "Compliance & Audit", "25"),
        ("13.", "Deployment & Infrastructure", "26"),
        ("14.", "Configuration Reference", "27"),
    ]
    toc_s = S("TOC", fontName="Helvetica", fontSize=10, textColor=DARK,
              leading=18, leftIndent=10)
    toc_n = S("TOCN", fontName="Helvetica-Bold", fontSize=10, textColor=PRIMARY)
    for num, title, pg in toc:
        row_text = f'<font name="Helvetica-Bold" color="#395886">{num}</font>  {title}'
        elems.append(Paragraph(row_text, toc_s))
    elems.append(PageBreak())
    return elems

# ─── 1. Project Overview ──────────────────────────────────────────────────────
def section_overview():
    elems = []
    elems += section_title("1. Project Overview")
    elems.append(para(
        "InsureNext360 is a full-stack, production-grade <b>Enterprise Insurance Management Platform</b> "
        "designed to handle the complete lifecycle of insurance operations — from customer onboarding "
        "and KYC verification, through policy issuance and underwriting, claims processing, "
        "payment collection, and regulatory compliance reporting."
    ))
    elems.append(sp())
    elems.append(info_box(
        "<b>Platform Mission:</b> Provide a unified, role-aware digital workspace for every stakeholder "
        "in the insurance value chain — policyholders, agents, underwriters, claims adjusters, "
        "compliance officers, and system administrators — with strict security and audit controls."
    ))
    elems.append(sp())
    elems += sub_title("1.1 Key Highlights")
    highlights = [
        ("Microservices Architecture", "9 independent Spring Boot services, each with its own MySQL database, enabling independent scaling and deployment."),
        ("Role-Based Access Control", "Six distinct user roles with granular, enforced permissions across all operations."),
        ("Four-Eyes Principle", "Underwriter approvals and claims adjudication enforce dual-control — the creator cannot be the approver."),
        ("Full Audit Trail", "Every user action is logged with timestamp, IP address, and context for compliance and forensic analysis."),
        ("KYC Verification Workflow", "End-to-end document upload, verification, and status tracking for customer identity compliance."),
        ("Multi-Channel Notifications", "28+ automated notification categories triggered by business events, delivered via email and in-app channels."),
        ("Regulatory Compliance", "Built-in report generation for IRDAI quarterly/annual submissions, GDPR compliance, and claims analysis."),
        ("Containerised Deployment", "Full Docker Compose setup with health checks, named volumes, and bridge networking for local and cloud deployment."),
    ]
    for title_h, desc in highlights:
        elems.append(bul(f"<b>{title_h}:</b> {desc}"))
    elems.append(sp())
    elems.append(PageBreak())
    return elems

# ─── 2. Architecture ──────────────────────────────────────────────────────────
def section_architecture():
    elems = []
    elems += section_title("2. System Architecture")
    elems.append(para(
        "InsureNext360 follows a <b>microservices architecture</b> pattern. The React frontend communicates "
        "exclusively through an API Gateway (Spring Cloud Gateway) which routes requests to the appropriate "
        "backend service. All services register themselves with a Eureka Service Discovery server, "
        "enabling dynamic routing and load balancing."
    ))
    elems.append(sp())
    elems += sub_title("2.1 High-Level Architecture")

    arch_data = [
        ["Layer", "Component", "Port", "Responsibility"],
        ["Frontend",      "React 18 SPA",         "3000",  "User interface, routing, state management"],
        ["Gateway",       "API Gateway",           "8080",  "Request routing, rate limiting, CORS"],
        ["Discovery",     "Eureka Server",         "8761",  "Service registry & health monitoring"],
        ["Auth",          "Auth Service",          "8081",  "JWT auth, users, roles, audit logging"],
        ["Customers",     "Customer Service",      "8082",  "Profiles, KYC documents & verification"],
        ["Policies",      "Policy Service",        "8083",  "Policy CRUD, lifecycle, underwriting"],
        ["Claims",        "Claims Service",        "8084",  "Claim submission, review, settlement"],
        ["Payments",      "Payment Service",       "8085",  "Invoices, payments, refunds"],
        ["Notifications", "Notification Service",  "8086",  "Email & in-app notification dispatch"],
        ["Compliance",    "Compliance Service",    "8087",  "Regulatory reports, audit summaries"],
        ["Analytics",     "Analytics Service",     "8088",  "KPI dashboards, trend data, metrics"],
        ["Database",      "MySQL 8.0",             "3306",  "Separate schema per service"],
    ]
    col_w = [3.2*cm, 4.0*cm, 1.8*cm, PAGE_W - 2*MARGIN - 9.0*cm]
    elems.append(styled_table(arch_data, col_w))
    elems.append(sp())

    elems += sub_title("2.2 Request Flow")
    steps = [
        "Browser → React SPA (localhost:3000)",
        "React → API Gateway (port 8080) with JWT Bearer token in Authorization header",
        "Gateway validates token & routes to target microservice via Eureka lookup",
        "Service processes request, applies role-based authorisation (@PreAuthorize)",
        "Service queries its own MySQL database via Spring Data JPA",
        "Cross-service calls use Feign clients with JWT propagation",
        "Response returned → React updates UI state",
        "Notification Service triggered asynchronously for business events",
    ]
    for i, step in enumerate(steps, 1):
        elems.append(bul(f"<b>Step {i}:</b> {step}"))

    elems.append(sp())
    elems += sub_title("2.3 Database Per Service")
    elems.append(para(
        "Each microservice owns its data in a dedicated MySQL schema. There are no cross-service "
        "joins — inter-service data is accessed via REST Feign clients. This ensures bounded "
        "contexts and independent schema evolution."
    ))
    db_data = [
        ["Service",       "Database Name"],
        ["Auth",          "insurenext360_auth"],
        ["Customer",      "insurenext360_customer"],
        ["Policy",        "insurenext360_policy"],
        ["Claims",        "insurenext360_claims"],
        ["Payment",       "insurenext360_payment"],
        ["Notification",  "insurenext360_notification"],
        ["Compliance",    "insurenext360_compliance"],
    ]
    elems.append(styled_table(db_data, [5*cm, PAGE_W - 2*MARGIN - 5*cm]))
    elems.append(PageBreak())
    return elems

# ─── 3. Tech Stack ────────────────────────────────────────────────────────────
def section_tech():
    elems = []
    elems += section_title("3. Technology Stack")

    elems += sub_title("3.1 Frontend")
    fe = [
        ["Library / Tool",      "Version",  "Purpose"],
        ["React",               "18.2.0",   "Core UI framework (hooks, context API)"],
        ["React Router",        "6.20.0",   "Client-side routing & protected routes"],
        ["Axios",               "1.6.0",    "HTTP client with request/response interceptors"],
        ["Recharts",            "2.10.0",   "Data visualisation (charts, graphs, KPIs)"],
        ["Lucide React",        "0.294.0",  "Icon library"],
        ["React Hot Toast",     "2.4.1",    "Toast notification system"],
        ["date-fns",            "2.30.0",   "Date formatting & manipulation utilities"],
        ["React Scripts",       "5.0.1",    "CRA build toolchain (Webpack, Babel)"],
        ["Nginx",               "latest",   "Static file serving in Docker container"],
    ]
    elems.append(styled_table(fe, [4.5*cm, 2.5*cm, PAGE_W - 2*MARGIN - 7.0*cm]))
    elems.append(sp())

    elems += sub_title("3.2 Backend")
    be = [
        ["Library / Tool",       "Version",     "Purpose"],
        ["Java",                 "17+",         "Primary backend language"],
        ["Spring Boot",          "3.x",         "Microservice framework"],
        ["Spring Cloud Gateway", "2023.x",      "API Gateway & routing"],
        ["Netflix Eureka",       "Spring Cloud","Service registry & discovery"],
        ["Spring Security",      "6.x",         "JWT authentication & authorisation"],
        ["Spring Data JPA",      "3.x",         "ORM & database access"],
        ["OpenFeign",            "Spring Cloud","Declarative REST clients for inter-service calls"],
        ["MySQL Connector/J",    "8.0",         "JDBC driver for MySQL"],
        ["JWT (jjwt)",           "0.11.x",      "Token generation & validation"],
        ["Lombok",               "1.18.x",      "Boilerplate code reduction"],
        ["SpringDoc OpenAPI",    "2.x",         "Swagger UI auto-generation"],
        ["Maven",                "3.8+",        "Build & dependency management"],
    ]
    elems.append(styled_table(be, [4.5*cm, 3.0*cm, PAGE_W - 2*MARGIN - 7.5*cm]))
    elems.append(sp())

    elems += sub_title("3.3 Infrastructure")
    infra = [
        ["Component",   "Technology",  "Notes"],
        ["Database",    "MySQL 8.0",   "7 schemas (one per service)"],
        ["Containers",  "Docker",      "Dockerfile per service + Nginx for frontend"],
        ["Orchestration","Docker Compose","Single command full-stack startup"],
        ["Networking",  "Bridge Network","All containers on private bridge, gateway exposed"],
        ["Volumes",     "Named Volumes","mysql_data persists across container restarts"],
    ]
    elems.append(styled_table(infra, [3.5*cm, 3.5*cm, PAGE_W - 2*MARGIN - 7.0*cm]))
    elems.append(PageBreak())
    return elems

# ─── 4. Roles & Permissions ───────────────────────────────────────────────────
def section_roles():
    elems = []
    elems += section_title("4. User Roles & Permissions")
    elems.append(para(
        "InsureNext360 uses <b>Role-Based Access Control (RBAC)</b>. Each user has exactly one role "
        "assigned at creation. Roles are enforced both in the React frontend (conditional rendering) "
        "and in every Spring Boot service via <b>@PreAuthorize</b> annotations."
    ))
    elems.append(sp())

    roles = [
        ["Role",                "Abbreviation",  "Registration",     "Key Responsibilities"],
        ["Administrator",       "ADMIN",         "By system only",   "Full system access; appoint staff; manage users; view all data; toggle user status"],
        ["Agent",               "AGENT",         "Admin appoints",   "Onboard customers; create policies; assist with claims; view own portfolio"],
        ["Policyholder",        "POLICYHOLDER",  "Self-register",    "View own policies; submit claims; make payments; update profile & KYC"],
        ["Underwriter",         "UNDERWRITER",   "Admin appoints",   "Approve/reject Health & Life policies; risk assessment; four-eyes enforcement"],
        ["Claims Adjuster",     "CLAIMS_ADJUSTER","Admin appoints",  "Review claims; request documents; approve/reject; create settlements; four-eyes enforcement"],
        ["Compliance Officer",  "COMPLIANCE_OFFICER","Admin appoints","Generate regulatory reports; review audit logs; submit & archive compliance reports"],
    ]
    elems.append(styled_table(roles, [3.0*cm, 3.2*cm, 3.0*cm, PAGE_W - 2*MARGIN - 9.2*cm]))
    elems.append(sp())

    elems += sub_title("4.1 Four-Eyes Principle")
    elems.append(info_box(
        "<b>Four-Eyes Principle:</b> For high-risk operations, the person who initiates an action "
        "cannot be the same person who approves it. This is enforced in two places:<br/>"
        "<br/>"
        "• <b>Policy Approval:</b> The underwriter who approves a policy cannot be the user (agent/admin) "
        "who created it. Tracked via <i>createdByUserId</i> vs <i>approvedByUnderwriterId</i>.<br/>"
        "• <b>Claims Adjudication:</b> The adjuster who approves/rejects a claim cannot be the user "
        "who submitted it. Tracked via <i>submittedByUserId</i> vs <i>assignedAdjusterId</i>.",
        bg=HexColor("#FFF7ED"), border=ORANGE
    ))
    elems.append(sp())

    elems += sub_title("4.2 Account Status Lifecycle")
    statuses = [
        ["Status",                  "Trigger",                              "Effect"],
        ["PENDING_PASSWORD_CHANGE", "Staff account created by Admin",       "User must change temp password on first login"],
        ["ACTIVE",                  "Password changed successfully",        "Full access to role-assigned features"],
        ["DISABLED",                "Admin toggles status off",             "Login blocked; existing sessions invalidated"],
    ]
    elems.append(styled_table(statuses, [4.5*cm, 5.5*cm, PAGE_W - 2*MARGIN - 10.0*cm]))
    elems.append(PageBreak())
    return elems

# ─── 5. Frontend Pages ────────────────────────────────────────────────────────
def section_frontend():
    elems = []
    elems += section_title("5. Frontend — Pages & Components")
    elems.append(para(
        "The frontend is a React 18 Single-Page Application (SPA) served on port 3000. "
        "Navigation is handled by React Router v6 with protected routes that guard each "
        "path based on the user's role. All state is held in React Context (AuthContext)."
    ))
    elems.append(sp())

    elems += sub_title("5.1 Page Inventory")
    pages = [
        ["Route",               "Component",                     "Roles",                 "Description"],
        ["/login",              "LoginPage.js",                  "Public",                "JWT login form with credential validation"],
        ["/register",           "RegisterPage.js",               "Public",                "Policyholder self-registration"],
        ["/change-password",    "ChangePasswordPage.js",         "Force (first login)",   "Mandatory password reset for new staff"],
        ["/dashboard",          "DashboardRouter.js",            "All authenticated",     "Routes to role-specific dashboard"],
        ["/dashboard (admin)",  "AdminDashboard.js",             "ADMIN",                 "System KPIs, user stats, quick actions"],
        ["/dashboard (agent)",  "AgentDashboard.js",             "AGENT",                 "Customer pipeline, policy overview"],
        ["/dashboard (ph)",     "PolicyholderDashboard.js",      "POLICYHOLDER",          "Own policies, claims summary, payment status"],
        ["/dashboard (uw)",     "UnderwriterDashboard.js",       "UNDERWRITER",           "Policies pending underwriter approval"],
        ["/dashboard (adj)",    "ClaimsAdjusterDashboard.js",    "CLAIMS_ADJUSTER",       "Claims queue, settlement actions"],
        ["/dashboard (comp)",   "ComplianceOfficerDashboard.js", "COMPLIANCE_OFFICER",    "Reports overview, pending actions"],
        ["/customers",          "CustomersPage.js",              "Admin, Agent, UW, Adj", "Customer list, KYC management"],
        ["/policies",           "PoliciesPage.js",               "All except Compliance", "Policy CRUD, lifecycle, underwriting"],
        ["/claims",             "ClaimsPage.js",                 "All except Compliance", "Claim submission, review, settlement"],
        ["/payments",           "PaymentsPage.js",               "Admin, Agent, PH",      "Invoices, payment history, refunds"],
        ["/notifications",      "NotificationsPage.js",          "All",                   "In-app & email notification list"],
        ["/compliance",         "CompliancePage.js",             "Admin, Compliance",     "Report generation & regulatory submission"],
        ["/analytics",          "AnalyticsPage.js",              "Admin, Agent, UW",      "KPI charts and trend analysis"],
        ["/audit-logs",         "AuditLogsPage.js",              "Admin, Compliance",     "Full audit trail with filters"],
        ["/profile",            "ProfilePage.js",                "All",                   "Profile update, password management"],
    ]
    elems.append(styled_table(pages, [3.0*cm, 4.0*cm, 3.5*cm, PAGE_W - 2*MARGIN - 10.5*cm]))
    elems.append(sp())

    elems += sub_title("5.2 Layout Shell")
    elems.append(para(
        "All authenticated pages are wrapped in <b>Layout.js</b> which provides:"
    ))
    layout_items = [
        "Collapsible <b>sidebar navigation</b> — role-filtered menu items",
        "<b>Topbar</b> with notification bell, settings, and current role badge",
        "<b>Main content area</b> for page rendering",
        "User card at sidebar bottom with name, role, and sign-out button",
    ]
    for item in layout_items:
        elems.append(bul(item))
    elems.append(sp())

    elems += sub_title("5.3 Auth Context & API Client")
    elems.append(para(
        "<b>AuthContext.js</b> manages global authentication state. It stores the JWT token "
        "in localStorage, decodes user claims (role, userId, username), and exposes login/logout "
        "helpers. <b>api.js</b> is an Axios instance with request interceptors that automatically "
        "attach the Bearer token and user ID headers to every outgoing request, and response "
        "interceptors that trigger automatic logout on 401 (token expired)."
    ))
    elems.append(sp())

    elems += sub_title("5.4 API Communication Pattern")
    api_routes = [
        ["Traffic Type",        "Target",               "Notes"],
        ["Authentication",      "Direct: port 8081",    "Bypasses gateway to avoid Eureka startup dependency"],
        ["Claims operations",   "Direct: port 8084",    "Direct for CORS bypass in some environments"],
        ["Compliance reports",  "Direct: port 8087",    "Direct for CORS bypass"],
        ["All other API calls", "Gateway: port 8080",   "Standard path through API Gateway with JWT validation"],
    ]
    elems.append(styled_table(api_routes, [4.0*cm, 4.0*cm, PAGE_W - 2*MARGIN - 8.0*cm]))
    elems.append(PageBreak())
    return elems

# ─── 6. Backend Services ──────────────────────────────────────────────────────
def section_backend():
    elems = []
    elems += section_title("6. Backend Microservices")
    elems.append(para(
        "Each microservice is an independent Spring Boot application. They follow a consistent "
        "internal structure: Controller → Service → Repository → Entity, with DTO objects for "
        "request/response mapping and a GlobalExceptionHandler for uniform error responses."
    ))
    elems.append(sp())

    # 6.1 Auth
    elems += sub_title("6.1 Auth Service  (Port 8081)")
    elems.append(para(
        "Handles user lifecycle, JWT issuance, role management, and audit logging. "
        "Acts as the identity provider for the entire platform."
    ))
    auth_endpoints = [
        ["Method", "Endpoint",                                     "Access",    "Description"],
        ["POST",   "/api/auth/login",                              "Public",    "Authenticate and receive JWT token"],
        ["POST",   "/api/auth/register",                           "Public",    "Policyholder self-registration"],
        ["POST",   "/api/auth/admin/appoint-staff",                "ADMIN",     "Create staff with temp password"],
        ["POST",   "/api/auth/admin/users/{id}/regenerate-credentials","ADMIN", "Reset temp password for staff"],
        ["PUT",    "/api/auth/change-password",                    "Auth",      "Force password change (first login)"],
        ["GET",    "/api/auth/admin/users",                        "ADMIN",     "List all system users"],
        ["GET",    "/api/auth/admin/users/role/{role}",            "ADMIN",     "Filter users by role"],
        ["PUT",    "/api/auth/admin/users/{id}/toggle-status",     "ADMIN",     "Enable or disable a user account"],
        ["GET",    "/api/auth/audit-logs",                         "Admin/Comp","Retrieve paginated audit trail"],
    ]
    elems.append(styled_table(auth_endpoints, [1.5*cm, 5.8*cm, 2.2*cm, PAGE_W - 2*MARGIN - 9.5*cm]))
    elems.append(sp())

    # 6.2 Customer
    elems += sub_title("6.2 Customer Service  (Port 8082)")
    elems.append(para("Manages customer profiles and the KYC document verification workflow."))
    cust_endpoints = [
        ["Method", "Endpoint",                         "Description"],
        ["POST",   "/api/customers",                   "Create a new customer profile"],
        ["GET",    "/api/customers/{id}",              "Retrieve customer by customer ID"],
        ["GET",    "/api/customers/user/{userId}",     "Retrieve customer by linked user ID"],
        ["PUT",    "/api/customers/{id}",              "Update customer profile fields"],
        ["POST",   "/api/customers/{id}/kyc/upload",  "Upload KYC document (multipart/form-data)"],
        ["PUT",    "/api/customers/{id}/kyc/status",  "Update KYC verification status"],
        ["GET",    "/api/customers",                  "List all customers (admin/agent)"],
    ]
    elems.append(styled_table(cust_endpoints, [1.5*cm, 5.0*cm, PAGE_W - 2*MARGIN - 6.5*cm]))
    elems.append(sp())

    # KYC workflow
    elems.append(info_box(
        "<b>KYC Status Workflow:</b>  "
        "PENDING (profile created) → UPLOADED (document submitted by customer) → "
        "VERIFIED (approved by agent/admin) or REJECTED (failed verification). "
        "Policies can only be purchased once KYC status is VERIFIED.",
        bg=HexColor("#F0FDF4"), border=GREEN
    ))
    elems.append(sp())

    # 6.3 Policy
    elems += sub_title("6.3 Policy Service  (Port 8083)")
    elems.append(para(
        "Core policy management service supporting the full policy lifecycle from creation "
        "to expiry or cancellation, including underwriting workflows."
    ))
    pol_types = [
        ["Policy Type",          "Auto-Approved?", "Coverage Example",    "Premium Frequencies"],
        ["HEALTH_INSURANCE",     "No (UW required)","Medical expenses",   "Monthly, Quarterly, Half-Yearly, Annually"],
        ["LIFE_INSURANCE",       "No (UW required)","Death benefit",      "Monthly, Quarterly, Half-Yearly, Annually"],
        ["VEHICLE_INSURANCE",    "Yes",             "Vehicle damage",     "Monthly, Quarterly, Half-Yearly, Annually"],
        ["TRAVEL_INSURANCE",     "Yes",             "Trip cancellation",  "Monthly, Quarterly, Half-Yearly, Annually"],
    ]
    elems.append(styled_table(pol_types, [3.5*cm, 3.0*cm, 3.5*cm, PAGE_W - 2*MARGIN - 10.0*cm]))
    elems.append(sp())

    pol_statuses = [
        ["Status",          "Meaning"],
        ["DRAFT",           "Policy created; awaiting underwriter submission or direct activation (non-UW types)"],
        ["PENDING_REVIEW",  "Submitted to underwriter queue for approval"],
        ["PENDING_PAYMENT", "Underwriter approved; waiting for premium payment"],
        ["ACTIVE",          "Payment confirmed; policy is in force"],
        ["EXPIRED",         "Policy end date passed without renewal"],
        ["CANCELLED",       "Cancelled by policyholder, admin, or rejected by underwriter"],
        ["SUSPENDED",       "Temporarily suspended pending investigation"],
        ["UNDER_REVIEW",    "Under secondary compliance review"],
    ]
    elems.append(Paragraph("Policy Status Reference:", h3))
    elems.append(styled_table(pol_statuses, [3.5*cm, PAGE_W - 2*MARGIN - 3.5*cm]))
    elems.append(sp())

    pol_endpoints = [
        ["Method", "Endpoint",                         "Description"],
        ["GET",    "/api/policies/types",              "Retrieve available policy types"],
        ["POST",   "/api/policies",                    "Create new policy"],
        ["GET",    "/api/policies/{id}",               "Get policy by ID"],
        ["GET",    "/api/policies/customer/{id}",      "Get all policies for a customer"],
        ["PUT",    "/api/policies/{id}",               "Update policy fields"],
        ["PUT",    "/api/policies/{id}/submit-review", "Submit to underwriter for review"],
        ["PUT",    "/api/policies/{id}/approve",       "Underwriter approves policy"],
        ["PUT",    "/api/policies/{id}/reject",        "Underwriter rejects policy"],
        ["PUT",    "/api/policies/{id}/activate",      "Activate policy after payment"],
        ["PUT",    "/api/policies/{id}/renew",         "Renew an expiring/expired policy"],
        ["PUT",    "/api/policies/{id}/cancel",        "Cancel a policy"],
    ]
    elems.append(Paragraph("Policy Service Endpoints:", h3))
    elems.append(styled_table(pol_endpoints, [1.5*cm, 5.0*cm, PAGE_W - 2*MARGIN - 6.5*cm]))
    elems.append(PageBreak())

    # 6.4 Claims
    elems += sub_title("6.4 Claims Service  (Port 8084)")
    elems.append(para(
        "Manages the complete claims lifecycle from submission through investigation, "
        "adjudication, and final settlement. Supports soft-deletes for immutable audit trails."
    ))
    claim_types = [
        ["Claim Type",       "Claim Type (cont.)", ],
        ["ACCIDENT",         "HEALTH"],
        ["THEFT",            "DEATH"],
        ["FIRE",             "PROPERTY_DAMAGE"],
        ["NATURAL_DISASTER", "LIABILITY"],
        ["TRAVEL",           "OTHER"],
    ]
    elems.append(Paragraph("Supported Claim Types:", h3))
    ct = Table(claim_types, colWidths=[(PAGE_W - 2*MARGIN)/2, (PAGE_W - 2*MARGIN)/2])
    ct.setStyle(TableStyle([
        ("BACKGROUND",    (0,0), (-1,0), SECONDARY),
        ("TEXTCOLOR",     (0,0), (-1,0), WHITE),
        ("FONTNAME",      (0,0), (-1,0), "Helvetica-Bold"),
        ("FONTNAME",      (0,1), (-1,-1), "Helvetica"),
        ("FONTSIZE",      (0,0), (-1,-1), 9),
        ("TOPPADDING",    (0,0), (-1,-1), 5),
        ("BOTTOMPADDING", (0,0), (-1,-1), 5),
        ("LEFTPADDING",   (0,0), (-1,-1), 10),
        ("GRID",          (0,0), (-1,-1), 0.4, BORDER),
        ("ROWBACKGROUNDS",(0,1),(-1,-1), [WHITE, LIGHT_BG]),
    ]))
    elems.append(ct)
    elems.append(sp())

    claim_statuses = [
        ["Status",              "Description"],
        ["SUBMITTED",           "Claim filed by policyholder or agent"],
        ["UNDER_REVIEW",        "Assigned adjuster is investigating"],
        ["DOCUMENTS_REQUIRED",  "Adjuster has requested additional documentation"],
        ["APPROVED",            "Adjuster approved the claim"],
        ["REJECTED",            "Adjuster rejected the claim (reason recorded)"],
        ["SETTLED",             "Payment settlement created and disbursed"],
        ["CLOSED",              "Claim fully resolved and archived"],
    ]
    elems.append(Paragraph("Claim Status Reference:", h3))
    elems.append(styled_table(claim_statuses, [3.5*cm, PAGE_W - 2*MARGIN - 3.5*cm]))
    elems.append(sp())

    claims_endpoints = [
        ["Method", "Endpoint",                           "Description"],
        ["POST",   "/api/claims",                        "Submit a new claim"],
        ["POST",   "/api/claims/{id}/document",          "Upload supporting document"],
        ["GET",    "/api/claims/{id}",                   "Get claim by ID"],
        ["GET",    "/api/claims/customer/{id}",          "Get all claims for a customer"],
        ["GET",    "/api/claims",                        "List all claims (admin/adjuster)"],
        ["PUT",    "/api/claims/{id}",                   "Update claim status or details"],
        ["DELETE", "/api/claims/{id}",                   "Soft-delete a claim (admin only)"],
        ["POST",   "/api/claims/settlements",            "Create a settlement record"],
        ["GET",    "/api/claims/settlements/claim/{id}", "Get settlement for a claim"],
    ]
    elems.append(Paragraph("Claims Service Endpoints:", h3))
    elems.append(styled_table(claims_endpoints, [1.5*cm, 5.0*cm, PAGE_W - 2*MARGIN - 6.5*cm]))
    elems.append(sp())

    # 6.5 Payment
    elems += sub_title("6.5 Payment Service  (Port 8085)")
    elems.append(para("Handles invoice generation, premium payment collection, and refund processing."))
    pay_methods = [
        ["Payment Methods",  "Payment Statuses"],
        ["ONLINE_BANKING",   "PENDING"],
        ["CREDIT_CARD",      "SUCCESS"],
        ["DEBIT_CARD",       "FAILED"],
        ["UPI",              "REFUNDED"],
        ["NEFT",             "CANCELLED"],
        ["RTGS",             ""],
        ["CHEQUE",           ""],
        ["CASH",             ""],
    ]
    pm = Table(pay_methods, colWidths=[(PAGE_W - 2*MARGIN)/2, (PAGE_W - 2*MARGIN)/2])
    pm.setStyle(TableStyle([
        ("BACKGROUND",    (0,0), (-1,0), SECONDARY),
        ("TEXTCOLOR",     (0,0), (-1,0), WHITE),
        ("FONTNAME",      (0,0), (-1,0), "Helvetica-Bold"),
        ("FONTNAME",      (0,1), (-1,-1), "Helvetica"),
        ("FONTSIZE",      (0,0), (-1,-1), 9),
        ("TOPPADDING",    (0,0), (-1,-1), 5),
        ("BOTTOMPADDING", (0,0), (-1,-1), 5),
        ("LEFTPADDING",   (0,0), (-1,-1), 10),
        ("GRID",          (0,0), (-1,-1), 0.4, BORDER),
        ("ROWBACKGROUNDS",(0,1),(-1,-1), [WHITE, LIGHT_BG]),
    ]))
    elems.append(pm)
    elems.append(sp())

    pay_endpoints = [
        ["Method", "Endpoint",                              "Description"],
        ["POST",   "/api/payments/invoices",                "Generate a premium invoice"],
        ["GET",    "/api/payments/invoices/{id}",           "Get invoice by ID"],
        ["GET",    "/api/payments/invoices/customer/{id}",  "List all invoices for a customer"],
        ["POST",   "/api/payments",                         "Record a payment against an invoice"],
        ["GET",    "/api/payments/{id}",                    "Get payment by ID"],
        ["GET",    "/api/payments/customer/{id}",           "Payment history for a customer"],
        ["PUT",    "/api/payments/{id}/refund",             "Process a payment refund"],
    ]
    elems.append(styled_table(pay_endpoints, [1.5*cm, 5.5*cm, PAGE_W - 2*MARGIN - 7.0*cm]))
    elems.append(PageBreak())
    return elems

# ─── 7. Database Schema ───────────────────────────────────────────────────────
def section_db():
    elems = []
    elems += section_title("7. Database Schema")
    elems.append(para(
        "Each service maintains its own MySQL schema. The following tables describe the "
        "primary entities and their most important fields."
    ))
    elems.append(sp())

    elems += sub_title("7.1 Auth Service — users table")
    users_fields = [
        ["Field",                   "Type",          "Notes"],
        ["id",                      "BIGINT (PK)",   "Auto-generated primary key"],
        ["username",                "VARCHAR",       "Unique login identifier"],
        ["password",                "VARCHAR",       "BCrypt-hashed password"],
        ["email",                   "VARCHAR",       "Unique email address"],
        ["full_name",               "VARCHAR",       "Display name"],
        ["role",                    "ENUM",          "ADMIN, AGENT, POLICYHOLDER, UNDERWRITER, CLAIMS_ADJUSTER, COMPLIANCE_OFFICER"],
        ["account_status",          "ENUM",          "PENDING_PASSWORD_CHANGE, ACTIVE, DISABLED"],
        ["enabled",                 "BOOLEAN",       "Spring Security enabled flag"],
        ["temp_password_expires_at","TIMESTAMP",     "Expiry for auto-generated temp passwords"],
        ["phone",                   "VARCHAR",       "Optional contact number"],
        ["created_at",              "TIMESTAMP",     "Immutable creation timestamp"],
        ["updated_at",              "TIMESTAMP",     "Auto-updated on every change"],
    ]
    elems.append(styled_table(users_fields, [4.5*cm, 3.0*cm, PAGE_W - 2*MARGIN - 7.5*cm]))
    elems.append(sp())

    elems += sub_title("7.2 Customer Service — customers table")
    cust_fields = [
        ["Field",               "Type",         "Notes"],
        ["id",                  "BIGINT (PK)",  "Auto-generated"],
        ["user_id",             "BIGINT",       "FK reference to auth.users.id"],
        ["full_name",           "VARCHAR",      "Customer full name"],
        ["date_of_birth",       "DATE",         "Used for age verification"],
        ["email",               "VARCHAR",      "Contact email"],
        ["phone",               "VARCHAR",      "Contact phone"],
        ["address / city / state / pincode", "VARCHAR", "Physical address fields"],
        ["kyc_status",          "ENUM",         "PENDING, UPLOADED, VERIFIED, REJECTED"],
        ["kyc_document_type",   "VARCHAR",      "Aadhaar, PAN, Passport, etc."],
        ["kyc_document_number", "VARCHAR",      "Document identifier"],
        ["kyc_document_path",   "VARCHAR",      "Server file path to uploaded document"],
        ["created_at / updated_at", "TIMESTAMP", "Audit timestamps"],
    ]
    elems.append(styled_table(cust_fields, [4.5*cm, 3.0*cm, PAGE_W - 2*MARGIN - 7.5*cm]))
    elems.append(sp())

    elems += sub_title("7.3 Policy Service — policies table")
    pol_fields = [
        ["Field",                        "Type",         "Notes"],
        ["id",                           "BIGINT (PK)",  "Auto-generated"],
        ["policy_number",                "VARCHAR",      "Unique format: POL-<timestamp>"],
        ["customer_id",                  "BIGINT",       "FK to customer service"],
        ["agent_id",                     "BIGINT",       "FK to auth.users (creating agent)"],
        ["created_by_user_id",           "BIGINT",       "Four-Eyes: creator ID"],
        ["policy_type",                  "ENUM",         "HEALTH, LIFE, VEHICLE, TRAVEL"],
        ["coverage_amount",              "DECIMAL",      "Total coverage value"],
        ["premium_amount",               "DECIMAL",      "Premium charged"],
        ["premium_frequency",            "ENUM",         "MONTHLY, QUARTERLY, HALF_YEARLY, ANNUALLY"],
        ["start_date / end_date",        "DATE",         "Policy validity window"],
        ["status",                       "ENUM",         "DRAFT, PENDING_REVIEW, ACTIVE, etc."],
        ["underwriter_approval_signature","VARCHAR",     "Format: UW-{underwriterId}-{timestamp}"],
        ["approved_by_underwriter_id",   "BIGINT",       "Four-Eyes: approver ID"],
        ["rejection_reason",             "TEXT",         "Filled when status = CANCELLED"],
        ["created_at / updated_at",      "TIMESTAMP",    "Audit timestamps"],
    ]
    elems.append(styled_table(pol_fields, [5.0*cm, 2.5*cm, PAGE_W - 2*MARGIN - 7.5*cm]))
    elems.append(sp())

    elems += sub_title("7.4 Claims Service — claims & settlements tables")
    claim_fields = [
        ["Field",               "Type",         "Notes"],
        ["id",                  "BIGINT (PK)",  "Auto-generated"],
        ["claim_number",        "VARCHAR",      "Unique claim reference"],
        ["policy_id",           "BIGINT",       "FK to policy service"],
        ["customer_id",         "BIGINT",       "FK to customer service"],
        ["assigned_adjuster_id","BIGINT",       "Four-Eyes: adjuster who reviews"],
        ["submitted_by_user_id","BIGINT",       "Four-Eyes: submitter ID"],
        ["claim_type",          "ENUM",         "ACCIDENT, THEFT, FIRE, HEALTH, etc."],
        ["claim_date",          "DATE",         "Date of incident"],
        ["incident_description","TEXT",         "Detailed description"],
        ["document_path",       "VARCHAR",      "Path to uploaded evidence file"],
        ["amount_requested",    "DECIMAL",      "Amount the claimant is requesting"],
        ["status",              "ENUM",         "SUBMITTED, UNDER_REVIEW, APPROVED, etc."],
        ["rejection_reason",    "TEXT",         "Reason if rejected"],
        ["deleted_at",          "TIMESTAMP",    "Soft-delete timestamp (null = active)"],
        ["deleted_by",          "BIGINT",       "User ID who deleted (soft-delete audit)"],
        ["created_at / updated_at","TIMESTAMP", "Audit timestamps"],
    ]
    elems.append(styled_table(claim_fields, [4.5*cm, 2.5*cm, PAGE_W - 2*MARGIN - 7.0*cm]))
    elems.append(PageBreak())
    return elems

# ─── 8. API Reference ─────────────────────────────────────────────────────────
def section_api():
    elems = []
    elems += section_title("8. API Reference")
    elems.append(para(
        "All API calls (except auth) route through the API Gateway on port 8080. "
        "Every protected endpoint requires the header:"
    ))
    elems.append(Paragraph("Authorization: Bearer &lt;JWT_TOKEN&gt;", code))
    elems.append(sp(0.2))
    elems.append(para(
        "Additionally, the Axios client automatically attaches:"
    ))
    elems.append(bul("<b>X-User-Id</b>: The authenticated user's numeric ID"))
    elems.append(bul("<b>X-User-Role</b>: The authenticated user's role string"))
    elems.append(sp())

    elems += sub_title("8.1 Auth Endpoints (Port 8081 — Direct)")
    auth_ref = [
        ["Method", "Endpoint",               "Body / Params",                 "Response"],
        ["POST",   "/api/auth/login",         "{ username, password }",        "{ token, role, userId, mustChangePassword }"],
        ["POST",   "/api/auth/register",      "{ username, password, email, fullName, phone }","{ id, username, role }"],
        ["PUT",    "/api/auth/change-password","{ oldPassword, newPassword }",  "200 OK + new JWT token"],
        ["POST",   "/api/auth/admin/appoint-staff","{ username, email, fullName, role, phone }","{ tempPassword, userId }"],
        ["PUT",    "/api/auth/admin/users/{id}/toggle-status","—",             "200 OK"],
        ["GET",    "/api/auth/audit-logs",    "?page=0&size=50",               "Page<AuditLogDTO>"],
    ]
    elems.append(styled_table(auth_ref, [1.5*cm, 5.0*cm, 5.0*cm, PAGE_W - 2*MARGIN - 11.5*cm]))
    elems.append(sp())

    elems += sub_title("8.2 Notification Service (Port 8086)")
    notif_endpoints = [
        ["Method", "Endpoint",                       "Description"],
        ["POST",   "/api/notifications/send",         "Trigger email/in-app notification"],
        ["GET",    "/api/notifications/user/{userId}", "Get all notifications for user"],
        ["PUT",    "/api/notifications/{id}/read",    "Mark notification as read"],
        ["POST",   "/api/notifications/{id}/retry",   "Retry a failed email notification"],
        ["GET",    "/api/notifications",              "Admin: list all notifications"],
    ]
    elems.append(styled_table(notif_endpoints, [1.5*cm, 5.5*cm, PAGE_W - 2*MARGIN - 7.0*cm]))
    elems.append(sp())

    elems += sub_title("8.3 Compliance Service (Port 8087 — Direct)")
    comp_endpoints = [
        ["Method", "Endpoint",                        "Description"],
        ["POST",   "/api/compliance/reports",          "Generate a new compliance report"],
        ["GET",    "/api/compliance/reports",          "List all generated reports"],
        ["GET",    "/api/compliance/reports/{id}",     "Get report by ID"],
        ["GET",    "/api/compliance/reports/type/{t}", "Filter reports by type"],
        ["PUT",    "/api/compliance/reports/{id}/status","Update report status"],
    ]
    elems.append(styled_table(comp_endpoints, [1.5*cm, 5.5*cm, PAGE_W - 2*MARGIN - 7.0*cm]))
    elems.append(sp())

    elems += sub_title("8.4 Standard HTTP Status Codes Used")
    http_codes = [
        ["Code", "Meaning",              "When Returned"],
        ["200",  "OK",                   "Successful GET, PUT, DELETE"],
        ["201",  "Created",              "Successful POST (resource created)"],
        ["400",  "Bad Request",          "Validation failure or malformed request body"],
        ["401",  "Unauthorized",         "Missing, expired, or invalid JWT token"],
        ["403",  "Forbidden",            "Valid token but insufficient role/permission"],
        ["404",  "Not Found",            "Requested resource does not exist"],
        ["409",  "Conflict",             "Duplicate username/email on registration"],
        ["500",  "Internal Server Error","Unexpected backend failure"],
    ]
    elems.append(styled_table(http_codes, [1.5*cm, 3.5*cm, PAGE_W - 2*MARGIN - 5.0*cm]))
    elems.append(PageBreak())
    return elems

# ─── 9. Auth & Security ───────────────────────────────────────────────────────
def section_security():
    elems = []
    elems += section_title("9. Authentication & Security")

    elems += sub_title("9.1 JWT Authentication Flow")
    steps = [
        "User submits credentials (POST /api/auth/login)",
        "Auth service validates password against BCrypt hash",
        "On success, a JWT is signed using a server-side secret (HS256 algorithm)",
        "JWT payload contains: userId, username, role, email, issued-at, expiry",
        "Frontend stores the token in localStorage; AuthContext decodes and reads claims",
        "Every subsequent API request includes Authorization: Bearer <token>",
        "JwtAuthenticationFilter on each service validates the token before processing",
        "On 401, Axios interceptor calls logout() and redirects to /login",
    ]
    for i, step in enumerate(steps, 1):
        elems.append(bul(f"<b>{i}.</b> {step}"))
    elems.append(sp())

    elems += sub_title("9.2 Password Security")
    pass_items = [
        "<b>BCrypt</b> with default strength factor for all password hashes — plain-text passwords are never stored",
        "<b>Temporary passwords</b> for admin-appointed staff have an expiry timestamp (<i>temp_password_expires_at</i>)",
        "<b>Force password change</b>: first-login staff receive <i>mustChangePassword: true</i> in JWT response — frontend hard-redirects to /change-password",
        "<b>Old password verification</b> required before any password change is accepted",
    ]
    for item in pass_items:
        elems.append(bul(item))
    elems.append(sp())

    elems += sub_title("9.3 Role Enforcement")
    elems.append(para(
        "Every controller method annotated with <b>@PreAuthorize</b> checks the role from the JWT "
        "before execution. The React frontend additionally uses the role stored in AuthContext "
        "to hide UI elements and redirect unauthorised navigation attempts."
    ))
    enforce_data = [
        ["Annotation",                                             "Permitted Roles"],
        ['@PreAuthorize("hasRole(\'ADMIN\')")',                   "ADMIN only"],
        ['@PreAuthorize("hasRole(\'UNDERWRITER\')")',             "UNDERWRITER only"],
        ['@PreAuthorize("hasRole(\'CLAIMS_ADJUSTER\')")',         "CLAIMS_ADJUSTER only"],
        ['@PreAuthorize("hasAnyRole(\'ADMIN\',\'AGENT\')")',      "ADMIN or AGENT"],
        ['@PreAuthorize("hasAnyRole(\'ADMIN\',\'COMPLIANCE_OFFICER\')")', "ADMIN or COMPLIANCE_OFFICER"],
        ['@PreAuthorize("isAuthenticated()")',                    "Any valid JWT holder"],
    ]
    elems.append(styled_table(enforce_data, [8.0*cm, PAGE_W - 2*MARGIN - 8.0*cm]))
    elems.append(sp())

    elems += sub_title("9.4 CORS Configuration")
    elems.append(para(
        "Each Spring Boot service defines CORS rules independently. The typical configuration "
        "allows origins from <b>http://localhost:3000</b> (React dev server) and the production "
        "domain, with all standard HTTP methods and Authorization header permitted."
    ))
    elems.append(sp())

    elems += sub_title("9.5 Audit Logging")
    elems.append(para(
        "All significant user actions (login, logout, user creation, role change, password reset, "
        "policy approval, claim adjudication, report generation) are written to the <b>audit_logs</b> "
        "table in the auth database. Each log entry captures:"
    ))
    audit_fields = [
        "<b>userId</b> & <b>username</b> — who performed the action",
        "<b>action</b> — event code (e.g. USER_LOGIN, POLICY_APPROVED, CLAIM_REJECTED)",
        "<b>details</b> — human-readable description",
        "<b>ipAddress</b> — client IP for fraud detection",
        "<b>timestamp</b> — exact UTC time of the event",
    ]
    for field in audit_fields:
        elems.append(bul(field))
    elems.append(PageBreak())
    return elems

# ─── 10. Business Workflows ───────────────────────────────────────────────────
def section_workflows():
    elems = []
    elems += section_title("10. Core Business Workflows")
    elems.append(sp(0.1))

    elems += sub_title("10.1 Policyholder Onboarding")
    steps_ph = [
        ("Self-Registration", "User visits /register, submits username/password/email. Account created with role=POLICYHOLDER."),
        ("Profile Creation", "On first login, system creates Customer record linked to the user account."),
        ("KYC Upload", "Policyholder uploads identity document (Aadhaar, PAN, Passport). Status → UPLOADED."),
        ("KYC Review", "Agent or Admin reviews document, sets status to VERIFIED (or REJECTED with reason)."),
        ("Policy Purchase", "Once KYC = VERIFIED, policyholder can request new policies via Buy Policy."),
    ]
    for step, desc in steps_ph:
        elems.append(bul(f"<b>{step}:</b> {desc}"))
    elems.append(sp())

    elems += sub_title("10.2 Policy Lifecycle")
    pol_flow = [
        ["Step", "Actor",            "Action",                       "Resulting Status"],
        ["1",    "Agent / PH",       "Create policy",                "DRAFT"],
        ["2",    "Agent / Admin",    "Submit for underwriting (Health/Life only)","PENDING_REVIEW"],
        ["3",    "Underwriter",      "Review & approve",             "PENDING_PAYMENT"],
        ["3b",   "Underwriter",      "Reject policy",                "CANCELLED"],
        ["4",    "Policyholder",     "Pay premium (UPI/Card/etc.)",  "ACTIVE"],
        ["5",    "System",           "End-date passes",              "EXPIRED"],
        ["6",    "PH / Admin",       "Renew policy",                 "ACTIVE (new term)"],
        ["7",    "PH / Admin",       "Cancel policy",                "CANCELLED"],
    ]
    elems.append(styled_table(pol_flow, [1.0*cm, 3.0*cm, 5.0*cm, PAGE_W - 2*MARGIN - 9.0*cm]))
    elems.append(sp())
    elems.append(info_box(
        "<b>Auto-Approval:</b> Vehicle Insurance and Travel Insurance skip the PENDING_REVIEW step "
        "entirely and move directly from DRAFT to PENDING_PAYMENT. Only Health Insurance and "
        "Life Insurance require underwriter review.",
        bg=HexColor("#EFF6FF"), border=SECONDARY
    ))
    elems.append(sp())

    elems += sub_title("10.3 Claims Processing Workflow")
    claim_flow = [
        ["Step", "Actor",              "Action",                           "Resulting Status"],
        ["1",    "Policyholder/Agent", "Submit claim with incident details","SUBMITTED"],
        ["2",    "Admin/System",       "Assign to Claims Adjuster",        "UNDER_REVIEW"],
        ["3",    "Adjuster",           "Request more documents (optional)", "DOCUMENTS_REQUIRED"],
        ["4",    "Policyholder",       "Upload additional documents",       "UNDER_REVIEW"],
        ["5",    "Adjuster",           "Approve claim",                    "APPROVED"],
        ["5b",   "Adjuster",           "Reject claim (reason required)",   "REJECTED"],
        ["6",    "Adjuster",           "Create settlement record",          "SETTLED"],
        ["7",    "Admin",              "Archive resolved claim",            "CLOSED"],
    ]
    elems.append(styled_table(claim_flow, [1.0*cm, 3.5*cm, 4.5*cm, PAGE_W - 2*MARGIN - 9.0*cm]))
    elems.append(sp())

    elems += sub_title("10.4 Payment & Invoice Workflow")
    pay_flow = [
        ("Invoice Generation", "When policy moves to PENDING_PAYMENT, an Invoice is created with the premium amount and due date."),
        ("Payment Recording", "Policyholder selects payment method (UPI, Card, etc.) and submits payment reference. Payment record created with status PENDING."),
        ("Payment Confirmation", "On successful payment verification, status → SUCCESS and policy status → ACTIVE."),
        ("Failure Handling", "Failed payments remain as FAILED records. Policyholder can retry by generating a new payment attempt."),
        ("Refund Processing", "Admin can issue refunds for eligible payments, setting status to REFUNDED and triggering a notification."),
    ]
    for step, desc in pay_flow:
        elems.append(bul(f"<b>{step}:</b> {desc}"))
    elems.append(sp())

    elems += sub_title("10.5 Staff Appointment Workflow")
    staff_steps = [
        ("Admin Creates Staff", "Admin fills in the Appoint Staff form with name, email, role, and contact details."),
        ("Temp Credentials Generated", "System auto-generates a secure temporary password with an expiry timestamp."),
        ("Credentials Shared", "Admin shares username and temp password with the new staff member out-of-band (email/slack)."),
        ("First Login", "Staff logs in — JWT response includes mustChangePassword: true."),
        ("Force Password Change", "Frontend redirects to /change-password. Staff must set a new password to proceed."),
        ("Account Activated", "account_status changes from PENDING_PASSWORD_CHANGE to ACTIVE. Full access granted."),
    ]
    for step, desc in staff_steps:
        elems.append(bul(f"<b>{step}:</b> {desc}"))
    elems.append(PageBreak())
    return elems

# ─── 11. Notifications ────────────────────────────────────────────────────────
def section_notifications():
    elems = []
    elems += section_title("11. Notifications System")
    elems.append(para(
        "The Notification Service (port 8086) provides a centralised, event-driven notification "
        "infrastructure supporting both email delivery and in-app notification tracking."
    ))
    elems.append(sp())

    elems += sub_title("11.1 Notification Categories")
    categories = [
        ["Category Group",  "Event Types"],
        ["Policy Events",   "POLICY_CREATED, POLICY_APPROVED, POLICY_REJECTED, POLICY_ACTIVATED, POLICY_RENEWED, POLICY_CANCELLED, POLICY_EXPIRY_REMINDER, POLICY_PENDING_REVIEW"],
        ["Claim Events",    "CLAIM_SUBMITTED, CLAIM_UNDER_REVIEW, CLAIM_DOCUMENTS_REQUIRED, CLAIM_APPROVED, CLAIM_REJECTED, CLAIM_SETTLED"],
        ["Payment Events",  "PAYMENT_DUE, PAYMENT_RECEIVED, PAYMENT_FAILED, PAYMENT_REFUNDED"],
        ["KYC Events",      "KYC_UPLOADED, KYC_VERIFIED, KYC_REJECTED"],
        ["Account Events",  "ACCOUNT_CREATED, PASSWORD_CHANGED, STAFF_APPOINTED"],
        ["Compliance",      "COMPLIANCE_REPORT_GENERATED, COMPLIANCE_REPORT_SUBMITTED, COMPLIANCE_REPORT_APPROVED"],
        ["General",         "CUSTOMER_CREATED, GENERAL"],
    ]
    elems.append(styled_table(categories, [3.5*cm, PAGE_W - 2*MARGIN - 3.5*cm]))
    elems.append(sp())

    elems += sub_title("11.2 Notification Entity Fields")
    notif_fields = [
        "<b>userId / recipientEmail / recipientName</b> — Recipient identification",
        "<b>title / subject / message</b> — Notification content",
        "<b>receiverRole</b> — Role of the intended recipient",
        "<b>relatedEntityId / relatedPage</b> — Deep-link data for in-app navigation",
        "<b>isRead</b> — Boolean read/unread state",
        "<b>category</b> — Event type from the 28+ categories above",
        "<b>channel</b> — EMAIL, SMS, or IN_APP",
        "<b>status</b> — PENDING, SENT, FAILED, SKIPPED",
        "<b>errorMessage</b> — Captured failure reason for retry logic",
        "<b>createdAt / sentAt</b> — Creation and delivery timestamps",
    ]
    for field in notif_fields:
        elems.append(bul(field))
    elems.append(sp())

    elems += sub_title("11.3 Email Delivery")
    elems.append(para(
        "The <b>EmailService</b> bean in the Notification Service uses Spring Mail (JavaMailSender) "
        "to dispatch HTML emails. Failed deliveries are captured with their error message and "
        "can be retried via the <b>POST /api/notifications/{id}/retry</b> endpoint. "
        "Email configuration (SMTP host, port, credentials) is provided via environment variables "
        "in application.yml."
    ))
    elems.append(sp())

    elems += sub_title("11.4 PDF Policy Generation")
    elems.append(para(
        "The <b>PolicyPdfService</b> within the Notification Service generates printable PDF policy "
        "certificates. These are triggered automatically when a policy reaches ACTIVE status "
        "and sent to the policyholder's email as an attachment."
    ))
    elems.append(PageBreak())
    return elems

# ─── 12. Compliance & Audit ───────────────────────────────────────────────────
def section_compliance():
    elems = []
    elems += section_title("12. Compliance & Audit")

    elems += sub_title("12.1 Compliance Report Types")
    report_types = [
        ["Report Type",              "Description"],
        ["IRDAI_QUARTERLY",          "Insurance Regulatory and Development Authority of India quarterly submission"],
        ["IRDAI_ANNUAL",             "IRDAI full-year regulatory report"],
        ["GDPR_COMPLIANCE",          "General Data Protection Regulation compliance status report"],
        ["CLAIMS_ANALYSIS",          "Statistical analysis of claims volume, approval rates, settlement amounts"],
        ["PREMIUM_COLLECTION",       "Premium income summary by policy type and time period"],
        ["POLICY_SUMMARY",           "Active/expired/cancelled policy breakdown by type and agent"],
        ["AUDIT_SUMMARY",            "Condensed view of audit log events for a given period"],
        ["KPI_REPORT",               "Key performance indicators for executive/board review"],
        ["CUSTOM",                   "Ad-hoc report with user-defined scope and metrics"],
    ]
    elems.append(styled_table(report_types, [4.5*cm, PAGE_W - 2*MARGIN - 4.5*cm]))
    elems.append(sp())

    elems += sub_title("12.2 Report Lifecycle")
    r_flow = [
        ("GENERATED", "Compliance Officer or Admin generates the report with period and metrics."),
        ("SUBMITTED", "Report submitted to the relevant regulatory body (status updated in system)."),
        ("APPROVED",  "Regulatory authority acknowledges approval — status updated."),
        ("ARCHIVED",  "Report archived for long-term retention and future audit reference."),
    ]
    for status, desc in r_flow:
        elems.append(bul(f"<b>{status}:</b> {desc}"))
    elems.append(sp())

    elems += sub_title("12.3 Audit Log Coverage")
    elems.append(para(
        "The audit logging system in the Auth Service records the following event types, "
        "ensuring full traceability for security forensics and regulatory inspection:"
    ))
    audit_events = [
        "USER_LOGIN / USER_LOGOUT",
        "USER_REGISTERED / STAFF_APPOINTED",
        "PASSWORD_CHANGED / CREDENTIALS_REGENERATED",
        "USER_STATUS_TOGGLED (enable/disable)",
        "POLICY_CREATED / POLICY_APPROVED / POLICY_REJECTED / POLICY_CANCELLED",
        "CLAIM_SUBMITTED / CLAIM_APPROVED / CLAIM_REJECTED / CLAIM_SETTLED",
        "PAYMENT_RECEIVED / PAYMENT_REFUNDED",
        "KYC_VERIFIED / KYC_REJECTED",
        "COMPLIANCE_REPORT_GENERATED / SUBMITTED / APPROVED",
    ]
    for event in audit_events:
        elems.append(bul(event))
    elems.append(PageBreak())
    return elems

# ─── 13. Deployment ───────────────────────────────────────────────────────────
def section_deployment():
    elems = []
    elems += section_title("13. Deployment & Infrastructure")

    elems += sub_title("13.1 Docker Compose Services")
    docker_svcs = [
        ["Service Name",      "Image",               "Port",  "Depends On"],
        ["mysql",             "mysql:8.0",           "3306",  "—"],
        ["eureka-server",     "Local build",         "8761",  "mysql"],
        ["api-gateway",       "Local build",         "8080",  "eureka-server"],
        ["auth-service",      "Local build",         "8081",  "mysql, eureka-server"],
        ["customer-service",  "Local build",         "8082",  "mysql, eureka-server"],
        ["policy-service",    "Local build",         "8083",  "mysql, eureka-server"],
        ["claims-service",    "Local build",         "8084",  "mysql, eureka-server"],
        ["payment-service",   "Local build",         "8085",  "mysql, eureka-server"],
        ["notification-service","Local build",       "8086",  "mysql, eureka-server"],
        ["compliance-service","Local build",         "8087",  "mysql, eureka-server"],
        ["analytics-service", "Local build",         "8088",  "mysql, eureka-server"],
        ["frontend",          "Local + Nginx",       "3000",  "api-gateway"],
    ]
    elems.append(styled_table(docker_svcs, [3.5*cm, 3.0*cm, 1.8*cm, PAGE_W - 2*MARGIN - 8.3*cm]))
    elems.append(sp())

    elems += sub_title("13.2 Running the Platform")
    elems.append(Paragraph("Option A — Docker Compose (recommended):", h3))
    elems.append(Paragraph("docker-compose up --build", code))
    elems.append(sp(0.2))
    elems.append(Paragraph("Option B — Manual (Spring Tool Suite / IntelliJ):", h3))
    manual_steps = [
        "Start MySQL 8.0 and create root user with password root123",
        "Start eureka-server first (port 8761)",
        "Start api-gateway (port 8080)",
        "Start all remaining services in any order",
        "Start React frontend: npm install && npm start (port 3000)",
    ]
    for i, step in enumerate(manual_steps, 1):
        elems.append(bul(f"<b>{i}.</b> {step}"))
    elems.append(sp())

    elems += sub_title("13.3 Health Check URLs")
    health = [
        ["Service",           "URL"],
        ["Eureka Dashboard",  "http://localhost:8761"],
        ["API Gateway",       "http://localhost:8080/actuator/health"],
        ["React Frontend",    "http://localhost:3000"],
        ["Auth Service",      "http://localhost:8081/actuator/health"],
        ["Swagger UI (Auth)", "http://localhost:8081/swagger-ui.html"],
    ]
    elems.append(styled_table(health, [4.0*cm, PAGE_W - 2*MARGIN - 4.0*cm]))
    elems.append(PageBreak())
    return elems

# ─── 14. Configuration ────────────────────────────────────────────────────────
def section_config():
    elems = []
    elems += section_title("14. Configuration Reference")

    elems += sub_title("14.1 Environment Variables (.env)")
    env_vars = [
        ["Variable",            "Default",          "Description"],
        ["MYSQL_ROOT_PASSWORD", "root123",           "MySQL root password (used by mysql container)"],
        ["DB_USERNAME",         "root",              "Spring DataSource username for all services"],
        ["DB_PASSWORD",         "root123",           "Spring DataSource password"],
        ["EUREKA_PASSWORD",     "eureka123",         "Basic auth password for Eureka server"],
        ["JWT_SECRET",          "(internal default)","Override the JWT signing secret"],
        ["MAIL_HOST",           "smtp.gmail.com",    "SMTP server for notification emails"],
        ["MAIL_PORT",           "587",               "SMTP port (TLS)"],
        ["MAIL_USERNAME",       "(set manually)",    "Email account for sending notifications"],
        ["MAIL_PASSWORD",       "(set manually)",    "App password for SMTP authentication"],
    ]
    elems.append(styled_table(env_vars, [4.5*cm, 3.5*cm, PAGE_W - 2*MARGIN - 8.0*cm]))
    elems.append(sp())

    elems += sub_title("14.2 Default Admin Credentials")
    elems.append(info_box(
        "<b>Default Admin Login:</b><br/>"
        "Username: <b>admin</b>  |  Password: <b>Admin@123</b><br/><br/>"
        "Change this immediately after first deployment. The admin account is seeded "
        "automatically on first startup.",
        bg=HexColor("#FEF2F2"), border=RED
    ))
    elems.append(sp())

    elems += sub_title("14.3 Frontend Environment")
    fe_config = [
        ["Variable",            "Value",                    "Purpose"],
        ["REACT_APP_API_URL",   "http://localhost:8080",    "API Gateway base URL"],
        ["REACT_APP_AUTH_URL",  "http://localhost:8081",    "Auth service direct URL"],
        ["PORT",                "3000",                     "React dev server port"],
    ]
    elems.append(styled_table(fe_config, [4.5*cm, 4.0*cm, PAGE_W - 2*MARGIN - 8.5*cm]))
    elems.append(sp())

    elems += sub_title("14.4 Quick Test Credentials (Development)")
    test_creds = [
        ["Role",               "Username (example)", "Use For"],
        ["ADMIN",              "admin",              "Full system administration"],
        ["AGENT",              "agent01",            "Customer & policy management"],
        ["POLICYHOLDER",       "john_doe",           "End-user policy & claims flow"],
        ["UNDERWRITER",        "uw_smith",           "Policy approval workflow"],
        ["CLAIMS_ADJUSTER",    "adj_jones",          "Claims review workflow"],
        ["COMPLIANCE_OFFICER", "comp_lee",           "Report generation & audit logs"],
    ]
    elems.append(styled_table(test_creds, [4.0*cm, 4.0*cm, PAGE_W - 2*MARGIN - 8.0*cm]))
    elems.append(sp())

    elems.append(hr())
    elems.append(sp(0.3))
    closing = S("Closing",
        fontName="Helvetica-Oblique", fontSize=9,
        textColor=MUTED, alignment=TA_CENTER)
    elems.append(Paragraph(
        "InsureNext360 — Enterprise Insurance Platform Documentation<br/>"
        f"Generated {datetime.date.today().strftime('%B %d, %Y')} | Version 1.0 | Confidential",
        closing))
    return elems

# ─── Build PDF ────────────────────────────────────────────────────────────────
def build():
    doc = BaseDocTemplate(
        OUTPUT,
        pagesize=A4,
        leftMargin=MARGIN, rightMargin=MARGIN,
        topMargin=1.6*cm, bottomMargin=1.4*cm,
        title="InsureNext360 Project Documentation",
        author="InsureNext360 Team",
        subject="Full Project Documentation",
    )

    frame = Frame(
        MARGIN, 1.4*cm,
        PAGE_W - 2*MARGIN, PAGE_H - 3.0*cm,
        id="normal"
    )
    template = PageTemplate(id="main", frames=[frame], onPage=header_footer)
    doc.addPageTemplates([template])

    story = []
    story += cover_page()
    story += toc_page()
    story += section_overview()
    story += section_architecture()
    story += section_tech()
    story += section_roles()
    story += section_frontend()
    story += section_backend()
    story += section_db()
    story += section_api()
    story += section_security()
    story += section_workflows()
    story += section_notifications()
    story += section_compliance()
    story += section_deployment()
    story += section_config()

    doc.build(story)
    print(f"PDF generated: {OUTPUT}")

if __name__ == "__main__":
    build()
