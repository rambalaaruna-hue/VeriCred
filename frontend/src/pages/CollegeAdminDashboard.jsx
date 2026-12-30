import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

const initialSubject = {
    subjectCode: "",
    subjectName: "",
    credits: "",
    marksObtained: "",
    maximumMarks: "",
    grade: "",
    result: "PASS",
};

export default function CollegeAdminDashboard() {
    const navigate = useNavigate();
    const user = JSON.parse(localStorage.getItem("vericred_user") || "{}");

    const [activeTab, setActiveTab] = useState("overview");
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const [student, setStudent] = useState({
        fullName: "",
        email: "",
        password: "",
        rollNumber: "",
        apaarId: "",
        degree: "",
        branch: "",
        admissionYear: "",
        graduationYear: "",
        dateOfBirth: "",
    });

    const [academic, setAcademic] = useState({
        rollNumber: "",
        academicYear: "",
        semester: "",
        subjectMarks: [{ ...initialSubject }],
    });

    const [certificate, setCertificate] = useState({
        rollNumber: "",
        documentType: "PROVISIONAL_DEGREE",
        degree: "",
        branch: "",
        graduationYear: "",
        semester: "",
        cgpa: "",
        file: null,
    });

    const [certificateId, setCertificateId] = useState("");

    const showMessage = (text) => {
        setMessage(text);
        setError("");
    };

    const showError = (err) => {
        setError(
            err.response?.data?.message ||
            err.response?.data?.error ||
            err.message ||
            "Something went wrong."
        );
        setMessage("");
    };

    const logout = () => {
        localStorage.removeItem("vericred_token");
        localStorage.removeItem("vericred_user");
        navigate("/login");
    };

    const submitStudent = async (e) => {
        e.preventDefault();
        setLoading(true);
        setMessage("");
        setError("");

        try {
            const response = await api.post("/college/students/register", {
                ...student,
                admissionYear: Number(student.admissionYear),
                graduationYear: Number(student.graduationYear),
            });

            showMessage(response.data.message || "Student registered successfully.");

            setStudent({
                fullName: "",
                email: "",
                password: "",
                rollNumber: "",
                apaarId: "",
                degree: "",
                branch: "",
                admissionYear: "",
                graduationYear: "",
                dateOfBirth: "",
            });
        } catch (err) {
            showError(err);
        } finally {
            setLoading(false);
        }
    };

    const updateSubject = (index, field, value) => {
        const updated = [...academic.subjectMarks];
        updated[index] = { ...updated[index], [field]: value };

        setAcademic({ ...academic, subjectMarks: updated });
    };

    const submitAcademic = async (e) => {
        e.preventDefault();
        setLoading(true);
        setMessage("");
        setError("");

        try {
            const payload = {
                ...academic,
                semester: Number(academic.semester),
                subjectMarks: academic.subjectMarks.map((subject) => ({
                    ...subject,
                    credits: Number(subject.credits),
                    marksObtained: Number(subject.marksObtained),
                    maximumMarks: Number(subject.maximumMarks),
                })),
            };

            const response = await api.post(
                "/college/academic-records",
                payload
            );

            showMessage(response.data.message || "Academic record saved successfully.");

            setAcademic({
                rollNumber: "",
                academicYear: "",
                semester: "",
                subjectMarks: [{ ...initialSubject }],
            });
        } catch (err) {
            showError(err);
        } finally {
            setLoading(false);
        }
    };

    const submitCertificate = async (e) => {
        e.preventDefault();

        if (!certificate.file) {
            setError("Please select a PDF certificate.");
            return;
        }

        setLoading(true);
        setMessage("");
        setError("");

        try {
            const details = {
                rollNumber: certificate.rollNumber,
                documentType: certificate.documentType,
                degree: certificate.degree,
                branch: certificate.branch,
                graduationYear: Number(certificate.graduationYear),
                semester: certificate.semester
                    ? Number(certificate.semester)
                    : null,
                cgpa: certificate.cgpa
                    ? Number(certificate.cgpa)
                    : null,
            };

            const formData = new FormData();

            formData.append(
                "details",
                new Blob([JSON.stringify(details)], {
                    type: "application/json",
                })
            );

            formData.append("file", certificate.file);

            const response = await api.post(
                "/college/certificates/issue",
                formData,
                {
                    headers: {
                        "Content-Type": "multipart/form-data",
                    },
                }
            );

            showMessage(
                `Certificate issued successfully. ${response.data.certificateId || ""}`
            );

            setCertificate({
                rollNumber: "",
                documentType: "PROVISIONAL_DEGREE",
                degree: "",
                branch: "",
                graduationYear: "",
                semester: "",
                cgpa: "",
                file: null,
            });

            e.target.reset();
        } catch (err) {
            showError(err);
        } finally {
            setLoading(false);
        }
    };

    const revokeCertificate = async (e) => {
        e.preventDefault();
        setLoading(true);
        setMessage("");
        setError("");

        try {
            const response = await api.patch(
                `/college/certificates/${encodeURIComponent(certificateId)}/revoke`
            );

            showMessage(response.data.message || "Certificate revoked successfully.");
            setCertificateId("");
        } catch (err) {
            showError(err);
        } finally {
            setLoading(false);
        }
    };

    const menuItems = [
        { id: "overview", label: "Overview", icon: "▦" },
        { id: "student", label: "Register Student", icon: "＋" },
        { id: "academic", label: "Academic Records", icon: "▤" },
        { id: "issue", label: "Issue Certificate", icon: "▧" },
        { id: "revoke", label: "Revoke Certificate", icon: "⊘" },
    ];

    const field = (label, name, value, onChange, type = "text", required = true) => (
        <div className="college-form-field" key={name}>
            <label htmlFor={name}>{label}</label>
            <input
                id={name}
                type={type}
                value={value}
                onChange={onChange}
                required={required}
                className="college-input"
            />
        </div>
    );

    const renderOverview = () => (
        <>
            <section className="dashboard-welcome college-welcome">
                <div>
                    <div className="dashboard-eyebrow">COLLEGE WORKSPACE</div>
                    <h1>Welcome back!</h1>
                    <p>
                        Manage students, academic records and certificates
                        from one secure workspace.
                    </p>
                    <div className="college-user-name">
                        {user.fullName || user.email}
                    </div>
                </div>
                <div className="welcome-icon">▤</div>
            </section>

            <div className="college-overview-grid">
                {menuItems.slice(1).map((item) => (
                    <button
                        key={item.id}
                        className="college-overview-card"
                        onClick={() => {
                            setActiveTab(item.id);
                            setMessage("");
                            setError("");
                        }}
                    >
                        <div className="college-overview-icon">{item.icon}</div>
                        <h3>{item.label}</h3>
                        <p>Open and manage</p>
                        <span className="college-card-arrow">→</span>
                    </button>
                ))}
            </div>

            <section className="dashboard-card college-info-card">
                <h2>College Administration</h2>
                <p>
                    Use the navigation menu to register students, maintain
                    academic records, issue verified certificates and revoke
                    certificates when required.
                </p>
            </section>
        </>
    );

    const activeItem = menuItems.find((item) => item.id === activeTab);

    return (
        <div className="dashboard-page college-dashboard">

            <aside className="dashboard-sidebar">
                <div className="dashboard-brand">
                    <div className="dashboard-brand-icon">✓</div>
                    VeriCred
                </div>

                <p className="sidebar-section-title">COLLEGE WORKSPACE</p>

                <nav className="college-sidebar-nav">
                    {menuItems.map((item) => (
                        <button
                            key={item.id}
                            onClick={() => {
                                setActiveTab(item.id);
                                setMessage("");
                                setError("");
                            }}
                            className={`sidebar-link ${activeTab === item.id ? "active" : ""}`}
                        >
                            <span>{item.icon}</span>
                            {item.label}
                        </button>
                    ))}
                </nav>

                <div className="sidebar-footer">
                    <span className="sidebar-status-dot"></span>
                    Secure Administration
                </div>

                <button className="college-logout-button" onClick={logout}>
                    ↪ Sign Out
                </button>
            </aside>

            <main className="dashboard-main">

                <header className="dashboard-topbar">
                    <div>
                        <div className="topbar-label">VERICRED WORKSPACE</div>
                        <h2>{activeItem?.label || "College Dashboard"}</h2>
                    </div>

                    <div className="topbar-profile">
                        <div className="profile-avatar">CA</div>
                        <span>College Admin</span>
                    </div>
                </header>

                <div className="dashboard-content">

                    {message && (
                        <div className="alert-success">{message}</div>
                    )}

                    {error && (
                        <div className="alert-error">{error}</div>
                    )}

                    {activeTab === "overview" && renderOverview()}

                    {activeTab === "student" && (
                        <section className="dashboard-card college-form-card">
                            <div className="card-heading">
                                <div>
                                    <h2>Register New Student</h2>
                                    <p>
                                        Enter the student's personal and academic details.
                                    </p>
                                </div>
                            </div>

                            <form onSubmit={submitStudent}>
                                <div className="college-form-grid">
                                    {field("Full Name", "fullName", student.fullName,
                                        (e) => setStudent({ ...student, fullName: e.target.value }))}

                                    {field("Email", "email", student.email,
                                        (e) => setStudent({ ...student, email: e.target.value }), "email")}

                                    {field("Password", "password", student.password,
                                        (e) => setStudent({ ...student, password: e.target.value }), "password")}

                                    {field("Roll Number", "rollNumber", student.rollNumber,
                                        (e) => setStudent({ ...student, rollNumber: e.target.value }))}

                                    {field("APAAR ID", "apaarId", student.apaarId,
                                        (e) => setStudent({ ...student, apaarId: e.target.value }))}

                                    {field("Degree", "degree", student.degree,
                                        (e) => setStudent({ ...student, degree: e.target.value }))}

                                    {field("Branch", "branch", student.branch,
                                        (e) => setStudent({ ...student, branch: e.target.value }))}

                                    {field("Admission Year", "admissionYear", student.admissionYear,
                                        (e) => setStudent({ ...student, admissionYear: e.target.value }), "number")}

                                    {field("Graduation Year", "graduationYear", student.graduationYear,
                                        (e) => setStudent({ ...student, graduationYear: e.target.value }), "number")}

                                    {field("Date of Birth", "dateOfBirth", student.dateOfBirth,
                                        (e) => setStudent({ ...student, dateOfBirth: e.target.value }), "date")}
                                </div>

                                <button className="hr-primary-button" disabled={loading}>
                                    {loading ? "Registering..." : "Register Student"}
                                </button>
                            </form>
                        </section>
                    )}

                    {activeTab === "academic" && (
                        <section className="dashboard-card college-form-card">
                            <div className="card-heading">
                                <div>
                                    <h2>Add Academic Record</h2>
                                    <p>
                                        Enter semester details and subject-wise marks.
                                    </p>
                                </div>
                            </div>

                            <form onSubmit={submitAcademic}>
                                <div className="college-form-grid">
                                    {field("Student Roll Number", "rollNumber", academic.rollNumber,
                                        (e) => setAcademic({ ...academic, rollNumber: e.target.value }))}

                                    {field("Academic Year", "academicYear", academic.academicYear,
                                        (e) => setAcademic({ ...academic, academicYear: e.target.value }))}

                                    {field("Semester", "semester", academic.semester,
                                        (e) => setAcademic({ ...academic, semester: e.target.value }), "number")}
                                </div>

                                <div className="college-subject-heading">
                                    <h3>Subject Marks</h3>
                                    <span>{academic.subjectMarks.length} subject(s)</span>
                                </div>

                                {academic.subjectMarks.map((subject, index) => (
                                    <div className="college-subject-card" key={index}>
                                        <h4>Subject {index + 1}</h4>

                                        <div className="college-form-grid">
                                            {Object.entries({
                                                subjectCode: "Subject Code",
                                                subjectName: "Subject Name",
                                                credits: "Credits",
                                                marksObtained: "Marks Obtained",
                                                maximumMarks: "Maximum Marks",
                                                grade: "Grade",
                                            }).map(([key, label]) => (
                                                <div className="college-form-field" key={key}>
                                                    <label>{label}</label>
                                                    <input
                                                        className="college-input"
                                                        type={["credits", "marksObtained", "maximumMarks"].includes(key)
                                                            ? "number" : "text"}
                                                        step="any"
                                                        value={subject[key]}
                                                        required
                                                        onChange={(e) => updateSubject(index, key, e.target.value)}
                                                    />
                                                </div>
                                            ))}

                                            <div className="college-form-field">
                                                <label>Result</label>
                                                <select
                                                    className="college-input"
                                                    value={subject.result}
                                                    onChange={(e) => updateSubject(index, "result", e.target.value)}
                                                >
                                                    <option value="PASS">PASS</option>
                                                    <option value="FAIL">FAIL</option>
                                                </select>
                                            </div>
                                        </div>

                                        {academic.subjectMarks.length > 1 && (
                                            <button
                                                type="button"
                                                className="college-danger-button"
                                                onClick={() => setAcademic({
                                                    ...academic,
                                                    subjectMarks: academic.subjectMarks.filter((_, i) => i !== index),
                                                })}
                                            >
                                                Remove Subject
                                            </button>
                                        )}
                                    </div>
                                ))}

                                <div className="college-form-actions">
                                    <button
                                        type="button"
                                        className="hr-secondary-button"
                                        onClick={() => setAcademic({
                                            ...academic,
                                            subjectMarks: [...academic.subjectMarks, { ...initialSubject }],
                                        })}
                                    >
                                        + Add Subject
                                    </button>

                                    <button className="hr-primary-button" disabled={loading}>
                                        {loading ? "Saving..." : "Save Academic Record"}
                                    </button>
                                </div>
                            </form>
                        </section>
                    )}

                    {activeTab === "issue" && (
                        <section className="dashboard-card college-form-card">
                            <div className="card-heading">
                                <div>
                                    <h2>Issue Certificate / Marksheet</h2>
                                    <p>
                                        Upload the student's original PDF document.
                                    </p>
                                </div>
                            </div>

                            <form onSubmit={submitCertificate}>
                                <div className="college-form-grid">
                                    {field("Student Roll Number", "rollNumber", certificate.rollNumber,
                                        (e) => setCertificate({ ...certificate, rollNumber: e.target.value }))}

                                    <div className="college-form-field">
                                        <label>Document Type</label>
                                        <select
                                            className="college-input"
                                            value={certificate.documentType}
                                            onChange={(e) => setCertificate({
                                                ...certificate,
                                                documentType: e.target.value,
                                            })}
                                        >
                                            <option value="PROVISIONAL_DEGREE">Provisional Degree</option>
                                            <option value="ORIGINAL_DEGREE">Original Degree</option>
                                            <option value="BONAFIDE_CERTIFICATE">Bonafide Certificate</option>
                                            <option value="SEMESTER_MARKSHEET">Semester Marksheet</option>
                                            <option value="CONSOLIDATED_MARKSHEET">Consolidated Marksheet</option>
                                        </select>
                                    </div>

                                    {field("Degree", "degree", certificate.degree,
                                        (e) => setCertificate({ ...certificate, degree: e.target.value }))}

                                    {field("Branch", "branch", certificate.branch,
                                        (e) => setCertificate({ ...certificate, branch: e.target.value }))}

                                    {field("Graduation Year", "graduationYear", certificate.graduationYear,
                                        (e) => setCertificate({ ...certificate, graduationYear: e.target.value }), "number")}

                                    {field("Semester (if applicable)", "semester", certificate.semester,
                                        (e) => setCertificate({ ...certificate, semester: e.target.value }), "number", false)}

                                    {field("CGPA (if applicable)", "cgpa", certificate.cgpa,
                                        (e) => setCertificate({ ...certificate, cgpa: e.target.value }), "number", false)}
                                </div>

                                <div className="college-form-field college-file-field">
                                    <label>Certificate PDF (Maximum 10 MB)</label>
                                    <input
                                        type="file"
                                        accept=".pdf,application/pdf"
                                        required
                                        onChange={(e) => setCertificate({
                                            ...certificate,
                                            file: e.target.files[0],
                                        })}
                                    />
                                </div>

                                <button className="hr-primary-button" disabled={loading}>
                                    {loading ? "Issuing..." : "Issue Certificate"}
                                </button>
                            </form>
                        </section>
                    )}

                    {activeTab === "revoke" && (
                        <section className="dashboard-card college-form-card">
                            <div className="card-heading">
                                <div>
                                    <h2>Revoke Certificate</h2>
                                    <p>
                                        Enter the certificate ID to revoke its validity.
                                    </p>
                                </div>
                            </div>

                            <form onSubmit={revokeCertificate}>
                                <div className="college-revoke-field">
                                    {field("Certificate ID", "certificateId", certificateId,
                                        (e) => setCertificateId(e.target.value))}
                                </div>

                                <button
                                    className="college-danger-button"
                                    disabled={loading}
                                >
                                    {loading ? "Revoking..." : "Revoke Certificate"}
                                </button>
                            </form>
                        </section>
                    )}

                    <footer className="dashboard-footer">
                        VeriCred · Secure Student Credential Verification
                    </footer>

                </div>
            </main>
        </div>
    );
}