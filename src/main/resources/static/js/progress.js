// L'étudiant déclare son avancement : la barre change sans recharger la page

const form = document.getElementById("progress-form");
const successBox = document.getElementById("success-message");

async function saveProgress(event) {
    event.preventDefault();
    hideError();
    successBox.classList.add("d-none");

    const data = {
        progress: document.getElementById("progress").value,
        note: document.getElementById("note").value
    };
    try {
        // data-internship-id, écrit par Thymeleaf dans la page, donne l'id du stage
        const url = "/api/internships/" + form.dataset.internshipId + "/progress";
        const internship = await callApi(url, "PUT", data);
        document.getElementById("progress-text").textContent = internship.progress + " %";
        document.getElementById("progress-bar").style.width = internship.progress + "%";
        successBox.textContent = "Avancement enregistré";
        successBox.classList.remove("d-none");
    } catch (error) {
        showError(error.message);
    }
}

form.addEventListener("submit", saveProgress);
