// Gestion des entreprises : lister, ajouter, modifier et supprimer sans recharger la page

const form = document.getElementById("company-form");
const formTitle = document.getElementById("form-title");
const cancelButton = document.getElementById("cancel-button");
const companyList = document.getElementById("company-list");
const fields = ["name", "sector", "email", "phone", "address"];

// Id de l'entreprise en cours de modification, ou null pour un ajout
let editedId = null;

async function loadCompanies() {
    try {
        const companies = await callApi("/api/companies");
        companyList.replaceChildren();
        for (const company of companies) {
            companyList.appendChild(createRow(company));
        }
        if (companies.length === 0) {
            showEmptyRow();
        }
    } catch (error) {
        showError(error.message);
    }
}

function createRow(company) {
    const row = document.createElement("tr");
    row.appendChild(createElement("td", company.name, "fw-semibold"));
    row.appendChild(createElement("td", company.sector || "–", ""));
    row.appendChild(createElement("td", company.email || "–", ""));
    row.appendChild(createElement("td", company.phone || "–", ""));

    const actions = createElement("td", "", "actions");
    actions.appendChild(createIconButton("pencil", "Modifier", () => startEdit(company)));
    actions.appendChild(createIconButton("trash", "Supprimer", () => deleteCompany(company)));
    row.appendChild(actions);
    return row;
}

function showEmptyRow() {
    const row = document.createElement("tr");
    const cell = createElement("td", "Aucune entreprise pour le moment.", "empty");
    cell.colSpan = 5;
    row.appendChild(cell);
    companyList.appendChild(row);
}

function startEdit(company) {
    editedId = company.id;
    for (const field of fields) {
        document.getElementById(field).value = company[field] || "";
    }
    formTitle.textContent = "Modifier l'entreprise";
    cancelButton.classList.remove("d-none");
    form.scrollIntoView();
}

function resetForm() {
    editedId = null;
    form.reset();
    formTitle.textContent = "Ajouter une entreprise";
    cancelButton.classList.add("d-none");
    hideError();
}

async function saveCompany(event) {
    // Empêche le navigateur d'envoyer le formulaire et de recharger la page
    event.preventDefault();

    const company = {};
    for (const field of fields) {
        company[field] = document.getElementById(field).value;
    }
    try {
        if (editedId === null) {
            await callApi("/api/companies", "POST", company);
        } else {
            await callApi("/api/companies/" + editedId, "PUT", company);
        }
        resetForm();
        await loadCompanies();
    } catch (error) {
        showError(error.message);
    }
}

async function deleteCompany(company) {
    if (!confirm("Supprimer cette entreprise ?")) {
        return;
    }
    try {
        await callApi("/api/companies/" + company.id, "DELETE");
        resetForm();
        await loadCompanies();
    } catch (error) {
        showError(error.message);
    }
}

form.addEventListener("submit", saveCompany);
cancelButton.addEventListener("click", resetForm);
startPage("Entreprises", "admin", "companies", loadCompanies);
