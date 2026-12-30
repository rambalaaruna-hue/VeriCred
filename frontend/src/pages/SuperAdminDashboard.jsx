import { useEffect, useState } from "react";
import api from "../services/api";

function SuperAdminDashboard() {
    const [companies, setCompanies] = useState([]);
    const [loading, setLoading] = useState(true);
    const [processingId, setProcessingId] = useState(null);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const fetchPendingCompanies = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await api.get("/admin/hr/pending");
            setCompanies(response.data);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to load pending HR registrations."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchPendingCompanies();
    }, []);

    const handleAction = async (companyId, action) => {
        const confirmed = window.confirm(
            `Are you sure you want to ${action} this HR registration?`
        );

        if (!confirmed) return;

        try {
            setProcessingId(companyId);
            setError("");
            setMessage("");

            const response = await api.patch(
                `/admin/hr/${companyId}/${action}`
            );

            setMessage(response.data.message);
            await fetchPendingCompanies();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                `Unable to ${action} HR registration.`
            );
        } finally {
            setProcessingId(null);
        }
    };

    return (
        <div className="dashboard-page super-admin-dashboard">
            <aside className="dashboard-sidebar">
                <div className="dashboard-brand">
                    <div className="dashboard-brand-icon">V</div>
                    <span>VeriCred</span>
                </div>

                <p className="sidebar-section-title">ADMINISTRATION</p>

                <div className="sidebar-link active">
                    <span>▦</span>
                    HR Approvals
                </div>

                <div className="sidebar-footer">
                    <span className="sidebar-status-dot"></span>
                    System Administration
                </div>
            </aside>

            <main className="dashboard-main">
                <header className="dashboard-topbar">
                    <span className="topbar-label">Super Admin Dashboard</span>

                    <div className="topbar-profile">
                        <div className="profile-avatar">SA</div>
                        <div>
                            <strong>Super Admin</strong>
                            <span>Administrator</span>
                        </div>
                    </div>
                </header>

                <div className="dashboard-content">
                    <section className="dashboard-welcome super-admin-welcome">
                        <div>
                            <p className="dashboard-eyebrow">
                                SYSTEM MANAGEMENT
                            </p>
                            <h1>HR Registration Approvals</h1>
                            <p>
                                Review and manage HR company registration
                                requests.
                            </p>
                        </div>

                        <button
                            className="hr-primary-button"
                            onClick={fetchPendingCompanies}
                            disabled={loading}
                        >
                            ↻ Refresh
                        </button>
                    </section>

                    <section className="super-admin-stats">
                        <div className="super-admin-stat-card">
                            <div className="super-admin-stat-icon">▤</div>
                            <div>
                                <span>Pending Registrations</span>
                                <h2>{companies.length}</h2>
                            </div>
                        </div>
                    </section>

                    <section className="dashboard-card super-admin-card">
                        <div className="card-heading super-admin-card-heading">
                            <div>
                                <h2>Pending HR Registrations</h2>
                                <p>
                                    Review company details and take appropriate
                                    action.
                                </p>
                            </div>

                            <span className="request-count">
                                {companies.length} Pending
                            </span>
                        </div>

                        {message && (
                            <div className="alert-success">{message}</div>
                        )}

                        {error && (
                            <div className="alert-error">{error}</div>
                        )}

                        {loading ? (
                            <div className="dashboard-empty">
                                <div className="empty-icon">⏳</div>
                                <h3>Loading registrations...</h3>
                                <p>Please wait while we fetch the requests.</p>
                            </div>
                        ) : companies.length === 0 ? (
                            <div className="dashboard-empty">
                                <div className="empty-icon">✓</div>
                                <h3>No Pending Registrations</h3>
                                <p>
                                    There are currently no HR registrations
                                    waiting for approval.
                                </p>
                            </div>
                        ) : (
                            <div className="table-container super-admin-table-container">
                                <table className="dashboard-table super-admin-table">
                                    <thead>
                                    <tr>
                                        <th>Company</th>
                                        <th>Email</th>
                                        <th>Website</th>
                                        <th>Registration Number</th>
                                        <th>Registered At</th>
                                        <th>Action</th>
                                    </tr>
                                    </thead>

                                    <tbody>
                                    {companies.map((company) => (
                                        <tr key={company.id}>
                                            <td>
                                                <div className="company-cell">
                                                    <div className="company-avatar">
                                                        {company.companyName?.charAt(0)?.toUpperCase() || "C"}
                                                    </div>
                                                    <strong>
                                                        {company.companyName}
                                                    </strong>
                                                </div>
                                            </td>

                                            <td>{company.companyEmail}</td>

                                            <td>
                                                {company.website ? (
                                                    <a
                                                        className="super-admin-website"
                                                        href={company.website}
                                                        target="_blank"
                                                        rel="noopener noreferrer"
                                                    >
                                                        Visit Website ↗
                                                    </a>
                                                ) : (
                                                    <span className="super-admin-muted">
                                                            Not provided
                                                        </span>
                                                )}
                                            </td>

                                            <td>
                                                {company.registrationNumber}
                                            </td>

                                            <td>
                                                {company.registeredAt
                                                    ? new Date(
                                                        company.registeredAt
                                                    ).toLocaleString()
                                                    : "-"}
                                            </td>

                                            <td>
                                                <div className="action-group super-admin-actions">
                                                    <button
                                                        className="action-button approve-button"
                                                        disabled={
                                                            processingId === company.id
                                                        }
                                                        onClick={() =>
                                                            handleAction(
                                                                company.id,
                                                                "approve"
                                                            )
                                                        }
                                                    >
                                                        {processingId === company.id
                                                            ? "Processing..."
                                                            : "Approve"}
                                                    </button>

                                                    <button
                                                        className="action-button reject-button"
                                                        disabled={
                                                            processingId === company.id
                                                        }
                                                        onClick={() =>
                                                            handleAction(
                                                                company.id,
                                                                "reject"
                                                            )
                                                        }
                                                    >
                                                        Reject
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </section>

                    <footer className="dashboard-footer">
                        VeriCred © 2026. All rights reserved.
                    </footer>
                </div>
            </main>
        </div>
    );
}

export default SuperAdminDashboard;