// Fonctions communes à toutes les pages du front JavaScript (CSR)

// Utilisateur connecté (nom, rôle, stage, jeton CSRF), rempli par startPage() dans layout.js
let currentUser = null;

// Appelle l'API et renvoie la réponse. En cas d'erreur, lance une exception avec le message du serveur.
async function callApi(url, method = "GET", data = null) {
    const options = { method: method, headers: {} };
    // Jeton CSRF, donné par /api/me : sans lui, Spring Security refuse les modifications
    if (currentUser !== null) {
        options.headers[currentUser.csrfHeader] = currentUser.csrfToken;
    }

    if (data !== null) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(data);
    }

    const response = await fetch(url, options);
    // 401 : la session est terminée, il faut se reconnecter
    if (response.status === 401) {
        window.location.href = "/login";
        // La page change : on ne continue pas
        return new Promise(() => {});
    }
    // 204 : l'action a réussi, mais il n'y a rien à lire (suppression)
    if (response.status === 204) {
        return null;
    }
    const result = await response.json();
    // 403 sans message : le jeton CSRF n'est plus valable, car la session est terminée
    if (response.status === 403 && !result.message) {
        throw new Error("Votre session est terminée. Rechargez la page pour vous reconnecter.");
    }
    if (!response.ok) {
        throw new Error(result.message || "Une erreur est survenue");
    }
    return result;
}

function showError(message) {
    const errorBox = document.getElementById("error-message");
    errorBox.textContent = message;
    errorBox.classList.remove("d-none");
}

function hideError() {
    document.getElementById("error-message").classList.add("d-none");
}

// Crée un élément HTML. textContent affiche le texte tel quel : du code HTML saisi n'est jamais exécuté.
function createElement(tag, text, className) {
    const element = document.createElement(tag);
    element.textContent = text;
    element.className = className;
    return element;
}

// Crée un petit bouton avec une icône
function createIconButton(icon, label, onClick) {
    const button = createElement("button", "", "btn btn-sm btn-light");
    button.type = "button";
    button.title = label;
    button.setAttribute("aria-label", label);
    button.appendChild(createElement("i", "", "bi bi-" + icon));
    button.addEventListener("click", onClick);
    return button;
}

// 2027-02-01 devient 01/02/2027
function formatDate(date) {
    return date.split("-").reverse().join("/");
}
