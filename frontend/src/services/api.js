import axios from "axios";

const api = axios.create({
    baseURL: "https://vericred-c8g9.onrender.com/api",
    headers: {
        "Content-Type": "application/json",
    },
});

api.interceptors.request.use((config) => {
    const token = localStorage.getItem("vericred_token");

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401) {
            localStorage.removeItem("vericred_token");
            localStorage.removeItem("vericred_user");
        }

        return Promise.reject(error);
    }
);

export const loginUser = async (email, password) => {
    const response = await api.post("/auth/login", {
        email,
        password,
    });

    const user = response.data;

    localStorage.setItem("vericred_token", user.token);
    localStorage.setItem("vericred_user", JSON.stringify(user));

    return user;
};

export default api;
