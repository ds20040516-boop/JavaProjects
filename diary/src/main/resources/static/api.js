function getCookie(name) {
    const prefix = name + "=";
    for (const part of document.cookie.split(";")) {
        const trimmed = part.trim();
        if (trimmed.startsWith(prefix)) {
            return decodeURIComponent(trimmed.slice(prefix.length));
        }
    }
    return "";
}

async function apiRequest(url, options = {}) {
    const method = (options.method || "GET").toUpperCase();
    const headers = new Headers(options.headers || {});

    if (method !== "GET" && method !== "HEAD") {
        const csrfToken = getCookie("XSRF-TOKEN");
        if (csrfToken) {
            headers.set("X-XSRF-TOKEN", csrfToken);
        }
    }

    const res = await fetch(url, {
        ...options,
        method,
        headers,
        credentials: "same-origin"
    });

    if (res.status === 401) {
        window.location.href = "/login";
        return null;
    }

    if (res.status === 204) {
        return null;
    }

    const isJson = (res.headers.get("content-type") || "").includes("application/json");
    const payload = isJson ? await res.json() : await res.text();

    if (!res.ok) {
        const detail = payload && payload.validationErrors
            ? Object.entries(payload.validationErrors).map(([k, v]) => `${k}: ${v}`).join(", ")
            : (payload && payload.message) || `Request failed (${res.status})`;
        throw new Error(detail);
    }

    return payload;
}

function formatDate(iso) {
    if (!iso) return "Not fixed";
    const parts = iso.split("-");
    return parts.length === 3 ? `${parts[2]}-${parts[1]}-${parts[0]}` : iso;
}
