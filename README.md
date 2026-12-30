# VeriCred

### Consent-Driven Student Certificate & Marksheet Verification System

VeriCred is a full-stack certificate management and verification
platform designed to make academic document verification more secure,
transparent, and student-controlled.

Educational institutions can register students, maintain academic
records, and issue digital certificates and marksheets. Students can
review verification requests from recruiters and decide whether to share
their documents. Authorized HR users can search for certificates and
access them only after the required consent is granted. A Super Admin
reviews and approves or rejects HR company registrations.

The system also provides public certificate verification using a
certificate ID and SHA-256 document-integrity validation. This helps
detect changes made to an issued PDF after it has been stored.

------------------------------------------------------------------------

## Table of Contents

-   [The Problem](#the-problem)
-   [The Solution](#the-solution)
-   [Key Features](#key-features)
-   [User Roles](#user-roles)
-   [Certificate Verification and
    Integrity](#certificate-verification-and-integrity)
-   [Technology Stack](#technology-stack)
-   [System Architecture](#system-architecture)
-   [Supported Document Types](#supported-document-types)
-   [Application Workflow](#application-workflow)
-   [Project Structure](#project-structure)
-   [Prerequisites](#prerequisites)
-   [Getting Started](#getting-started)
-   [Configuration](#configuration)
-   [Build](#build)
-   [Security Considerations](#security-considerations)
-   [Future Enhancements](#future-enhancements)
-   [Author](#author)

------------------------------------------------------------------------

## The Problem

Traditional academic certificate verification can involve manual
communication between recruiters and educational institutions. This
process may be slow and difficult to track. Students may also have
limited control over when and with whom their academic documents are
shared.

Digitally shared documents introduce another concern: a recipient needs
a reliable way to check whether a document is genuine and whether its
contents have been altered.

## The Solution

VeriCred brings certificate issuance, consent management, and document
verification into one platform.

-   Institutions issue and manage academic documents.
-   Students control access by responding to HR verification requests.
-   HR users request permission before accessing protected documents.
-   Super Admins review HR company registrations.
-   A public verification endpoint checks certificate information and
    validates the stored PDF's SHA-256 integrity hash.

The goal is to reduce manual verification effort while giving students
clear control over document sharing.

------------------------------------------------------------------------

## Key Features

### 1. Role-Based Access Control

The application provides separate access and dashboards for four user
roles:

-   **Super Admin** --- reviews HR company registrations and approves or
    rejects them.
-   **College Admin** --- registers students, records academic
    information, issues certificates, and manages certificate
    revocation.
-   **Student** --- views incoming consent requests and controls whether
    access is granted.
-   **HR / Recruiter** --- searches for student certificates, requests
    consent, and views or downloads documents after authorization.

### 2. Student Registration and Academic Records

College administrators can: - Register student information. - Maintain
academic details. - Add semester-wise subject records, marks, and
results. - Associate academic records with student profiles.

### 3. Certificate and Marksheet Issuance

College administrators can issue supported academic documents as PDF
files. Certificate issuance includes document details and the uploaded
PDF.

The issuance flow includes OCR-based text extraction as part of document
processing.

### 4. Student-Controlled Consent

Students remain in control of access to their academic documents.

-   HR users submit certificate access requests.
-   Students can review pending requests.
-   Students can approve or reject requests.
-   Approved access can be limited by a consent duration.
-   Consent can be revoked.
-   Expired or revoked consent should no longer authorize document
    access.

### 5. HR Certificate Search

Approved HR users can search for student certificate records using the
available search options, request access, and track their consent
requests.

### 6. Controlled Document Viewing and Downloading

Protected certificate viewing and downloading are available to HR users
only when the required consent is valid.

### 7. SHA-256 Document Integrity Verification

VeriCred calculates a SHA-256 hash from the PDF file bytes when a
certificate is issued. During public verification, the submitted/stored
document data is checked against the recorded hash.

If the PDF has been modified, the integrity check fails and verification
is rejected.

### 8. Public Certificate Verification

A certificate can be looked up using its certificate ID. The
verification response provides selected certificate details, such as: -
Certificate ID - Student name - Degree - Graduation year - Document
type - Certificate status - Issue date

The public response is designed to expose verification information
rather than private student records.

### 9. Certificate Revocation

College administrators can revoke an issued certificate. Revocation
status is considered during certificate verification and access
workflows.

### 10. Administrative HR Approval

New HR company registrations remain subject to Super Admin review. The
Super Admin can approve or reject pending registrations.

### 11. Responsive Web Dashboards

The React frontend provides dedicated dashboards for Student, HR,
College Admin, and Super Admin users, with responsive styling for
different screen sizes.

------------------------------------------------------------------------

## User Roles

  -----------------------------------------------------------------------
  Role                                Main Responsibilities
  ----------------------------------- -----------------------------------
  Super Admin                         Review, approve, or reject HR
                                      company registrations

  College Admin                       Register students, maintain
                                      academic records, issue and revoke
                                      certificates

  Student                             Review HR consent requests, approve
                                      or reject access, and revoke
                                      consent

  HR / Recruiter                      Search student certificates,
                                      request consent, and access
                                      authorized documents
  -----------------------------------------------------------------------

Access to protected operations is enforced by the backend rather than
relying only on frontend navigation or visibility.

------------------------------------------------------------------------

## Certificate Verification and Integrity

VeriCred uses a document-integrity workflow based on SHA-256:

1.  The College Admin submits certificate details and a PDF.
2.  The backend processes the document and stores the certificate
    record.
3.  A SHA-256 hash is calculated from the original PDF bytes and
    associated with the issued certificate.
4.  A verifier looks up the certificate using its certificate ID.
5.  The backend checks the document's integrity against the stored hash.
6.  If the document has been altered, the integrity check fails.

**Important:** A matching hash confirms that the checked file matches
the file represented by the stored hash. It does not, by itself, prove
that the original academic information was issued by a legitimate
institution. Institutional account security and the issuance process
remain important parts of trust.

------------------------------------------------------------------------

## Technology Stack

### Backend

-   **Java 17** --- primary programming language
-   **Spring Boot** --- backend application and REST API development
-   **Spring Security** --- authentication and authorization
-   **JWT (JSON Web Token)** --- token-based authentication
-   **Spring Data JPA / Hibernate** --- persistence and ORM
-   **Maven** --- dependency management and build automation

### Frontend

-   **React.js** --- component-based user interface
-   **Vite** --- frontend development server and production build
-   **JavaScript, HTML, CSS** --- frontend implementation
-   **Axios** --- communication with backend REST APIs
-   **React Router** --- frontend navigation

### Database

-   **MySQL** --- relational database for users, academic records,
    certificates, consent requests, and related application data

### Document Processing and Integrity

-   **OCR** --- text extraction during certificate processing
-   **SHA-256** --- PDF file-integrity hashing
-   **PDF documents** --- certificate and marksheet upload, viewing, and
    download

### Development Tools

-   **IntelliJ IDEA** --- backend development
-   **Visual Studio Code** --- frontend development
-   **Git and GitHub** --- source control and project hosting
-   **Postman** --- REST API testing

------------------------------------------------------------------------

## System Architecture

VeriCred follows a client-server architecture.

``` text
                  ┌──────────────────────────┐
                  │       React Frontend     │
                  │  Vite • React Router     │
                  └────────────┬─────────────┘
                               │ HTTP / REST
                               │ JWT
                  ┌────────────▼─────────────┐
                  │    Spring Boot Backend  │
                  │                          │
                  │  Controllers             │
                  │  Services                │
                  │  Spring Security / JWT   │
                  │  Repositories            │
                  │  OCR & SHA-256           │
                  └────────────┬─────────────┘
                               │ JPA / Hibernate
                  ┌────────────▼─────────────┐
                  │        MySQL Database    │
                  │ Users • Students         │
                  │ Academic Records         │
                  │ Certificates • Consent   │
                  └──────────────────────────┘
```

### Request Flow

1.  A user signs in through the React application.
2.  The backend authenticates the user and issues an authentication
    token.
3.  The frontend sends authorized API requests to the Spring Boot
    backend.
4.  Spring Security validates authentication and role permissions.
5.  Controllers delegate application operations to service classes.
6.  Repositories interact with the MySQL database through JPA/Hibernate.
7.  The frontend displays the result to the user.

------------------------------------------------------------------------

## Supported Document Types

VeriCred supports the following document type values:

-   `PROVISIONAL_DEGREE`
-   `ORIGINAL_DEGREE`
-   `BONAFIDE_CERTIFICATE`
-   `SEMESTER_MARKSHEET`
-   `CONSOLIDATED_MARKSHEET`

------------------------------------------------------------------------

## Application Workflow

### HR Company Registration

1.  An HR company submits its registration.
2.  The registration appears in the Super Admin approval dashboard.
3.  The Super Admin approves or rejects the registration.
4.  Approved HR users can use the authorized HR features.

### Certificate Issuance

1.  The College Admin registers a student.
2.  Academic records are added when required.
3.  The College Admin selects a document type and submits certificate
    details with a PDF.
4.  The backend processes the document and records its integrity hash.
5.  The issued certificate becomes available for authorized verification
    workflows.

### Consent-Based Verification

1.  An HR user searches for a student or certificate.
2.  The HR user requests access to the relevant certificate.
3.  The student reviews the request.
4.  The student approves or rejects it and can specify the allowed
    duration when approving.
5.  While consent remains valid, the HR user can view or download the
    authorized document.
6.  Consent may be revoked, and expired or revoked access is not treated
    as valid authorization.

### Public Verification

1.  A verifier submits a certificate ID to the public verification
    function.
2.  The backend retrieves the certificate record.
3.  The document-integrity check is performed.
4.  The application returns the available verification result and
    selected certificate details.

------------------------------------------------------------------------

## Project Structure

The repository is organized into backend and frontend applications.

``` text
VeriCred/
│
├── vericred/                  # Spring Boot backend
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/vericred/
│   │       │       ├── controller/
│   │       │       ├── service/
│   │       │       ├── repository/
│   │       │       ├── entity/
│   │       │       ├── dto/
│   │       │       └── config/
│   │       └── resources/
│   │           └── application.properties
│   └── pom.xml
│
└── frontend/                  # React + Vite frontend
    ├── src/
    │   ├── pages/
    │   ├── services/
    │   ├── App.jsx
    │   ├── App.css
    │   ├── index.css
    │   └── main.jsx
    ├── package.json
    └── vite.config.js
```

*The package and folder names above describe the main architectural
areas; individual files may vary as the project evolves.*

------------------------------------------------------------------------

## Prerequisites

Install the following before running the application:

-   Java Development Kit (JDK) 17
-   Apache Maven
-   Node.js and npm
-   MySQL Server
-   Git

------------------------------------------------------------------------

## Getting Started

### 1. Clone the Repository

``` bash
git clone https://github.com/rambalaaruna-hue/VeriCred.git
cd VeriCred
```

### 2. Create the Database

Start MySQL and create the application database:

``` sql
CREATE DATABASE vericred_db;
```

### 3. Configure the Backend

Open the backend configuration file:

``` text
vericred/src/main/resources/application.properties
```

Configure the database connection and all required application secrets
and service settings for your local environment. Use your own MySQL
username and password.

Do not commit real passwords, JWT secrets, email credentials, or other
private configuration values to GitHub.

### 4. Run the Backend

Open a terminal in the backend directory:

``` bash
cd vericred
mvn spring-boot:run
```

The backend uses the port configured in the Spring Boot application
settings (commonly `8080`).

### 5. Install Frontend Dependencies

Open another terminal in the repository's frontend directory:

``` bash
cd frontend
npm install
```

### 6. Run the Frontend

``` bash
npm run dev
```

Vite prints the local development URL in the terminal. Open that URL in
your browser.

------------------------------------------------------------------------

## Build

### Backend Build

From the backend directory:

``` bash
mvn clean package
```

### Frontend Production Build

From the frontend directory:

``` bash
npm run build
```

The frontend production output is generated in the `dist/` directory.

------------------------------------------------------------------------

## Security Considerations

-   Keep database passwords, JWT signing secrets, and email credentials
    out of source control.
-   Use HTTPS when deploying outside a local development environment.
-   Configure CORS for trusted frontend origins only.
-   Enforce authorization on backend endpoints; frontend route
    protection alone is not sufficient.
-   Keep certificate files and private student information protected.
-   Validate uploaded files, file size, and file type on the server.
-   Apply appropriate retention and access policies to academic
    documents.
-   Use production-grade secrets and database credentials for
    deployment.

------------------------------------------------------------------------

## Future Enhancements

Potential areas for further development include:

-   Automated deployment and CI/CD pipeline.
-   Expanded automated unit and integration test coverage.
-   Production deployment with HTTPS and managed secrets.
-   More detailed administrative reporting and analytics.
-   Additional document lifecycle and verification monitoring.

------------------------------------------------------------------------

## Author

**Aruna Rambala**\
B.Tech -- Computer Science and Engineering

GitHub: [rambalaaruna-hue](https://github.com/rambalaaruna-hue)

Project Repository:
[VeriCred](https://github.com/rambalaaruna-hue/VeriCred)

------------------------------------------------------------------------

## License

No license has been specified for this repository yet. Add a `LICENSE`
file if you intend to distribute the project under a particular
open-source license.
