(function () {
    // Shared browser-side session helper for the SSO demo pages.
    const TOKEN_KEY = "token";
    const LOGIN_TIME_KEY = "loginTime";
    const PAGES_KEY = "pagesVisited";

    function base64UrlDecode(value) {
        const normalized = value.replace(/-/g, "+").replace(/_/g, "/");
        const padding = normalized.length % 4;
        const padded = padding ? normalized + "=".repeat(4 - padding) : normalized;
        return atob(padded);
    }

    function decodeJwt(token) {
        if (!token) {
            return null;
        }

        const parts = token.split(".");
        if (parts.length !== 3) {
            return null;
        }

        try {
            return JSON.parse(base64UrlDecode(parts[1]));
        } catch (error) {
            console.error("[Enterprise SSO Gateway] Failed to decode token", error);
            return null;
        }
    }

    function isExpired(payload) {
        if (!payload || !payload.exp) {
            return false;
        }

        return Math.floor(Date.now() / 1000) >= payload.exp;
    }

    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(LOGIN_TIME_KEY);
        localStorage.removeItem(PAGES_KEY);
    }

    // Users can arrive with a token in the URL before it is persisted locally.
    function readToken() {
        const params = new URLSearchParams(window.location.search);
        const tokenFromUrl = params.get("token");

        if (tokenFromUrl) {
            localStorage.setItem(TOKEN_KEY, tokenFromUrl);
            return tokenFromUrl;
        }

        return localStorage.getItem(TOKEN_KEY);
    }

    function ensureLoginTime() {
        const stored = localStorage.getItem(LOGIN_TIME_KEY);
        if (stored) {
            return stored;
        }

        const now = new Date().toISOString();
        localStorage.setItem(LOGIN_TIME_KEY, now);
        return now;
    }

    // Fail closed in the browser if the token cannot be decoded or has already expired.
    function getSession() {
        const token = readToken();
        if (!token) {
            return null;
        }

        const payload = decodeJwt(token);
        if (!payload || !payload.sub || isExpired(payload)) {
            clearSession();
            return null;
        }

        return {
            token,
            payload,
            username: payload.sub,
            role: payload.role || "USER",
            loginTime: ensureLoginTime()
        };
    }

    function startSession(token) {
        localStorage.setItem(TOKEN_KEY, token);
        localStorage.setItem(LOGIN_TIME_KEY, new Date().toISOString());
        localStorage.setItem(PAGES_KEY, JSON.stringify([]));
        return getSession();
    }

    function readPagesVisited() {
        const raw = localStorage.getItem(PAGES_KEY);
        if (!raw) {
            return [];
        }

        try {
            const pages = JSON.parse(raw);
            return Array.isArray(pages) ? pages : [];
        } catch (error) {
            console.error("[Enterprise SSO Gateway] Failed to parse pagesVisited", error);
            return [];
        }
    }

    // Record each module once so the logout email stays compact and readable.
    function trackPage(pageName) {
        const pages = readPagesVisited();
        if (!pages.includes(pageName)) {
            pages.push(pageName);
            localStorage.setItem(PAGES_KEY, JSON.stringify(pages));
        }
        return pages;
    }

    function formatDateTime(value) {
        if (!value) {
            return "Not recorded";
        }

        return new Date(value).toLocaleString();
    }

    function formatDuration(milliseconds) {
        const totalSeconds = Math.max(0, Math.floor(milliseconds / 1000));
        const hours = Math.floor(totalSeconds / 3600);
        const minutes = Math.floor((totalSeconds % 3600) / 60);
        const seconds = totalSeconds % 60;

        const parts = [];
        if (hours > 0) {
            parts.push(`${hours}h`);
        }
        if (minutes > 0 || hours > 0) {
            parts.push(`${minutes}m`);
        }
        parts.push(`${seconds}s`);

        return parts.join(" ");
    }

    // keepalive helps the browser finish the report even when logout immediately navigates away.
    async function postSessionLog() {
        const session = getSession();
        if (!session) {
            return false;
        }

        const loginTime = localStorage.getItem(LOGIN_TIME_KEY) || new Date().toISOString();
        const logoutTime = new Date().toISOString();
        const duration = formatDuration(Date.parse(logoutTime) - Date.parse(loginTime));
        const pagesVisited = readPagesVisited();

        const response = await fetch("/session/log", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                username: session.username,
                loginTime,
                logoutTime,
                duration,
                pagesVisited
            }),
            keepalive: true
        });

        if (!response.ok) {
            throw new Error("Failed to record session activity");
        }

        return true;
    }

    async function logoutAndReport(redirectUrl) {
        try {
            await postSessionLog();
        } catch (error) {
            console.error("[Enterprise SSO Gateway] Logout reporting failed", error);
        } finally {
            clearSession();
            window.location.href = redirectUrl || "/index.html";
        }
    }

    function buildSecuredUrl(path) {
        const session = getSession();
        if (!session) {
            return path;
        }

        return `${path}?token=${encodeURIComponent(session.token)}`;
    }

    function renderLoggedInAs(selector) {
        const target = document.querySelector(selector);
        const session = getSession();
        if (!target || !session) {
            return;
        }

        target.textContent = `Logged in as: ${session.username}`;
    }

    function renderText(selector, value) {
        const target = document.querySelector(selector);
        if (target) {
            target.textContent = value;
        }
    }

    // Keep the public API tiny so individual pages can focus on layout and navigation.
    window.BhelSso = {
        TOKEN_KEY,
        LOGIN_TIME_KEY,
        decodeJwt,
        getSession,
        startSession,
        clearSession,
        trackPage,
        readPagesVisited,
        formatDateTime,
        formatDuration,
        logoutAndReport,
        buildSecuredUrl,
        renderLoggedInAs,
        renderText
    };
})();
