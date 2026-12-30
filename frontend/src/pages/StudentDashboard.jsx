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

    const styles = {
        page: {
            minHeight: "100vh",
            background: "#f5f7fb",
            padding: "30px",
            fontFamily: "Arial, sans-serif",
            color: "#172033",
        },
        card: {
            background: "#fff",
            padding: "22px",
            borderRadius: "12px",
            marginTop: "20px",
            boxShadow: "0 2px 12px rgba(0,0,0,0.05)",
            overflowX: "auto",
        },
        button: {
            padding: "9px 15px",
            border: "none",
            borderRadius: "6px",
            color: "#fff",
            cursor: "pointer",
            margin: "4px",
        },
        input: {
            width: "75px",
            padding: "8px",
            border: "1px solid #d1d5db",
            borderRadius: "6px",
        },
    };

    return (
        <div style={styles.page}>
            <h1>Student Dashboard</h1>
            <p>Manage your certificate access and consent requests.</p>

            <div style={styles.card}>
                <h2>HR Access Requests</h2>

                {message && <p style={{ color: "green" }}>{message}</p>}
                {error && <p style={{ color: "red" }}>{error}</p>}

                {loading ? (
                    <p>Loading requests...</p>
                ) : requests.length === 0 ? (
                    <p>No consent requests found.</p>
                ) : (
                    <table
                        style={{
                            width: "100%",
                            borderCollapse: "collapse",
                            minWidth: "850px",
                        }}
                    >
                        <thead>
                        <tr style={{ background: "#f1f5f9", textAlign: "left" }}>
                            {[
                                "Company",
                                "Certificate ID",
                                "Document",
                                "Status",
                                "Requested At",
                                "Expires At",
                                "Actions",
                            ].map((heading) => (
                                <th key={heading} style={{ padding: "13px" }}>
                                    {heading}
                                </th>
                            ))}
                        </tr>
                        </thead>

                        <tbody>
                        {requests.map((request) => (
                            <tr key={request.requestId}>
                                <td style={{ padding: "13px" }}>{request.companyName}</td>
                                <td style={{ padding: "13px" }}>{request.certificateId}</td>
                                <td style={{ padding: "13px" }}>{request.documentType}</td>
                                <td style={{ padding: "13px" }}>{request.status}</td>
                                <td style={{ padding: "13px" }}>
                                    {formatDate(request.requestedAt)}
                                </td>
                                <td style={{ padding: "13px" }}>
                                    {formatDate(request.expiresAt)}
                                </td>
                                <td style={{ padding: "13px" }}>
                                    {request.status === "PENDING" && (
                                        <>
                                            <input
                                                type="number"
                                                min="1"
                                                value={durations[request.requestId] ?? 30}
                                                onChange={(e) =>
                                                    setDurations({
                                                        ...durations,
                                                        [request.requestId]: e.target.value,
                                                    })
                                                }
                                                style={styles.input}
                                                title="Consent duration in days"
                                            />

                                            <button
                                                style={{ ...styles.button, background: "#16a34a" }}
                                                onClick={() =>
                                                    handleAction(request.requestId, "approve")
                                                }
                                            >
                                                Approve
                                            </button>

                                            <button
                                                style={{ ...styles.button, background: "#dc2626" }}
                                                onClick={() =>
                                                    handleAction(request.requestId, "reject")
                                                }
                                            >
                                                Reject
                                            </button>
                                        </>
                                    )}

                                    {request.status === "APPROVED" && (
                                        <button
                                            style={{ ...styles.button, background: "#dc2626" }}
                                            onClick={() =>
                                                handleAction(request.requestId, "revoke")
                                            }
                                        >
                                            Revoke
                                        </button>
                                    )}

                                    {["REJECTED", "REVOKED", "EXPIRED"].includes(
                                        request.status
                                    ) && "No actions"}
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                )}
            </div>
        </div>
    );
}