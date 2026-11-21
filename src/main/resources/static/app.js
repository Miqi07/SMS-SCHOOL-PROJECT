
/*
 * GREEN LIGHT ISLAMIC SECONDARY SCHOOL
 * STUDENT ADMISSION SYSTEM
 */

const API_BASE_URL = "/api/students";


const form = document.getElementById("admissionForm");
const admissionPage = document.getElementById("admissionPage");
const studentsPage = document.getElementById("studentsPage");

const formMessage = document.getElementById("formMessage");
const registerMessage = document.getElementById("registerMessage");

const params = new URLSearchParams(window.location.search);
const isSchoolView = params.get("view") === "school";

// ==================================================
// MESSAGE HANDLING
// ==================================================

function showMessage(element, message, type = "info") {
    if (!element) return;

    element.textContent = message;
    element.className = `message ${type}`;
}

function clearMessage(element) {
    if (!element) return;

    element.textContent = "";
    element.className = "message hidden";
}

// ==================================================
// INTERFACE NAVIGATION
// ==================================================

function setupInterface() {

    const nav = document.querySelector("nav");

    if (!isSchoolView) {

        if (nav) nav.classList.add("hidden");

        studentsPage?.classList.add("hidden");
        admissionPage?.classList.remove("hidden");

        document.title = "Student Admission";
        return;
    }

    nav?.classList.remove("hidden");

    document.title = "Green Light Student Register";

    document.querySelectorAll(".navbtn").forEach(button => {

        button.addEventListener("click", () => {

            const page = button.dataset.page;

            document.querySelectorAll(".navbtn").forEach(item => {
                item.classList.toggle("active", item === button);
            });

            admissionPage.classList.toggle(
                "hidden",
                page !== "admission"
            );

            studentsPage.classList.toggle(
                "hidden",
                page !== "students"
            );

            if (page === "students") {
                loadStudents();
            }

        });

    });

}

// ==================================================
// STUDENT PHOTO PREVIEW
// ==================================================

const photoInput = document.getElementById("photo");
const photoPreview = document.getElementById("photoPreview");

if (photoInput) {

    photoInput.addEventListener("change", event => {

        const file = event.target.files[0];

        if (!file) return;

        const allowedTypes = ["image/jpeg", "image/png"];

        if (!allowedTypes.includes(file.type)) {

            showMessage(
                formMessage,
                "Please select a JPG or PNG photograph.",
                "error"
            );

            photoInput.value = "";
            return;
        }

        if (file.size > 2 * 1024 * 1024) {

            showMessage(
                formMessage,
                "The photograph must be smaller than 2 MB.",
                "error"
            );

            photoInput.value = "";
            return;
        }

        const reader = new FileReader();

        reader.onload = () => {

            photoPreview.src = reader.result;

        };

        reader.readAsDataURL(file);

        clearMessage(formMessage);

    });

}

// ==================================================
// ADMISSION DOCUMENT VALIDATION
// ==================================================

function validateDocument(inputId, label) {

    const input = document.getElementById(inputId);

    if (!input || !input.files.length) {
        return true;
    }

    const file = input.files[0];

    const allowedTypes = [
        "application/pdf",
        "image/jpeg",
        "image/png"
    ];

    if (!allowedTypes.includes(file.type)) {

        showMessage(
            formMessage,
            `${label} must be a PDF, JPG or PNG file.`,
            "error"
        );

        return false;
    }

    // Maximum document size: 5 MB
    if (file.size > 5 * 1024 * 1024) {

        showMessage(
            formMessage,
            `${label} must be smaller than 5 MB.`,
            "error"
        );

        return false;
    }

    return true;
}

// ==================================================
// READ BACKEND ERROR RESPONSES
// ==================================================

function getErrorMessage(responseText) {

    if (!responseText) {
        return "Something went wrong. Please try again.";
    }

    try {

        const errorData = JSON.parse(responseText);

        if (errorData.errors) {

            return Object.values(errorData.errors).join(". ");

        }

        if (errorData.message) {
            return errorData.message;
        }

        return "The server rejected the admission information.";

    } catch {

        return responseText;

    }

}

// ==================================================
// REGISTER STUDENT
// ==================================================

let isSubmitting = false;

if (form) {
    form.addEventListener("submit", async event => {
        event.preventDefault();

        if (isSubmitting) return;

        clearMessage(formMessage);

        // 1. Run all validations BEFORE locking the form
        if (!form.reportValidity()) return;

        if (!validateDocument("recommendation", "Recommendation letter")) {
            return;
        }

        if (!validateDocument("birthCert", "Birth certificate")) {
            return;
        }

        // 2. Lock the form and update UI now that data is valid
        isSubmitting = true;
        const submitButton = form.querySelector('button[type="submit"]');

        if (submitButton) {
            submitButton.disabled = true;
            submitButton.textContent = "Saving admission...";
        }

        const formData = new FormData(form);

        const student = {
            fullName: String(formData.get("fullName") || "").trim(),
            dateOfBirth: formData.get("dob"),
            gender: formData.get("gender"),
            className: formData.get("className"),
            studyArrangement: formData.get("studyArrangement"),
            address: String(formData.get("address") || "").trim(),
            guardianName: String(formData.get("guardian") || "").trim(),
            guardianPhone: String(formData.get("phone") || "").trim(),
            guardianEmail: String(formData.get("email") || "").trim(),
            emergencyContact: String(formData.get("emergency") || "").trim()
        };

        try {
            const response = await fetch(API_BASE_URL, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "text/plain, application/json"
                },
                body: JSON.stringify(student)
            });

            const responseText = await response.text();

            if (!response.ok) {
                throw new Error(getErrorMessage(responseText));
            }

            form.reset();

            if (photoPreview) {
                photoPreview.removeAttribute("src");
            }

            showMessage(
                formMessage,
                responseText || "Student admission saved successfully.",
                "success"
            );

            if (isSchoolView && !studentsPage.classList.contains("hidden")) {
                await loadStudents();
            }
        } catch (error) {
            console.error("Admission error:", error);
            showMessage(
                formMessage,
                `Admission failed: ${error.message}`,
                "error"
            );
        } finally {
            isSubmitting = false;

            if (submitButton) {
                submitButton.disabled = false;
                submitButton.textContent = "Save admission";
            }
        }
    });

    form.addEventListener("reset", () => {
        if (photoPreview) {
            photoPreview.removeAttribute("src");
        }
        clearMessage(formMessage);
    });
}


// ==================================================
// STUDENT REGISTER HELPERS
// ==================================================

function valueFrom(student, ...keys) {

    for (const key of keys) {

        if (
            student &&
            student[key] !== undefined &&
            student[key] !== null
        ) {

            return student[key];

        }

    }

    return "—";

}

function addCell(row, value) {

    const cell = document.createElement("td");

    cell.textContent =
        value === undefined ||
        value === null ||
        value === ""
            ? "—"
            : String(value);

    row.appendChild(cell);

}

// ==================================================
// DISPLAY STUDENTS
// ==================================================

let cachedStudents = [];

// ==================================================
// UPDATE STUDENT SUMMARY CARDS
// ==================================================

function updateStudentStats(students) {

    const total = students.length;

    const pending = students.filter(student =>
        String(student.status || "PENDING").toUpperCase() === "PENDING"
    ).length;

    const accepted = students.filter(student =>
        String(student.status || "PENDING").toUpperCase() === "ACCEPTED"
    ).length;

    const rejected = students.filter(student =>
        String(student.status || "PENDING").toUpperCase() === "REJECTED"
    ).length;

    document.getElementById("totalStudents").textContent = total;
    document.getElementById("pendingStudents").textContent = pending;
    document.getElementById("acceptedStudents").textContent = accepted;
    document.getElementById("rejectedStudents").textContent = rejected;
}

function renderStudents(students) {


    const body = document.getElementById("studentRows");
    const emptyState = document.getElementById("emptyState");

    if (!body || !emptyState) return;

   const query = (
       document.getElementById("search")?.value || ""
   ).toLowerCase().trim();

   const selectedClass =
       document.getElementById("classFilter")?.value || "";

   const selectedStatus =
       document.getElementById("statusFilter")?.value || "";

   const filtered = students.filter(student => {

       const name = String(
           valueFrom(student, "fullName")
       ).toLowerCase();

       const admissionNumber = String(
           valueFrom(student, "admissionNumber")
       ).toLowerCase();

       const matchesSearch =
           name.includes(query) ||
           admissionNumber.includes(query);

       const matchesClass =
           !selectedClass ||
           student.className === selectedClass;

       const studentStatus = String(
           student.status || "PENDING"
       ).toUpperCase();

       const matchesStatus =
           !selectedStatus ||
           studentStatus === selectedStatus;

       return (
           matchesSearch &&
           matchesClass &&
           matchesStatus
       );

   });

    body.replaceChildren();

    emptyState.classList.toggle(
        "hidden",
        filtered.length > 0
    );

    if (filtered.length === 0 && query !== "") {
        emptyState.textContent = "No matching students found.";
    } else {
        emptyState.textContent =
            "No students registered yet. Add a student using New admission.";
    }

    filtered.forEach(student => {

        const row = document.createElement("tr");

        addCell(row, student.admissionNumber);
        addCell(row, student.fullName);
        addCell(row, student.className);
        addCell(row, student.guardianName);
        addCell(row, student.guardianPhone);

        const statusCell = document.createElement("td");

        const statusBadge = document.createElement("span");

        statusBadge.className = "badge";
        statusBadge.textContent = student.status || "PENDING";

        statusCell.appendChild(statusBadge);
        row.appendChild(statusCell);
const actionCell = document.createElement("td");

const viewButton = document.createElement("button");

viewButton.textContent = "View Details";
viewButton.className = "secondary";

viewButton.addEventListener("click", () => {
    openStudentProfile(student.id);
});

actionCell.appendChild(viewButton);

row.appendChild(actionCell);
        body.appendChild(row);

    });

}
//LOAD STUDENTS

async function loadStudents() {

    if (!isSchoolView) return;

    clearMessage(registerMessage);

    showMessage(
        registerMessage,
        "Loading student register...",
        "info"
    );

    try {

        const response = await fetch(API_BASE_URL, {
            method: "GET",
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error(
                `Server returned ${response.status}`
            );
        }

        const students = await response.json();

        if (!Array.isArray(students)) {
            throw new Error(
                "The server did not return a student list."
            );
        }

        cachedStudents = students;

        updateStudentStats(cachedStudents);

        renderStudents(cachedStudents);

        clearMessage(registerMessage);

    } catch (error) {

        console.error("Register loading error:", error);

        showMessage(
            registerMessage,
            `Could not load students: ${error.message}`,
            "error"
        );

    }
}



// ==================================================
// SEARCH AND FILTERS
// ==================================================

const searchInput = document.getElementById("search");
const classFilter = document.getElementById("classFilter");
const statusFilter = document.getElementById("statusFilter");
const clearSearchButton = document.getElementById("clearSearch");

// SEARCH
if (searchInput) {
    searchInput.addEventListener("input", () => {
        renderStudents(cachedStudents);
    });
}

// CLASS FILTER
if (classFilter) {
    classFilter.addEventListener("change", () => {
        renderStudents(cachedStudents);
    });
}

// STATUS FILTER
if (statusFilter) {
    statusFilter.addEventListener("change", () => {
        renderStudents(cachedStudents);
    });
}

// CLEAR ALL FILTERS
if (clearSearchButton) {
    clearSearchButton.addEventListener("click", () => {
        if (searchInput) searchInput.value = "";
        if (classFilter) classFilter.value = "";
        if (statusFilter) statusFilter.value = "";

        renderStudents(cachedStudents);
    });
}

// ==================================================
// SINGLE STUDENT PROFILE
// ==================================================

const studentProfilePage =
    document.getElementById("studentProfilePage");

const profileMessage =
    document.getElementById("profileMessage");

// ==================================================
// ADMISSION DECISION
// ==================================================

let currentStudentId = null;

const acceptButton = document.getElementById("acceptStudent");
const rejectButton = document.getElementById("rejectStudent");
const admissionActions = document.getElementById("admissionActions");

async function makeAdmissionDecision(newStatus) {

    if (!currentStudentId) {
        showMessage(
            profileMessage,
            "No student has been selected.",
            "error"
        );
        return;
    }

    const decision = newStatus === "ACCEPTED"
        ? "accept"
        : "reject";

    const confirmed = window.confirm(
        `Are you sure you want to ${decision} this admission?`
    );

    if (!confirmed) return;

    acceptButton.disabled = true;
    rejectButton.disabled = true;

    showMessage(
        profileMessage,
        "Saving admission decision...",
        "info"
    );

    try {

        const response = await fetch(
            `${API_BASE_URL}/${currentStudentId}/status`,
            {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({
                    status: newStatus
                })
            }
        );

        const responseText = await response.text();

        if (!response.ok) {
            throw new Error(
                getErrorMessage(responseText)
            );
        }

        const updatedStudent = JSON.parse(responseText);

        document.getElementById("profileStatus").textContent =
            updatedStudent.status;

        admissionActions.classList.add("hidden");

        showMessage(
            profileMessage,
            `Admission successfully ${decision}ed.`,
            "success"
        );

        // Refresh register and summary cards
        await loadStudents();

    } catch (error) {

        console.error("Admission decision error:", error);

        showMessage(
            profileMessage,
            `Could not update admission: ${error.message}`,
            "error"
        );

        acceptButton.disabled = false;
        rejectButton.disabled = false;

    }
}

// ACCEPT BUTTON
if (acceptButton) {
    acceptButton.addEventListener("click", () => {
        makeAdmissionDecision("ACCEPTED");
    });
}

// REJECT BUTTON
if (rejectButton) {
    rejectButton.addEventListener("click", () => {
        makeAdmissionDecision("REJECTED");
    });
}

async function openStudentProfile(id) {
    currentStudentId = id;
    admissionPage.classList.add("hidden");
    studentsPage.classList.add("hidden");

    studentProfilePage.classList.remove("hidden");

    showMessage(
        profileMessage,
        "Loading student information...",
        "info"
    );

    try {

        const response = await fetch(
            `${API_BASE_URL}/${id}`
        );

        if (!response.ok) {
            throw new Error(
                response.status === 404
                    ? "Student not found."
                    : "Could not retrieve student information."
            );
        }

        const student = await response.json();

        document.getElementById("profileName").textContent =
            student.fullName;

        document.getElementById("profileAdmissionNumber").textContent =
            student.admissionNumber;

        document.getElementById("profileGender").textContent =
            student.gender;

        document.getElementById("profileDob").textContent =
            student.dateOfBirth;

        document.getElementById("profileClass").textContent =
            student.className;

        document.getElementById("profileArrangement").textContent =
            student.studyArrangement;

        document.getElementById("profileAddress").textContent =
            student.address || "Not provided";

        document.getElementById("profileGuardian").textContent =
            student.guardianName;

        document.getElementById("profilePhone").textContent =
            student.guardianPhone;

        document.getElementById("profileEmail").textContent =
            student.guardianEmail || "Not provided";

        document.getElementById("profileEmergency").textContent =
            student.emergencyContact || "Not provided";

        document.getElementById("profileStatus").textContent =
            student.status;

         // Only pending admissions can receive a decision
        const isPending = (student.status || "PENDING").toUpperCase() === "PENDING";

        admissionActions.classList.toggle("hidden", !isPending);

            acceptButton.disabled = false;
            rejectButton.disabled = false;

        document.getElementById("profileCreatedAt").textContent =
            student.createdAt || "Not available";

        clearMessage(profileMessage);

    } catch (error) {

        showMessage(
            profileMessage,
            error.message,
            "error"
        );

    }
    document.getElementById("backToStudents")
        .addEventListener("click", () => {

            studentProfilePage.classList.add("hidden");

            studentsPage.classList.remove("hidden");

        });
}
// ==================================================
// START APPLICATION
// ==================================================

setupInterface();

if (isSchoolView) {
    loadStudents();
}
