import { useEffect, useState } from "react";
import api from "../services/api";

function HRDashboard() {
    const [searchType, setSearchType] = useState("certificate");
    const [searchValue, setSearchValue] = useState("");
    const [results, setResults] = useState([]);
    const [requests, setRequests] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const loadRequests = async () => {
        try {
            const response = await api.get("/hr/consent");
            setRequests(response.data);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to load access requests."
            );
        }
    };

    useEffect(() => {
        loadRequests();
    }, []);

    const handleSearch = async (e) => {
        e.preventDefault();

        if (!searchValue.trim()) {
            setError("Please enter a search value.");
            return;
        }

        try {
            setLoading(true);
            setError("");
            setMessage("");
            setResults([]);

            const response = await api.get(
                `/hr/search/${searchType}/${encodeURIComponent(
                    searchValue.trim()
                )}`
            );

            setResults(response.data);

            if (response.data.length === 0) {
                setMessage("No certificates found.");
            }
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Student search failed."
            );
        } finally {
            setLoading(false);
        }
    };

    const requestConsent = async (certificateId) => {
        try {
            setError("");
            setMessage("");

            const response = await api.post(
                "/hr/consent/request",
                null,
                {
                    params: { certificateId },
                }
            );

            setMessage(response.data.message);
            await loadRequests();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to send consent request."
            );
        }
    };

    const viewCertificate = async (certificateId) => {
        try {
            const response = await api.get(
                `/hr/documents/${encodeURIComponent(certificateId)}/view`,
                { responseType: "blob" }
            );

            const url = URL.createObjectURL(response.data);
            window.open(url, "_blank", "noopener,noreferrer");

            setTimeout(() => URL.revokeObjectURL(url), 60000);
        } catch (err) {
            setError("Unable to view certificate. Check consent approval.");
        }
    };

    const downloadCertificate = async (certificateId) => {
        try {
            const response = await api.get(
                `/hr/documents/${encodeURIComponent(certificateId)}/download`,
                { responseType: "blob" }
            );

            const url = URL.createObjectURL(response.data);
            const link = document.createElement("a");

            link.href = url;
            link.download = `${certificateId}.pdf`;
            document.body.appendChild(link);
            link.click();
            link.remove();

            URL.revokeObjectURL(url);
        } catch (err) {
            setError("Unable to download certificate. Check consent approval.");
        }
    };

    const formatDate = (date) => {
        return date ? new Date(date).toLocaleString() : "-";
    };

    return (
        <div className="dashboard-page hr-dashboard">

            <aside className="dashboard-sidebar">
                <div className="dashboard-brand">
                    <div className="dashboard-brand-icon">✓</div>
                    VeriCred
                </div>

                <p className="sidebar-section-title">WORKSPACE</p>

                <div className="sidebar-link active">
                    <span>▦</span> HR Dashboard
                </div>

                <div className="sidebar-footer">
                    <span className="sidebar-status-dot"></span>
                    Secure HR Workspace
                </div>
            </aside>

            <main className="dashboard-main">

                <header className="dashboard-topbar">
                    <div>
                        <div className="topbar-label">VERICRED WORKSPACE</div>
                        <h2>HR Dashboard</h2>
                    </div>

                    <div className="topbar-profile">
                        <div className="profile-avatar">HR</div>
                        HR Recruiter
                    </div>
                </header>

                <div className="dashboard-content">

                    <section className="dashboard-welcome">
                        <div>
                            <div className="dashboard-eyebrow">
                                RECRUITER PORTAL
                            </div>
                            <h1>Welcome to VeriCred</h1>
                            <p>
                                Verify student credentials securely with
                                consent-based document access.
                            </p>
                        </div>
                        <div className="welcome-icon">✓</div>
                    </section>

                    {error && (
                        <div className="alert-error">{error}</div>
                    )}

                    {message && (
                        <div className="alert-success">{message}</div>
                    )}

                    <section className="dashboard-card hr-section">
                        <div className="card-heading">
                            <div>
                                <h2>Search Student Certificates</h2>
                                <p>
                                    Find student credentials using certificate
                                    ID, roll number, or APAAR ID.
                                </p>
                            </div>
                        </div>

                        <form className="hr-search-form" onSubmit={handleSearch}>
                            <select
                                value={searchType}
                                onChange={(e) => setSearchType(e.target.value)}
                            >
                                <option value="certificate">Certificate ID</option>
                                <option value="roll">Roll Number</option>
                                <option value="apaar">APAAR ID</option>
                            </select>

                            <input
                                type="text"
                                value={searchValue}
                                onChange={(e) => setSearchValue(e.target.value)}
                                placeholder="Enter search value"
                            />

                            <button
                                type="submit"
                                className="hr-primary-button"
                                disabled={loading}
                            >
                                {loading ? "Searching..." : "Search"}
                            </button>
                        </form>

                        {results.length > 0 && (
                            <div className="hr-results">
                                <h3>Search Results</h3>

                                <div className="hr-results-grid">
                                    {results.map((certificate) => (
                                        <div
                                            key={certificate.certificateId}
                                            className="certificate-card"
                                        >
                                            <div className="hr-certificate-heading">
                                                <h3>{certificate.studentName}</h3>
                                                <span className="status-badge approved">
                                                    {certificate.status}
                                                </span>
                                            </div>

                                            <p>
                                                <strong>Certificate ID:</strong>{" "}
                                                {certificate.certificateId}
                                            </p>
                                            <p>
                                                <strong>Degree:</strong>{" "}
                                                {certificate.degree}
                                            </p>
                                            <p>
                                                <strong>Graduation Year:</strong>{" "}
                                                {certificate.graduationYear}
                                            </p>
                                            <p>
                                                <strong>Document Type:</strong>{" "}
                                                {certificate.documentType}
                                            </p>
                                            <p>
                                                <strong>Issued At:</strong>{" "}
                                                {formatDate(certificate.issuedAt)}
                                            </p>

                                            <div className="hr-card-actions">
                                                <button
                                                    className="hr-primary-button"
                                                    onClick={() =>
                                                        requestConsent(certificate.certificateId)
                                                    }
                                                >
                                                    Request Student Consent
                                                </button>

                                                <button
                                                    className="hr-secondary-button"
                                                    onClick={() =>
                                                        viewCertificate(certificate.certificateId)
                                                    }
                                                >
                                                    View Certificate
                                                </button>

                                                <button
                                                    className="hr-secondary-button"
                                                    onClick={() =>
                                                        downloadCertificate(certificate.certificateId)
                                                    }
                                                >
                                                    Download
                                                </button>
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            </div>
                        )}
                    </section>

                    <section className="dashboard-card hr-section">
                        <div className="card-heading">
                            <div>
                                <h2>My Access Requests</h2>
                                <p>
                                    Track consent requests and approved document
                                    access.
                                </p>
                            </div>

                            <button
                                className="hr-secondary-button"
                                onClick={loadRequests}
                            >
                                ↻ Refresh Requests
                            </button>
                        </div>

                        {requests.length === 0 ? (
                            <div className="dashboard-empty">
                                <div className="empty-icon">▤</div>
                                <h3>No access requests found</h3>
                                <p>Your consent requests will appear here.</p>
                            </div>
                        ) : (
                            <div className="hr-requests-grid">
                                {requests.map((request) => (
                                    <div
                                        key={request.requestId}
                                        className="request-card"
                                    >
                                        <div className="hr-request-heading">
                                            <h3>Access Request</h3>
                                            <span
                                                className={`status-badge ${request.status?.toLowerCase()}`}
                                            >
                                                {request.status}
                                            </span>
                                        </div>

                                        <p>
                                            <strong>Request ID:</strong>{" "}
                                            {request.requestId}
                                        </p>
                                        <p>
                                            <strong>Certificate ID:</strong>{" "}
                                            {request.certificateId}
                                        </p>
                                        <p>
                                            <strong>Requested At:</strong>{" "}
                                            {formatDate(request.requestedAt)}
                                        </p>
                                        <p>
                                            <strong>Approved At:</strong>{" "}
                                            {formatDate(request.approvedAt)}
                                        </p>
                                        <p>
                                            <strong>Expires At:</strong>{" "}
                                            {formatDate(request.expiresAt)}
                                        </p>

                                        {request.rejectionReason && (
                                            <p>
                                                <strong>Rejection Reason:</strong>{" "}
                                                {request.rejectionReason}
                                            </p>
                                        )}

                                        {request.status === "APPROVED" && (
                                            <div className="hr-card-actions">
                                                <button
                                                    className="hr-primary-button"
                                                    onClick={() =>
                                                        viewCertificate(request.certificateId)
                                                    }
                                                >
                                                    View Certificate
                                                </button>

                                                <button
                                                    className="hr-secondary-button"
                                                    onClick={() =>
                                                        downloadCertificate(request.certificateId)
                                                    }
                                                >
                                                    Download Certificate
                                                </button>
                                            </div>
                                        )}
                                    </div>
                                ))}
                            </div>
                        )}
                    </section>

                    <footer className="dashboard-footer">
                        VeriCred · Secure Student Credential Verification
                    </footer>

                </div>
            </main>
        </div>
    );
}

export default HRDashboard;