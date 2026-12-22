document.addEventListener("DOMContentLoaded", function () {

    // =========================
    // REGISTRATION
    // =========================
    const registerForm = document.getElementById("registerForm");

    if (registerForm) {
        registerForm.addEventListener("submit", async function (event) {
            event.preventDefault();

            const message = document.getElementById("message");
            const formData = new FormData(registerForm);

            message.textContent = "Registering...";

            try {
                const response = await fetch("register", {
                    method: "POST",
                    body: new URLSearchParams(formData)
                });

                const result = await response.text();
                message.textContent = result;

                if (response.ok) {
                    registerForm.reset();
                }
            } catch (error) {
                message.textContent =
                    "Unable to connect to the server. Please try again.";
            }
        });
    }

    // =========================
    // LOGIN
    // =========================
    const loginForm = document.getElementById("loginForm");

    if (loginForm) {
        loginForm.addEventListener("submit", async function (event) {
            event.preventDefault();

            const message = document.getElementById("message");
            const email = document.getElementById("email").value.trim();
            const password = document.getElementById("password").value;

            message.textContent = "Checking login...";

            try {
                const response = await fetch("login", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    },
                    body: new URLSearchParams({
                        email: email,
                        password: password
                    })
                });

                const result = await response.text();

                if (response.ok) {
                    message.textContent = "Login successful! Opening dashboard...";

                    window.location.href = "dashboard.html";
                } else {
                    message.textContent = result || "Invalid email or password.";
                }
            } catch (error) {
                message.textContent =
                    "Unable to connect to the server. Please try again.";
            }
        });
    }

});
