/*
 * Gestion des entreprises par l'administrateur, sans recharger la page.
 *
 * HTML attendu :
 *   <section id="companies">
 *     <p class="api-message" role="status"></p>
 *     <form>
 *       <h2 class="form-title">Ajouter une entreprise</h2>
 *       champs : name, sector, address, email, phone
 *       <button type="submit">Enregistrer</button>
 *       <button type="reset">Annuler</button>
 *     </form>
 *     <table>
 *       <thead> Nom, Secteur, Adresse, Email, Téléphone, Actions </thead>
 *       <tbody></tbody>
 *     </table>
 *   </section>
 */
const companiesSection = document.getElementById("companies");

if (companiesSection) {
    const form = companiesSection.querySelector("form");
    const formTitle = form.querySelector(".form-title");
    const tableBody = companiesSection.querySelector("tbody");
    const fields = ["name", "sector", "address", "email", "phone"];

    // null : le formulaire ajoute. Sinon : il modifie l'entreprise qui a cet id.
    let editedId = null;

    async function loadCompanies() {
        const companies = await callApi("/api/companies");
        tableBody.replaceChildren(...companies.map(createRow));
        if (companies.length === 0) {
            const cell = createElement("td", "Aucune entreprise");
            cell.colSpan = fields.length + 1;
            const row = document.createElement("tr");
            row.append(cell);
            tableBody.append(row);
        }
    }

    function createRow(company) {
        const row = document.createElement("tr");
        fields.forEach(field => row.append(createElement("td", company[field])));

        const actions = document.createElement("td");
        actions.append(
            createButton("Modifier", "btn-edit", () => startEditing(company)),
            createButton("Supprimer", "btn-delete", button => deleteCompany(company, button)));
        row.append(actions);
        return row;
    }

    function startEditing(company) {
        editedId = company.id;
        fields.forEach(field => form.elements[field].value = company[field] ?? "");
        formTitle.textContent = "Modifier une entreprise";
        showMessage(companiesSection, "");
        form.elements.name.focus();
    }

    function deleteCompany(company, button) {
        if (!confirm(`Supprimer l'entreprise « ${company.name} » ?`)) {
            return;
        }
        runWithButton(button, companiesSection, async () => {
            await callApi(`/api/companies/${company.id}`, "DELETE");
            // L'entreprise supprimée était peut-être ouverte dans le formulaire
            if (editedId === company.id) {
                form.reset();
            }
            await loadCompanies();
            showMessage(companiesSection, "Entreprise supprimée");
        });
    }

    form.addEventListener("submit", event => {
        // Empêche le navigateur d'envoyer le formulaire et de recharger la page
        event.preventDefault();
        runWithButton(event.submitter ?? form.querySelector("[type=submit]"), companiesSection, async () => {
            const isEditing = editedId !== null;
            if (isEditing) {
                await callApi(`/api/companies/${editedId}`, "PUT", readForm(form));
            } else {
                await callApi("/api/companies", "POST", readForm(form));
            }
            form.reset();
            await loadCompanies();
            showMessage(companiesSection, isEditing ? "Entreprise modifiée" : "Entreprise ajoutée");
        });
    });

    // Bouton Annuler, ou form.reset() : le formulaire revient en mode ajout
    form.addEventListener("reset", () => {
        editedId = null;
        formTitle.textContent = "Ajouter une entreprise";
        showMessage(companiesSection, "");
    });

    loadCompanies().catch(error => showError(companiesSection, error));
}
