// L'étudiant gère ses livrables sans recharger la page

const form = document.getElementById("deliverable-form");
const deliverableList = document.getElementById("deliverable-list");
const deliverablesUrl = "/api/internships/" + form.dataset.internshipId + "/deliverables";

async function loadDeliverables() {
    try {
        const deliverables = await callApi(deliverablesUrl);
        deliverableList.replaceChildren();
        for (const deliverable of deliverables) {
            deliverableList.appendChild(createItem(deliverable));
        }
        if (deliverables.length === 0) {
            deliverableList.appendChild(createElement("li", "Aucun livrable pour le moment.", "text-muted"));
        }
    } catch (error) {
        showError(error.message);
    }
}

function createItem(deliverable) {
    const content = document.createElement("div");
    content.appendChild(createElement("span", deliverable.title, "fw-semibold me-2"));
    content.appendChild(createElement("span", formatDate(deliverable.submittedAt), "text-muted small"));
    if (deliverable.description) {
        content.appendChild(createElement("p", deliverable.description, "text-block mb-0"));
    }
    if (deliverable.link) {
        const link = createElement("a", "Ouvrir le lien", "d-block");
        link.href = deliverable.link;
        link.target = "_blank";
        link.rel = "noopener";
        content.appendChild(link);
    }

    const item = createElement("li", "", "item-row");
    item.appendChild(content);
    item.appendChild(createIconButton("trash", "Supprimer", () => deleteDeliverable(deliverable)));
    return item;
}

async function addDeliverable(event) {
    event.preventDefault();
    hideError();

    const deliverable = {
        title: document.getElementById("title").value,
        link: document.getElementById("link").value,
        description: document.getElementById("description").value
    };
    try {
        await callApi(deliverablesUrl, "POST", deliverable);
        form.reset();
        await loadDeliverables();
    } catch (error) {
        showError(error.message);
    }
}

async function deleteDeliverable(deliverable) {
    if (!confirm("Supprimer ce livrable ?")) {
        return;
    }
    hideError();
    try {
        await callApi("/api/deliverables/" + deliverable.id, "DELETE");
        await loadDeliverables();
    } catch (error) {
        showError(error.message);
    }
}

form.addEventListener("submit", addDeliverable);
loadDeliverables();
