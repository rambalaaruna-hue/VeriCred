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
        <div className="admin-container">
            <header className="admin-header">
                <div>
                    <h1>VeriCred Admin Dashboard</h1>
                    <p>Manage HR company registrations and approvals.</p>
                </div>

                <button onClick={fetchPendingCompanies}>
                    Refresh
                </button>
            </header>

            <section className="admin-section">
                <h2>Pending HR Registrations</h2>

                {message && (
                    <p className="success-message">{message}</p>
                )}

                {error && (
                    <p className="error-message">{error}</p>
                )}

                {loading ? (
                    <p>Loading registrations...</p>
                ) : companies.length === 0 ? (
                    <p>No pending HR registrations found.</p>
                ) : (
                    <div className="table-wrapper">
                        <table>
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
                                    <td>{company.companyName}</td>
                                    <td>{company.companyEmail}</td>
                                    <td>
                                        {company.website ? (
                                            <a
                                                href={company.website}
                                                target="_blank"
                                                rel="noopener noreferrer"
                                            >
                                                Visit Website
                                            </a>
                                        ) : (
                                            "Not provided"
                                        )}
                                    </td>
                                    <td>{company.registrationNumber}</td>
                                    <td>
                                        {company.registeredAt
                                            ? new Date(
                                                company.registeredAt
                                            ).toLocaleString()
                                            : "-"}
                                    </td>
                                    <td>
                                        <button
                                            disabled={processingId === company.id}
                                            onClick={() =>
                                                handleAction(company.id, "approve")
                                            }
                                        >
                                            Approve
                                        </button>

                                        <button
                                            disabled={processingId === company.id}
                                            onClick={() =>
                                                handleAction(company.id, "reject")
                                            }
                                        >
                                            Reject
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </section>
        </div>
    );
}

export default SuperAdminDashboard;