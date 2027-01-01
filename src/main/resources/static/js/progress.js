// L'étudiant déclare son avancement : la barre change sans recharger la page

const form = document.getElementById("progress-form");
const successBox = document.getElementById("success-message");

// Adresse de l'API pour le stage de l'étudiant, connue après startPage()
let internshipUrl = null;

async function loadProgress() {
    try {
        const internship = await callApi(internshipUrl);
        showProgress(internship);
        document.getElementById("progress").value = internship.progress;
        document.getElementById("note").value = internship.progressNote || "";
    } catch (error) {
        showError(error.message);
    }
}

function showProgress(internship) {
    document.getElementById("progress-text").textContent = internship.progress + " %";
    document.getElementById("progress-bar").style.width = internship.progress + "%";
}

async function saveProgress(event) {
    event.preventDefault();
    hideError();
    successBox.classList.add("d-none");

    const data = {
        progress: document.getElementById("progress").value,
        note: document.getElementById("note").value
    };
    try {
        const internship = await callApi(internshipUrl + "/progress", "PUT", data);
        showProgress(internship);
        successBox.textContent = "Avancement enregistré";
        successBox.classList.remove("d-none");
    } catch (error) {
        showError(error.message);
    }
}

form.addEventListener("submit", saveProgress);
startPage("Avancement", "student", "progress", async user => {
    internshipUrl = "/api/internships/" + user.internshipId;
    await loadProgress();
});
