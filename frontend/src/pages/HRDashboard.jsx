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
        <div className="hr-dashboard">
            <header>
                <h1>VeriCred HR Dashboard</h1>
                <p>Search student certificates and manage access requests.</p>
            </header>

            <section>
                <h2>Search Student Certificates</h2>

                <form onSubmit={handleSearch}>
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

                    <button type="submit" disabled={loading}>
                        {loading ? "Searching..." : "Search"}
                    </button>
                </form>

                {error && <p className="error-message">{error}</p>}
                {message && <p className="success-message">{message}</p>}

                {results.length > 0 && (
                    <div>
                        <h3>Search Results</h3>

                        {results.map((certificate) => (
                            <div
                                key={certificate.certificateId}
                                className="certificate-card"
                            >
                                <p>
                                    <strong>Student:</strong> {certificate.studentName}
                                </p>
                                <p>
                                    <strong>Certificate ID:</strong>{" "}
                                    {certificate.certificateId}
                                </p>
                                <p>
                                    <strong>Degree:</strong> {certificate.degree}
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
                                    <strong>Status:</strong> {certificate.status}
                                </p>
                                <p>
                                    <strong>Issued At:</strong>{" "}
                                    {formatDate(certificate.issuedAt)}
                                </p>

                                <button
                                    onClick={() =>
                                        requestConsent(certificate.certificateId)
                                    }
                                >
                                    Request Student Consent
                                </button>

                                <div>
                                    <div>
                                        <button
                                            onClick={() => viewCertificate(certificate.certificateId)}
                                        >
                                            View Certificate
                                        </button>

                                        <button
                                            onClick={() => downloadCertificate(certificate.certificateId)}
                                        >
                                            Download Certificate
                                        </button>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </section>

            <section>
                <h2>My Access Requests</h2>

                <button onClick={loadRequests}>Refresh Requests</button>

                {requests.length === 0 ? (
                    <p>No access requests found.</p>
                ) : (
                    <div>
                        {requests.map((request) => (
                            <div key={request.requestId} className="request-card">
                                <p>
                                    <strong>Request ID:</strong> {request.requestId}
                                </p>

                                <p>
                                    <strong>Certificate ID:</strong> {request.certificateId}
                                </p>

                                <p>
                                    <strong>Status:</strong> {request.status}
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
                                    <div>
                                        <button
                                            onClick={() => viewCertificate(request.certificateId)}
                                        >
                                            View Certificate
                                        </button>

                                        <button
                                            onClick={() => downloadCertificate(request.certificateId)}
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
        </div>
    );
}

export default HRDashboard;