// Check if the user is logged in
async function updateNavigation() {

    const nav = document.querySelector(".site-nav");

    const loginLink = document.querySelector(
        '.site-nav a[href="/sam-login.html"]'
    );

    if (!nav || !loginLink) {
        return;
    }

    try {

        // Check the current login status
        const response = await fetch("/api/auth/status", {
            cache: "no-store"
        });

        if (!response.ok) {
            return;
        }

        const data = await response.json();

        if (data.authenticated) {

            // Show Staff Management to authorized users
            if (data.role === "SECURITY_STAFF" ||
                data.role === "CAMPUS_ADMINISTRATOR") {

                const staffLink = document.createElement("a");

                staffLink.href = "/sam-staff-review.html";
                staffLink.textContent = "Staff Management";

                // Place the staff link before Logout
                nav.insertBefore(staffLink, loginLink);
            }

            // Change Login to Logout
            loginLink.textContent = "Logout";

            loginLink.addEventListener("click", async function(event) {

                event.preventDefault();

                try {

                    // End the user's session
                    const result = await fetch("/api/auth/logout", {
                        method: "POST"
                    });

                    if (result.ok) {

                        window.location.href = "/sam-login.html";

                    } else {

                        alert("Logout failed.");
                    }

                } catch (error) {

                    alert("Unable to log out.");
                }
            });
        }

    } catch (error) {

        console.error("Unable to check login status:", error);
    }
}

// Update navigation when the page opens
updateNavigation();