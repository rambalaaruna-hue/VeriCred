import { useState } from "react";
import api from "../services/api";

export default function HRRegistration() {
    const [form, setForm] = useState({
        fullName: "",
        companyEmail: "",
        password: "",
        companyName: "",
        website: "",
        registrationNumber: "",
    });

    const [otp, setOtp] = useState("");
    const [otpSent, setOtpSent] = useState(false);
    const [otpVerified, setOtpVerified] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const sendOtp = async () => {
        try {
            setError("");
            setMessage("");
            setLoading(true);

            await api.post("/auth/send-otp", {
                email: form.companyEmail,
            });

            setOtpSent(true);
            setMessage("OTP sent. Check your company email.");
        } catch (err) {
            setError(err.response?.data?.message || "Unable to send OTP.");
        } finally {
            setLoading(false);
        }
    };

    const verifyOtp = async () => {
        try {
            setError("");
            setMessage("");
            setLoading(true);

            await api.post("/auth/verify-otp", {
                email: form.companyEmail,
                otp,
            });

            setOtpVerified(true);
            setMessage("Email verified successfully.");
        } catch (err) {
            setError(err.response?.data?.message || "OTP verification failed.");
        } finally {
            setLoading(false);
        }
    };

    const registerHR = async (e) => {
        e.preventDefault();

        if (!otpVerified) {
            setError("Please verify your company email first.");
            return;
        }

        try {
            setError("");
            setMessage("");
            setLoading(true);

            const response = await api.post("/auth/register-hr", form);

            setMessage(
                response.data.message || "Registration submitted successfully."
            );
        } catch (err) {
            setError(err.response?.data?.message || "Registration failed.");
        } finally {
            setLoading(false);
        }
    };

    const inputStyle = {
        width: "100%",
        padding: "12px",
        margin: "8px 0 16px",
        border: "1px solid #d1d5db",
        borderRadius: "7px",
        boxSizing: "border-box",
    };

    const buttonStyle = {
        padding: "11px 18px",
        background: "#2563eb",
        color: "white",
        border: "none",
        borderRadius: "7px",
        cursor: "pointer",
    };

    return (
        <div style={{
            minHeight: "100vh",
            background: "#f4f7fb",
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
            padding: "25px",
            fontFamily: "Arial",
        }}>
            <form
                onSubmit={registerHR}
                style={{
                    background: "white",
                    padding: "35px",
                    borderRadius: "14px",
                    width: "100%",
                    maxWidth: "480px",
                    boxShadow: "0 4px 20px rgba(0,0,0,0.07)",
                }}
            >
                <h2>HR Company Registration</h2>
                <p>Register your organization to verify student credentials.</p>

                {message && <p style={{ color: "green" }}>{message}</p>}
                {error && <p style={{ color: "red" }}>{error}</p>}

                {[
                    ["Full Name", "fullName", "text"],
                    ["Company Email", "companyEmail", "email"],
                    ["Password", "password", "password"],
                    ["Company Name", "companyName", "text"],
                    ["Company Website", "website", "text"],
                    ["Registration Number", "registrationNumber", "text"],
                ].map(([label, name, type]) => (
                    <div key={name}>
                        <label>{label}</label>
                        <input
                            name={name}
                            type={type}
                            value={form[name]}
                            onChange={handleChange}
                            required={name !== "website"}
                            minLength={name === "password" ? 8 : undefined}
                            style={inputStyle}
                            disabled={otpVerified}
                        />
                    </div>
                ))}

                {!otpVerified && (
                    <>
                        <button
                            type="button"
                            onClick={sendOtp}
                            disabled={loading || !form.companyEmail}
                            style={buttonStyle}
                        >
                            {loading ? "Please wait..." : "Send Email OTP"}
                        </button>

                        {otpSent && (
                            <div style={{ marginTop: "20px" }}>
                                <label>Enter Email OTP</label>
                                <input
                                    value={otp}
                                    onChange={(e) => setOtp(e.target.value)}
                                    style={inputStyle}
                                    required
                                />

                                <button
                                    type="button"
                                    onClick={verifyOtp}
                                    disabled={loading || !otp}
                                    style={buttonStyle}
                                >
                                    Verify OTP
                                </button>
                            </div>
                        )}
                    </>
                )}

                {otpVerified && (
                    <button
                        type="submit"
                        disabled={loading}
                        style={{ ...buttonStyle, width: "100%", marginTop: "15px" }}
                    >
                        {loading ? "Registering..." : "Register Company"}
                    </button>
                )}
            </form>
        </div>
    );
}