
document.addEventListener("DOMContentLoaded", async () => {

    const form = document.getElementById("login");
    const message = document.getElementById("message");
    const password = document.getElementById("password");
    const showPassword = document.getElementById("show");
    const submit = document.getElementById("submit");

    console.log("SmartTrip login.js loaded");

    // ============================================
    // 1. הצגת הודעות התחברות
    // ============================================

    const params = new URLSearchParams(
        window.location.search
    );

    if (params.has("error")) {
        message.textContent =
            "שם משתמש או סיסמה אינם תקינים";
    }

    if (params.has("logout")) {
        message.textContent =
            "התנתקת בהצלחה";
    }

    // ============================================
    // 2. הצגת והסתרת סיסמה
    // ============================================

    showPassword.addEventListener("change", () => {

        password.type = showPassword.checked
            ? "text"
            : "password";
    });

    // ============================================
    // 3. קבלת אסימון אבטחה CSRF
    // ============================================

    submit.disabled = true;

    try {

        const response = await fetch("/api/csrf", {
            method: "GET",
            credentials: "same-origin",
            cache: "no-store",
            headers: {
                "Accept": "application/json"
            }
        });

        console.log("CSRF status:", response.status);

        if (!response.ok) {
            throw new Error(
                "HTTP " + response.status
            );
        }

        const csrf = await response.json();

        if (!csrf.token || !csrf.parameterName) {
            throw new Error("Invalid CSRF response");
        }

        const hiddenInput =
            document.createElement("input");

        hiddenInput.type = "hidden";
        hiddenInput.name = csrf.parameterName;
        hiddenInput.value = csrf.token;

        form.appendChild(hiddenInput);

        // הפעלת כפתור ההתחברות
        submit.disabled = false;

        console.log("Login button enabled");

    } catch (error) {

        console.error("Login initialization failed:", error);

        message.textContent =
            "שגיאה בהתחברות לשרת: " + error.message;

        submit.disabled = true;
    }
});
