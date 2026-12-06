const API = (() => {
    const BASE_URL = "";

    async function request(path, options = {}) {
        const headers = {
            "Content-Type": "application/json",
            ...(options.headers || {})
        };

        const token = sessionStorage.getItem("jwt");

        if (token) {
            headers.Authorization = `Bearer ${token}`;
        }

        const response = await fetch(
            `${BASE_URL}${path}`,
            {
                ...options,
                headers
            }
        );

        let body = null;
        const contentType =
            response.headers.get("content-type") || "";

        if (contentType.includes("application/json")) {
            body = await response.json();
        }

        if (!response.ok) {
            const error = new Error(
                body?.message
                || `Erreur HTTP ${response.status}`
            );

            error.status = response.status;
            error.body = body;
            throw error;
        }

        return body;
    }

    function register(username, motDePasse) {
        return request("/api/comptes", {
            method: "POST",
            body: JSON.stringify({
                username,
                motDePasse
            })
        });
    }

    function login(username, motDePasse) {
        return request("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({
                username,
                motDePasse
            })
        });
    }

    function getUsers() {
        return request("/api/utilisateurs");
    }

    function getConversation(interlocuteurId) {
        return request(
            `/api/messages/${interlocuteurId}`
        );
    }

    return {
        register,
        login,
        getUsers,
        getConversation
    };
})();