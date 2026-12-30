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
                `Certificate issued successfully. ${
                    response.data.certificateId || ""
                }`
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

    const inputStyle = {
        width: "100%",
        padding: "12px 14px",
        border: "1px solid #dce3ed",
        borderRadius: "8px",
        fontSize: "14px",
        boxSizing: "border-box",
        outlineColor: "#2563eb",
        background: "#fff",
    };

    const labelStyle = {
        display: "block",
        fontSize: "13px",
        fontWeight: "600",
        color: "#475569",
        marginBottom: "7px",
    };

    const fieldStyle = { marginBottom: "18px" };

    const gridStyle = {
        display: "grid",
        gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))",
        gap: "18px",
    };

    const buttonStyle = {
        background: "#2563eb",
        color: "#fff",
        border: "none",
        borderRadius: "8px",
        padding: "12px 22px",
        fontWeight: "600",
        cursor: "pointer",
    };

    const cardStyle = {
        background: "#fff",
        border: "1px solid #e8edf4",
        borderRadius: "12px",
        padding: "25px",
        marginBottom: "22px",
    };

    const field = (label, name, value, onChange, type = "text", required = true) => (
        <div style={fieldStyle}>
            <label style={labelStyle}>{label}</label>
            <input
                style={inputStyle}
                type={type}
                value={value}
                onChange={onChange}
                required={required}
            />
        </div>
    );

    const renderOverview = () => (
        <>
            <div style={{ marginBottom: "25px" }}>
                <h2 style={{ margin: "0 0 8px", color: "#172554" }}>
                    College Admin Dashboard
                </h2>
                <p style={{ color: "#64748b", margin: 0 }}>
                    Manage students, academic records and certificates.
                </p>
            </div>

            <div style={cardStyle}>
                <h3 style={{ color: "#172554" }}>Welcome back!</h3>
                <p style={{ color: "#64748b" }}>
                    {user.fullName || user.email}
                </p>
                <p style={{ color: "#64748b", fontSize: "14px" }}>
                    Use the navigation menu to manage your college's academic documents.
                </p>
            </div>

            <div style={gridStyle}>
                {menuItems.slice(1).map((item) => (
                    <button
                        key={item.id}
                        onClick={() => {
                            setActiveTab(item.id);
                            setMessage("");
                            setError("");
                        }}
                        style={{
                            ...cardStyle,
                            textAlign: "left",
                            cursor: "pointer",
                            color: "#1e3a8a",
                            margin: 0,
                        }}
                    >
                        <div style={{ fontSize: "25px", marginBottom: "12px" }}>
                            {item.icon}
                        </div>
                        <strong>{item.label}</strong>
                        <p style={{ color: "#64748b", fontSize: "13px" }}>
                            Open and manage
                        </p>
                    </button>
                ))}
            </div>
        </>
    );

    return (
        <div style={{
            minHeight: "100vh",
            display: "flex",
            background: "#f5f7fb",
            fontFamily: "'DM Sans', sans-serif",
            color: "#172554",
        }}>
            <aside style={{
                width: "245px",
                flexShrink: 0,
                background: "#10234b",
                color: "#fff",
                padding: "25px 15px",
                boxSizing: "border-box",
            }}>
                <h2 style={{ margin: "0 0 5px 10px", fontSize: "23px" }}>
                    VeriCred
                </h2>
                <p style={{
                    margin: "0 0 35px 10px",
                    color: "#a9badb",
                    fontSize: "12px",
                }}>
                    COLLEGE ADMINISTRATION
                </p>

                {menuItems.map((item) => (
                    <button
                        key={item.id}
                        onClick={() => {
                            setActiveTab(item.id);
                            setMessage("");
                            setError("");
                        }}
                        style={{
                            display: "block",
                            width: "100%",
                            padding: "13px 12px",
                            marginBottom: "7px",
                            border: "none",
                            borderRadius: "8px",
                            textAlign: "left",
                            color: "#fff",
                            background: activeTab === item.id ? "#2563eb" : "transparent",
                            cursor: "pointer",
                            fontSize: "14px",
                        }}
                    >
                        <span style={{ marginRight: "12px" }}>{item.icon}</span>
                        {item.label}
                    </button>
                ))}

                <button
                    onClick={logout}
                    style={{
                        ...buttonStyle,
                        width: "100%",
                        marginTop: "35px",
                        background: "#dc3545",
                    }}
                >
                    Sign out
                </button>
            </aside>

            <main style={{
                flex: 1,
                minWidth: 0,
                padding: "35px",
                overflowX: "auto",
            }}>
                {message && (
                    <div style={{
                        padding: "13px",
                        background: "#dcfce7",
                        color: "#166534",
                        borderRadius: "8px",
                        marginBottom: "18px",
                    }}>
                        {message}
                    </div>
                )}

                {error && (
                    <div style={{
                        padding: "13px",
                        background: "#fee2e2",
                        color: "#991b1b",
                        borderRadius: "8px",
                        marginBottom: "18px",
                    }}>
                        {error}
                    </div>
                )}

                {activeTab === "overview" && renderOverview()}

                {activeTab === "student" && (
                    <div style={cardStyle}>
                        <h2>Register New Student</h2>
                        <p style={{ color: "#64748b" }}>
                            Enter the student's personal and academic details.
                        </p>

                        <form onSubmit={submitStudent}>
                            <div style={gridStyle}>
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

                            <button style={buttonStyle} disabled={loading}>
                                {loading ? "Registering..." : "Register Student"}
                            </button>
                        </form>
                    </div>
                )}

                {activeTab === "academic" && (
                    <div style={cardStyle}>
                        <h2>Add Academic Record</h2>

                        <form onSubmit={submitAcademic}>
                            <div style={gridStyle}>
                                {field("Student Roll Number", "rollNumber", academic.rollNumber,
                                    (e) => setAcademic({ ...academic, rollNumber: e.target.value }))}

                                {field("Academic Year", "academicYear", academic.academicYear,
                                    (e) => setAcademic({ ...academic, academicYear: e.target.value }))}

                                {field("Semester", "semester", academic.semester,
                                    (e) => setAcademic({ ...academic, semester: e.target.value }), "number")}
                            </div>

                            <h3>Subject Marks</h3>

                            {academic.subjectMarks.map((subject, index) => (
                                <div key={index} style={{
                                    ...cardStyle,
                                    background: "#f8fafc",
                                    padding: "18px",
                                }}>
                                    <h4>Subject {index + 1}</h4>

                                    <div style={gridStyle}>
                                        {Object.entries({
                                            subjectCode: "Subject Code",
                                            subjectName: "Subject Name",
                                            credits: "Credits",
                                            marksObtained: "Marks Obtained",
                                            maximumMarks: "Maximum Marks",
                                            grade: "Grade",
                                        }).map(([key, label]) => (
                                            <div key={key} style={fieldStyle}>
                                                <label style={labelStyle}>{label}</label>
                                                <input
                                                    style={inputStyle}
                                                    type={["credits", "marksObtained", "maximumMarks"].includes(key)
                                                        ? "number" : "text"}
                                                    step="any"
                                                    value={subject[key]}
                                                    required
                                                    onChange={(e) => updateSubject(index, key, e.target.value)}
                                                />
                                            </div>
                                        ))}

                                        <div style={fieldStyle}>
                                            <label style={labelStyle}>Result</label>
                                            <select
                                                style={inputStyle}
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
                                            onClick={() => setAcademic({
                                                ...academic,
                                                subjectMarks: academic.subjectMarks.filter((_, i) => i !== index),
                                            })}
                                            style={{ ...buttonStyle, background: "#dc3545" }}
                                        >
                                            Remove Subject
                                        </button>
                                    )}
                                </div>
                            ))}

                            <button
                                type="button"
                                style={{ ...buttonStyle, background: "#475569", marginRight: "10px" }}
                                onClick={() => setAcademic({
                                    ...academic,
                                    subjectMarks: [...academic.subjectMarks, { ...initialSubject }],
                                })}
                            >
                                + Add Subject
                            </button>

                            <button style={buttonStyle} disabled={loading}>
                                {loading ? "Saving..." : "Save Academic Record"}
                            </button>
                        </form>
                    </div>
                )}

                {activeTab === "issue" && (
                    <div style={cardStyle}>
                        <h2>Issue Certificate / Marksheet</h2>
                        <p style={{ color: "#64748b" }}>
                            Upload the student's original PDF document.
                        </p>

                        <form onSubmit={submitCertificate}>
                            <div style={gridStyle}>
                                {field("Student Roll Number", "rollNumber", certificate.rollNumber,
                                    (e) => setCertificate({ ...certificate, rollNumber: e.target.value }))}

                                <div style={fieldStyle}>
                                    <label style={labelStyle}>Document Type</label>
                                    <select
                                        style={inputStyle}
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

                            <div style={fieldStyle}>
                                <label style={labelStyle}>Certificate PDF (Maximum 10 MB)</label>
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

                            <button style={buttonStyle} disabled={loading}>
                                {loading ? "Issuing..." : "Issue Certificate"}
                            </button>
                        </form>
                    </div>
                )}

                {activeTab === "revoke" && (
                    <div style={cardStyle}>
                        <h2>Revoke Certificate</h2>
                        <p style={{ color: "#64748b" }}>
                            Enter the certificate ID to revoke its validity.
                        </p>

                        <form onSubmit={revokeCertificate}>
                            <div style={{ maxWidth: "450px" }}>
                                {field("Certificate ID", "certificateId", certificateId,
                                    (e) => setCertificateId(e.target.value))}
                            </div>

                            <button
                                style={{ ...buttonStyle, background: "#dc3545" }}
                                disabled={loading}
                            >
                                {loading ? "Revoking..." : "Revoke Certificate"}
                            </button>
                        </form>
                    </div>
                )}
            </main>
        </div>
    );
}