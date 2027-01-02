// L'enseignant gère les observations d'un stage sans recharger la page

const form = document.getElementById("observation-form");
const observationList = document.getElementById("observation-list");
// L'adresse de la page donne l'id du stage : /csr/observations.html?internship=3
const internshipId = Number(new URLSearchParams(window.location.search).get("internship"));
const observationsUrl = "/api/internships/" + internshipId + "/observations";

async function loadPage() {
    document.getElementById("details-tab").href = "/teacher/internships/" + internshipId;
    document.getElementById("meetings-tab").href = "/teacher/internships/" + internshipId + "/meetings";
    document.getElementById("progress-tab").href = "/csr/progress.html?internship=" + internshipId;
    try {
        const internship = await callApi("/api/internships/" + internshipId);
        document.getElementById("student-name").textContent = "Stage de " + internship.studentName;
        await loadObservations();
    } catch (error) {
        // Stage introuvable ou suivi par un autre enseignant : le formulaire ne sert à rien
        form.classList.add("d-none");
        observationList.replaceChildren();
        showError(error.message);
    }
}

async function loadObservations() {
    try {
        const observations = await callApi(observationsUrl);
        observationList.replaceChildren();
        for (const observation of observations) {
            observationList.appendChild(createItem(observation));
        }
        if (observations.length === 0) {
            observationList.appendChild(createElement("li", "Aucune observation pour le moment.", "text-muted"));
        }
    } catch (error) {
        showError(error.message);
    }
}

function createItem(observation) {
    const content = document.createElement("div");
    content.appendChild(createElement("span", formatDate(observation.createdAt), "text-muted small"));
    content.appendChild(createElement("p", observation.content, "text-block mb-0"));
    if (observation.recommendation) {
        content.appendChild(createElement("p", "Recommandation : " + observation.recommendation,
            "text-block recommendation mb-0"));
    }

    const item = createElement("li", "", "item-row");
    item.appendChild(content);
    item.appendChild(createIconButton("trash", "Supprimer", () => deleteObservation(observation)));
    return item;
}

async function addObservation(event) {
    event.preventDefault();
    hideError();

    const observation = {
        content: document.getElementById("content").value,
        recommendation: document.getElementById("recommendation").value
    };
    try {
        await callApi(observationsUrl, "POST", observation);
        form.reset();
        await loadObservations();
    } catch (error) {
        showError(error.message);
    }
}

async function deleteObservation(observation) {
    if (!confirm("Supprimer cette observation ?")) {
        return;
    }
    hideError();
    try {
        await callApi("/api/observations/" + observation.id, "DELETE");
        await loadObservations();
    } catch (error) {
        showError(error.message);
    }
}

form.addEventListener("submit", addObservation);
startPage("Observations", "teacher", "dashboard", loadPage);
