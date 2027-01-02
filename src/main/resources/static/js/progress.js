// L'enseignant fixe l'avancement d'un stage : la barre change sans recharger la page

const form = document.getElementById("progress-form");
const successBox = document.getElementById("success-message");

// L'adresse de la page donne l'id du stage : /csr/progress.html?internship=3
const internshipId = Number(new URLSearchParams(window.location.search).get("internship"));
const internshipUrl = "/api/internships/" + internshipId;

async function loadPage() {
    document.getElementById("details-tab").href = "/teacher/internships/" + internshipId;
    document.getElementById("meetings-tab").href = "/teacher/internships/" + internshipId + "/meetings";
    document.getElementById("observations-tab").href = "/csr/observations.html?internship=" + internshipId;
    try {
        const internship = await callApi(internshipUrl);
        document.getElementById("student-name").textContent = "Stage de " + internship.studentName;
        showProgress(internship);
        // Stage terminé : l'avancement ne peut plus changer
        form.classList.toggle("d-none", internship.status === "Terminé");
        document.getElementById("progress").value = internship.progress;
        document.getElementById("note").value = internship.progressNote || "";
    } catch (error) {
        // Stage introuvable ou suivi par un autre enseignant : le formulaire ne sert à rien
        form.classList.add("d-none");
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
startPage("Avancement", "teacher", "dashboard", loadPage);
