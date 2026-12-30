import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { ShieldCheck, Mail, Lock, Eye, EyeOff, ArrowRight } from "lucide-react";
import { loginUser } from "../services/api";
import { Link } from "react-router-dom";

export default function Login() {
    const navigate = useNavigate();

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [showPassword, setShowPassword] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");

        if (!email.trim() || !password) {
            setError("Please enter your email and password.");
            return;
        }

        try {
            setLoading(true);

            const user = await loginUser(email.trim(), password);

            const routes = {
                SUPER_ADMIN: "/super-admin",
                COLLEGE_ADMIN: "/college-admin",
                STUDENT: "/student",
                HR_RECRUITER: "/hr",
            };

            navigate(routes[user.role] || "/");
        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                "Login failed. Please check your credentials."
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
                    <span className="eyebrow">TRUSTED DIGITAL CREDENTIALS</span>
                    <h1>Verify credentials.<br />Build trust.</h1>
                    <p>
                        A secure platform for managing, sharing and verifying
                        academic certificates with complete control and transparency.
                    </p>

                    <div className="brand-feature">
                        <ShieldCheck size={19} />
                        <span>Secure document verification</span>
                    </div>
                    <div className="brand-feature">
                        <Lock size={19} />
                        <span>Consent-driven document access</span>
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

                    <span className="form-eyebrow">WELCOME BACK</span>
                    <h2>Sign in to your account</h2>
                    <p className="form-description">
                        Enter your registered credentials to continue.
                    </p>

                    <form onSubmit={handleSubmit}>
                        <label htmlFor="email">Email address</label>
                        <div className="input-wrapper">
                            <Mail size={19} />
                            <input
                                id="email"
                                type="email"
                                placeholder="name@company.com"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                autoComplete="username"
                                required
                            />
                        </div>

                        <label htmlFor="password">Password</label>
                        <div className="input-wrapper">
                            <Lock size={19} />
                            <input
                                id="password"
                                type={showPassword ? "text" : "password"}
                                placeholder="Enter your password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                autoComplete="current-password"
                                required
                            />
                            <button
                                type="button"
                                className="password-toggle"
                                onClick={() => setShowPassword(!showPassword)}
                                aria-label={showPassword ? "Hide password" : "Show password"}
                            >
                                {showPassword ? <EyeOff size={19} /> : <Eye size={19} />}
                            </button>
                        </div>

                        {error && <div className="login-error">{error}</div>}

                        <button className="login-button" type="submit" disabled={loading}>
                            {loading ? "Signing in..." : "Sign in"}
                            {!loading && <ArrowRight size={19} />}
                        </button>
                    </form>
                    <div style={{ textAlign: "right", marginTop: "14px" }}>
                        <Link to="/forgot-password" style={{ color: "#2563eb", textDecoration: "none", fontSize: "14px" }}>
                            Forgot Password?
                        </Link>
                    </div>

                    <div className="login-security">
                        <ShieldCheck size={17} />
                        <span>Your credentials are protected with secure authentication.</span>
                    </div>
                </div>
            </div>
        </div>
    );
}