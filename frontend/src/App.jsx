import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Login from "./pages/Login";
import ForgotPassword from "./pages/ForgotPassword";
import CollegeAdminDashboard from "./pages/CollegeAdminDashboard";
import StudentDashboard from "./pages/StudentDashboard";
import HRRegistration from "./pages/HRRegistration";
import SuperAdminDashboard from "./pages/SuperAdminDashboard";
import HRDashboard from "./pages/HRDashboard";

function ProtectedRoute({ children, allowedRoles }) {
    const token = localStorage.getItem("vericred_token");
    const storedUser = localStorage.getItem("vericred_user");

    if (!token || !storedUser) {
        return <Navigate to="/login" replace />;
    }

    try {
        const user = JSON.parse(storedUser);

        if (allowedRoles && !allowedRoles.includes(user.role)) {
            return <Navigate to="/unauthorized" replace />;
        }

        return children;
    } catch {
        localStorage.removeItem("vericred_token");
        localStorage.removeItem("vericred_user");
        return <Navigate to="/login" replace />;
    }
}

function Dashboard({ title }) {
    const user = JSON.parse(localStorage.getItem("vericred_user") || "{}");

    const logout = () => {
        localStorage.removeItem("vericred_token");
        localStorage.removeItem("vericred_user");
        window.location.href = "/login";
    };

    return (
        <div style={{ padding: "40px", fontFamily: "DM Sans, sans-serif" }}>
            <h1>{title}</h1>
            <p>Welcome, {user.fullName || user.email}</p>
            <p>Your VeriCred account is successfully authenticated.</p>
            <button onClick={logout}>Sign out</button>
        </div>
    );
}

function Unauthorized() {
    return (
        <div style={{ padding: "50px", textAlign: "center" }}>
            <h1>Access Denied</h1>
            <p>You don't have permission to access this page.</p>
            <a href="/login">Return to login</a>
        </div>
    );
}

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Navigate to="/login" replace />} />
                <Route path="/login" element={<Login />} />
                <Route path="/forgot-password" element={<ForgotPassword />} />

                <Route path="/hr-register" element={<HRRegistration />} />

                <Route
                    path="/super-admin"
                    element={
                        <ProtectedRoute>
                            <SuperAdminDashboard />
                        </ProtectedRoute>
                    }
                />

                <Route
                    path="/college-admin"
                    element={
                        <ProtectedRoute allowedRoles={["COLLEGE_ADMIN"]}>
                            <CollegeAdminDashboard />
                        </ProtectedRoute>
                    }
                />

                <Route
                    path="/student"
                    element={
                        <ProtectedRoute allowedRoles={["STUDENT"]}>
                            <StudentDashboard />
                        </ProtectedRoute>
                    }
                />

                <Route
                    path="/hr"
                    element={
                        <ProtectedRoute>
                            <HRDashboard />
                        </ProtectedRoute>
                    }
                />

                <Route path="/unauthorized" element={<Unauthorized />} />
                <Route path="*" element={<Navigate to="/login" replace />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;