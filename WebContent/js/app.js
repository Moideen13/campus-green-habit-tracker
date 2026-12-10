/**
 * Campus Green Habit Tracker - Client-Side Logic
 * Covers Phase 1 (Client-side validation, Dynamic inputs), Phase 2 (Data submission),
 * Phase 3 (Session state sync), and Phase 4 (Client-side filtering and calculation).
 */

// Category to Activities and Units mapping (Cascading Dropdown)
const HABIT_DEFINITIONS = {
    "Mobility": [
        { activity: "Bicycle to Campus", unit: "km", co2PerUnit: 0.21, pointsPerUnit: 10 },
        { activity: "Walking to Classes", unit: "km", co2PerUnit: 0.15, pointsPerUnit: 10 },
        { activity: "Carpool / Shared Ride", unit: "km", co2PerUnit: 0.12, pointsPerUnit: 8 }
    ],
    "Waste Reduction": [
        { activity: "Reusable Water Bottle", unit: "refills", co2PerUnit: 0.08, pointsPerUnit: 10 },
        { activity: "E-waste / Paper Recycling", unit: "kg", co2PerUnit: 0.40, pointsPerUnit: 25 },
        { activity: "Reusable Lunchbox / Cutlery", unit: "meals", co2PerUnit: 0.18, pointsPerUnit: 15 }
    ],
    "Energy Conservation": [
        { activity: "Stair Climbing", unit: "floors", co2PerUnit: 0.05, pointsPerUnit: 5 },
        { activity: "Lights & AC Turn-off", unit: "hours", co2PerUnit: 0.60, pointsPerUnit: 20 },
        { activity: "Laptop Eco-Mode", unit: "hours", co2PerUnit: 0.04, pointsPerUnit: 5 }
    ],
    "Water Conservation": [
        { activity: "Short Shower (< 5 mins)", unit: "showers", co2PerUnit: 0.35, pointsPerUnit: 15 },
        { activity: "Reported Leaking Tap", unit: "taps", co2PerUnit: 1.20, pointsPerUnit: 30 }
    ],
    "Green Diet": [
        { activity: "Plant-based Meal", unit: "meals", co2PerUnit: 0.90, pointsPerUnit: 25 },
        { activity: "Zero Food Waste", unit: "meals", co2PerUnit: 0.50, pointsPerUnit: 20 }
    ]
};

document.addEventListener("DOMContentLoaded", () => {
    initFormLogic();
    syncSessionProfile();
    initUrlAlerts();
});

/**
 * Phase 1: Client-side Validation and Dynamic Cascading Dropdowns
 */
function initFormLogic() {
    const habitForm = document.getElementById("habitForm");
    if (!habitForm) return;

    const categorySelect = document.getElementById("category");
    const activitySelect = document.getElementById("activity");
    const quantityInput = document.getElementById("quantity");
    const unitInput = document.getElementById("unit");
    const dateInput = document.getElementById("date");
    const studentNameInput = document.getElementById("studentName");
    const rollNumberInput = document.getElementById("rollNumber");

    // Set today's date as max date (prevents future habit logging)
    if (dateInput) {
        const today = new Date().toISOString().split("T")[0];
        dateInput.max = today;
        if (!dateInput.value) {
            dateInput.value = today;
        }
    }

    // Populate activities dynamically based on selected category
    if (categorySelect && activitySelect) {
        categorySelect.addEventListener("change", () => {
            const selectedCat = categorySelect.value;
            activitySelect.innerHTML = '<option value="">-- Select Specific Activity --</option>';

            if (HABIT_DEFINITIONS[selectedCat]) {
                HABIT_DEFINITIONS[selectedCat].forEach(item => {
                    const opt = document.createElement("option");
                    opt.value = item.activity;
                    opt.textContent = `${item.activity} (${item.unit})`;
                    activitySelect.appendChild(opt);
                });
                activitySelect.disabled = false;
            } else {
                activitySelect.disabled = true;
            }
            updateImpactPreview();
            validateField(categorySelect);
        });

        activitySelect.addEventListener("change", () => {
            const selectedCat = categorySelect.value;
            const selectedAct = activitySelect.value;
            if (HABIT_DEFINITIONS[selectedCat]) {
                const found = HABIT_DEFINITIONS[selectedCat].find(a => a.activity === selectedAct);
                if (found && unitInput) {
                    unitInput.value = found.unit;
                }
            }
            updateImpactPreview();
            validateField(activitySelect);
        });
    }

    if (quantityInput) {
        quantityInput.addEventListener("input", () => {
            updateImpactPreview();
            validateField(quantityInput);
        });
    }

    // Real-time validation listeners
    [studentNameInput, rollNumberInput, dateInput].forEach(field => {
        if (field) {
            field.addEventListener("blur", () => validateField(field));
            field.addEventListener("input", () => {
                if (field.classList.contains("input-error")) {
                    validateField(field);
                }
            });
        }
    });

    // Form Submission Handler with Client-Side Validation (CLO1)
    habitForm.addEventListener("submit", (e) => {
        const isValid = validateEntireForm();
        if (!isValid) {
            e.preventDefault();
            const firstErr = document.querySelector(".input-error");
            if (firstErr) firstErr.focus();
        }
    });
}

/**
 * Validates a single input field and shows/hides error message
 */
function validateField(field) {
    if (!field) return true;
    const errorEl = document.getElementById(field.id + "Error");
    let errorMsg = "";

    const val = field.value ? field.value.trim() : "";

    switch (field.id) {
        case "studentName":
            if (!val) {
                errorMsg = "Student name is required.";
            } else if (val.length < 2) {
                errorMsg = "Name must be at least 2 characters.";
            }
            break;

        case "rollNumber":
            if (!val) {
                errorMsg = "Student/Roll ID is required.";
            } else if (!/^[A-Za-z0-9_-]{3,15}$/.test(val)) {
                errorMsg = "Roll ID must be 3-15 alphanumeric characters (e.g., 22CS101).";
            }
            break;

        case "category":
            if (!val) {
                errorMsg = "Please choose a habit category.";
            }
            break;

        case "activity":
            if (!val) {
                errorMsg = "Please choose an activity.";
            }
            break;

        case "quantity":
            const num = parseFloat(val);
            if (!val || isNaN(num) || num <= 0) {
                errorMsg = "Enter a valid positive number greater than 0.";
            }
            break;

        case "date":
            if (!val) {
                errorMsg = "Date of habit is required.";
            } else {
                const selected = new Date(val);
                const today = new Date();
                today.setHours(23, 59, 59, 999);
                if (selected > today) {
                    errorMsg = "Date cannot be in the future.";
                }
            }
            break;
    }

    if (errorMsg) {
        field.classList.add("input-error");
        if (errorEl) errorEl.textContent = errorMsg;
        return false;
    } else {
        field.classList.remove("input-error");
        if (errorEl) errorEl.textContent = "";
        return true;
    }
}

/**
 * Validates all form fields before HTTP POST submission (CLO1 & CLO2)
 */
function validateEntireForm() {
    const fields = ["studentName", "rollNumber", "category", "activity", "quantity", "date"];
    let allValid = true;
    fields.forEach(id => {
        const field = document.getElementById(id);
        if (field && !validateField(field)) {
            allValid = false;
        }
    });
    return allValid;
}

/**
 * Live Impact Preview Calculator (calculates dynamic estimate before submission)
 */
function updateImpactPreview() {
    const catEl = document.getElementById("category");
    const actEl = document.getElementById("activity");
    const qtyEl = document.getElementById("quantity");

    const previewCo2 = document.getElementById("previewCo2");
    const previewPoints = document.getElementById("previewPoints");

    if (!catEl || !actEl || !qtyEl || !previewCo2 || !previewPoints) return;

    const cat = catEl.value;
    const act = actEl.value;
    const qty = parseFloat(qtyEl.value) || 0;

    let co2Rate = 0.2;
    let pointsRate = 10;

    if (HABIT_DEFINITIONS[cat]) {
        const found = HABIT_DEFINITIONS[cat].find(a => a.activity === act);
        if (found) {
            co2Rate = found.co2PerUnit;
            pointsRate = found.pointsPerUnit;
        }
    }

    const estCo2 = (qty * co2Rate).toFixed(2);
    const estPoints = Math.round(qty * pointsRate);

    previewCo2.textContent = `-${estCo2} kg`;
    previewPoints.textContent = `+${estPoints} pts`;
}

/**
 * Phase 3: Synchronize Session Profile and Enforce Authentication Gate
 * Requires users to log in first before accessing tracker features.
 */
async function syncSessionProfile() {
    const path = window.location.pathname;
    const page = path.substring(path.lastIndexOf('/') + 1) || 'index.html';

    try {
        const resp = await fetch("session");
        if (!resp.ok) return;
        const data = await resp.json();

        // Enforce login requirement for all pages except index.html (which handles the login gateway itself)
        if (page !== "index.html" && page !== "") {
            if (!data.loggedIn) {
                window.location.replace("index.html?error=" + encodeURIComponent("Authentication required. Please log in first to access the Campus Green Tracker."));
                return;
            }
            if (page === "admin.html" && data.role !== "ADMIN") {
                window.location.replace("index.html?tab=admin&error=" + encodeURIComponent("Elevated Administrator access required."));
                return;
            }
        }

        // If user is in session
        if (data.loggedIn) {
            updateNavbarSession(data);

            // Auto-lock and populate student identity ONLY on habit logging form (log-habit.html)
            const habitForm = document.getElementById("habitForm");
            if (habitForm && data.role === "USER" && data.studentName && data.rollNumber) {
                const studentNameInput = document.getElementById("studentName");
                const rollNumberInput = document.getElementById("rollNumber");
                if (studentNameInput) {
                    studentNameInput.value = data.studentName;
                    studentNameInput.readOnly = true;
                    studentNameInput.style.backgroundColor = "#f8fafc";
                    studentNameInput.style.borderColor = "#a7f3d0";
                    studentNameInput.style.cursor = "not-allowed";
                }
                if (rollNumberInput) {
                    rollNumberInput.value = data.rollNumber;
                    rollNumberInput.readOnly = true;
                    rollNumberInput.style.backgroundColor = "#f8fafc";
                    rollNumberInput.style.borderColor = "#a7f3d0";
                    rollNumberInput.style.cursor = "not-allowed";
                }
                const autofillNotice = document.getElementById("studentAutofillNotice");
                if (autofillNotice) {
                    autofillNotice.innerHTML = `🔒 Authenticated Student: <strong>${data.studentName}</strong> (${data.rollNumber}). <a href="index.html" style="color: #065f46; font-weight: 700; text-decoration: underline; margin-left: 6px;">Switch Student Account</a>`;
                    autofillNotice.style.display = "block";
                }
            }


            // Update top session indicator if exists
            const sessionBanner = document.getElementById("activeSessionNotice");
            if (sessionBanner) {
                if (data.role === "ADMIN") {
                    sessionBanner.className = "alert alert-error";
                    sessionBanner.style.background = "#fee2e2";
                    sessionBanner.style.color = "#991b1b";
                    sessionBanner.style.borderColor = "#fca5a5";
                    sessionBanner.innerHTML = `
                        <span>🛡️ Logged in as <strong>${data.studentName || 'Administrator'}</strong> (Role: ADMIN)</span>
                        <a href="admin.html" class="btn btn-secondary" style="background:#991b1b; border-color:#991b1b; padding:0.25rem 0.6rem; font-size:0.8rem;">Open Admin Monitoring Portal &rarr;</a>
                    `;
                } else {
                    sessionBanner.className = "alert alert-success";
                    sessionBanner.innerHTML = `
                        <span>Logged in as <strong>${data.studentName}</strong> (${data.rollNumber}) &bull; <span class="role-badge-user">User Role</span></span>
                        <span>Logged: <strong>${data.sessionCount}</strong> | Points: <strong>${data.sessionPoints} pts</strong> &bull; <a href="profile.html" style="color: inherit; text-decoration: underline;">View Rewards</a></span>
                    `;
                }
                sessionBanner.style.display = "flex";
            }


            // Update sessionCard if on view-habits (and not ADMIN)
            const sessionGreeting = document.getElementById("sessionGreeting");
            const sessionSubtitle = document.getElementById("sessionSubtitle");
            if (sessionGreeting && data.role !== "ADMIN") {
                sessionGreeting.textContent = `Student Session: ${data.studentName} (${data.rollNumber})`;
            }
            if (sessionSubtitle && data.role !== "ADMIN") {
                sessionSubtitle.textContent = `Logged this session: ${data.sessionCount} habit(s) | Score: ${data.sessionPoints} pts`;
            }
        } else {
            const sessionGreeting = document.getElementById("sessionGreeting");
            const sessionSubtitle = document.getElementById("sessionSubtitle");
            if (sessionGreeting) {
                sessionGreeting.textContent = "Student Session: Ready";
            }
            if (sessionSubtitle) {
                sessionSubtitle.textContent = "Log habits in Phase 1 to track your personal session score.";
            }
        }
    } catch (e) {
        console.log("Session sync error:", e);
    }
}

function updateNavbarSession(data) {
    const navs = document.querySelectorAll(".nav-links");
    navs.forEach(nav => {
        if (window.location.pathname.endsWith("login.html")) return;
        
        // Remove old switch / login buttons
        const oldBtns = nav.querySelectorAll(".nav-login-btn, a[href='login.html'], a[href='login.html?tab=admin']");
        oldBtns.forEach(b => b.remove());

        if (!nav.querySelector(".session-nav-badge")) {
            const wrap = document.createElement("div");
            wrap.className = "session-nav-badge";
            wrap.style.display = "inline-flex";
            wrap.style.alignItems = "center";
            wrap.style.gap = "0.5rem";
            wrap.style.marginLeft = "0.5rem";

            wrap.innerHTML = `
                <span style="font-size: 0.8rem; font-weight: 700; color: #1e293b; background: #ecfdf5; border: 1px solid #a7f3d0; padding: 3px 8px; border-radius: 9999px;">
                    ${data.role === 'ADMIN' ? '🛡️ Admin' : '🎓 ' + escapeNavHtml(data.studentName)}
                </span>
                <form method="POST" action="session" style="display: inline; margin: 0;">
                    <input type="hidden" name="action" value="logout">
                    <button type="submit" class="btn btn-outline" style="padding: 0.25rem 0.6rem; font-size: 0.78rem; border-color: #fca5a5; color: #991b1b; background: white;">
                        Sign Out
                    </button>
                </form>
            `;
            nav.appendChild(wrap);
        }
    });
}

function escapeNavHtml(str) {
    if (!str) return "";
    return String(str).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
}

/**
 * Displays alerts from URL parameters (e.g. ?success=true or ?error=...)
 */
function initUrlAlerts() {
    const params = new URLSearchParams(window.location.search);
    const alertBox = document.getElementById("statusAlert");
    if (!alertBox) return;

    if (params.has("success")) {
        alertBox.className = "alert alert-success";
        alertBox.innerHTML = "<strong>Success!</strong> Your green habit was processed and recorded in the ledger.";
        alertBox.style.display = "flex";
    } else if (params.has("deleted")) {
        alertBox.className = "alert alert-success";
        alertBox.innerHTML = `<strong>Success!</strong> Habit record #${params.get("deleted")} was permanently deleted by Administrator.`;
        alertBox.style.display = "flex";
    } else if (params.has("error")) {
        alertBox.className = "alert alert-error";
        alertBox.innerHTML = `<strong>Error:</strong> ${decodeURIComponent(params.get("error"))}`;
        alertBox.style.display = "flex";
    }
}
