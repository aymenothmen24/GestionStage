/*
 * Observations et livrables d'un stage : liste, ajout et suppression.
 * Les deux blocs fonctionnent de la même façon, donc ils partagent le même code.
 *
 * HTML attendu (le formulaire est présent seulement pour celui qui a le droit d'ajouter :
 * l'enseignant pour les observations, l'étudiant pour les livrables) :
 *   <section id="observations" th:data-internship-id="${internship.id}">
 *     <p class="api-message" role="status"></p>
 *     <form> champs : content, recommendation <button type="submit">Ajouter</button> </form>
 *     <ul></ul>
 *   </section>
 *
 *   <section id="deliverables" th:data-internship-id="${internship.id}">
 *     <p class="api-message" role="status"></p>
 *     <form> champs : title, description, link <button type="submit">Ajouter</button> </form>
 *     <ul></ul>
 *   </section>
 */

// name : "observations" ou "deliverables". fillItem : remplit un <li> avec les données reçues.
function setUpItems(name, emptyText, fillItem) {
    const section = document.getElementById(name);
    if (!section) {
        return;
    }
    const listUrl = `/api/internships/${section.dataset.internshipId}/${name}`;
    const form = section.querySelector("form");
    const list = section.querySelector("ul");

    async function loadItems() {
        const items = await callApi(listUrl);
        list.replaceChildren(...items.map(createItem));
        if (items.length === 0) {
            list.append(createElement("li", emptyText));
        }
    }

    function createItem(item) {
        const element = document.createElement("li");
        fillItem(element, item);
        // Sans formulaire, l'utilisateur peut seulement lire. Le serveur vérifie aussi ce droit.
        if (form) {
            element.append(createButton("Supprimer", "btn-delete", button => deleteItem(item, button)));
        }
        return element;
    }

    function deleteItem(item, button) {
        if (!confirm("Confirmer la suppression ?")) {
            return;
        }
        runWithButton(button, section, async () => {
            await callApi(`/api/${name}/${item.id}`, "DELETE");
            await loadItems();
            showMessage(section, "Suppression effectuée");
        });
    }

    if (form) {
        form.addEventListener("submit", event => {
            event.preventDefault();
            runWithButton(event.submitter ?? form.querySelector("[type=submit]"), section, async () => {
                await callApi(listUrl, "POST", readForm(form));
                form.reset();
                await loadItems();
                showMessage(section, "Ajout effectué");
            });
        });
    }

    loadItems().catch(error => showError(section, error));
}

setUpItems("observations", "Aucune observation", (element, observation) => {
    element.append(
        createElement("small", formatDate(observation.createdAt)),
        createElement("p", observation.content));
    if (observation.recommendation) {
        element.append(createElement("p", `Conseil : ${observation.recommendation}`));
    }
});

setUpItems("deliverables", "Aucun livrable", (element, deliverable) => {
    element.append(
        createElement("strong", deliverable.title),
        createElement("small", ` ${formatDate(deliverable.submittedAt)}`));
    if (deliverable.description) {
        element.append(createElement("p", deliverable.description));
    }
    if (deliverable.link) {
        const link = createElement("a", "Ouvrir le livrable");
        link.href = deliverable.link;
        link.target = "_blank";
        // La page ouverte ne peut pas agir sur la nôtre
        link.rel = "noopener noreferrer";
        element.append(link);
    }
});
