import { useEffect, useState } from "react";
import api from "../services/api";

export default function StudentDashboard() {
    const [requests, setRequests] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [durations, setDurations] = useState({});

    const loadRequests = async () => {
        try {
            setLoading(true);
            const response = await api.get("/student/consent/requests");
            setRequests(response.data);
            setError("");
        } catch (err) {
            setError(err.response?.data?.message || "Unable to load consent requests.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadRequests();
    }, []);

    const handleAction = async (requestId, action) => {
        try {
            setMessage("");
            setError("");

            if (action === "approve") {
                const durationDays = Number(durations[requestId] || 30);

                if (!Number.isInteger(durationDays) || durationDays < 1) {
                    setError("Enter a valid consent duration.");
                    return;
                }

                await api.patch(`/student/consent/${requestId}/approve`, {
                    durationDays,
                });
            } else {
                await api.patch(`/student/consent/${requestId}/${action}`);
            }

            setMessage(`Request ${action}d successfully.`);
            await loadRequests();
        } catch (err) {
            setError(err.response?.data?.message || `Unable to ${action} request.`);
        }
    };

    const formatDate = (date) =>
        date ? new Date(date).toLocaleString() : "—";

    return (
        <div className="dashboard-page">
            <aside className="dashboard-sidebar">
                <div className="dashboard-brand">
                    <div className="dashboard-brand-icon">V</div>
                    <span>VeriCred</span>
                </div>

                <div className="sidebar-section-title">WORKSPACE</div>

                <div className="sidebar-link active">
                    <span>▦</span> Dashboard
                </div>

                <div className="sidebar-footer">
                    <span className="sidebar-status-dot"></span>
                    Secure Student Portal
                </div>
            </aside>

            <main className="dashboard-main">
                <header className="dashboard-topbar">
                    <div>
                        <span className="topbar-label">STUDENT PORTAL</span>
                        <h2>My Dashboard</h2>
                    </div>
                    <div className="topbar-profile">
                        <div className="profile-avatar">S</div>
                        <span>Student</span>
                    </div>
                </header>

                <section className="dashboard-content">
                    <div className="dashboard-welcome">
                        <div>
                            <span className="dashboard-eyebrow">WELCOME BACK</span>
                            <h1>Student Dashboard</h1>
                            <p>Manage your certificate access and consent requests.</p>
                        </div>
                        <div className="welcome-icon">▤</div>
                    </div>

                    <div className="dashboard-stats">
                        <div className="stat-card">
                            <div className="stat-icon blue">▤</div>
                            <div>
                                <p>Total Requests</p>
                                <h3>{requests.length}</h3>
                            </div>
                        </div>

                        <div className="stat-card">
                            <div className="stat-icon orange">◷</div>
                            <div>
                                <p>Pending Requests</p>
                                <h3>{requests.filter(r => r.status === "PENDING").length}</h3>
                            </div>
                        </div>

                        <div className="stat-card">
                            <div className="stat-icon green">✓</div>
                            <div>
                                <p>Approved Requests</p>
                                <h3>{requests.filter(r => r.status === "APPROVED").length}</h3>
                            </div>
                        </div>
                    </div>

                    <section className="dashboard-card">
                        <div className="card-heading">
                            <div>
                                <h2>HR Access Requests</h2>
                                <p>Review and manage requests to access your certificates.</p>
                            </div>
                            <span className="request-count">{requests.length} Requests</span>
                        </div>

                        {message && <div className="alert-success">{message}</div>}
                        {error && <div className="alert-error">{error}</div>}

                        {loading ? (
                            <div className="dashboard-empty">Loading requests...</div>
                        ) : requests.length === 0 ? (
                            <div className="dashboard-empty">
                                <div className="empty-icon">▤</div>
                                <h3>No consent requests yet</h3>
                                <p>New HR access requests will appear here.</p>
                            </div>
                        ) : (
                            <div className="table-container">
                                <table className="dashboard-table">
                                    <thead>
                                    <tr>
                                        {[
                                            "Company",
                                            "Certificate ID",
                                            "Document",
                                            "Status",
                                            "Requested At",
                                            "Expires At",
                                            "Actions",
                                        ].map(heading => (
                                            <th key={heading}>{heading}</th>
                                        ))}
                                    </tr>
                                    </thead>

                                    <tbody>
                                    {requests.map(request => (
                                        <tr key={request.requestId}>
                                            <td className="company-cell">{request.companyName}</td>
                                            <td>{request.certificateId}</td>
                                            <td>{request.documentType}</td>
                                            <td>
                                                    <span className={`status-badge ${request.status.toLowerCase()}`}>
                                                        {request.status}
                                                    </span>
                                            </td>
                                            <td>{formatDate(request.requestedAt)}</td>
                                            <td>{formatDate(request.expiresAt)}</td>
                                            <td>
                                                {request.status === "PENDING" && (
                                                    <div className="action-group">
                                                        <input
                                                            className="duration-input"
                                                            type="number"
                                                            min="1"
                                                            value={durations[request.requestId] ?? 30}
                                                            onChange={e =>
                                                                setDurations({
                                                                    ...durations,
                                                                    [request.requestId]: e.target.value,
                                                                })
                                                            }
                                                            title="Consent duration in days"
                                                        />

                                                        <button
                                                            className="action-button approve-button"
                                                            onClick={() => handleAction(request.requestId, "approve")}
                                                        >
                                                            Approve
                                                        </button>

                                                        <button
                                                            className="action-button reject-button"
                                                            onClick={() => handleAction(request.requestId, "reject")}
                                                        >
                                                            Reject
                                                        </button>
                                                    </div>
                                                )}

                                                {request.status === "APPROVED" && (
                                                    <button
                                                        className="action-button revoke-button"
                                                        onClick={() => handleAction(request.requestId, "revoke")}
                                                    >
                                                        Revoke
                                                    </button>
                                                )}

                                                {["REJECTED", "REVOKED", "EXPIRED"].includes(request.status) && (
                                                    <span className="no-action">No actions</span>
                                                )}
                                            </td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </section>

                    <footer className="dashboard-footer">
                        © 2026 VeriCred. Secure Certificate Verification System.
                    </footer>
                </section>
            </main>
        </div>
    );
}