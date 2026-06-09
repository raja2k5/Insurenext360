'use strict';
const PDFDocument = require('pdfkit');
const fs = require('fs');
const path = require('path');

const OUT = path.join(__dirname, 'InsureNext360_Documentation.pdf');

// ── Colours ───────────────────────────────────────────────────────────────────
const C = {
  primary:'#395886', secondary:'#628ECB', accent:'#F0F3FA',
  dark:'#1E2A45',    muted:'#546080',     white:'#FFFFFF',
  light:'#F7F9FE',   border:'#DCE5F2',
  gBg:'#F0FDF4',  gBdr:'#166534',
  oBg:'#FFF7ED',  oBdr:'#B45309',
  rBg:'#FEF2F2',  rBdr:'#B91C1C',
  bBg:'#EFF6FF',
};

// ── Page geometry ─────────────────────────────────────────────────────────────
const PW=595.28, PH=841.89, ML=45, MR=45;
const CW = PW-ML-MR;          // 505.28
const HDR=28, FTR=24;
const TOP = HDR+14;            // content starts at y=42
const BOT = PH-FTR-12;        // content ends  at y=805.89

// ── Document ──────────────────────────────────────────────────────────────────
const doc = new PDFDocument({
  size:'A4',
  margins:{ top:TOP, bottom:FTR+12, left:ML, right:MR },
  autoFirstPage:false,
  info:{ Title:'InsureNext360 — Project Documentation', Author:'InsureNext360' },
});
doc.pipe(fs.createWriteStream(OUT));

// ── Page-chrome event ─────────────────────────────────────────────────────────
let pg = 0;
let coverNext = false;
const DD = new Date().toLocaleDateString('en-GB',{day:'2-digit',month:'long',year:'numeric'});

doc.on('pageAdded', () => {
  if (coverNext) { coverNext=false; doc.x=ML; doc.y=0; return; }
  pg++;
  // ── header ──
  doc.rect(0,0,PW,HDR).fill(C.primary);
  doc.y = 10;
  doc.fillColor(C.white).font('Helvetica-Bold').fontSize(8)
     .text('InsureNext360 — Enterprise Insurance Platform', ML, 10,
           {width:CW*0.62, lineBreak:false});
  doc.y = 10;
  doc.fillColor('#BDD3F0').font('Helvetica').fontSize(8)
     .text('Project Documentation', ML+CW*0.62, 10,
           {width:CW*0.38, align:'right', lineBreak:false});
  // ── footer ── temporarily expand bottom margin so PDFKit won't auto-page at y=PH-16
  const savedBottom = doc.page.margins.bottom;
  doc.page.margins.bottom = 0;
  doc.y = TOP;
  doc.rect(0,PH-FTR,PW,FTR).fill(C.accent);
  doc.y = TOP;
  doc.fillColor(C.muted).font('Helvetica').fontSize(7.5)
     .text(`Generated ${DD} — Confidential`, ML, PH-16,
           {width:CW*0.62, lineBreak:false});
  doc.y = TOP;
  doc.fillColor(C.muted).font('Helvetica').fontSize(7.5)
     .text(`Page ${pg}`, ML+CW*0.62, PH-16,
           {width:CW*0.38, align:'right', lineBreak:false});
  doc.page.margins.bottom = savedBottom;
  // ── reset cursor to content area ──
  doc.fillColor(C.dark);
  doc.x=ML; doc.y=TOP;
});

// ── Core layout helpers ───────────────────────────────────────────────────────
const newPage = () => doc.addPage();

function guard(h) { if (doc.y+h > BOT) newPage(); }

function sp(n) { doc.y += (n||8); }   // n = raw PDF points

function HR() {
  const y=doc.y;
  doc.rect(ML,y,CW,0.9).fill(C.border);
  doc.y=y+0.9; sp(6); doc.fillColor(C.dark);
}

// ── Typography helpers ────────────────────────────────────────────────────────
function H1(t) {
  guard(46); sp(8);
  doc.fillColor(C.primary).font('Helvetica-Bold').fontSize(17)
     .text(t, ML, doc.y, {width:CW});
  const u=doc.y;
  doc.rect(ML,u,CW,2).fill(C.primary);
  doc.y=u+2; sp(10); doc.fillColor(C.dark);
}
function H2(t) {
  guard(34); sp(8);
  doc.fillColor(C.dark).font('Helvetica-Bold').fontSize(12.5)
     .text(t, ML, doc.y, {width:CW});
  sp(5); doc.fillColor(C.dark);
}
function H3(t) {
  guard(24); sp(5);
  doc.fillColor(C.primary).font('Helvetica-Bold').fontSize(10.5)
     .text(t, ML, doc.y, {width:CW});
  sp(4); doc.fillColor(C.dark);
}
function P(t) {
  doc.font('Helvetica').fontSize(9.5);
  const h = doc.heightOfString(t,{width:CW,lineGap:3})+14;
  guard(h);
  doc.fillColor(C.dark).text(t, ML, doc.y, {width:CW,lineGap:3,align:'justify'});
  sp(6);
}
function BUL(t) {
  doc.font('Helvetica').fontSize(9.5);
  const h = doc.heightOfString(t,{width:CW-18,lineGap:2})+8;
  guard(h);
  const y=doc.y;
  doc.fillColor(C.secondary).font('Helvetica-Bold').fontSize(9.5)
     .text('•  ',ML,y,{continued:true});
  doc.fillColor(C.dark).font('Helvetica').fontSize(9.5)
     .text(t,{lineGap:2,width:CW-18});
  sp(3);
}
function NL(n,t) {
  doc.font('Helvetica').fontSize(9.5);
  const h = doc.heightOfString(t,{width:CW-20,lineGap:2})+8;
  guard(h);
  const y=doc.y;
  doc.fillColor(C.primary).font('Helvetica-Bold').fontSize(9.5)
     .text(`${n}.  `,ML,y,{continued:true});
  doc.fillColor(C.dark).font('Helvetica').fontSize(9.5)
     .text(t,{lineGap:2,width:CW-20});
  sp(3);
}

// ── Info box ──────────────────────────────────────────────────────────────────
function BOX(lines, bg, bdr) {
  bg  = bg  || C.accent;
  bdr = bdr || C.secondary;
  const PAD=10, TW=CW-PAD*2;
  // measure
  let h=PAD;
  lines.forEach(ln=>{
    const t = typeof ln==='object' ? ln.text : ln;
    if(!t){h+=6;return;}
    doc.font(ln.bold?'Helvetica-Bold':'Helvetica').fontSize(9.5);
    h += doc.heightOfString(t,{width:TW})+5;
  });
  h+=PAD;
  guard(h+12);
  const sy=doc.y;
  doc.rect(ML,sy,CW,h).fill(bg);
  doc.lineWidth(0.8).rect(ML,sy,CW,h).stroke(bdr).lineWidth(1);
  let ty=sy+PAD;
  lines.forEach(ln=>{
    const t = typeof ln==='object' ? ln.text : ln;
    if(!t){ty+=6;return;}
    const fn = ln.bold ? 'Helvetica-Bold' : 'Helvetica';
    doc.font(fn).fontSize(9.5);
    const lh=doc.heightOfString(t,{width:TW});
    doc.fillColor(C.dark).text(t,ML+PAD,ty,{width:TW,lineGap:2});
    ty+=lh+5;
  });
  doc.y=sy+h+10; doc.fillColor(C.dark);
}

// ── Code block ────────────────────────────────────────────────────────────────
function CODE(t) {
  const PAD=8;
  doc.font('Courier').fontSize(9);
  const h=doc.heightOfString(t,{width:CW-PAD*2})+PAD*2;
  guard(h+8);
  const sy=doc.y;
  doc.rect(ML,sy,CW,h).fill('#EEF2FA');
  doc.lineWidth(0.6).rect(ML,sy,CW,h).stroke(C.border).lineWidth(1);
  doc.fillColor('#2D3A5A').text(t,ML+PAD,sy+PAD,{width:CW-PAD*2,lineGap:1});
  doc.y=sy+h+8; doc.fillColor(C.dark);
}

// ── Table ─────────────────────────────────────────────────────────────────────
function TBL(headers, rows, cols, opts) {
  const HDR_H = (opts&&opts.headerH)||22;
  const FS    = (opts&&opts.fontSize)||8.5;
  const PAD   = 6;
  const MIN_R = 18;
  const HBGC  = (opts&&opts.headerBg)||C.primary;
  const TW    = cols.reduce((a,b)=>a+b,0);

  function rh(row){
    doc.font('Helvetica').fontSize(FS);
    let m=MIN_R;
    row.forEach((c,i)=>{
      const w=cols[i]-PAD*2;
      const hh=doc.heightOfString(String(c||''),{width:w})+PAD*2;
      if(hh>m) m=hh;
    });
    return m;
  }

  function drawHdr(y){
    doc.rect(ML,y,TW,HDR_H).fill(HBGC);
    let x=ML;
    headers.forEach((h,i)=>{
      const w=cols[i]-PAD*2;
      const ty=y+(HDR_H-FS)/2;
      doc.fillColor(C.white).font('Helvetica-Bold').fontSize(FS)
         .text(String(h),x+PAD,ty,{width:w,lineBreak:false});
      x+=cols[i];
    });
  }

  // start table
  if(doc.y+HDR_H+MIN_R*2>BOT) newPage();
  let y=doc.y;
  drawHdr(y); y+=HDR_H;

  rows.forEach((row,ri)=>{
    const h=rh(row);
    if(y+h>BOT){ newPage(); y=doc.y; drawHdr(y); y+=HDR_H; }
    const bg = ri%2===0 ? C.white : C.light;
    doc.rect(ML,y,TW,h).fill(bg);
    let x=ML;
    row.forEach((c,i)=>{
      const w=cols[i]-PAD*2;
      doc.fillColor(C.dark).font('Helvetica').fontSize(FS)
         .text(String(c||''),x+PAD,y+PAD,{width:w,lineGap:1});
      x+=cols[i];
    });
    doc.lineWidth(0.4).rect(ML,y,TW,h).stroke(C.border).lineWidth(1);
    y+=h;
  });
  doc.y=y+10; doc.fillColor(C.dark);
}

// ═════════════════════════════════════════════════════════════════════════════
//  COVER PAGE
// ═════════════════════════════════════════════════════════════════════════════
function cover(){
  coverNext=true;
  doc.addPage();                         // event sets doc.y=0

  // blue slab
  doc.rect(0,0,PW,195).fill(C.primary);

  // logo box
  doc.rect(ML,55,48,48).fill(C.secondary);
  doc.fillColor(C.white).font('Helvetica-Bold').fontSize(20)
     .text('IN',ML+9,70,{lineBreak:false});

  // title stack
  doc.fillColor(C.white).font('Helvetica-Bold').fontSize(30)
     .text('InsureNext360',ML+72,58,{width:CW-72,lineBreak:false});
  doc.fillColor('#BDD3F0').font('Helvetica').fontSize(13)
     .text('Enterprise Insurance Platform',ML+72,96,{width:CW-72,lineBreak:false});
  doc.fillColor('#C8D8F0').font('Helvetica').fontSize(10)
     .text('Full Project Documentation',ML+72,116,{width:CW-72,lineBreak:false});

  // white meta card
  const cy=215, ch=212;
  doc.rect(ML,cy,CW,ch).fill(C.white);
  doc.lineWidth(0.8).rect(ML,cy,CW,ch).stroke(C.border).lineWidth(1);

  const LW=138;
  const meta=[
    ['Document Type',  'Full Technical & Functional Documentation'],
    ['Version',        '1.0'],
    ['Generated',      DD],
    ['Classification', 'Confidential'],
    ['Architecture',   'Spring Boot Microservices (9 services) + React 18'],
    ['Database',       'MySQL 8.0 — 7 independent schemas'],
    ['Auth Method',    'JWT  |  Role-Based Access Control (6 roles)'],
  ];
  let my=cy+18;
  meta.forEach(([k,v])=>{
    doc.fillColor(C.primary).font('Helvetica-Bold').fontSize(9.5)
       .text(k,ML+14,my,{width:LW,lineBreak:false});
    doc.fillColor(C.dark).font('Helvetica').fontSize(9.5)
       .text(v,ML+14+LW+8,my,{width:CW-14-LW-22,lineBreak:false});
    my+=26;
  });

  // bottom note
  doc.fillColor(C.muted).font('Helvetica-Oblique').fontSize(8.5)
     .text('This document contains proprietary and confidential information.',
           0,PH-52,{width:PW,align:'center',lineBreak:false});
}

// ═════════════════════════════════════════════════════════════════════════════
//  TOC
// ═════════════════════════════════════════════════════════════════════════════
function toc(){
  newPage();
  H1('Table of Contents');
  const items=[
    '1.  Project Overview',
    '2.  System Architecture',
    '3.  Technology Stack',
    '4.  User Roles & Permissions',
    '5.  Frontend — Pages & Components',
    '6.  Backend Microservices',
    '7.  Database Schema',
    '8.  API Reference',
    '9.  Authentication & Security',
    '10. Core Business Workflows',
    '11. Notifications System',
    '12. Compliance & Audit',
    '13. Deployment & Infrastructure',
    '14. Configuration Reference',
  ];
  items.forEach(t=>{
    guard(16);
    const y=doc.y;
    doc.fillColor(C.primary).font('Helvetica-Bold').fontSize(10.5)
       .text(t.split('.')[0]+'.', ML+8, y, {width:28,lineBreak:false});
    doc.fillColor(C.dark).font('Helvetica').fontSize(10.5)
       .text(t.split('.').slice(1).join('.').trim(), ML+38, y,
             {width:CW-38,lineBreak:false});
    sp(10);
  });
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 1 — OVERVIEW
// ═════════════════════════════════════════════════════════════════════════════
function s1(){
  newPage(); H1('1. Project Overview');
  P('InsureNext360 is a full-stack, production-grade Enterprise Insurance Management Platform covering the complete lifecycle of insurance operations — customer onboarding and KYC verification, policy issuance, underwriting, claims processing, payment collection, and regulatory compliance reporting.');
  sp(6);
  BOX([
    {text:'Platform Mission:', bold:true},
    'Provide a unified, role-aware digital workspace for every stakeholder in the insurance value chain — policyholders, agents, underwriters, claims adjusters, compliance officers, and administrators — with strict security, audit controls, and regulatory compliance.',
  ]);
  H2('1.1  Key Highlights');
  [
    ['Microservices Architecture','9 independent Spring Boot services, each with its own MySQL schema.'],
    ['Role-Based Access Control','Six user roles with granular permissions enforced at every API endpoint.'],
    ['Four-Eyes Principle','Dual-control for policy approvals and claims adjudication — creator cannot be the approver.'],
    ['Full Audit Trail','Every user action logged with timestamp, IP address, and context.'],
    ['KYC Verification','End-to-end document upload, verification, and status tracking.'],
    ['28+ Notification Categories','Automated email and in-app alerts for every business event.'],
    ['Regulatory Compliance','IRDAI quarterly/annual, GDPR, claims analysis, and KPI report generation.'],
    ['Docker Compose Deployment','Full containerised setup with health checks, named volumes, and bridge networking.'],
  ].forEach(([t,d])=>BUL(`${t}: ${d}`));
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 2 — ARCHITECTURE
// ═════════════════════════════════════════════════════════════════════════════
function s2(){
  newPage(); H1('2. System Architecture');
  P('InsureNext360 follows a microservices pattern. The React 18 SPA communicates through an API Gateway (Spring Cloud Gateway) which routes requests to backend services. All services register with Netflix Eureka for dynamic routing.');
  sp(4);
  H2('2.1  Service Inventory');
  TBL(
    ['Layer','Component','Port','Responsibility'],
    [
      ['Frontend',     'React 18 SPA',         '3000','UI, routing, state management'],
      ['Gateway',      'API Gateway',           '8080','Request routing, JWT validation, CORS'],
      ['Discovery',    'Eureka Server',         '8761','Service registry and health monitoring'],
      ['Auth',         'Auth Service',          '8081','JWT auth, users, roles, audit logging'],
      ['Customer',     'Customer Service',      '8082','Customer profiles, KYC documents'],
      ['Policy',       'Policy Service',        '8083','Policy CRUD, lifecycle, underwriting'],
      ['Claims',       'Claims Service',        '8084','Claim submission, review, settlement'],
      ['Payment',      'Payment Service',       '8085','Invoices, payments, refunds'],
      ['Notification', 'Notification Service',  '8086','Email and in-app notification dispatch'],
      ['Compliance',   'Compliance Service',    '8087','Regulatory reports, audit summaries'],
      ['Analytics',    'Analytics Service',     '8088','KPI dashboards, trend data, metrics'],
      ['Database',     'MySQL 8.0',             '3306','Separate schema per service'],
    ],
    [60,104,40,CW-60-104-40]
  );
  H2('2.2  Request Flow');
  ['Browser → React SPA (port 3000)',
   'React → API Gateway (port 8080) with JWT Bearer token',
   'Gateway validates token and routes to target service via Eureka',
   'Service applies @PreAuthorize role enforcement',
   'Service queries its own MySQL schema via Spring Data JPA',
   'Cross-service calls use Feign clients with JWT propagation',
   'Response returned — React updates UI state',
   'Notification Service triggered asynchronously for business events',
  ].forEach((s,i)=>NL(i+1,s));
  sp(4);
  H2('2.3  Database-per-Service');
  TBL(
    ['Service','Schema Name'],
    [
      ['Auth Service','insurenext360_auth'],
      ['Customer Service','insurenext360_customer'],
      ['Policy Service','insurenext360_policy'],
      ['Claims Service','insurenext360_claims'],
      ['Payment Service','insurenext360_payment'],
      ['Notification Service','insurenext360_notification'],
      ['Compliance Service','insurenext360_compliance'],
    ],
    [120,CW-120]
  );
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 3 — TECH STACK
// ═════════════════════════════════════════════════════════════════════════════
function s3(){
  newPage(); H1('3. Technology Stack');
  H2('3.1  Frontend');
  TBL(
    ['Library / Tool','Version','Purpose'],
    [
      ['React','18.2.0','Core UI framework — hooks, context API'],
      ['React Router','6.20.0','Client-side routing and protected route guards'],
      ['Axios','1.6.0','HTTP client with JWT interceptors'],
      ['Recharts','2.10.0','Charts and KPI visualisations'],
      ['Lucide React','0.294.0','Icon library'],
      ['React Hot Toast','2.4.1','Toast notification system'],
      ['date-fns','2.30.0','Date formatting utilities'],
      ['React Scripts (CRA)','5.0.1','Webpack + Babel build toolchain'],
      ['Nginx','latest','Static file server inside Docker'],
    ],
    [140,62,CW-140-62]
  );
  H2('3.2  Backend');
  TBL(
    ['Library / Tool','Version','Purpose'],
    [
      ['Java','17+','Primary backend language'],
      ['Spring Boot','3.x','Microservice application framework'],
      ['Spring Cloud Gateway','2023.x','API Gateway and routing'],
      ['Netflix Eureka','Spring Cloud','Service registry and discovery'],
      ['Spring Security','6.x','JWT authentication and authorisation'],
      ['Spring Data JPA','3.x','ORM and database access'],
      ['OpenFeign','Spring Cloud','Declarative REST clients'],
      ['jjwt','0.11.x','JWT generation and validation'],
      ['Lombok','1.18.x','Boilerplate reduction'],
      ['SpringDoc OpenAPI','2.x','Swagger UI auto-generation'],
      ['MySQL Connector/J','8.0','JDBC driver for MySQL'],
      ['Maven','3.8+','Build and dependency management'],
    ],
    [152,80,CW-152-80]
  );
  H2('3.3  Infrastructure');
  TBL(
    ['Component','Technology','Notes'],
    [
      ['Database','MySQL 8.0','7 schemas — one per service'],
      ['Containers','Docker','Dockerfile per service; Nginx for frontend'],
      ['Orchestration','Docker Compose','Single command full-stack startup'],
      ['Networking','Bridge Network','All containers on private bridge; gateway exposed'],
      ['Persistence','Named Volumes','mysql_data persists across restarts'],
    ],
    [90,100,CW-90-100]
  );
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 4 — ROLES
// ═════════════════════════════════════════════════════════════════════════════
function s4(){
  newPage(); H1('4. User Roles & Permissions');
  P('InsureNext360 uses Role-Based Access Control (RBAC). Each user has exactly one role. Roles are enforced in the React frontend via conditional rendering and in every Spring Boot service via @PreAuthorize annotations.');
  sp(4);
  TBL(
    ['Role','Code','Registration','Key Responsibilities'],
    [
      ['Administrator','ADMIN','System seeded','Full access; appoint staff; manage users; view all data'],
      ['Agent','AGENT','Admin appoints','Onboard customers; create policies; assist with claims'],
      ['Policyholder','POLICYHOLDER','Self-register','Own policies; submit claims; make payments; update KYC'],
      ['Underwriter','UNDERWRITER','Admin appoints','Approve/reject Health and Life policies; four-eyes rule'],
      ['Claims Adjuster','CLAIMS_ADJUSTER','Admin appoints','Review claims; approve/reject; create settlements'],
      ['Compliance Officer','COMPLIANCE_OFFICER','Admin appoints','Generate reports; audit logs; submit regulatory filings'],
    ],
    [88,98,82,CW-88-98-82]
  );
  H2('4.1  Four-Eyes Principle');
  BOX([
    {text:'Dual-Control Enforcement:', bold:true},
    '',
    'Policy Approval: The underwriter approving a policy cannot be the same user who created it. Enforced via createdByUserId vs approvedByUnderwriterId.',
    '',
    'Claims Adjudication: The adjuster approving a claim cannot be the user who submitted it. Enforced via submittedByUserId vs assignedAdjusterId.',
  ], C.oBg, C.oBdr);
  H2('4.2  Account Status Lifecycle');
  TBL(
    ['Status','Trigger','Effect'],
    [
      ['PENDING_PASSWORD_CHANGE','Staff account created by Admin','Must change temp password before accessing the platform'],
      ['ACTIVE','Password changed successfully','Full access to all role-assigned features'],
      ['DISABLED','Admin toggles account off','Login blocked; active sessions invalidated'],
    ],
    [140,148,CW-140-148]
  );
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 5 — FRONTEND
// ═════════════════════════════════════════════════════════════════════════════
function s5(){
  newPage(); H1('5. Frontend — Pages & Components');
  P('The frontend is a React 18 SPA on port 3000. React Router v6 guards each route by checking the user role stored in AuthContext before rendering.');
  sp(4);
  H2('5.1  Page Inventory');
  TBL(
    ['Route','Component','Roles','Description'],
    [
      ['/login','LoginPage.js','Public','JWT login form'],
      ['/register','RegisterPage.js','Public','Policyholder self-registration'],
      ['/change-password','ChangePasswordPage.js','Force (1st login)','Mandatory password reset for new staff'],
      ['/dashboard','DashboardRouter.js','All auth','Routes to role-specific dashboard'],
      ['/dashboard','AdminDashboard.js','ADMIN','System KPIs, user stats, quick actions'],
      ['/dashboard','AgentDashboard.js','AGENT','Customer pipeline and policy overview'],
      ['/dashboard','PolicyholderDashboard.js','POLICYHOLDER','Own policies, claims, payment status'],
      ['/dashboard','UnderwriterDashboard.js','UNDERWRITER','Policies pending approval queue'],
      ['/dashboard','ClaimsAdjusterDashboard.js','CLAIMS_ADJUSTER','Claims queue and settlements'],
      ['/dashboard','ComplianceOfficerDashboard.js','COMPLIANCE_OFFICER','Reports and pending actions'],
      ['/customers','CustomersPage.js','Admin, Agent, UW','Customer list and KYC management'],
      ['/policies','PoliciesPage.js','Most roles','Policy CRUD, lifecycle, underwriting'],
      ['/claims','ClaimsPage.js','Most roles','Claim submission, review, settlement'],
      ['/payments','PaymentsPage.js','Admin, Agent, PH','Invoices, payment history, refunds'],
      ['/notifications','NotificationsPage.js','All','In-app notification list and read status'],
      ['/compliance','CompliancePage.js','Admin, Compliance','Report generation and submission'],
      ['/analytics','AnalyticsPage.js','Admin, Agent, UW','KPI charts and trend analysis'],
      ['/audit-logs','AuditLogsPage.js','Admin, Compliance','Full audit trail with filters'],
      ['/profile','ProfilePage.js','All','Profile update and password management'],
    ],
    [72,122,82,CW-72-122-82]
  );
  H2('5.2  Layout Shell  (Layout.js)');
  ['Collapsible sidebar — role-filtered menu with active state highlighting',
   'Topbar with notification bell badge, settings icon, and current role chip',
   'Main content area with scroll management',
   'User card at sidebar bottom: full name, role, and sign-out button',
  ].forEach(BUL);
  H2('5.3  API Communication Pattern');
  TBL(
    ['Traffic Type','Target','Notes'],
    [
      ['Authentication','Direct — port 8081','Bypasses gateway to avoid Eureka startup dependency'],
      ['Claims operations','Direct — port 8084','Direct call for CORS compatibility'],
      ['Compliance reports','Direct — port 8087','Direct call for CORS compatibility'],
      ['All other calls','Gateway — port 8080','Standard path through API Gateway with JWT validation'],
    ],
    [118,112,CW-118-112]
  );
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 6 — BACKEND  (split into two pages)
// ═════════════════════════════════════════════════════════════════════════════
function s6(){
  newPage(); H1('6. Backend Microservices');
  P('Each service is a standalone Spring Boot app: Controller → Service → Repository → Entity, with DTOs for API contracts and a GlobalExceptionHandler for uniform error responses.');
  sp(4);

  H2('6.1  Auth Service  (Port 8081)');
  P('Identity provider for the platform — user lifecycle, JWT issuance, role management, audit logging.');
  TBL(
    ['Method','Endpoint','Access','Description'],
    [
      ['POST','/api/auth/login','Public','Authenticate; receive JWT token'],
      ['POST','/api/auth/register','Public','Policyholder self-registration'],
      ['POST','/api/auth/admin/appoint-staff','ADMIN','Create staff with temp password'],
      ['POST','/api/auth/admin/users/{id}/regenerate-credentials','ADMIN','Reset temp password'],
      ['PUT','/api/auth/change-password','Authenticated','Force password change on first login'],
      ['GET','/api/auth/admin/users','ADMIN','List all system users'],
      ['GET','/api/auth/admin/users/role/{role}','ADMIN','Filter users by role'],
      ['PUT','/api/auth/admin/users/{id}/toggle-status','ADMIN','Enable or disable a user'],
      ['GET','/api/auth/audit-logs','Admin/Comp.','Retrieve paginated audit trail'],
    ],
    [38,182,72,CW-38-182-72]
  );

  H2('6.2  Customer Service  (Port 8082)');
  TBL(
    ['Method','Endpoint','Description'],
    [
      ['POST','/api/customers','Create a new customer profile'],
      ['GET','/api/customers/{id}','Retrieve customer by ID'],
      ['GET','/api/customers/user/{userId}','Retrieve customer by linked user ID'],
      ['PUT','/api/customers/{id}','Update customer profile'],
      ['POST','/api/customers/{id}/kyc/upload','Upload KYC document (multipart)'],
      ['PUT','/api/customers/{id}/kyc/status','Update KYC verification status'],
      ['GET','/api/customers','List all customers (admin / agent)'],
    ],
    [38,158,CW-38-158]
  );
  sp(4);
  BOX([
    {text:'KYC Workflow:', bold:true},
    'PENDING → UPLOADED (document submitted) → VERIFIED or REJECTED. Policies can only be purchased once KYC = VERIFIED.',
  ], C.gBg, C.gBdr);

  H2('6.3  Policy Service  (Port 8083)');
  H3('Policy Types');
  TBL(
    ['Type','UW Required?','Coverage','Frequencies'],
    [
      ['HEALTH_INSURANCE','Yes — mandatory','Medical expenses','Monthly / Quarterly / Half-Yearly / Annually'],
      ['LIFE_INSURANCE','Yes — mandatory','Death benefit','Monthly / Quarterly / Half-Yearly / Annually'],
      ['VEHICLE_INSURANCE','No — auto-approved','Vehicle damage','Monthly / Quarterly / Half-Yearly / Annually'],
      ['TRAVEL_INSURANCE','No — auto-approved','Trip cancellation','Monthly / Quarterly / Half-Yearly / Annually'],
    ],
    [98,82,82,CW-98-82-82]
  );
  H3('Policy Statuses');
  TBL(
    ['Status','Meaning'],
    [
      ['DRAFT','Created; awaiting submission or direct activation'],
      ['PENDING_REVIEW','In underwriter queue for manual approval'],
      ['PENDING_PAYMENT','Underwriter approved; awaiting premium payment'],
      ['ACTIVE','Payment confirmed; policy in force'],
      ['EXPIRED','End date passed without renewal'],
      ['CANCELLED','Cancelled or rejected by underwriter'],
      ['SUSPENDED','Temporarily suspended pending investigation'],
    ],
    [112,CW-112]
  );
  H3('Policy Endpoints');
  TBL(
    ['Method','Endpoint','Description'],
    [
      ['GET','/api/policies/types','Available policy types'],
      ['POST','/api/policies','Create policy'],
      ['GET','/api/policies/{id}','Get by ID'],
      ['GET','/api/policies/customer/{id}','All policies for a customer'],
      ['PUT','/api/policies/{id}/submit-review','Submit to underwriter'],
      ['PUT','/api/policies/{id}/approve','Underwriter approves'],
      ['PUT','/api/policies/{id}/reject','Underwriter rejects'],
      ['PUT','/api/policies/{id}/activate','Activate after payment'],
      ['PUT','/api/policies/{id}/renew','Renew policy'],
      ['PUT','/api/policies/{id}/cancel','Cancel policy'],
    ],
    [38,158,CW-38-158]
  );

  // ── page break before claims ──
  newPage();
  H2('6.4  Claims Service  (Port 8084)');
  P('Full claims lifecycle from submission through adjudication and settlement. Soft-deletes preserve audit trail.');
  H3('Claim Types  &  Statuses');
  TBL(
    ['Claim Types','Statuses'],
    [
      ['ACCIDENT','SUBMITTED — filed, awaiting assignment'],
      ['THEFT','UNDER_REVIEW — adjuster investigating'],
      ['FIRE','DOCUMENTS_REQUIRED — more evidence needed'],
      ['NATURAL_DISASTER','APPROVED — adjuster approved'],
      ['HEALTH','REJECTED — rejected (reason recorded)'],
      ['DEATH','SETTLED — payout disbursed'],
      ['PROPERTY_DAMAGE / LIABILITY / TRAVEL / OTHER','CLOSED — archived'],
    ],
    [CW*0.4, CW*0.6]
  );
  H3('Claims Endpoints');
  TBL(
    ['Method','Endpoint','Description'],
    [
      ['POST','/api/claims','Submit new claim'],
      ['POST','/api/claims/{id}/document','Upload supporting document'],
      ['GET','/api/claims/{id}','Get claim by ID'],
      ['GET','/api/claims/customer/{id}','All claims for customer'],
      ['GET','/api/claims','List all claims (admin/adjuster)'],
      ['PUT','/api/claims/{id}','Update status / adjuster notes'],
      ['DELETE','/api/claims/{id}','Soft-delete (admin only)'],
      ['POST','/api/claims/settlements','Create settlement record'],
      ['GET','/api/claims/settlements/claim/{id}','Get settlement for claim'],
    ],
    [42,158,CW-42-158]
  );

  H2('6.5  Payment Service  (Port 8085)');
  TBL(
    ['Methods','Statuses'],
    [
      ['ONLINE_BANKING, CREDIT_CARD, DEBIT_CARD','PENDING, SUCCESS, FAILED'],
      ['UPI, NEFT, RTGS, CHEQUE, CASH','REFUNDED, CANCELLED'],
    ],
    [CW*0.55, CW*0.45]
  );
  TBL(
    ['Method','Endpoint','Description'],
    [
      ['POST','/api/payments/invoices','Generate premium invoice'],
      ['GET','/api/payments/invoices/customer/{id}','List invoices for customer'],
      ['POST','/api/payments','Record a payment'],
      ['GET','/api/payments/customer/{id}','Payment history'],
      ['PUT','/api/payments/{id}/refund','Process refund'],
    ],
    [38,175,CW-38-175]
  );
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 7 — DATABASE SCHEMA
// ═════════════════════════════════════════════════════════════════════════════
function s7(){
  newPage(); H1('7. Database Schema');
  P('Each service owns its data in a dedicated MySQL schema. All entities include createdAt (immutable) and updatedAt (auto-updated) fields.');
  sp(4);

  H2('7.1  users  (auth schema)');
  TBL(
    ['Field','Type','Notes'],
    [
      ['id','BIGINT PK','Auto-generated'],
      ['username','VARCHAR','Unique login identifier'],
      ['password','VARCHAR','BCrypt-hashed — plain-text never stored'],
      ['email','VARCHAR','Unique email address'],
      ['full_name','VARCHAR','Display name'],
      ['role','ENUM','ADMIN | AGENT | POLICYHOLDER | UNDERWRITER | CLAIMS_ADJUSTER | COMPLIANCE_OFFICER'],
      ['account_status','ENUM','PENDING_PASSWORD_CHANGE | ACTIVE | DISABLED'],
      ['enabled','BOOLEAN','Spring Security enabled flag'],
      ['temp_password_expires_at','TIMESTAMP','Expiry for admin-generated temp passwords'],
      ['phone','VARCHAR','Optional contact number'],
    ],
    [148,70,CW-148-70]
  );

  H2('7.2  customers  (customer schema)');
  TBL(
    ['Field','Type','Notes'],
    [
      ['id','BIGINT PK','Auto-generated'],
      ['user_id','BIGINT','FK → auth.users.id'],
      ['full_name / date_of_birth','VARCHAR / DATE','Name and age verification'],
      ['email / phone','VARCHAR','Contact details'],
      ['address / city / state / pincode','VARCHAR','Physical address fields'],
      ['kyc_status','ENUM','PENDING | UPLOADED | VERIFIED | REJECTED'],
      ['kyc_document_type','VARCHAR','Aadhaar, PAN, Passport, etc.'],
      ['kyc_document_number','VARCHAR','Document identifier'],
      ['kyc_document_path','VARCHAR','Server-side file path to uploaded document'],
    ],
    [168,70,CW-168-70]
  );

  H2('7.3  policies  (policy schema)');
  TBL(
    ['Field','Type','Notes'],
    [
      ['id','BIGINT PK','Auto-generated'],
      ['policy_number','VARCHAR','Unique — format: POL-{timestamp}'],
      ['customer_id / agent_id','BIGINT','FK → customer / auth services'],
      ['created_by_user_id','BIGINT','Four-Eyes: creator ID'],
      ['policy_type','ENUM','HEALTH | LIFE | VEHICLE | TRAVEL _INSURANCE'],
      ['coverage_amount / premium_amount','DECIMAL','Values in Rs.'],
      ['premium_frequency','ENUM','MONTHLY | QUARTERLY | HALF_YEARLY | ANNUALLY'],
      ['start_date / end_date','DATE','Policy validity window'],
      ['status','ENUM','DRAFT | PENDING_REVIEW | ACTIVE | EXPIRED | CANCELLED...'],
      ['underwriter_approval_signature','VARCHAR','UW-{underwriterId}-{timestamp}'],
      ['approved_by_underwriter_id','BIGINT','Four-Eyes: approver ID (≠ creator)'],
      ['rejection_reason','TEXT','Populated when status = CANCELLED'],
    ],
    [172,68,CW-172-68]
  );

  H2('7.4  claims  (claims schema)');
  TBL(
    ['Field','Type','Notes'],
    [
      ['id','BIGINT PK','Auto-generated'],
      ['claim_number','VARCHAR','Unique claim reference'],
      ['policy_id / customer_id','BIGINT','FK → policy / customer services'],
      ['assigned_adjuster_id','BIGINT','Four-Eyes: reviewing adjuster'],
      ['submitted_by_user_id','BIGINT','Four-Eyes: original submitter'],
      ['claim_type','ENUM','ACCIDENT | THEFT | FIRE | HEALTH | DEATH | TRAVEL...'],
      ['claim_date','DATE','Date of incident'],
      ['amount_requested','DECIMAL','Claim amount in Rs.'],
      ['status','ENUM','SUBMITTED | UNDER_REVIEW | APPROVED | SETTLED | CLOSED...'],
      ['rejection_reason','TEXT','Populated on rejection'],
      ['deleted_at / deleted_by','TIMESTAMP / BIGINT','Soft-delete fields'],
    ],
    [152,68,CW-152-68]
  );
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 8 — API REFERENCE
// ═════════════════════════════════════════════════════════════════════════════
function s8(){
  newPage(); H1('8. API Reference');
  P('All API calls (except auth) route through the API Gateway on port 8080. Every protected endpoint requires:');
  CODE('Authorization: Bearer <JWT_TOKEN>');
  P('The Axios client also automatically attaches X-User-Id and X-User-Role headers to every request.');
  sp(4);

  H2('8.1  Auth Endpoints  (direct to port 8081)');
  TBL(
    ['Method','Endpoint','Request Body / Params','Response'],
    [
      ['POST','/api/auth/login','{ username, password }','{ token, role, userId, mustChangePassword }'],
      ['POST','/api/auth/register','{ username, password, email, fullName, phone }','{ id, username, role }'],
      ['PUT','/api/auth/change-password','{ oldPassword, newPassword }','200 OK + new JWT'],
      ['POST','/api/auth/admin/appoint-staff','{ username, email, fullName, role, phone }','{ tempPassword, userId }'],
      ['PUT','/api/auth/admin/users/{id}/toggle-status','—','200 OK'],
      ['GET','/api/auth/audit-logs','?page=0&size=50','Page<AuditLogDTO>'],
    ],
    [38,138,130,CW-38-138-130]
  );

  H2('8.2  Notification Service  (port 8086)');
  TBL(
    ['Method','Endpoint','Description'],
    [
      ['POST','/api/notifications/send','Trigger email or in-app notification'],
      ['GET','/api/notifications/user/{id}','Get all notifications for a user'],
      ['PUT','/api/notifications/{id}/read','Mark notification as read'],
      ['POST','/api/notifications/{id}/retry','Retry a failed email'],
      ['GET','/api/notifications','Admin: list all notifications'],
    ],
    [38,168,CW-38-168]
  );

  H2('8.3  Compliance Service  (direct to port 8087)');
  TBL(
    ['Method','Endpoint','Description'],
    [
      ['POST','/api/compliance/reports','Generate a compliance report'],
      ['GET','/api/compliance/reports','List all reports'],
      ['GET','/api/compliance/reports/{id}','Get report by ID'],
      ['GET','/api/compliance/reports/type/{t}','Filter by report type'],
      ['PUT','/api/compliance/reports/{id}/status','Update report status'],
    ],
    [38,168,CW-38-168]
  );

  H2('8.4  HTTP Status Codes');
  TBL(
    ['Code','Meaning','When Returned'],
    [
      ['200','OK','Successful GET, PUT, DELETE'],
      ['201','Created','Successful POST — resource created'],
      ['400','Bad Request','Validation failure or malformed body'],
      ['401','Unauthorized','Missing, expired, or invalid JWT'],
      ['403','Forbidden','Valid token but insufficient role'],
      ['404','Not Found','Resource does not exist'],
      ['409','Conflict','Duplicate username or email'],
      ['500','Internal Server Error','Unexpected backend failure'],
    ],
    [38,118,CW-38-118]
  );
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 9 — SECURITY
// ═════════════════════════════════════════════════════════════════════════════
function s9(){
  newPage(); H1('9. Authentication & Security');

  H2('9.1  JWT Authentication Flow');
  ['User submits credentials to POST /api/auth/login',
   'Auth service validates password against BCrypt hash',
   'JWT signed with server secret (HS256); payload: userId, username, role, expiry',
   'Frontend stores token in localStorage; AuthContext decodes claims',
   'Every request carries Authorization: Bearer <token>',
   'JwtAuthenticationFilter validates token before processing each request',
   'On 401, Axios interceptor calls logout() and redirects to /login',
  ].forEach((s,i)=>NL(i+1,s));

  H2('9.2  Password Security');
  ['BCrypt hashing — plain-text passwords never stored anywhere',
   'Admin-created staff receive temp passwords with expiry timestamps',
   'First-login flag (mustChangePassword: true) forces /change-password redirect before any other navigation',
   'Old password verification required before any change is accepted',
  ].forEach(BUL);

  H2('9.3  Role Enforcement at Service Layer');
  TBL(
    ['Spring Annotation','Permitted Roles'],
    [
      ["@PreAuthorize(\"hasRole('ADMIN')\")",'ADMIN only'],
      ["@PreAuthorize(\"hasRole('UNDERWRITER')\")",'UNDERWRITER only'],
      ["@PreAuthorize(\"hasRole('CLAIMS_ADJUSTER')\")",'CLAIMS_ADJUSTER only'],
      ["@PreAuthorize(\"hasAnyRole('ADMIN','AGENT')\")",'ADMIN or AGENT'],
      ["@PreAuthorize(\"hasAnyRole('ADMIN','COMPLIANCE_OFFICER')\")",'ADMIN or COMPLIANCE_OFFICER'],
      ["@PreAuthorize(\"isAuthenticated()\")",'Any valid JWT holder'],
    ],
    [240,CW-240]
  );

  H2('9.4  Security Best Practices');
  BOX([
    {text:'Implemented Security Controls:', bold:true},
    '• BCrypt password hashing — no plain-text storage',
    '• JWT expiry enforced server-side; auto-logout on 401',
    '• Four-Eyes dual-control for policies and claims',
    '• @PreAuthorize at every sensitive endpoint',
    '• Soft-delete preserves immutable audit trail',
    '• Full audit logging with IP, timestamp, and context',
    '• CORS configured per service; Authorization header explicitly allowed',
  ], C.bBg, C.secondary);
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 10 — WORKFLOWS
// ═════════════════════════════════════════════════════════════════════════════
function s10(){
  newPage(); H1('10. Core Business Workflows');

  H2('10.1  Policyholder Onboarding');
  [['Self-Registration','Visit /register, submit credentials. Role = POLICYHOLDER.'],
   ['Profile Creation','On first login, Customer record created and linked to user account.'],
   ['KYC Upload','Upload identity document. Status → UPLOADED.'],
   ['KYC Review','Agent or Admin sets status to VERIFIED or REJECTED.'],
   ['Policy Purchase','Buy Policy button activates once KYC = VERIFIED.'],
  ].forEach(([t,d])=>BUL(`${t}: ${d}`));

  H2('10.2  Policy Lifecycle');
  TBL(
    ['Step','Actor','Action','Status After'],
    [
      ['1','Agent / PH','Create policy','DRAFT'],
      ['2','Agent / Admin','Submit for underwriting (Health/Life only)','PENDING_REVIEW'],
      ['3','Underwriter','Approve','PENDING_PAYMENT'],
      ['3b','Underwriter','Reject (reason required)','CANCELLED'],
      ['4','Policyholder','Pay premium','ACTIVE'],
      ['5','System','End date passes','EXPIRED'],
      ['6','PH / Admin','Renew','ACTIVE (new term)'],
      ['7','PH / Admin','Cancel','CANCELLED'],
    ],
    [28,96,148,CW-28-96-148]
  );
  sp(4);
  BOX([
    {text:'Auto-Approval:', bold:true},
    'Vehicle and Travel Insurance skip PENDING_REVIEW — they move directly DRAFT → PENDING_PAYMENT. Only Health and Life require underwriter review.',
  ], C.bBg, C.secondary);

  H2('10.3  Claims Workflow');
  TBL(
    ['Step','Actor','Action','Status After'],
    [
      ['1','PH / Agent','Submit claim with evidence','SUBMITTED'],
      ['2','Admin / System','Assign to adjuster','UNDER_REVIEW'],
      ['3','Adjuster','Request more documents','DOCUMENTS_REQUIRED'],
      ['4','Policyholder','Upload documents','UNDER_REVIEW'],
      ['5','Adjuster','Approve','APPROVED'],
      ['5b','Adjuster','Reject (reason required)','REJECTED'],
      ['6','Adjuster','Create settlement','SETTLED'],
      ['7','Admin','Archive','CLOSED'],
    ],
    [28,94,148,CW-28-94-148]
  );

  H2('10.4  Payment Flow');
  [['Invoice Generation','Policy → PENDING_PAYMENT creates an Invoice with premium amount and due date.'],
   ['Payment Recording','Policyholder picks method, submits reference. Payment created with PENDING status.'],
   ['Confirmation','On verification: payment → SUCCESS, policy → ACTIVE.'],
   ['Failure','Failed payments stay as FAILED. A new payment attempt can be created.'],
   ['Refund','Admin issues refund → status → REFUNDED + notification email sent.'],
  ].forEach(([t,d])=>BUL(`${t}: ${d}`));

  H2('10.5  Staff Appointment Flow');
  [['Admin Creates Staff','Fills Appoint Staff form: name, email, role, phone.'],
   ['Temp Credentials','System generates secure temp password with expiry timestamp.'],
   ['First Login','JWT response contains mustChangePassword: true.'],
   ['Force Change','Frontend redirects to /change-password; new password required.'],
   ['Activated','account_status → ACTIVE. Full role-based access granted.'],
  ].forEach(([t,d])=>BUL(`${t}: ${d}`));
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 11 — NOTIFICATIONS
// ═════════════════════════════════════════════════════════════════════════════
function s11(){
  newPage(); H1('11. Notifications System');
  P('The Notification Service (port 8086) provides centralised, event-driven notifications supporting email delivery via Spring Mail and in-app tracking with per-user read/unread state.');
  sp(4);
  H2('11.1  Event Categories  (28+ types)');
  TBL(
    ['Group','Event Types'],
    [
      ['Policy','POLICY_CREATED, APPROVED, REJECTED, ACTIVATED, RENEWED, CANCELLED, EXPIRY_REMINDER, PENDING_REVIEW'],
      ['Claims','CLAIM_SUBMITTED, UNDER_REVIEW, DOCUMENTS_REQUIRED, APPROVED, REJECTED, SETTLED'],
      ['Payment','PAYMENT_DUE, RECEIVED, FAILED, REFUNDED'],
      ['KYC','KYC_UPLOADED, VERIFIED, REJECTED'],
      ['Account','ACCOUNT_CREATED, PASSWORD_CHANGED, STAFF_APPOINTED'],
      ['Compliance','REPORT_GENERATED, SUBMITTED, APPROVED'],
      ['General','CUSTOMER_CREATED, GENERAL'],
    ],
    [86,CW-86]
  );
  H2('11.2  Notification Entity Fields');
  ['userId / recipientEmail / recipientName — Recipient identification',
   'title / subject / message — Content for email and in-app display',
   'receiverRole — Role of the intended recipient for filtering',
   'relatedEntityId / relatedPage — Deep-link data for in-app navigation',
   'isRead — Per-user boolean read/unread state',
   'channel — EMAIL | SMS | IN_APP',
   'status — PENDING | SENT | FAILED | SKIPPED',
   'errorMessage — Failure reason for retry mechanism',
   'createdAt / sentAt — Creation and delivery timestamps',
  ].forEach(BUL);
  H2('11.3  Email Delivery & Retry');
  P('EmailService uses JavaMailSender for HTML emails. Failed deliveries record the error message and can be retried via POST /api/notifications/{id}/retry. SMTP config (host, port, username, password) is provided via environment variables.');
  H2('11.4  PDF Policy Certificate');
  P('PolicyPdfService generates a printable PDF policy certificate when a policy reaches ACTIVE status. The PDF is emailed to the policyholder as an attachment alongside the activation notification.');
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 12 — COMPLIANCE
// ═════════════════════════════════════════════════════════════════════════════
function s12(){
  newPage(); H1('12. Compliance & Audit');
  H2('12.1  Report Types');
  TBL(
    ['Report Type','Description'],
    [
      ['IRDAI_QUARTERLY','IRDAI quarterly regulatory submission'],
      ['IRDAI_ANNUAL','IRDAI full-year regulatory filing'],
      ['GDPR_COMPLIANCE','GDPR compliance and data processing status report'],
      ['CLAIMS_ANALYSIS','Claims volume, approval rates, settlement amounts'],
      ['PREMIUM_COLLECTION','Premium income by policy type and period'],
      ['POLICY_SUMMARY','Active/expired/cancelled breakdown by type and agent'],
      ['AUDIT_SUMMARY','Condensed audit events for a date range'],
      ['KPI_REPORT','Key performance indicators for executive review'],
      ['CUSTOM','Ad-hoc report with user-defined scope and metrics'],
    ],
    [116,CW-116]
  );
  H2('12.2  Report Lifecycle');
  [['GENERATED','Compliance Officer generates report with period and scope selected.'],
   ['SUBMITTED','Report submitted to regulatory body; status updated in system.'],
   ['APPROVED','Authority acknowledges approval; status updated.'],
   ['ARCHIVED','Archived for long-term retention and future audit reference.'],
  ].forEach(([s,d])=>BUL(`${s}: ${d}`));
  H2('12.3  Audit Log Events');
  ['USER_LOGIN / USER_LOGOUT',
   'USER_REGISTERED / STAFF_APPOINTED',
   'PASSWORD_CHANGED / CREDENTIALS_REGENERATED',
   'USER_STATUS_TOGGLED (enable/disable)',
   'POLICY_CREATED / APPROVED / REJECTED / CANCELLED',
   'CLAIM_SUBMITTED / APPROVED / REJECTED / SETTLED',
   'PAYMENT_RECEIVED / REFUNDED',
   'KYC_VERIFIED / KYC_REJECTED',
   'REPORT_GENERATED / SUBMITTED / APPROVED',
  ].forEach(BUL);
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 13 — DEPLOYMENT
// ═════════════════════════════════════════════════════════════════════════════
function s13(){
  newPage(); H1('13. Deployment & Infrastructure');
  H2('13.1  Docker Compose Services');
  TBL(
    ['Service','Image','Port','Depends On'],
    [
      ['mysql','mysql:8.0','3306','—'],
      ['eureka-server','Local build','8761','mysql'],
      ['api-gateway','Local build','8080','eureka-server'],
      ['auth-service','Local build','8081','mysql, eureka-server'],
      ['customer-service','Local build','8082','mysql, eureka-server'],
      ['policy-service','Local build','8083','mysql, eureka-server'],
      ['claims-service','Local build','8084','mysql, eureka-server'],
      ['payment-service','Local build','8085','mysql, eureka-server'],
      ['notification-service','Local build','8086','mysql, eureka-server'],
      ['compliance-service','Local build','8087','mysql, eureka-server'],
      ['analytics-service','Local build','8088','mysql, eureka-server'],
      ['frontend','Local + Nginx','3000','api-gateway'],
    ],
    [110,82,44,CW-110-82-44]
  );
  H2('13.2  Starting the Platform');
  H3('Option A — Docker Compose (Recommended)');
  CODE('docker-compose up --build');
  H3('Option B — Manual');
  ['Start MySQL 8.0 (root password: root123)',
   'Start eureka-server (port 8761) first',
   'Start api-gateway (port 8080)',
   'Start all other Spring Boot services in any order',
   'cd insurenext360-frontend && npm install && npm start',
  ].forEach((s,i)=>NL(i+1,s));
  H2('13.3  Health Check URLs');
  TBL(
    ['Service','URL'],
    [
      ['Eureka Dashboard','http://localhost:8761'],
      ['API Gateway Health','http://localhost:8080/actuator/health'],
      ['React Frontend','http://localhost:3000'],
      ['Auth Service Health','http://localhost:8081/actuator/health'],
      ['Swagger UI — Auth','http://localhost:8081/swagger-ui.html'],
    ],
    [140,CW-140]
  );
  H2('13.4  Service Package Structure');
  ['controller/ — REST endpoints with @PreAuthorize role enforcement',
   'service/ — Business logic and transaction management',
   'repository/ — Spring Data JPA interfaces',
   'entity/ — JPA entity classes mapped to MySQL tables',
   'dto/ — Request/Response Data Transfer Objects',
   'security/ — JwtAuthenticationFilter, CustomUserDetailsService',
   'exception/ — GlobalExceptionHandler for uniform error responses',
   'config/ — SecurityConfig, FeignConfig, SwaggerConfig',
  ].forEach(BUL);
}

// ═════════════════════════════════════════════════════════════════════════════
//  SECTION 14 — CONFIGURATION
// ═════════════════════════════════════════════════════════════════════════════
function s14(){
  newPage(); H1('14. Configuration Reference');

  H2('14.1  Environment Variables  (.env)');
  TBL(
    ['Variable','Default','Description'],
    [
      ['MYSQL_ROOT_PASSWORD','root123','MySQL root password'],
      ['DB_USERNAME','root','Spring DataSource username'],
      ['DB_PASSWORD','root123','Spring DataSource password'],
      ['EUREKA_PASSWORD','eureka123','Eureka server basic-auth password'],
      ['JWT_SECRET','(internal)','Override JWT signing secret'],
      ['MAIL_HOST','smtp.gmail.com','SMTP server for notification emails'],
      ['MAIL_PORT','587','SMTP port (TLS)'],
      ['MAIL_USERNAME','(set manually)','Email account for sending notifications'],
      ['MAIL_PASSWORD','(set manually)','App password for SMTP auth'],
    ],
    [130,90,CW-130-90]
  );

  H2('14.2  Default Admin Credentials');
  BOX([
    {text:'Change immediately after first deployment:', bold:true},
    '',
    'Username:  admin',
    'Password:  Admin@123',
    '',
    'The admin account is seeded automatically on first startup by the auth-service initialiser.',
  ], C.rBg, C.rBdr);

  H2('14.3  Frontend Environment');
  TBL(
    ['Variable','Value','Purpose'],
    [
      ['REACT_APP_API_URL','http://localhost:8080','API Gateway base URL'],
      ['REACT_APP_AUTH_URL','http://localhost:8081','Auth service direct URL'],
      ['PORT','3000','React dev server port'],
    ],
    [148,120,CW-148-120]
  );

  H2('14.4  Test Credentials  (Development)');
  TBL(
    ['Role','Username','Use For'],
    [
      ['ADMIN','admin','Full system administration'],
      ['AGENT','agent01','Customer onboarding and policy creation'],
      ['POLICYHOLDER','john_doe','End-user policy and claims flow'],
      ['UNDERWRITER','uw_smith','Policy approval workflow'],
      ['CLAIMS_ADJUSTER','adj_jones','Claims review and settlement'],
      ['COMPLIANCE_OFFICER','comp_lee','Report generation and audit logs'],
    ],
    [130,112,CW-130-112]
  );

  H2('14.5  Platform Summary');
  TBL(
    ['Aspect','Detail'],
    [
      ['Frontend','React 18.2.0 + React Router v6 + Axios'],
      ['Backend','Spring Boot 3.x — 9 independent microservices'],
      ['Service Discovery','Netflix Eureka (Spring Cloud)'],
      ['API Gateway','Spring Cloud Gateway — port 8080'],
      ['Authentication','JWT HS256 + BCrypt + RBAC'],
      ['Database','MySQL 8.0 — 7 independent schemas'],
      ['User Roles','6 roles with @PreAuthorize enforcement'],
      ['Four-Eyes','Policy approvals and claims adjudication'],
      ['Audit Logging','Full trail: action, IP, timestamp'],
      ['Policy Types','Health, Life, Vehicle, Travel'],
      ['Claim Statuses','7 statuses from SUBMITTED to CLOSED'],
      ['Payment Methods','8: UPI, cards, NEFT, RTGS, cheque, cash'],
      ['Compliance Reports','9 types including IRDAI and GDPR'],
      ['Notification Events','28+ automated categories'],
      ['Containerisation','Docker Compose with health checks'],
    ],
    [148,CW-148]
  );

  sp(12); HR(); sp(8);
  doc.fillColor(C.muted).font('Helvetica-Oblique').fontSize(8.5)
     .text(`InsureNext360 — Enterprise Insurance Platform  |  Version 1.0  |  ${DD}  |  Confidential`,
           ML, doc.y, {width:CW, align:'center'});
}

// ═════════════════════════════════════════════════════════════════════════════
//  BUILD
// ═════════════════════════════════════════════════════════════════════════════
cover();
toc();
s1(); s2(); s3(); s4(); s5();
s6(); s7(); s8(); s9(); s10();
s11(); s12(); s13(); s14();

doc.end();
console.log('PDF ready: ' + OUT);
