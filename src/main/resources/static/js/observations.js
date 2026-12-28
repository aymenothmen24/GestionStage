// L'enseignant gère les observations d'un stage sans recharger la page

const form = document.getElementById("observation-form");
const observationList = document.getElementById("observation-list");
const observationsUrl = "/api/internships/" + form.dataset.internshipId + "/observations";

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
loadObservations();
