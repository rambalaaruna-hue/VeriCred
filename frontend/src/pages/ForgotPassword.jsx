import { useState } from "react";
import { Link } from "react-router-dom";
import {
    ShieldCheck,
    Mail,
    Lock,
    KeyRound,
    ArrowRight,
} from "lucide-react";
import api from "../services/api";

export default function ForgotPassword() {
    const [email, setEmail] = useState("");
    const [otp, setOtp] = useState("");
    const [newPassword, setNewPassword] = useState("");
    const [otpSent, setOtpSent] = useState(false);
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const sendOtp = async (e) => {
        e.preventDefault();
        setError("");
        setMessage("");
        setLoading(true);

        try {
            const response = await api.post("/auth/forgot-password", {
                email: email.trim(),
            });

            setMessage(response.data.message);
            setOtpSent(true);
        } catch (err) {
            setError(
                err.response?.data?.message || "Unable to send OTP."
            );
        } finally {
            setLoading(false);
        }
    };

    const resetPassword = async (e) => {
        e.preventDefault();
        setError("");
        setMessage("");
        setLoading(true);

        try {
            const response = await api.post("/auth/reset-password", {
                email: email.trim(),
                otp,
                newPassword,
            });

            setMessage(response.data.message);
            setOtpSent(false);
            setOtp("");
            setNewPassword("");
        } catch (err) {
            setError(
                err.response?.data?.message || "Password reset failed."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-page">
            <div className="login-brand-panel">
                <div className="brand-logo">
                    <ShieldCheck size={30} />
                    <span>VeriCred</span>
                </div>

                <div className="brand-content">
                    <span className="eyebrow">ACCOUNT SECURITY</span>
                    <h1>Secure access.<br />Complete control.</h1>
                    <p>
                        Recover your VeriCred account securely and regain
                        access to your academic credentials.
                    </p>

                    <div className="brand-feature">
                        <ShieldCheck size={19} />
                        <span>Secure OTP verification</span>
                    </div>

                    <div className="brand-feature">
                        <Lock size={19} />
                        <span>Protected password recovery</span>
                    </div>
                </div>

                <div className="brand-footer">
                    © 2026 VeriCred. All rights reserved.
                </div>
            </div>

            <div className="login-form-panel">
                <div className="login-form-container">
                    <div className="mobile-brand">
                        <ShieldCheck size={28} />
                        <span>VeriCred</span>
                    </div>

                    <span className="form-eyebrow">
                        ACCOUNT RECOVERY
                    </span>

                    <h2>
                        {otpSent ? "Reset your password" : "Forgot password?"}
                    </h2>

                    <p className="form-description">
                        {otpSent
                            ? "Enter the OTP sent to your registered email and create a new password."
                            : "Enter your registered email address to receive a password reset OTP."}
                    </p>

                    <form onSubmit={otpSent ? resetPassword : sendOtp}>
                        <label htmlFor="email">Email address</label>

                        <div className="input-wrapper">
                            <Mail size={19} />
                            <input
                                id="email"
                                type="email"
                                placeholder="name@company.com"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                autoComplete="email"
                                required
                                disabled={otpSent}
                            />
                        </div>

                        {otpSent && (
                            <>
                                <label htmlFor="otp">Email OTP</label>

                                <div className="input-wrapper">
                                    <KeyRound size={19} />
                                    <input
                                        id="otp"
                                        type="text"
                                        placeholder="Enter your OTP"
                                        value={otp}
                                        onChange={(e) => setOtp(e.target.value)}
                                        required
                                    />
                                </div>

                                <label htmlFor="newPassword">
                                    New password
                                </label>

                                <div className="input-wrapper">
                                    <Lock size={19} />
                                    <input
                                        id="newPassword"
                                        type="password"
                                        placeholder="Minimum 8 characters"
                                        value={newPassword}
                                        onChange={(e) =>
                                            setNewPassword(e.target.value)
                                        }
                                        minLength={8}
                                        autoComplete="new-password"
                                        required
                                    />
                                </div>
                            </>
                        )}

                        {error && (
                            <div className="login-error">{error}</div>
                        )}

                        {message && (
                            <div style={{
                                color: "#15803d",
                                background: "#f0fdf4",
                                padding: "12px",
                                borderRadius: "8px",
                                fontSize: "14px",
                                marginTop: "15px",
                            }}>
                                {message}
                            </div>
                        )}

                        <button
                            className="login-button"
                            type="submit"
                            disabled={loading}
                        >
                            {loading
                                ? otpSent ? "Resetting..." : "Sending OTP..."
                                : otpSent ? "Reset Password" : "Send OTP"}

                            {!loading && <ArrowRight size={19} />}
                        </button>
                    </form>

                    <div style={{
                        textAlign: "right",
                        marginTop: "18px",
                    }}>
                        <Link
                            to="/login"
                            style={{
                                color: "#2563eb",
                                textDecoration: "none",
                                fontSize: "14px",
                            }}
                        >
                            Back to Login
                        </Link>
                    </div>

                    <div className="login-security">
                        <ShieldCheck size={17} />
                        <span>
                            Your account recovery is protected with secure verification.
                        </span>
                    </div>git add frontend/src/pages/ForgotPassword.jsx

                </div>
            </div>
        </div>
    );
}