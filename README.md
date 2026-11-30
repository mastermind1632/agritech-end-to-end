# AgriTech Command Center: Industry Project (WIL) Documentation

| | |
|---|---|
| **Project name** | AgriTech Command Center: a farm business platform for South African smallholder farmers |
| **Institution** | Tshwane University of Technology (TUT): Software Development |
| **Module** | Industry Project (IP), 24 credits, weight 40, 6 months WIL (June – November 2026) |
| **Student** | Kgodiso Lebese |
| **Student number** | ______________________ |
| **Supervisor / Mentor** | ______________________ |
| **Repository** | https://github.com/mastermind1632/agritech-end-to-end |
| **Architecture** | 3-tier client–server: React PWA (presentation) → Spring Boot REST API (logic) → PostgreSQL (data) |
| **Date** | 1 December 2026 |

---

## Table of Contents

- [Phase 1: Proposal](#phase-1-proposal)
  - [1. Name of the Project](#1-name-of-the-project)
  - [2. Domain Analysis](#2-domain-analysis)
  - [3. Define the Problem](#3-define-the-problem)
  - [4. Define the Scope (IRBM)](#4-define-the-scope-irbm)
  - [5. Vision and Objectives (SMART)](#5-vision-and-objectives-smart)
  - [6. Users of the System](#6-users-of-the-system)
  - [7. Mandatory Functions (CRUD)](#7-mandatory-functions-crud)
  - [8. Functional Requirements](#8-functional-requirements)
  - [9. Non-functional Requirements](#9-non-functional-requirements)
  - [10. Use Cases](#10-use-cases)
  - [11. Tools and Technologies](#11-tools-and-technologies)
- [Phase 2: Modelling with Classes](#phase-2-modelling-with-classes)
- [Phase 3: User Interface](#phase-3-user-interface)
- [Phase 4: Database and Integration](#phase-4-build-the-database-and-demonstrate-integration)
- [Phase 5: Final Project Deliverance](#phase-5-final-project-deliverance)
- [Appendix: Project Plan](#appendix-project-plan)
- [Appendix: Technical Reference (setup, services, API)](#appendix-technical-reference)

---

# Phase 1: Proposal

## 1. Name of the Project

**AgriTech Command Center**: a farm business platform that helps South African smallholder and emerging farmers **sell their produce, formalise their business, understand their costs and prepare for export**, all from one mobile-friendly web application.

## 2. Domain Analysis

### 2.1 General field of business

The project sits in **agriculture and agribusiness (AgriTech)**, specifically the **smallholder and emerging farmer** sector in South Africa. Agriculture contributes directly to food security, rural employment and exports (citrus, avocados and subtropical fruit are among South Africa's largest agricultural exports). Most smallholder farmers, however, work informally. They sell at the farm gate or to middlemen, keep few written records, and find it hard to get finance, formal buyers or export markets.

### 2.2 Glossary / terminology

| Term | Meaning |
|---|---|
| **Smallholder / emerging farmer** | A farmer working a small area of land, often family-run, moving from subsistence to commercial farming. |
| **Listing** | Produce a farmer offers for sale on the market (product, grade, unit, price, quantity). |
| **COD (Cash on Delivery)** | The buyer pays when the produce is delivered. Both sides confirm payment in the system. |
| **Group buying (group order)** | Farmers pool orders for inputs (seed, fertiliser) to get bulk prices from suppliers. |
| **Dispute** | A formal complaint about an order (not delivered, wrong quality, etc.), resolved by an administrator. |
| **CIPC** | Companies and Intellectual Property Commission: registers companies and co-operatives. |
| **SARS** | South African Revenue Service: income tax, VAT and PAYE registration. |
| **VAT** | Value-Added Tax. Registration is compulsory above R1 million taxable turnover in 12 months. |
| **UIF / COIDA** | Unemployment Insurance Fund / Compensation for Occupational Injuries and Diseases Act: employer registrations. |
| **Compliance calendar** | A list of legal deadlines (returns, renewals) with reminders. |
| **Crop plan** | Crop, hectares, expected yield, price and cost per hectare, used to project 12-month cash flow. |
| **Cost per hectare** | Total spending on a crop divided by the area planted. |
| **PPECB** | Perishable Products Export Control Board: inspects and certifies perishable exports. |
| **HS code** | Harmonised System code that classifies a product for customs (e.g. 0804.40 Avocados). |
| **Export readiness** | How prepared a farmer is to export, measured as a score over 8 stages. |
| **OCR** | Optical Character Recognition: reading text from scanned or photographed documents. |
| **JWT** | JSON Web Token: a signed token that proves a user is logged in. |
| **Segmentation** | Grouping farmers with similar characteristics (K-means / K-modes clustering) for market insights. |
| **POPIA** | Protection of Personal Information Act: South Africa's data-privacy law. |

### 2.3 Business environment

- **Market access:** smallholders sell mostly through middlemen, who take a large share of the margin. Formal buyers (grocers, restaurants) need reliable supply, quality grades and invoices.
- **Formalisation:** to get finance, government support or formal buyers, a farm must usually be registered (CIPC), tax-compliant (SARS) and keep proper records.
- **Finance:** banks and development lenders ask for bank statements, cash-flow projections and proof of income.
- **Export:** export markets (EU, UK, SADC) pay more but need PPECB inspection, registrations, phytosanitary certificates and customs clearance.
- **Technology:** most farmers own an Android smartphone but have limited data, so the solution must be light, mobile-first and installable (PWA).

### 2.4 Tasks and procedures currently performed (as-is)

1. **Selling:** the farmer phones or WhatsApps known buyers or sells to a middleman at the farm gate. Prices are negotiated informally. There is no record of orders or payment.
2. **Payment:** cash on delivery, recorded (if at all) in a notebook. Disputes are settled verbally.
3. **Record keeping:** income and expenses are kept on paper or not at all. Bank statements are read manually.
4. **Business registration:** the farmer must find out on their own which registrations (CIPC, SARS, VAT, UIF, COIDA) apply, often through consultants.
5. **Planning:** crop and cash-flow planning is done from experience, with no written projection.
6. **Export:** the farmer must work out from many government websites which steps, documents and inspections are needed.

### 2.5 Customers and users

- **Farmers** (main customers): smallholder and emerging farmers who sell produce.
- **Buyers:** grocers, restaurants and households buying fresh produce.
- **Suppliers:** agricultural input suppliers (seed, fertiliser, equipment).
- **Administrators:** platform staff who verify users, moderate listings and resolve disputes.
- **Indirect stakeholders:** lenders, co-operatives, extension officers and export agents who receive reports from the farmer.

### 2.6 Competing software

| Product | What it does | Gap the AgriTech Command Center fills |
|---|---|---|
| **Khula! (Khula App)** | Fresh-produce marketplace and input buying in South Africa | No business-formalisation path, expense analysis or export workflow |
| **Facebook Marketplace / WhatsApp groups** | Informal selling | No order lifecycle, ratings, disputes or records |
| **Xero / Sage Business Cloud** | General accounting | Not farm-specific, costly, too complex for smallholders, no marketplace |
| **FarmTrace / Agrigateway / similar farm-management tools** | Farm records, traceability | Aimed at commercial farms; no marketplace or formalisation help |
| **Government portals (CIPC, SARS eFiling, PPECB)** | Single-purpose registration | Separate systems; no guidance or checklist across them |

### 2.7 Similarities to other domains

- **E-commerce marketplaces** (Takealot, Amazon): listings, orders, ratings, dispute handling.
- **Personal finance apps** (22seven): bank statement import and spending categorisation.
- **Compliance / tax software:** deadline calendars and reminders.
- **Logistics / delivery apps:** order status tracking and delivery confirmation codes.
- **Workflow / project management tools:** staged checklists with gates (the export workflow).

## 3. Define the Problem

**Difficulty:** smallholder farmers in South Africa **lose income and growth opportunities** because:

1. They depend on middlemen to sell produce and have **no trusted, recorded channel** to formal buyers.
2. They **lack financial records** (cost per crop, profit, cash flow), so they cannot price properly or qualify for finance.
3. **Formalising a farm business is confusing**: many separate authorities and deadlines, with penalties for missing them.
4. **Export requirements are complex and scattered**, so high-value export markets remain out of reach.

**Opportunity:** one affordable, mobile-friendly platform that combines a marketplace, a guided formalisation path, automatic expense analysis and an export-readiness workflow can **increase farmers' income, improve record keeping and open finance and export markets**.

## 4. Define the Scope (IRBM)

### 4.1 Narrowed problem

The project focuses on **Limpopo-based smallholder farmers** (the demo data uses Tzaneen and Polokwane) and delivers **five integrated modules**:

1. **Farm Market:** listings, cash-on-delivery orders, ratings, disputes and group buying.
2. **Business Builder:** a guided formalisation checklist, a compliance calendar and a crop plan with a 12-month cash-flow projection.
3. **Expense Analysis:** bank-statement upload (CSV, PDF, scan or photo), automatic categorisation, cost per crop and per hectare, and a lender report.
4. **Export Readiness (PPECB):** an 8-stage workflow with requirements, a readiness score and stage gates.
5. **Market Insights:** farmer segments, market prices and recommended next steps.

**Out of scope:** online card payments, logistics/courier integration, and a native mobile app (a PWA is used instead).

### 4.2 IRBM results chain

```mermaid
flowchart LR
    I["INPUTS<br/>Developer time (6 months)<br/>Laptop, Docker, GitHub<br/>Oracle Cloud (OCI) server<br/>Open-source stack<br/>Farmer and mentor input"] --> A["ACTIVITIES<br/>Requirements analysis<br/>UML modelling and DB design<br/>Build API, UI and services<br/>Testing and CI/CD<br/>Deployment and training"]
    A --> O["OUTPUTS<br/>Working 3-tier web app<br/>5 modules, 4 user roles<br/>42-table normalised database<br/>Test plan and user manual"]
    O --> OC["OUTCOMES<br/>Farmers sell directly to buyers<br/>Accurate financial records<br/>Registered, compliant farms<br/>Export-ready farmers"]
    OC --> IM["IMPACT<br/>Higher rural household income<br/>Job creation and food security<br/>Inclusive agricultural economy"]
```

| IRBM level | Description for this project |
|---|---|
| **Inputs** | 1 developer for 6 months; laptop, Docker Desktop, GitHub (code and CI/CD), an Oracle Cloud server for hosting; open-source tools (Java, Spring Boot, React, PostgreSQL, Python); domain knowledge from farmers and the industry mentor. |
| **Activities** | Domain analysis and requirements; UML modelling; database design and normalisation; developing the REST API, React UI, OCR document service and segmentation service; unit and integration testing; CI/CD and deployment; preparing the user manual. |
| **Outputs** | A deployed 3-tier application with 5 modules and 4 roles; 8 Flyway database migrations (42 tables); 17 backend test classes plus frontend and Python tests; documentation (this document, platform guide, deployment manual). |
| **Outcomes** | Farmers list and sell produce directly; know their cost per crop and profit; meet compliance deadlines; follow a clear export path; lenders receive standardised reports. |
| **Impact** | Higher and more stable income for rural households, more formal agribusinesses, better access to finance and export markets, and support for food security and job creation in rural communities. |

### 4.3 Assess, Think, Envision, Plan

| Step | Answer |
|---|---|
| **Assess: what is the current situation?** | Smallholders sell informally through middlemen, keep few records, find business registration and compliance confusing, and cannot reach export markets. |
| **Think: what caused it? Who is involved?** | Causes: no affordable digital tools built for smallholders, scattered government information, low financial literacy, middlemen controlling market access. Involved: farmers, buyers, input suppliers, government agencies (CIPC, SARS, PPECB), lenders and co-operatives. |
| **Envision: what are we going to achieve?** | One platform where a farmer can sell directly, see real costs and profit, follow a guided path to a formal business and prepare step by step for export. |
| **Plan: how, with whom, when, with what resources?** | **How:** agile two-week iterations following the 5 phases in this document. **With whom:** industry mentor, academic supervisor and test farmers/buyers. **When:** 6-month WIL period (see the [project plan](#appendix-project-plan)). **Resources:** open-source stack, Docker, GitHub Actions, Oracle Cloud server. |

## 5. Vision and Objectives (SMART)

**Vision:** *"To give every South African smallholder farmer the tools to sell directly, run a formal and profitable business, and reach export markets, from their phone."*

| # | Objective | S | M | A | R | T |
|---|---|---|---|---|---|---|
| O1 | Enable farmers to list produce and receive COD orders that move through a tracked lifecycle (pending → completed). | Marketplace with order lifecycle | 100% of order transitions logged; demo order completes end to end | Built with Spring Boot + React | Removes dependence on middlemen | By month 3 |
| O2 | Import a bank statement (CSV/PDF/photo) and categorise at least **80%** of transactions automatically. | Statement import and categoriser | % auto-categorised; balance check passes | Rules + OCR + optional AI | Gives farmers real cost records | By month 4 |
| O3 | Generate a personalised formalisation checklist and compliance calendar with reminders 30, 7 and 1 days before each deadline. | Business Builder | Reminders sent at 30/7/1 days | Rule engine + scheduler | Avoids penalties, enables finance | By month 4 |
| O4 | Provide an 8-stage export workflow with a readiness score for at least 3 products and 3 destinations. | Export Readiness | 3 products × 3 destinations; score 0–100% | Requirements stored in DB | Opens high-value markets | By month 5 |
| O5 | Deploy the full 3-tier system to a cloud server with automated CI/CD, API response times under 2 seconds for normal requests, and passing tests. | Deployment | Pipeline green; health `UP`; < 2 s | Docker + GitHub Actions + OCI | Makes the system usable in the field | By month 6 |

## 6. Users of the System

| User (role) | Description | Main responsibilities in the system |
|---|---|---|
| **Farmer** (`FARMER`) | Smallholder / emerging farmer | Register and log in; manage profile; create/update/delete listings; accept, dispatch and deliver orders; rate buyers; raise disputes; join group orders; use Business Builder, Expense Analysis and Export Readiness; view insights; manage the document vault. |
| **Buyer** (`BUYER`) | Grocer, restaurant or household | Browse listings; place COD orders; cancel before dispatch; confirm delivery code and payment; rate farmers; raise disputes. |
| **Supplier** (`SUPPLIER`) | Agricultural input supplier | Manage a supplier profile and products; serve group orders. |
| **Administrator** (`ADMIN`) | Platform staff | Manage users and verifications; moderate listings; resolve disputes; view statistics and the audit log; manage export requirements and review requirement changes; handle POPIA data requests; manage Business Builder steps. |
| **System (scheduled jobs)** | Background processes | Send compliance reminders; monitor official export-requirement pages; expire tokens. |

Admin accounts cannot be self-registered. They are created only by another admin or by start-up configuration.

## 7. Mandatory Functions (CRUD)

The system adds, updates and deletes data in the database for every main entity:

| Entity | Add / Register | Update | Delete / Remove | View |
|---|---|---|---|---|
| User (`farmers`) | `POST /api/farmers/register` | `PUT /api/farmers/me` (profile), avatar upload | Account deletion via POPIA data request (admin-approved) | `GET /api/farmers/me` |
| Produce listing | `POST /api/market/listings` | `PUT /api/market/listings/{id}` | `DELETE /api/market/listings/{id}` | `GET /api/market/listings` |
| Market order | `POST /api/market/orders` | status actions: confirm, dispatch, deliver, confirm payment | cancel / decline | `GET /api/market/orders/buying` and `/selling` |
| Review | `POST /api/market/reviews/{orderId}` | re-submit updates own review | — | `GET /api/market/reviews/ratings` |
| Expense / income | `POST /api/finance/expenses`, `/income` | `PUT` | `DELETE` | `GET /api/finance/{farmerId}/summary` |
| Crop plan | `POST /api/companion/crops` | `PUT /api/companion/crops/{id}` | `DELETE /api/companion/crops/{id}` | `GET /api/companion/plan` |
| Compliance deadline | `POST /api/companion/deadlines` (custom) | `PUT /api/companion/deadlines/{id}` (mark done) | `DELETE /api/companion/deadlines/{id}` | `GET /api/companion/deadlines` |
| Bank statement | upload `POST /api/statements` (multipart) | re-categorise transaction, confirm / reopen | `DELETE /api/statements/{id}` | `GET /api/statements` |
| Export workflow | `POST /api/export/workflows` | update item, `advance` stage | `close` / delete workflow | `GET /api/export/workflows` |
| Vault document | upload | rename / retype | delete | `GET /api/vault` |
| Supplier product | `POST /api/suppliers/{id}/products` | `PUT` | `DELETE` | `GET /api/suppliers` |

During testing, a listing was created (HTTP 201) and then deleted (HTTP 204) through the deployed system. See [Test results](#52-test-plan-and-test-cases).

## 8. Functional Requirements

### 8.1 Requirements list

| ID | Requirement | Module |
|---|---|---|
| FR1 | The system shall allow a user to register with name, contact (phone or e-mail), location, password and role (Farmer, Buyer or Supplier). | Accounts |
| FR2 | The system shall authenticate users with contact and password and issue an access token (30 min) and a refresh token (14 days). | Accounts |
| FR3 | The system shall allow users to reset a forgotten password through a one-time link. | Accounts |
| FR4 | Farmers shall create, update and delete produce listings (product, category, grade, unit, price, quantity, availability dates, location). | Farm Market |
| FR5 | Buyers shall search and filter listings and place COD orders; stock shall be reserved when an order is confirmed. | Farm Market |
| FR6 | The system shall enforce the order lifecycle: PENDING → CONFIRMED → DISPATCHED → DELIVERED → COMPLETED, with DECLINED, CANCELLED and DISPUTED branches. | Farm Market |
| FR7 | Delivery shall be confirmed with a 6-digit delivery code, and payment shall be confirmed by both buyer and seller. | Farm Market |
| FR8 | Buyers and sellers shall rate each other once per order (1–5 stars) and raise disputes that an admin resolves. | Farm Market |
| FR9 | Farmers shall create and join group orders for inputs from suppliers. | Farm Market |
| FR10 | The system shall build a personalised formalisation checklist (CIPC, SARS, VAT, UIF/COIDA…) from the farmer's business profile. | Business Builder |
| FR11 | The system shall generate a compliance calendar and send reminders 30, 7 and 1 days before each deadline. | Business Builder |
| FR12 | The system shall compute a 12-month cash-flow projection from the crop plan and export it to Excel. | Business Builder |
| FR13 | The system shall accept bank statements as CSV, PDF, scan or photo, extract transactions (OCR where needed) and check that the opening balance plus transactions equals the closing balance. | Expense Analysis |
| FR14 | The system shall categorise each transaction with a confidence value, learn from user corrections, and flag unusual transactions. | Expense Analysis |
| FR15 | The system shall report spending by month, category, crop and hectare, and export a lender report (CSV/Excel). | Expense Analysis |
| FR16 | The system shall show export requirements per product and destination and track an 8-stage workflow with a readiness score and stage gates. | Export Readiness |
| FR17 | The system shall show market prices, farmer segments and recommended next steps. | Market Insights |
| FR18 | The system shall notify users in-app and in real time (Server-Sent Events), with optional e-mail/SMS/WhatsApp according to preferences. | Notifications |
| FR19 | Admins shall manage users, verifications, listings, disputes, export requirements and data requests, and view statistics and the audit log. | Administration |
| FR20 | Users shall export their personal data and record consent (POPIA). | Privacy |

### 8.2 Inputs and outputs

| Inputs | Outputs |
|---|---|
| Registration and login details | Access and refresh tokens, user profile |
| Listing details, images | Public listing cards, seller's listing list |
| Orders (listing, quantity, delivery note), delivery code | Order status timeline, notifications, sales summary |
| Ratings and dispute details | Average ratings, dispute decisions |
| Business profile (turnover, employees, structure) | Personalised checklist, compliance calendar |
| Crop plan (crop, hectares, yield, price, cost, months) | 12-month cash-flow table, Excel file |
| Bank statement files (CSV, PDF, JPG/PNG) | Categorised transactions, cost per crop/ha, alerts, CSV/Excel lender report |
| Export product, destination, item progress | Requirement checklist, readiness score, stage status |
| Documents for the vault | Encrypted stored documents, download links |

### 8.3 Computations

- **Order total** = price per unit × quantity; **margin** = total − (cost per unit × quantity).
- **Stock reservation**: available quantity decreases when an order is confirmed and is restored on cancel or decline.
- **Average rating** per farmer/buyer = mean of ratings (1–5).
- **VAT obligation**: compulsory when 12-month turnover is above R1 000 000 (configurable).
- **Cash-flow projection**: per month, income = hectares × yield/ha × expected price in the harvest month; costs = hectares × cost/ha spread from planting to harvest; cumulative balance.
- **Statement balance check**: opening balance + Σ transactions = closing balance (PASS/FAIL).
- **Cost per crop and per hectare** = Σ categorised expenses for a crop ÷ hectares planted.
- **Export readiness score** = completed requirements ÷ applicable requirements × 100%, per stage and overall.
- **Farmer segmentation**: K-means/K-modes clustering on farm profile features.

### 8.4 Timing and synchronisation of events

- Access tokens expire after **30 minutes**; the client silently refreshes them with the refresh token (valid **14 days**; it rotates on each use).
- Login is limited to **5 attempts per contact and address every 15 minutes**.
- Order status changes are **sequential and logged** (`market_order_events`); a buyer may cancel only while the order is PENDING or CONFIRMED.
- A dispute must be answered by the other party before its `respond_by` deadline.
- A **daily scheduler** sends compliance reminders (30/7/1 days) and (optionally) checks official export pages for changes.
- **Real-time notifications** are pushed over Server-Sent Events as soon as an order or dispute changes.

## 9. Non-functional Requirements

### 9.1 Authentication (login / logout)

- **Login:** the user enters contact and password. Passwords are stored only as **BCrypt hashes**. On success the API returns a signed **JWT access token** (30 min) and a **refresh token** (14 days, stored hashed in `refresh_tokens`).
- **Optional MFA:** users can enable a time-based one-time password (TOTP authenticator app).
- **Password rule:** at least 8 characters with a letter and a number.
- **Brute-force protection:** 5 attempts per 15 minutes, after which HTTP 429 is returned.
- **Authorisation:** role-based access (FARMER, BUYER, SUPPLIER, ADMIN). Every admin endpoint returns 403 for non-admins (verified in testing).
- **Logout:** `POST /api/auth/logout` **revokes** the refresh token on the server and the client deletes its tokens; `logout-all` signs the user out on every device.
- **Password reset:** a one-time, expiring reset token is sent by e-mail or SMS.

### 9.2 Availability

- Deployed in **Docker containers** with `restart: unless-stopped`, so services restart automatically after a failure or reboot.
- **Health checks** (`/actuator/health`) on the API, database and services; Docker waits for the database to be healthy before starting the API.
- **CI/CD** (GitHub Actions) builds and deploys automatically on every push to `main`. Graceful shutdown avoids dropping requests during redeploys.
- **Target availability:** 99% during business hours (06:00–20:00).
- **Offline-friendly PWA:** the frontend can be installed on a phone and caches the app shell.
- **Daily database backups** with `pg_dump` (see Phase 5).

### 9.3 Other quality attributes

| Attribute | How it is met |
|---|---|
| Performance | Normal API requests complete in under 1 s (measured 0.0–0.8 s in testing); 10 MB upload limit. |
| Security | HTTPS overlay, CORS allow-list, JWT, BCrypt, encrypted document vault (AES), audit log, ownership checks on farmer data. |
| Usability | Mobile-first PWA, 5 languages, dark theme, plain-language messages. |
| Privacy (POPIA) | Consent records, personal-data export, data-deletion requests. |
| Maintainability | Layered architecture (controller → service → repository), Flyway-versioned schema, automated tests. |
| Portability | Runs anywhere Docker runs; images built for AMD64 and ARM64. |

## 10. Use Cases

### 10.1 Use case diagram

```mermaid
flowchart LR
    Farmer(["👤 Farmer"])
    Buyer(["👤 Buyer"])
    Supplier(["👤 Supplier"])
    Admin(["👤 Administrator"])

    subgraph SYS["AgriTech Command Center"]
        UC3(["Place COD order"])
        UC5(["Rate and raise dispute"])
        UC1(["Register / Log in / Log out"])
        UC2(["Manage produce listings"])
        UC4(["Process order<br/>confirm, dispatch, deliver"])
        UC6(["Join group order"])
        UC7(["Build business plan and<br/>compliance calendar"])
        UC8(["Upload and analyse<br/>bank statement"])
        UC9(["Track export readiness"])
        UC10(["View market insights"])
        UC11(["Manage supplier products"])
        UC12(["Resolve disputes"])
        UC13(["Manage users and listings"])
        UC14(["Manage export requirements"])
    end

    Farmer --- UC1 & UC2 & UC4 & UC5 & UC6 & UC7 & UC8 & UC9 & UC10
    Buyer --- UC1 & UC3 & UC5
    UC1 & UC11 & UC6 --- Supplier
    UC1 & UC12 & UC13 & UC14 --- Admin
```

### 10.2 Use case: Buy produce (Place a COD order)

| | |
|---|---|
| **Actors** | Buyer (primary), Farmer (secondary) |
| **Precondition** | Buyer is logged in; listing is ACTIVE with stock available |
| **Postcondition** | Order is COMPLETED, stock is reduced and both parties can rate each other |

**Main flow:**
1. Buyer opens **Farm Market** and searches or filters listings.
2. Buyer selects a listing and views details and the seller's rating.
3. Buyer enters quantity and a delivery note, then taps **Place order**.
4. System shows the order as **PENDING** and notifies the farmer.
5. Farmer opens **Selling**, reviews the order and taps **Confirm** (stock is reserved).
6. Farmer taps **Dispatch** when the produce leaves the farm.
7. On arrival, the buyer gives the farmer the **6-digit delivery code**; the farmer enters it and taps **Deliver**.
8. Buyer and farmer each tap **Confirm payment** (cash received / paid).
9. System marks the order **COMPLETED** and invites both parties to rate each other.

**Alternative flows:** 5a. Farmer taps **Decline** → order DECLINED. 3a/5b. Buyer cancels while PENDING/CONFIRMED → CANCELLED, stock released. 7a. Wrong code entered too many times → delivery blocked. 9a. Problem with the order → buyer taps **Raise dispute** → DISPUTED → admin resolves.

### 10.3 Use case: Upload and analyse a bank statement

| | |
|---|---|
| **Actor** | Farmer |
| **Precondition** | Farmer is logged in and has given consent for statement processing |
| **Postcondition** | Transactions are saved and categorised; reports are available |

1. Farmer opens **Statements** and taps **Upload**.
2. Farmer chooses a CSV, PDF or photo of the statement and gives consent.
3. System shows the extracted transactions with suggested categories and the balance check.
4. Farmer corrects any category marked **Needs review** and assigns crops.
5. Farmer taps **Confirm**.
6. Farmer opens **Analysis** to see spending per month, category, crop and hectare, and taps **Export** for a lender report.

### 10.4 Use case: Track export readiness

1. Farmer opens **Export Readiness** and selects a product (e.g. Avocados) and destination (e.g. EU).
2. System shows the requirement checklist grouped into 8 stages.
3. Farmer starts a workflow and marks each requirement as done, attaching documents from the vault.
4. Farmer views the readiness score and moves to the next stage when the stage gate is met.
5. After shipping, the farmer closes the workflow and records the outcome and lessons learned.

## 11. Tools and Technologies

| Tier / area | Technology | Purpose |
|---|---|---|
| **Presentation tier** | React 18, Vite, JavaScript (JSX), CSS, PWA manifest, Nginx | Mobile-first user interface, served by Nginx, which also proxies `/api` |
| **Logic tier** | Java 21, Spring Boot 4.1.1 (Web MVC, Security, Data JPA, Validation, Mail, Actuator), JWT, springdoc OpenAPI | REST API, business rules, security |
| **Data tier** | PostgreSQL 18, Flyway (8 migrations), Hibernate/JPA | Relational database and versioned schema |
| **Supporting services** | Python 3.12, FastAPI; Tesseract OCR (document-service); scikit-learn, K-modes (segmentation-service); LangChain/LangGraph + Ollama Qwen 2.5 (optional AI) | Statement OCR, farmer segmentation, AI assistant |
| **DevOps** | Docker, Docker Compose, GitHub, GitHub Actions, Oracle Cloud Infrastructure (OCI) | Containers, CI/CD, hosting |
| **Testing** | JUnit 5, Spring Boot Test, Python `unittest`, Node test runner (`node --test`) for frontend logic, manual API smoke tests | Quality assurance |
| **Design and tools** | IntelliJ IDEA / VS Code, Mermaid (UML), Postman / Swagger UI | Development, diagrams, API testing |

---

# Phase 2: Modelling with Classes

## 1. Class Diagram

The domain classes are JPA entities (`@Entity`) in the `tut.ac.za.AgriFinanceAPIs` package. The diagram shows the core classes. The full model has 41 entities.

```mermaid
classDiagram
    direction LR
    class Farmer {
        -String id
        -String name
        -String location
        -String contact
        -String passwordHash
        -String role
        -boolean mfaEnabled
        -LocalDateTime createdAt
        +register()
        +login()
        +updateProfile()
    }
    class Listing {
        -Long id
        -String sellerId
        -String product
        -String category
        -String grade
        -String unit
        -BigDecimal pricePerUnit
        -BigDecimal quantityAvailable
        -String status
        +create()
        +update()
        +delete()
        +reserveStock(qty)
    }
    class MarketOrder {
        -Long id
        -Long listingId
        -String buyerId
        -String sellerId
        -BigDecimal quantity
        -BigDecimal totalAmount
        -String status
        -String deliveryCode
        -boolean buyerConfirmedPaid
        -boolean sellerConfirmedPaid
        +confirm()
        +decline()
        +dispatch()
        +deliver(code)
        +confirmPayment()
        +cancel()
    }
    class MarketOrderEvent {
        -Long id
        -Long orderId
        -String fromStatus
        -String toStatus
        -LocalDateTime at
    }
    class MarketReview {
        -Long id
        -String targetType
        -String targetId
        -String reviewerId
        -int rating
        -String comment
    }
    class MarketDispute {
        -Long id
        -Long orderId
        -String reason
        -String status
        -String resolution
        +respond()
        +resolve()
    }
    class BusinessProfile {
        -String farmerId
        -String structure
        -BigDecimal turnover
        -int employees
    }
    class CropPlan {
        -Long id
        -String crop
        -BigDecimal hectares
        -BigDecimal yieldPerHa
        -BigDecimal expectedPrice
        -BigDecimal costPerHa
        -int plantMonth
        -int harvestMonth
        +projectCashFlow()
    }
    class ComplianceDeadline {
        -Long id
        -String code
        -String title
        -LocalDate dueDate
        -String status
    }
    class BankStatement {
        -String id
        -String fileName
        -String sourceType
        -BigDecimal openingBalance
        -BigDecimal closingBalance
        -String balanceCheck
        -String status
        +confirm()
    }
    class StatementTransaction {
        -Long id
        -LocalDate txnDate
        -String description
        -BigDecimal amount
        -String category
        -double confidence
        -String crop
        +recategorise()
    }
    class ExportWorkflow {
        -String id
        -String productCode
        -String destinationCode
        -int currentStage
        -String status
        +readinessScore()
        +advanceStage()
    }
    class ExportWorkflowItem {
        -Long id
        -Long requirementId
        -String status
    }
    class ExportRequirement {
        -Long id
        -int stage
        -String authority
        -String title
    }
    class Supplier {
        -String id
        -String name
    }
    class SupplierProduct {
        -Long id
        -String name
        -BigDecimal price
    }
    class GroupOrder {
        -String id
        -String product
        -String status
        +join()
    }
    class RefreshToken {
        -String id
        -String tokenHash
        -LocalDateTime expiresAt
        -LocalDateTime revokedAt
    }

    Farmer "1" --> "0..*" Listing : sells
    Farmer "1" --> "0..*" MarketOrder : buys / sells
    Listing "1" --> "0..*" MarketOrder : ordered in
    MarketOrder "1" *-- "1..*" MarketOrderEvent : history
    MarketOrder "1" --> "0..*" MarketReview : rated by
    MarketOrder "1" --> "0..1" MarketDispute : disputed by
    Farmer "1" --> "0..1" BusinessProfile
    Farmer "1" --> "0..*" CropPlan
    Farmer "1" --> "0..*" ComplianceDeadline
    Farmer "1" --> "0..*" BankStatement
    BankStatement "1" *-- "0..*" StatementTransaction
    Farmer "1" --> "0..*" ExportWorkflow
    ExportWorkflow "1" *-- "1..*" ExportWorkflowItem
    ExportWorkflowItem "0..*" --> "1" ExportRequirement
    Supplier "1" *-- "0..*" SupplierProduct
    Farmer "0..*" --> "0..*" GroupOrder : joins
    Farmer "1" --> "0..*" RefreshToken
```

**Layered design (per module):** `Controller` (REST endpoints) → `Service` (business rules, transactions) → `Repository` (Spring Data JPA) → `Entity` (table). Example: `OrderController` → `OrderService` → `MarketOrderRepository` → `MarketOrder`.

## 2. Sequence Diagram: Place and confirm an order

```mermaid
sequenceDiagram
    autonumber
    actor B as Buyer
    participant UI as React PWA
    participant NG as Nginx
    participant OC as OrderController
    participant SEC as JWT Filter
    participant OS as OrderService
    participant DB as PostgreSQL
    participant NS as NotificationService
    actor F as Farmer

    B->>UI: Select listing, enter quantity, tap "Place order"
    UI->>NG: POST /api/market/orders (Bearer JWT)
    NG->>SEC: forward request
    SEC->>SEC: validate JWT, load role BUYER
    SEC->>OC: authenticated request
    OC->>OS: place(buyerId, listingId, qty, note)
    OS->>DB: SELECT listing (status ACTIVE, stock >= qty)
    DB-->>OS: listing
    OS->>DB: INSERT market_orders (PENDING) + market_order_events
    OS->>NS: notify(seller, "New order")
    NS-->>F: in-app + live (SSE) notification
    OS-->>OC: OrderView
    OC-->>UI: 201 Created
    UI-->>B: Show order "Pending"
    F->>UI: Tap "Confirm"
    UI->>OC: POST /api/market/orders/{id}/confirm
    OC->>OS: confirm(orderId, sellerId)
    OS->>DB: BEGIN, UPDATE listing stock, UPDATE order CONFIRMED, INSERT event, COMMIT
    OS->>NS: notify(buyer, "Order confirmed")
    OC-->>UI: 200 OK
```

## 3. State Diagram: Market order

```mermaid
stateDiagram-v2
    [*] --> PENDING : buyer places order
    PENDING --> CONFIRMED : farmer confirms (stock reserved)
    PENDING --> DECLINED : farmer declines
    PENDING --> CANCELLED : buyer cancels
    CONFIRMED --> DISPATCHED : farmer dispatches
    CONFIRMED --> CANCELLED : buyer or farmer cancels (stock released)
    DISPATCHED --> DELIVERED : farmer enters correct delivery code
    DELIVERED --> COMPLETED : buyer and farmer both confirm payment
    DISPATCHED --> DISPUTED : dispute raised
    DELIVERED --> DISPUTED : dispute raised
    DISPUTED --> COMPLETED : admin resolves for seller
    DISPUTED --> CANCELLED : admin resolves for buyer
    DECLINED --> [*]
    CANCELLED --> [*]
    COMPLETED --> [*]
```

**State diagram: Export workflow**

```mermaid
stateDiagram-v2
    [*] --> Eligibility
    Eligibility --> MarketAccess : gate met
    MarketAccess --> Registrations : gate met
    Registrations --> ProductionCompliance : gate met
    ProductionCompliance --> ShipmentPreparation : gate met
    ShipmentPreparation --> Inspection : gate met
    Inspection --> CustomsClearance : PPECB inspection passed
    CustomsClearance --> ShippedAndClosed : cleared
    ShippedAndClosed --> [*] : outcome and lessons recorded
```

## 4. Activity Diagram: Bank statement analysis (with concurrent activities)

```mermaid
flowchart TD
    S((Start)) --> A[Farmer uploads statement file]
    A --> B{File type?}
    B -- CSV --> C[Parse rows directly]
    B -- PDF with text --> D[Extract text layer]
    B -- Scan or photo --> E[document-service: Tesseract OCR]
    C & D & E --> F[Detect bank and parse transactions]
    F --> FORK{{"Fork: run in parallel"}}
    FORK --> G[Check opening + transactions = closing balance]
    FORK --> H[Categorise each transaction<br/>rules → memory → optional AI]
    FORK --> I[Flag unusual or duplicate transactions]
    G & H & I --> JOIN{{"Join"}}
    JOIN --> J[Show transactions to farmer]
    J --> K{Any 'needs review'?}
    K -- Yes --> L[Farmer corrects category / crop]
    L --> M[System remembers correction]
    M --> J
    K -- No --> N[Farmer confirms statement]
    N --> O[Save to ledger: expenses and income]
    O --> P[Compute cost per crop, per ha, monthly report]
    P --> E2((End))
```

## 5. Component Diagram

```mermaid
flowchart LR
    subgraph Client["Presentation tier"]
        PWA["React PWA<br/>(pages: Market, Companion,<br/>Statements, Export, Admin…)"]
        API_JS["api.js<br/>(fetch + JWT refresh)"]
        PWA --> API_JS
    end
    subgraph Web["Web server"]
        NGINX["Nginx<br/>static files + /api proxy"]
    end
    subgraph Logic["Logic tier: Spring Boot API"]
        SEC["Security<br/>(JWT filter, roles)"]
        MKT["Marketplace<br/>(listings, orders, reviews, disputes)"]
        COMP["Business Companion<br/>(checklist, deadlines, crop plan)"]
        STM["Statements<br/>(parser, categoriser, analyser)"]
        EXP["Export Readiness"]
        INS["Insights / Recommendations"]
        NOTIF["Notifications<br/>(in-app, SSE, mail, SMS)"]
        ADM["Admin / Privacy / Vault"]
        REPO["JPA Repositories"]
        SEC --> MKT & COMP & STM & EXP & INS & ADM
        MKT & COMP & STM & EXP & INS & ADM --> REPO
        MKT & COMP & EXP --> NOTIF
    end
    subgraph Services["Supporting services (Python)"]
        DOC["document-service<br/>(PDF text + OCR)"]
        SEG["segmentation-service<br/>(K-means / K-modes)"]
        LC["langchain-service + Ollama<br/>(optional AI)"]
    end
    subgraph Data["Data tier"]
        PG[("PostgreSQL<br/>42 tables, Flyway")]
    end
    API_JS -->|HTTPS REST + SSE| NGINX --> SEC
    STM -->|REST| DOC
    INS -->|REST| SEG
    INS -->|REST| LC
    REPO -->|JDBC| PG
    SEG -->|SQL| PG
```

## 6. Deployment Diagram

```mermaid
flowchart TB
    subgraph Device["«device» Farmer / Buyer smartphone or PC"]
        BR["«artifact» Browser + installed PWA"]
    end
    subgraph Cloud["«node» Oracle Cloud (OCI) Linux VM: Docker Engine"]
        subgraph C1["«container» agritech-web (nginx:alpine)"]
            FE["«artifact» React build (dist/)"]
        end
        subgraph C2["«container» agritech-api (eclipse-temurin 21)"]
            JAR["«artifact» app.jar (Spring Boot)"]
        end
        subgraph C3["«container» agritech-postgres (postgres:18)"]
            DBX[("«database» agritech")]
            VOL[["«volume» postgres_data"]]
        end
        subgraph C4["«container» agritech-documents (python:3.12)"]
            OCR["«artifact» FastAPI + Tesseract"]
        end
        subgraph C5["«container» segmentation-service + worker"]
            SEGA["«artifact» FastAPI + scikit-learn"]
        end
    end
    subgraph GH["«node» GitHub"]
        REPO2["Repository"] --> CI["GitHub Actions CI/CD<br/>build, test, push images"]
        CI --> REG["GHCR image registry"]
    end
    BR -->|"HTTPS :443 / HTTP :3000"| C1
    C1 -->|"HTTP :8080 (internal network)"| C2
    C2 -->|"JDBC :5432"| C3
    C2 -->|"HTTP :8003"| C4
    C2 -->|"HTTP :8002"| C5
    C5 -->|"SQL :5432"| C3
    REG -->|"docker compose pull / up (SSH deploy)"| Cloud
```

---

# Phase 3: User Interface

## 1. Design User Interfaces

The UI is a **mobile-first React Progressive Web App** with a bottom/side navigation bar, light and dark themes, and translations into 5 languages. Screens (`frontend/src/pages`):

| Screen | Purpose | Main controls |
|---|---|---|
| **Login / Register** (`Login.jsx`) | Sign in, register, reset password | Contact, password, role picker, "Forgot password" |
| **Dashboard** | Overview of sales, deadlines, alerts | Summary cards, quick actions |
| **Farm Market** (`FarmMarket.jsx`, `Marketplace.jsx`) | Browse, list and buy produce | Search, filters, listing cards, "Place order", "New listing" |
| **Disputes** | Raise and follow disputes | Reason, description, status timeline |
| **Groups** | Group buying | Join group order, quantity |
| **Business Builder** (`Companion.jsx`) | Formalisation checklist, deadlines, crop plan | Checklist ticks, calendar, crop-plan form, "Export to Excel" |
| **Finance** | Income and expenses | Add/edit/delete entries, monthly chart |
| **Statements** | Upload and analyse bank statements | Upload, category dropdowns, "Confirm", "Export" |
| **Export Readiness** | 8-stage export workflow | Product/destination pickers, stage checklist, score bar |
| **Market Insights** (`Intelligence.jsx`) | Prices, segments, next steps | Charts, filters by crop and province |
| **Documents** | Encrypted document vault | Upload, type, download, delete |
| **Chat / AI** | Messaging and AI farm assistant | Conversation list, message box |
| **Notifications / Settings / Profile** | Alerts, preferences, account | Toggles, language, theme, MFA |
| **Supplier Portal** | Supplier products | Add/edit products |
| **Admin** | Platform administration | Users, verifications, listings, disputes, audit log |

### Screenshots of the implemented system

All screenshots were captured from the running system (`http://localhost:3000`) on 1 December 2026, using the demo accounts.

**Figure 1: Login screen (desktop).** Sign in with mobile number or e-mail, language picker, light/dark toggle, links to register and reset the password.

![Login screen](docs/screenshots/01-login.png)

**Figure 2: Login screen (mobile PWA).** The same screen on a 412 px phone display.

<img src="docs/screenshots/02-login-mobile.png" alt="Login on mobile" width="300">

**Figure 3: Farmer dashboard (Overview).** Income, expenses, profit, progress in each module, a 6-month income and expense chart, and next steps.

![Dashboard](docs/screenshots/03-dashboard.png)

**Figure 4: Farm Market.** Search and filter produce listings by category, price, rating, date and distance; cart, own listings and orders.

![Farm Market](docs/screenshots/04-farm-market.png)

**Figure 5: Farm Market on a phone.**

<img src="docs/screenshots/13-farm-market-mobile.png" alt="Farm Market on mobile" width="300">

**Figure 6: Supplier Shop.** Input products from suppliers, with ratings and contact.

![Supplier Shop](docs/screenshots/04b-supplier-shop.png)

**Figure 7: Group Orders.** Farmers pool demand to unlock supplier discounts.

![Group Orders](docs/screenshots/06b-group-orders.png)

**Figure 8: Business Builder.** A personalised formalisation checklist (CIPC, SARS, banking, employees, permits, records, business plan) with progress, calendar, business plan and farm profile.

![Business Builder](docs/screenshots/05-business-builder.png)

**Figure 9: My Finances.** Income, expenses, profit, monthly chart and biggest costs; Excel export.

![Finance](docs/screenshots/06-finance.png)

**Figure 10: Expense Analysis (bank statements).** Upload a statement (CSV, PDF, scan or photo) with POPIA consent, then view the analysis.

![Statements](docs/screenshots/07-statements.png)

**Figure 11: Export Readiness.** Export plans per product and destination (e.g. Avocados → EU) with stage and readiness score.

![Export Readiness](docs/screenshots/08-export-readiness.png)

**Figure 12: Market Insights.** Produce market opportunities, listings and demand insights from the segmentation service.

![Market Insights](docs/screenshots/09-market-insights.png)

**Figure 13: AI farm assistant.** Ask questions about the farm; answers use the farm's own records and cite sources. Planting, pest, soil and VAT questions are answered word for word from verified guides, so the small local model cannot give wrong advice, and questions with no verified source get an honest "I won't guess" reply. Also shows farm comparisons.

![AI assistant](docs/screenshots/10-ai-assistant.png)

**Figure 14: Documents vault.** Encrypted storage for certificates, permits and contracts, with expiry reminders.

![Documents](docs/screenshots/11-documents.png)

**Figure 15: Notifications.** Order, deadline and verification notifications with read/unread filter.

![Notifications](docs/screenshots/12-notifications.png)

**Figure 16: Supplier portal (Supplier role).** Supplier profile and product management.

![Supplier portal](docs/screenshots/14-supplier-portal.png)

**Figure 17: Admin console (Administrator role).** Users, disputes, verification, content, listings, audit log and POPIA requests, with platform statistics.

![Admin console](docs/screenshots/15-admin.png)

## 2. Demo the Prototype

1. Start the system (see [Deployment manual](#54-application-deployment-and-user-manual)).
2. Open `http://localhost:3000` and sign in as the demo farmer **0710000001 / Demo@2026**.
3. Demo flow: Dashboard → Farm Market (create a listing) → log in as buyer **0720000001** and place an order → back as the farmer: confirm, dispatch, deliver → Business Builder → Statements (upload `docs/samples`) → Export Readiness (Avocados → EU) → log in as admin **0700000000** for the admin console.

## 3. Evaluate the User Interface: Heuristic Evaluation

Evaluation against **Nielsen's 10 usability heuristics**. Severity: 0 = none, 1 = cosmetic, 2 = minor, 3 = major, 4 = catastrophe.

| # | Heuristic | How the system meets it | Possible usability defect found | Severity | Recommendation |
|---|---|---|---|---|---|
| 1 | Visibility of system status | Order status timeline, upload progress, live notifications, unread badge | Slow statement OCR on large scans gives limited progress feedback | 2 | Show a step-by-step progress indicator during OCR |
| 2 | Match between system and real world | Farming terms (hectare, grade, harvest month), plain language, 5 languages | Some compliance terms (COIDA, UIF) may be unfamiliar | 2 | Add "What is this?" tooltips linking to the glossary |
| 3 | User control and freedom | Cancel order before dispatch, edit/delete listings, re-open a confirmed statement, undo category changes | Once an order is dispatched the buyer cannot cancel; they must raise a dispute | 2 | Explain this clearly on the order screen before the buyer places an order |
| 4 | Consistency and standards | Same card layout, button styles and colours across modules | Buttons mix icon-only and text labels on some pages | 1 | Always show a text label next to icons on mobile |
| 5 | Error prevention | Role checks, stock checks, delivery code, confirmation before delete | Order quantity could exceed stock between viewing and ordering | 2 | Re-check stock and show the live quantity on the order form |
| 6 | Recognition rather than recall | Drop-downs for crops, provinces, categories, products, destinations | Delivery code must be remembered by the buyer | 1 | Show the code prominently on the buyer's order card |
| 7 | Flexibility and efficiency | Filters, CSV/Excel exports, PWA install, keyboard use on desktop | No bulk edit of listings | 1 | Add multi-select for price/stock updates |
| 8 | Aesthetic and minimalist design | Clean cards, light/dark theme, one main action per screen | Dashboard can feel busy for first-time users | 1 | Collapse advanced cards by default |
| 9 | Help users recover from errors | Clear API messages, e.g. "Password must be at least 8 characters and include a letter and a number" | Network errors on poor connections can show a generic message | 2 | Show "You're offline, we'll retry" and retry automatically |
| 10 | Help and documentation | Platform guide, onboarding checklist, demo accounts | No in-app help centre | 2 | Add a Help page with short how-to videos/FAQs |

**Method:** an expert heuristic review of the deployed system (Figures 1–17), walking through every main task for each role. **Next step:** repeat the walkthrough with 3–5 real farmers and buyers to confirm the severity ratings.

## 4. Validate Fields (Verification and Validation)

| Field | Validation rule | Where enforced | Error message (example) |
|---|---|---|---|
| Name | Required, max 150 characters | UI + API + DB `NOT NULL` | "Please enter your name" |
| Contact | Required, unique, valid SA phone number (10 digits starting with 0) or e-mail | UI + API + DB `UNIQUE` | "This contact is already registered" |
| Password | ≥ 8 characters with a letter and a number | UI + `AuthService` | "Password must be at least 8 characters and include a letter and a number" |
| Role | One of FARMER, BUYER, SUPPLIER (ADMIN not self-service) | API | "Invalid role" |
| Listing product / unit | Required | API + DB `NOT NULL` | "Product is required" |
| Price per unit / quantity | Numeric, > 0, 2 decimals | UI + API + DB `numeric(12,2)` | "Enter a price greater than 0" |
| Order quantity | > 0 and ≤ stock available | `OrderService` | "Not enough stock available" |
| Delivery code | Exactly 6 digits; limited attempts | `OrderService` | "The delivery code is not correct" |
| Rating | Integer 1–5, once per order | API + DB `UNIQUE` | "You have already rated this order" |
| Dispute description | ≥ 10 characters | `DisputeService` | "Please describe what happened (at least 10 characters)" |
| Admin resolution note | ≥ 5 characters | `DisputeService` | "Explain the decision to both parties (at least 5 characters)" |
| Crop plan months | 1–12; hectares > 0 | UI + API | "Choose a month between 1 and 12" |
| Statement file | CSV/PDF/JPG/PNG, ≤ 10 MB | UI + Spring multipart limit | "File is too large (max 10 MB)" |
| MFA code | 6 digits, valid TOTP | `FarmerController` | "The authenticator code is not correct" |

**Verification** (are we building the product right?): unit tests, code review, CI build. **Validation** (are we building the right product?): demos with the mentor and test farmers, acceptance testing against FR1–FR20.

---

# Phase 4: Build the Database and Demonstrate Integration

## 1. Build the Database: data structures

- **DBMS:** PostgreSQL 18. **Schema management:** Flyway migrations `V1`–`V8` in `src/main/resources/db/migration` (Hibernate only *validates* the schema).
- **42 tables** grouped by module:

| Module | Tables |
|---|---|
| Accounts and security | `farmers`, `farmer_avatars`, `refresh_tokens`, `password_reset_tokens`, `audit_log` |
| Marketplace | `market_listings`, `market_listing_images`, `market_orders`, `market_order_events`, `market_reviews`, `market_disputes`, `group_orders`, `group_order_items` |
| Suppliers | `suppliers`, `supplier_products` |
| Finance | `expenses`, `income` |
| Business Builder | `business_profiles`, `companion_steps`, `companion_tasks`, `compliance_deadlines`, `crop_plans` |
| Expense Analysis | `bank_statements`, `statement_transactions`, `category_memory`, `allocation_rules` |
| Export Readiness | `export_products`, `export_destinations`, `export_requirements`, `export_requirement_changes`, `export_workflows`, `export_workflow_items` |
| Notifications | `notifications`, `user_notifications`, `notification_preferences`, `notification_deliveries` |
| Privacy and documents | `consent_records`, `data_requests`, `vault_documents` |
| AI and chat | `ai_recommendations`, `chat_messages` |

## 2. Manage Objects: schema and integrity constraints

### 2.1 Entity Relationship Diagram (core)

```mermaid
erDiagram
    FARMERS ||--o{ MARKET_LISTINGS : "sells"
    FARMERS ||--o{ MARKET_ORDERS : "buys"
    MARKET_LISTINGS ||--o{ MARKET_ORDERS : "ordered in"
    MARKET_ORDERS ||--|{ MARKET_ORDER_EVENTS : "logs"
    MARKET_ORDERS ||--o{ MARKET_REVIEWS : "reviewed"
    MARKET_ORDERS ||--o{ MARKET_DISPUTES : "disputed"
    FARMERS ||--o{ CROP_PLANS : "plans"
    FARMERS ||--o{ COMPLIANCE_DEADLINES : "must meet"
    FARMERS ||--o{ BANK_STATEMENTS : "uploads"
    BANK_STATEMENTS ||--o{ STATEMENT_TRANSACTIONS : "contains"
    FARMERS ||--o{ EXPORT_WORKFLOWS : "runs"
    EXPORT_PRODUCTS ||--o{ EXPORT_WORKFLOWS : "for product"
    EXPORT_DESTINATIONS ||--o{ EXPORT_WORKFLOWS : "to destination"
    EXPORT_WORKFLOWS ||--|{ EXPORT_WORKFLOW_ITEMS : "tracks"
    EXPORT_REQUIREMENTS ||--o{ EXPORT_WORKFLOW_ITEMS : "checked by"
    FARMERS ||--o{ REFRESH_TOKENS : "holds"

    FARMERS {
        varchar id PK
        varchar name
        varchar location
        varchar contact UK
        varchar password_hash
        varchar role
        timestamp created_at
    }
    MARKET_LISTINGS {
        bigint id PK
        varchar seller_id FK
        varchar product
        varchar unit
        numeric price_per_unit
        numeric quantity_available
        varchar status
    }
    MARKET_ORDERS {
        bigint id PK
        bigint listing_id FK
        varchar buyer_id FK
        varchar seller_id FK
        numeric quantity
        numeric total_amount
        varchar status
        varchar delivery_code
    }
    MARKET_ORDER_EVENTS {
        bigint id PK
        bigint order_id FK
        varchar from_status
        varchar to_status
    }
    MARKET_REVIEWS {
        bigint id PK
        varchar reviewer_id FK
        varchar target_id
        bigint order_id FK
        int rating
    }
    MARKET_DISPUTES {
        bigint id PK
        bigint order_id FK
        varchar raised_by FK
        varchar against_id FK
        varchar reason
        varchar status
    }
    CROP_PLANS {
        bigint id PK
        varchar farmer_id FK
        varchar crop
        numeric hectares
        int plant_month
        int harvest_month
    }
    COMPLIANCE_DEADLINES {
        bigint id PK
        varchar farmer_id FK
        varchar code
        date due_date
        varchar status
    }
    BANK_STATEMENTS {
        varchar id PK
        varchar farmer_id FK
        varchar file_name
        numeric opening_balance
        numeric closing_balance
        varchar balance_check
    }
    STATEMENT_TRANSACTIONS {
        bigint id PK
        varchar statement_id FK
        date txn_date
        numeric amount
        varchar category
        float confidence
    }
    EXPORT_PRODUCTS {
        varchar code PK
        varchar name
        varchar hs_code
    }
    EXPORT_DESTINATIONS {
        varchar code PK
        varchar name
        varchar region
    }
    EXPORT_REQUIREMENTS {
        bigint id PK
        int stage
        varchar authority
        varchar title
    }
    EXPORT_WORKFLOWS {
        varchar id PK
        varchar farmer_id FK
        varchar product_code FK
        varchar destination_code FK
        int current_stage
    }
    EXPORT_WORKFLOW_ITEMS {
        bigint id PK
        varchar workflow_id FK
        bigint requirement_id FK
        varchar status
    }
    REFRESH_TOKENS {
        varchar id PK
        varchar farmer_id FK
        varchar token_hash UK
        timestamp expires_at
    }
```

### 2.2 Integrity constraints used

| Constraint type | Example from the schema |
|---|---|
| **Primary key** | `farmers.id varchar(36) PRIMARY KEY` (UUID); `market_orders.id bigint GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY` |
| **Foreign key + cascade** | `statement_transactions.statement_id REFERENCES bank_statements(id) ON DELETE CASCADE` |
| **Foreign key (restrict)** | `export_workflow_items.requirement_id REFERENCES export_requirements(id)` |
| **Unique** | `farmers.contact UNIQUE`; `refresh_tokens.token_hash UNIQUE` |
| **Composite unique** | `uk_market_review_once UNIQUE (reviewer_id, target_type, target_id, order_id)`: one review per order; `uk_compliance_deadline UNIQUE (farmer_id, code, due_date)`; `uk_export_item UNIQUE (workflow_id, requirement_id)` |
| **NOT NULL** | `market_listings.price_per_unit numeric(12,2) NOT NULL` |
| **Default** | `bank_statements.balance_check DEFAULT 'UNKNOWN'`; `compliance_deadlines.status DEFAULT 'UPCOMING'` |
| **Domain / precision** | Money as `numeric(12,2)` / `numeric(14,2)`, never floating point |
| **Application-level checks** | Rating 1–5, positive quantities, valid status transitions (in the service layer) |

**Sample DDL (from Flyway):**

```sql
CREATE TABLE IF NOT EXISTS market_disputes (
    id            bigint GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    order_id      bigint       NOT NULL REFERENCES market_orders (id) ON DELETE CASCADE,
    raised_by     varchar(36)  NOT NULL REFERENCES farmers (id),
    against_id    varchar(36)  NOT NULL REFERENCES farmers (id),
    reason        varchar(30)  NOT NULL,
    description   varchar(1000) NOT NULL,
    status        varchar(20)  NOT NULL,
    previous_status varchar(20) NOT NULL,
    respond_by    timestamp(6) NOT NULL,
    response      varchar(1000),
    resolution    varchar(30),
    resolution_note varchar(1000),
    resolved_by   varchar(36),
    resolved_at   timestamp(6),
    created_at    timestamp(6) NOT NULL,
    updated_at    timestamp(6) NOT NULL
);
```

## 3. Normalization Process

**Un-normalised form (UNF):** an informal paper order record:

`OrderRecord(orderNo, buyerName, buyerPhone, farmerName, farmerPhone, farmerLocation, {product, grade, unit, price, qty}, statusHistory, rating, comment)`

| Step | Problem | Action | Result |
|---|---|---|---|
| **1NF** | Repeating group of products and status history; multi-valued fields | Make every field atomic; one row per order line; move history to its own table | `market_orders(id, …, product, quantity…)`, `market_order_events(id, order_id, from_status, to_status, at)` |
| **2NF** | Buyer/farmer details depend only on the person, not the whole key | Move people to their own table, referenced by key | `farmers(id, name, contact, location, role)`; orders hold `buyer_id`, `seller_id` |
| **3NF** | Transitive dependencies: product details depend on the listing; rating depends on the review | Separate listings and reviews | `market_listings(id, seller_id, product, grade, unit, price_per_unit…)`, `market_reviews(id, order_id, reviewer_id, rating, comment)` |
| **BCNF** | Lookup values (export products, destinations, requirements) repeated in workflows | Reference tables with natural keys | `export_products(code PK)`, `export_destinations(code PK)`, `export_requirements(id PK)` |

**Deliberate, documented denormalisation:** `market_orders` stores `product`, `unit` and `price_per_unit` **as a snapshot at the time of ordering**. This is required for correct financial records: if the farmer later changes the listing price, past orders and invoices must not change. Similarly, `bank_statements.transaction_count` is a cached total for fast listing screens.

## 4. Manipulate Data: populate the database using a script

The database is populated in two ways:

1. **`DemoDataSeeder`** (Java, runs at start-up when `APP_DEMO_SEED=true`) creates demo users (farmer, emerging farmer, buyer, supplier, admin), listings, orders, crop plans and deadlines.
2. **SQL script** (example: `database_schema.sql` in the repository root holds the DDL; the inserts below can be run with `psql`):

```sql
-- Reference data
INSERT INTO export_products (code, name, category, hs_code, active) VALUES
 ('AVOCADO', 'Avocados', 'Fruit', '0804.40', true),
 ('BUTTERNUT', 'Butternut and other squash', 'Vegetables', '0709.93', true),
 ('CITRUS_ORANGES', 'Citrus - oranges', 'Fruit', '0805.10', true)
ON CONFLICT (code) DO NOTHING;

INSERT INTO export_destinations (code, name, region, active) VALUES
 ('EU', 'European Union', 'Europe', true),
 ('UK', 'United Kingdom', 'Europe', true),
 ('SADC', 'SADC neighbours (e.g. Botswana, Namibia)', 'Africa', true)
ON CONFLICT (code) DO NOTHING;

-- A farmer and a buyer (password hashes are BCrypt; create real users through the app)
INSERT INTO farmers (id, name, location, contact, password_hash, role, created_at) VALUES
 ('11111111-1111-1111-1111-111111111111', 'Test Farmer', 'Tzaneen, Limpopo', '0711111111', '$2a$10$replaceWithBcryptHash', 'FARMER', now()),
 ('22222222-2222-2222-2222-222222222222', 'Test Buyer',  'Polokwane, Limpopo', '0722222222', '$2a$10$replaceWithBcryptHash', 'BUYER', now());

-- A produce listing
INSERT INTO market_listings (seller_id, product, category, grade, unit, price_per_unit,
                             quantity_available, location, status, created_at, updated_at)
VALUES ('11111111-1111-1111-1111-111111111111', 'Tomatoes', 'Vegetables', 'A', 'kg', 12.50,
        500, 'Tzaneen, Limpopo', 'ACTIVE', now(), now());

-- A crop plan
INSERT INTO crop_plans (farmer_id, crop, hectares, yield_per_ha, yield_unit, expected_price,
                        cost_per_ha, plant_month, harvest_month, created_at, updated_at)
VALUES ('11111111-1111-1111-1111-111111111111', 'Tomatoes', 2.0, 40000, 'kg', 8.00, 120000, 9, 12, now(), now());
```

## 5. Manage Transactions: transactions and queries

All service methods that change several rows run inside a Spring `@Transactional` boundary, so they either **commit completely or roll back completely**.

**Transaction 1: Confirm an order and reserve stock (FR5, FR6; use case 10.2 step 5)**

```sql
BEGIN;
  -- lock the listing row so two buyers cannot take the same stock
  SELECT quantity_available FROM market_listings WHERE id = :listingId FOR UPDATE;

  UPDATE market_listings
     SET quantity_available = quantity_available - :qty, updated_at = now()
   WHERE id = :listingId AND quantity_available >= :qty;      -- 0 rows → ROLLBACK

  UPDATE market_orders
     SET status = 'CONFIRMED', stock_reserved = true, confirmed_at = now(), updated_at = now()
   WHERE id = :orderId AND status = 'PENDING';

  INSERT INTO market_order_events (order_id, from_status, to_status, actor_id, created_at)
  VALUES (:orderId, 'PENDING', 'CONFIRMED', :sellerId, now());
COMMIT;
```

**Transaction 2: Cancel an order and release stock (FR6)**

```sql
BEGIN;
  UPDATE market_orders SET status = 'CANCELLED', updated_at = now()
   WHERE id = :orderId AND status IN ('PENDING', 'CONFIRMED');
  UPDATE market_listings SET quantity_available = quantity_available + :qty
   WHERE id = :listingId AND :stockWasReserved;
  INSERT INTO market_order_events (order_id, from_status, to_status, actor_id, created_at)
  VALUES (:orderId, :previous, 'CANCELLED', :userId, now());
COMMIT;
```

**Transaction 3: Confirm a bank statement into the ledger (FR13–FR15)**

```sql
BEGIN;
  UPDATE bank_statements SET status = 'CONFIRMED', confirmed_at = now() WHERE id = :statementId;
  INSERT INTO expenses (farmer_id, item, category, amount, date)
  SELECT farmer_id, description, category, -amount, txn_date
    FROM statement_transactions WHERE statement_id = :statementId AND amount < 0;
  INSERT INTO income (farmer_id, item, amount, date)
  SELECT farmer_id, description, amount, txn_date
    FROM statement_transactions WHERE statement_id = :statementId AND amount > 0;
COMMIT;
```

**Queries linked to functional requirements**

```sql
-- FR4/FR5: active listings with seller rating
SELECT l.id, l.product, l.grade, l.price_per_unit, l.quantity_available, f.name AS seller,
       ROUND(AVG(r.rating), 1) AS rating
  FROM market_listings l
  JOIN farmers f ON f.id = l.seller_id
  LEFT JOIN market_reviews r ON r.target_type = 'FARMER' AND r.target_id = f.id
 WHERE l.status = 'ACTIVE' AND l.quantity_available > 0
 GROUP BY l.id, f.name
 ORDER BY l.created_at DESC;

-- Sales summary for a farmer (Reports)
SELECT status, COUNT(*) AS orders, SUM(total_amount) AS revenue
  FROM market_orders WHERE seller_id = :farmerId GROUP BY status;

-- FR15: cost per crop and per hectare
SELECT t.crop, SUM(-t.amount) AS total_cost, p.hectares, SUM(-t.amount) / p.hectares AS cost_per_ha
  FROM statement_transactions t
  JOIN crop_plans p ON p.farmer_id = t.farmer_id AND p.crop = t.crop
 WHERE t.farmer_id = :farmerId AND t.amount < 0
 GROUP BY t.crop, p.hectares;

-- FR11: deadlines due in the next 30 days
SELECT title, authority, due_date FROM compliance_deadlines
 WHERE farmer_id = :farmerId AND status = 'UPCOMING' AND due_date <= CURRENT_DATE + 30
 ORDER BY due_date;

-- FR16: export readiness score
SELECT w.id, ROUND(100.0 * COUNT(*) FILTER (WHERE i.status = 'DONE') / COUNT(*), 0) AS readiness_pct
  FROM export_workflows w JOIN export_workflow_items i ON i.workflow_id = w.id
 WHERE w.farmer_id = :farmerId GROUP BY w.id;
```

## 6. Integration (3-tier) demonstration

```mermaid
flowchart LR
    U["Tier 1: Presentation<br/>React PWA in browser<br/>localhost:3000"] -- "HTTP/JSON (REST), JWT,<br/>SSE for live updates" --> L["Tier 2: Logic<br/>Spring Boot API<br/>:8080 (container)"]
    L -- "JDBC / JPA,<br/>SQL transactions" --> D[("Tier 3: Data<br/>PostgreSQL<br/>:5432 (container)")]
```

The tiers are **physically separate processes/containers** that communicate only over the network: the browser never connects to the database, and the database is bound to `127.0.0.1` only.

---

# Phase 5: Final Project Deliverance

## 1. Application: fully working system

The system was run locally on 30 November 2026 with Docker Compose. All three tiers were integrated and verified:

| Component | Container | Status |
|---|---|---|
| Presentation (React + Nginx) | `agritech-web` | ✅ Up (`localhost:3000`) |
| Logic (Spring Boot API) | `agritech-api` | ✅ Up, health `UP` |
| Data (PostgreSQL 18) | `agritech-postgres` | ✅ Up (healthy), schema validated by Flyway |
| OCR document service | `agritech-documents` | ✅ Up (healthy) |
| Segmentation service (+ worker) | `segmentation-service` | ✅ Up (healthy), Market Intelligence returns 200 |
| AI assistant (LangChain + Ollama, Qwen 2.5 0.5b) | `langchain-service` + Ollama | ✅ Up (healthy), conversations answered (TC26–TC30) |

## 2. Test Plan and Test Cases

### 2.1 Test plan

| Item | Detail |
|---|---|
| **Objective** | Verify that the system meets FR1–FR20 and the non-functional requirements before release. |
| **Scope** | REST API, UI flows, database integrity, security (authentication and authorisation), integration between tiers. Out of scope: load testing above 50 concurrent users, payment gateways. |
| **Test levels** | **Unit** (JUnit 5: 17 test classes, e.g. `JwtServiceTest`, `AuthServiceTest`, `StatementParserTest`, `CategorizerAndAnalyzerTest`, `CompanionLogicTest`, `FinanceSummaryTest`); **Integration** (API against a real PostgreSQL in Docker); **System** (end-to-end API smoke test of 74 endpoints); **Acceptance** (demo with mentor and test users). |
| **Environment** | Windows 11, Docker Desktop, PostgreSQL 18, Java 21 (container), Chrome/Edge browsers, Android phone for the PWA. |
| **Test data** | Demo seed accounts (farmer, emerging farmer, buyer, supplier, admin) and sample statements in `docs/samples`. |
| **Entry criteria** | Build succeeds; containers healthy; database migrated. |
| **Exit criteria** | All high-priority test cases pass; no open severity-3/4 defects. |
| **Tools** | JUnit, Spring Boot Test, Python `unittest`, Python HTTP smoke-test script, Swagger UI, GitHub Actions CI. |
| **Roles** | Developer (writes and runs tests), mentor (acceptance), test users (usability). |
| **Commands** | `./mvnw test` · `cd frontend && npm ci && npm run build` · `cd langchain-service && python -m unittest discover -s tests -v` |
| **Risks** | Low-memory machines (AI overlay), slow networks (OCR uploads), external SMS/e-mail providers. |

### 2.2 Test cases and results

The results below were recorded from the running system on 30 November – 1 December 2026.

| TC | Requirement | Test case | Input | Expected result | Actual result | Status |
|---|---|---|---|---|---|---|
| TC01 | FR2 | Login with valid demo farmer | `0710000001` / `Demo@2026` | 200, token + refresh token | 200; `token`, `refreshToken`, `expiresIn` returned | ✅ Pass |
| TC02 | FR2 | Login for each role | buyer, supplier, admin, 2nd farmer | 200 with correct role | All 5 accounts logged in with correct roles | ✅ Pass |
| TC03 | FR2 | Refresh access token | valid refresh token | New access token | New token issued | ✅ Pass |
| TC04 | NFR Auth | Refresh with invalid token | `refreshToken = "x"` | 401 | 401 "Your session has ended. Please sign in again." | ✅ Pass |
| TC05 | NFR Auth | Access protected profile | Bearer token → `/api/farmers/me` | 200 with own profile | 200 "Thandi Maluleke (demo)", role FARMER | ✅ Pass |
| TC06 | NFR Auth | Unauthenticated access | `/api/farmers/me` without token | 401 | 401 (verified) | ✅ Pass |
| TC07 | FR19 | Farmer opens admin endpoints | farmer token → 10 `/api/admin/*` endpoints | 403 Forbidden | 403 on all 10 | ✅ Pass |
| TC08 | FR19 | Admin opens admin endpoints | admin token → 10 admin endpoints | 200 | 14/14 admin checks OK | ✅ Pass |
| TC09 | FR4 | Create listing | Tomatoes, 10 kg, R12.50 | 201 Created | 201 | ✅ Pass |
| TC10 | FR4 | Delete own listing | id of TC09 listing | 204 No Content | 204 | ✅ Pass |
| TC11 | FR5 | Browse listings | GET `/api/market/listings` | 200 with active listings | 200, 5 listings | ✅ Pass |
| TC12 | FR8 | Get ratings | `type=FARMER&ids=…` | 200 rating map | 200 | ✅ Pass |
| TC13 | FR6 | View orders buying/selling + sales summary | farmer token | 200 | 200 | ✅ Pass |
| TC14 | FR10–12 | Business Builder plan, checklist, deadlines, Excel export | farmer token | 200 + .xlsx | 200 on all; Excel generated | ✅ Pass |
| TC15 | FR13–15 | Statements list, analysis, CSV/Excel export | farmer token | 200 | 200 on all | ✅ Pass |
| TC16 | FR16 | Export options and requirements | AVOCADO → EU | 200 with 8 stages | 200; 3 products, 3 destinations, 8 stages | ✅ Pass |
| TC17 | FR18 | Live notifications | ticket → SSE stream | Stream stays open | Ticket issued; stream open | ✅ Pass |
| TC18 | FR20 | Personal data export (POPIA) | farmer token | 200 with data | 200 | ✅ Pass |
| TC19 | Integration | Frontend loads | `/`, `/market`, `/business`, `/export`, JS/CSS assets | 200 | 200 on all | ✅ Pass |
| TC20 | Integration | API health through Nginx proxy | `/actuator/health` | `UP` | `UP` | ✅ Pass |
| TC21 | NFR Perf | Normal API response time | 49 GET endpoints | < 2 s | 0.0–0.8 s (cold first call 2.3 s; data export 8 s) | ✅ Pass |
| TC22 | FR17 | Market intelligence records and options | farmer token (segmentation overlay running) | 200 | 200; 16 crops returned; records empty until real farm data is collected (without the overlay the API returns a clear 502 "unavailable" message) | ✅ Pass |
| TC23 | NFR Auth | Brute-force protection: wrong password 6 times | contact `0799999999`, wrong password | 401 for attempts 1–5, then 429 | Attempts 1–5: 401 "Invalid contact or password"; attempt 6: 429 "Too many sign-in attempts. Please wait 14 minute(s)…" | ✅ Pass |
| TC24 | FR7 | Wrong delivery code | `000000` on a DISPATCHED order | Rejected; attempts counted | 400 "Wrong delivery code (4 attempts left)" | ✅ Pass |
| TC25 | FR5–FR7 | Full COD order lifecycle (end to end) | Buyer `0720000001` orders 1 × Avocados (Hass) from farmer `0710000001` | PENDING → CONFIRMED → DISPATCHED → DELIVERED → COMPLETED | 201 PENDING → 200 CONFIRMED → 200 DISPATCHED → correct code 200 DELIVERED → buyer and farmer confirm payment → 200 COMPLETED | ✅ Pass |
| TC26 | FR17 | AI assistant conversation | "When should I plant tomatoes in Limpopo and what is my profit so far?" | Answer using the farm's records, with sources | Answered from the farm ledger (income R297 000, expenses R207 000, profit R90 000) and cited "Farm ledger and budgeting" | ✅ Pass |
| TC27 | FR17 | AI farming question from a verified guide | "When should I plant tomatoes in Limpopo?" | Correct planting window, no guessing | Lowveld winter crop, transplant about February–April; frost areas September–January; cited "Planting calendar" (0.2 s) | ✅ Pass |
| TC28 | FR17 | AI pest and compliance questions | "How can I control aphids on my cabbage?", "Do I need to register for VAT?" | Answer from the pest and tax guides | Scouting, natural enemies and registered remedies (Act 36 of 1947); VAT compulsory above the SARS threshold, voluntary from R50 000, check SARS (0.1 s each) | ✅ Pass |
| TC29 | FR17 | AI greeting and help | "hello", "What can you do?" | Friendly reply listing example questions | Greeting plus the list of topics with example questions | ✅ Pass |
| TC30 | FR17 | AI off-topic question | "Who won the football yesterday?" | Does not invent an answer | "I don't have verified information on that yet, so I won't guess", followed by the topics it can help with | ✅ Pass |

**Smoke test summary (system test):** 74 endpoints called as a farmer: 49 OK (200/204); 10 × 403 on admin endpoints (correct); 7 × 404 and 6 × 400 caused by deliberately wrong IDs/missing parameters in the automated probe (all passed when re-run with valid input); 2 × 502 from optional AI/segmentation services that were not running at the time (both returned 200 once the services were started; see TC22 and TC26).

**Result: 30 of 30 test cases passed.** In addition, the LangChain service's 81 automated unit tests pass.

## 3. Reports generated by the system

| # | Report | Format | User |
|---|---|---|---|
| R1 | Sales summary (orders and revenue by status) | Screen | Farmer |
| R2 | Income and expense summary, monthly finance | Screen + Excel (`/api/finance/export.xlsx`) | Farmer |
| R3 | Bank statement analysis: spending by month, category, crop and per hectare, plus alerts | Screen | Farmer |
| R4 | Lender report / categorised transactions | CSV + Excel (`/api/statements/export.csv`, `.xlsx`) | Farmer → lender |
| R5 | 12-month cash-flow projection (crop plan) | Excel (`/api/companion/plan/export.xlsx`) | Farmer → lender |
| R6 | Compliance calendar and upcoming deadlines | Screen + reminders | Farmer |
| R7 | Export readiness report (score per stage) | Screen | Farmer, export agent |
| R8 | Market insights: prices, segments, recommendations | Screen | Farmer |
| R9 | Platform statistics (users, listings, orders, disputes) | Screen | Admin |
| R10 | Audit log (who did what, when) | Screen | Admin |
| R11 | Personal data export (POPIA) | JSON download | Any user |

## 4. Application Deployment and User Manual

### 4.1 Requirements

- Docker Desktop (Windows/macOS) or Docker Engine + Compose (Linux); 4 GB RAM minimum (8 GB recommended, more for the AI overlay).
- For IDE development: Java 21, Node 18+, PostgreSQL.

### 4.2 Deploy with Docker (recommended)

```bash
git clone https://github.com/mastermind1632/agritech-end-to-end.git
cd agritech-end-to-end
cp .env.example .env          # then edit .env:
#   APP_JWT_SECRET=<long random value, at least 32 characters>
#   POSTGRES_PASSWORD=<strong password>
#   APP_DEMO_SEED=true        # demo accounts (local demos only)
#   POSTGRES_PORT=5433        # only if a local PostgreSQL already uses 5432
#   API_PORT=8081             # only if port 8080 is already in use

docker compose up -d --build                     # base system (3 tiers + OCR)
docker compose -f docker-compose.yml -f docker-compose.segmentation.yml up -d   # + market intelligence
docker compose -f docker-compose.yml -f docker-compose.ai.yml up -d             # + AI assistant (optional)
```

- Web app: **http://localhost:3000** · API: **http://localhost:8080** (or `API_PORT`) · API docs: `/swagger-ui.html`
- Stop: `docker compose down` (data is kept in the `postgres_data` volume).
- Production: the GitHub Actions pipeline (`.github/workflows/ci-cd.yml`) builds AMD64/ARM64 images on every push to `main` and deploys them to the OCI server; use `docker-compose.prod.yml` and `docker-compose.https.yml` for HTTPS.

### 4.3 Run from source (IDE)

```bash
docker compose up -d postgres          # database only
./mvnw spring-boot:run                 # API on :8080   (Windows: mvnw.cmd spring-boot:run)
cd frontend && npm install && npm run dev   # UI on :5173
```

### 4.4 User manual (quick guide)

| Task | Steps |
|---|---|
| **Register** | Open the app → **Register** → enter name, phone, location, password → choose Farmer/Buyer/Supplier → **Create account**. |
| **Log in / Log out** | Enter phone and password → **Sign in**. Use **Profile → Log out** to end the session. |
| **Sell produce** | **Farm Market → New listing** → product, grade, unit, price, quantity → **Save**. Edit or delete from **My listings**. |
| **Buy produce** | **Farm Market** → choose listing → quantity → **Place order** → give the 6-digit code to the farmer on delivery → **Confirm payment**. |
| **Process an order (farmer)** | **Selling** → **Confirm** → **Dispatch** → enter the buyer's code → **Deliver** → **Confirm payment**. |
| **Raise a dispute** | Open the order → **Raise dispute** → reason and description. |
| **Business Builder** | Fill in the business profile → follow the checklist → view deadlines → add crop plans → **Export to Excel**. |
| **Analyse a bank statement** | **Statements → Upload** → choose the file → review categories → **Confirm** → **Analysis** / **Export**. |
| **Export readiness** | **Export** → choose product and destination → **Start** → tick requirements stage by stage. |
| **Admin** | Log in as admin → **Admin** → users, verifications, listings, disputes, audit log. |

Demo accounts (password `Demo@2026`): farmer `0710000001`, emerging farmer `0710000002`, buyer `0720000001`, supplier `0730000001`, admin `0700000000`.

## 5. Final Deliverables Checklist

| Deliverable | Where / how |
|---|---|
| **Application deployment execution and manual** | Section [4](#4-application-deployment-and-user-manual) above; `README.md`; `docs/PLATFORM_GUIDE.md` |
| **Application archive with source code** | Spring Boot packages the API as an executable **JAR** (`./mvnw clean package` → `target/*.jar`), which contains an embedded Tomcat server. If a **.war** is required for an external Tomcat, set `<packaging>war</packaging>` in `pom.xml`, mark `spring-boot-starter-tomcat` as `provided` and extend `SpringBootServletInitializer`, then run `./mvnw clean package`. Source archive: `git archive --format=zip -o agritech-source.zip HEAD`. |
| **Database backup** | `docker exec agritech-postgres pg_dump -U postgres -d agritech -F c -f /tmp/agritech.backup && docker cp agritech-postgres:/tmp/agritech.backup .` · Restore: `pg_restore -U postgres -d agritech agritech.backup` |
| **DDL script** | `src/main/resources/db/migration/V1__baseline_schema.sql` … `V8__add_export_sop_fields.sql`; `database_schema.sql`; schema-only export: `docker exec agritech-postgres pg_dump -U postgres -d agritech --schema-only > agritech_ddl.sql` |
| **Complete source code** | GitHub repository (backend `src/`, frontend `frontend/`, services `document-service/`, `segmentation-service/`, `langchain-service/`, Docker and CI files) |

---

# Appendix: Project Plan

```mermaid
gantt
    title AgriTech Command Center: 6-month WIL plan
    dateFormat  YYYY-MM-DD
    axisFormat  %b
    section Phase 1: Proposal
    Domain analysis and requirements     :p1, 2026-06-01, 21d
    Proposal presentation                :milestone, m1, after p1, 0d
    section Phase 2: Modelling
    UML class, sequence, state, activity :p2, after p1, 21d
    Component and deployment design      :p2b, after p2, 7d
    section Phase 3: User Interface
    UI design and prototype              :p3, after p2b, 21d
    Heuristic evaluation                 :p3b, after p3, 7d
    Initial phase presentation (3 months):milestone, m2, 2026-08-31, 0d
    section Phase 4: Database and Integration
    Schema, normalisation, migrations    :p4, 2026-09-01, 21d
    API and services integration         :p4b, after p4, 28d
    section Phase 5: Final Delivery
    Testing and fixes                    :p5, 2026-10-20, 21d
    Deployment (OCI, CI/CD) and manual   :p5b, after p5, 14d
    Final presentation (month 6)         :milestone, m3, 2026-11-30, 0d
```

| Risk | Likelihood | Impact | Mitigation |
|---|---|---|---|
| Limited server memory for AI features | Medium | Medium | AI layer is optional; small Qwen model; separate compose overlay |
| Poor rural connectivity | High | Medium | Lightweight PWA, app-shell caching, small payloads |
| Changing export regulations | Medium | High | Requirements stored in the database; daily change monitor with admin review |
| Data privacy (POPIA) | Low | High | Consent records, encrypted vault, data-export and deletion requests, audit log |
| Scope creep | Medium | Medium | IRBM scope, fixed 5 modules, out-of-scope list |

---

# Appendix: Technical Reference

The original technical README of the platform, kept for developers.

## Platform overview

A farm business platform for South African farmers, built with **Spring Boot 4.1.1 (Java 21), PostgreSQL + Flyway,
React/Vite (installable PWA), Python document/OCR and ML services, Docker and GitHub Actions**.

> **Start here:** [docs/PLATFORM_GUIDE.md](docs/PLATFORM_GUIDE.md) explains every module, the architecture, the demo
> accounts and a 10-minute demo script, what was verified, and the known risks.

### Five services in one platform

1. **Farm Market**: buy and sell produce directly; roles, cash-on-delivery orders with delivery codes, ratings,
   disputes with evidence and admin decisions, verified-business and export-ready badges, group buying with deadlines.
2. **Business Builder**: a personalised path from informal farm to formal business (CIPC, SARS, VAT, banking,
   UIF/COIDA, permits), a compliance calendar with reminders, and a crop plan with a 12-month cash-flow projection.
3. **Expense Analysis (OCR + AI)**: upload a bank statement (CSV, PDF, scan or photo); it is read, balance-checked,
   categorised and turned into cost per crop and per hectare, unusual-expense alerts and a lender-ready report.
4. **Export Readiness (PPECB)**: an 8-stage workflow with every requirement tagged by the authority it comes from,
   a readiness score, stage gates and change alerts that are reviewed by a person first.
5. **Market Insights**: farmer segments (rules now, Floyd ML when there is enough data), market prices and next steps.

Shared foundations: roles and permissions, an encrypted document vault, an audit log, live notifications
(plus email, SMS and WhatsApp), five languages, offline support, two-step sign-in, and POPIA consent, data
export and deletion.

### Architecture

```text
React + Vite PWA  --REST + JWT / refresh tokens, Server-Sent Events-->  Spring Boot API
                                                                          |-- PostgreSQL (Flyway V1..V6)
                                                                          |-- document-service (PDF text + Tesseract OCR)
                                                                          |-- segmentation-service (Floyd ML)
                                                                          '-- langchain-service + Ollama (optional AI)
```

Demo: set `APP_DEMO_SEED=true` in `.env`, start with Docker, and sign in as `0710000001` / `Demo@2026`
(see the guide for all demo accounts). API documentation: `http://localhost:8080/swagger-ui.html`.

### Run with Docker

1. Copy `.env.example` to `.env`.
2. Replace the database password and JWT secret (the defaults are for local use only).
3. From the project root, start the full local stack, including AI Insights chat,
   Produce Markets segmentation and the analytics worker:

```bash
docker compose -f docker-compose.yml -f docker-compose.ai.yml -f docker-compose.segmentation.yml up -d --build
```

Open:

- Web app: `http://localhost:3000`
- API: `http://localhost:8080`
- API health: `http://localhost:8080/actuator/health`

The frontend container reverse-proxies `/api` to the Spring Boot service, so the browser does not need to know the internal Docker hostname.

The addresses above use the default ports. On the current development machine,
ports 3000 and 5432 are occupied, so its `.env` uses `FRONTEND_PORT=3001` and
`POSTGRES_PORT=15432`; open `http://localhost:3001` there. These are local overrides,
not project defaults. Docker services still reach PostgreSQL internally on port 5432.

AI Insights chat requires LangChain, Ollama and the configured Qwen model. The first
start downloads the model; wait for `langchain-service` to become healthy, then use
**Retry conversation** if the page was opened while services were starting.
Include all three Compose files when updating the full stack.

For the base finance, supplier and group-order app only, the smaller startup command is:

```bash
docker compose up --build
```

### Optional Qwen AI Services

The Wednesday-to-Friday workflow now includes explicit LangGraph routing, JWT-isolated durable
conversation memory, human approval for order reviews, and opt-in payload-redacted LangSmith
tracing/evaluation. See [workflow implementation](docs/weekly-ai-workflow.md).

Personalised buying opportunities, server-calculated price comparisons, published farming
sources and a 12-case AI regression dataset are documented in [AI quality](docs/ai-quality.md).
Product pack/specification fields are optional; unknown delivery and unconfirmed discounts
remain clearly labelled. Recommendations are refreshed from current records, not accumulated.

This branch copies the AI implementation from `kgodisoLeonard/AgritechSystemApp`
without changing that project. The two apps keep separate databases, sessions,
and deployments. No farmer data or secrets were migrated.

For the base app plus AI Insights chat, without the Produce Markets segmentation service:

```bash
docker compose -f docker-compose.yml -f docker-compose.ai.yml up -d --build
```

Use the combined command under **Run with Docker** when both features are needed.
Open the **AI Insights** navigation item. It includes farming
questions, source titles, buying comparisons, spending alerts, and the original
rule-based recommendations. The model defaults to `qwen2.5:0.5b`; the first run
downloads it. Set `AI_MODEL` to use another installed Ollama model. LangChain
and Ollama are internal Docker services, not public browser endpoints.

To run alongside another app on port 3000, choose an available `FRONTEND_PORT`
in this repository's `.env` and open the corresponding localhost address.
`API_PORT` and `POSTGRES_PORT` can also be changed if those ports are occupied;
the current machine's overrides are shown above.
This does not change ports, containers, or database volumes in the original app.

For an IDE backend, run Ollama on port 11434 and the Python adapter on port 8001
(see `langchain-service/README.md`). Spring reads `OLLAMA_BASE_URL`,
`AI_LANGCHAIN_URL`, and `AI_MODEL`. Existing finance and farmer chat continue
working without the optional AI stack; grounded AI questions report an upstream
error if the model service is unavailable. Farmer-to-farmer `/api/chat` is unchanged.

JWT-authenticated AI endpoints:

- `POST /api/ai/chat`: `{ "prompt": "What should I check before buying seed?" }`.
  Returns `{model, response, sources}`. Ledger totals come from the authenticated
  farmer's database records, not client-supplied context or a submitted farmer ID.
- `GET /api/ai/farmer-clusters`: the number of other active farmers with a similar overall spending profile, not membership in an actual group order.
  It does not return other farmers' names, IDs, financial records, or centroids.
- `GET /api/ai/farmers/{yourId}/nearest`: anonymous similarities and comparison reasons.
- `GET /api/ai/farmers/{yourId}/anomalies`: your own spending comparisons. Requests
  for another farmer's analytics are forbidden.

Grounding uses PostgreSQL full-text retrieval over curated farming guides,
supplier products and open group orders. This is retrieval, not model training.
Questions with no matching source are redirected to farming topics without a
model call. Replies can still be wrong; source retrieval is not a guarantee.
There are no autonomous purchase/payment tools. Conversation memory uses owned SQLite
checkpoints; payload-redacted LangSmith spans are opt-in and require a private API key.
The analytics engine is the existing deterministic clustering,
nearest-profile comparison and population-based anomaly implementation.

Empty farms are excluded from spending clusters and buying matches. Matching
requires shared recorded terms, two positive expense totals within 20% of the
larger total, or two positive group-order counts within one order of each other.
Location alone and two zero order counts are not matching evidence. The UI
summarizes shared signals without anonymous numbered farmer rows; a farm may
appear in more than one signal category. Nearest matches are capped at five in
the UI and can differ from the overall spending-cluster count.

Pushes to `main` test and publish the API, web and LangChain images for AMD64 and
ARM64, then deploy `docker-compose.prod.yml` with `docker-compose.ai.yml` to the
existing OCI server using the configured GitHub secrets. All application images
use the release commit tag. Deployment waits for the AI stack, checks backend
health and verifies a real Qwen response. Ollama and LangChain remain internal;
the browser uses the existing frontend and authenticated `/api` proxy.
Production also publishes a CPU-only Ollama runtime from checksum-verified official
release binaries. Its image excludes GPU libraries to fit the OCI server's disk
capacity. Local Compose keeps the standard Ollama image unless `OLLAMA_IMAGE` is set.

Tests: `./mvnw test`, `npm ci && npm run build` in `frontend`, and
`python -m unittest discover -s tests -v` in `langchain-service` after installing
its requirements. Java tests cover grounding, analytics and ownership checks;
Python tests exercise the real LangChain agent with a fake model. These run in
CI on this branch and pull requests; production images publish only from `main`.

### Local IDE Setup

Requirements: **Java 21**, **Node 18+**, and a running **PostgreSQL**.

#### 1. Start PostgreSQL

Easiest option - only start the database container:

```bash
docker compose up -d postgres
```

Or use your own PostgreSQL and create the database once:

```sql
CREATE DATABASE agritech;
```

The tables are created automatically on first start (`ddl-auto=update`). `database_schema.sql` is only a reference copy.

#### 2. Backend

All settings have local defaults (`postgres` / `postgres` on `localhost:5432/agritech`, and a development-only JWT secret), so **no environment variables are required**. Just run `AgriFinanceApIsApplication` from your IDE, or:

```bash
./mvnw clean verify
./mvnw spring-boot:run
```

(On Windows use `mvnw.cmd`.) To override anything, set these environment variables:

```text
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/agritech
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your-password
APP_JWT_SECRET=your-long-random-secret-at-least-32-characters
```

Check it is up: `http://localhost:8080/actuator/health` should return `{"status":"UP"}`.

#### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The dev server proxies `/api` to `http://localhost:8080`, so there are no CORS problems. If your backend runs elsewhere: `VITE_PROXY_TARGET=http://host:port npm run dev`.

### Troubleshooting

| Symptom | Cause / fix |
| --- | --- |
| `Could not resolve placeholder 'app.security.jwt-secret'` | A property points at an env variable with no default. `application.properties` now has defaults for everything; make sure you are running the fixed file from `src/main/resources` and do a clean rebuild. |
| `JWT secret must contain at least 32 characters` | `APP_JWT_SECRET` is set but too short. |
| `Connection to localhost:5432 refused` | PostgreSQL is not running. `docker compose up -d postgres`. |
| `password authentication failed for user "postgres"` | The DB password differs from `SPRING_DATASOURCE_PASSWORD` (default `postgres`). If the volume was created with another password run `docker compose down -v` once to reset it (this deletes local data). |
| `database "agritech" does not exist` | Create it (`CREATE DATABASE agritech;`). |
| `Port 8080 was already in use` | Stop the other process or set `SERVER_PORT=8081` (and `VITE_PROXY_TARGET=http://localhost:8081`). |
| Browser shows "Cannot reach the server" | Backend is not running on 8080. |
| AI Insights shows "The farming workflow is unavailable" | Start the combined stack above, including `docker-compose.ai.yml`. AI Insights chat needs LangChain/Ollama even when Produce Markets segmentation is already running. Wait for model readiness, then use **Retry conversation**. |
| Signed out unexpectedly | Tokens last 24 h (`APP_JWT_EXPIRATION_SECONDS`); the app returns you to sign-in when one expires. Changing `APP_JWT_SECRET` also invalidates old tokens. |

### Main API surface

#### Authentication

`POST /api/farmers/register`

```json
{
  "name": "John Farmer",
  "location": "Polokwane",
  "contact": "0712345689",
  "password": "Password123"
}
```

`POST /api/farmers/login`

```json
{
  "contact": "0712345689",
  "password": "Password123"
}
```

The response contains a JWT and farmer profile. The frontend stores the token locally and sends it as a Bearer token for protected requests.

#### Finance

- `POST /api/finance/expenses`
- `GET /api/finance/expenses/{farmerId}`
- `POST /api/finance/income`
- `GET /api/finance/income/{farmerId}`
- `GET /api/finance/{farmerId}/summary`

#### Suppliers / marketplace

- `GET /api/suppliers`
- `GET /api/suppliers/{supplierId}/products`
- `POST /api/suppliers`
- `POST /api/suppliers/{supplierId}/products`

#### Group purchasing

- `POST /api/group-orders`
- `GET /api/group-orders?status=open`
- `GET /api/group-orders/{id}`
- `GET /api/group-orders/{id}/items`
- `POST /api/group-orders/{id}/join`
- `PUT /api/group-orders/{id}/close`

#### Decision intelligence

- `POST /api/recommendations/generate`
- `GET /api/recommendations/farmer/{farmerId}`

The current recommendation engine is intentionally described as **rule-based decision intelligence**, not as a trained machine-learning model. This is more defensible in a technical interview because the implementation matches the claim.

#### Monitoring

- `GET /actuator/health`
- `GET /actuator/info`
- `GET /actuator/metrics`

### Production hardening notes

This repository is substantially more production-oriented than the original demo, but a real commercial deployment should still add:

1. Supplier identity/authentication and role-based access control.
2. Ownership checks across every farmer-owned finance/recommendation endpoint, preferably deriving farmer identity exclusively from the JWT rather than accepting arbitrary farmer IDs from request bodies.
3. Database migrations with Flyway or Liquibase instead of relying on `ddl-auto=update`.
4. Secret management through a cloud secret manager rather than `.env` files on a server.
5. HTTPS/TLS, rate limiting, security headers and a production CORS allow-list.
6. Automated integration tests using Testcontainers/PostgreSQL.
7. Audit logging and structured observability.
8. Refresh-token/session revocation strategy if long-lived sessions are required.
9. A real ML service/model if the recommendation feature is marketed as machine learning rather than rule-based intelligence.
10. Payment/delivery integration only when those business processes are actually implemented and secured.

These items are deliberately documented instead of hidden: they give you credible talking points when presenting the project to an employer.

### Suggested portfolio demo

1. Register a farmer.
2. Open the dashboard and explain the financial KPI cards.
3. Add an expense and income record.
4. Open Marketplace and show supplier/product data.
5. Create a group order and explain the progress/discount logic.
6. Join the order as another farmer account and show the target being updated.
7. Generate AI Insights and explain exactly what the current recommendation engine analyses.
8. Switch to the Supplier Portal and show catalogue/notification activity.
9. Open `/actuator/health` to demonstrate operational readiness.
10. Explain the Docker + PostgreSQL + CI/CD architecture.

### ML Market Segmentation (Floyd)

The production-profile onboarding and Produce Markets screens are backed by a separate
FastAPI market-intelligence service. It includes explainable buyer matching, consented
analytics, clustering candidates, human-review promotion, drift checks and sourced market
observation imports. It is separate from the Qwen chatbot.

See [Floyd's implementation and operations guide](docs/FLOYD_SEGMENTATION.md) for scope,
test commands, deployment, model review and data-dependent work that still requires real data.
The [Floyd task checklist](docs/FLOYD_TASKS_STATUS.md) maps the platform guide's requirements
to the implementation and records the real local backend/frontend verification.
