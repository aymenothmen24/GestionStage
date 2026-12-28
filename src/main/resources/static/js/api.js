/*
 * Fonctions communes pour appeler l'API REST avec fetch().
 * À charger avant les autres scripts, avec defer :
 *
 *   <meta name="_csrf" th:content="${_csrf.token}">
 *   <meta name="_csrf_header" th:content="${_csrf.headerName}">
 *   <script th:src="@{/js/api.js}" defer></script>
 *   <script th:src="@{/js/companies.js}" defer></script>
 *
 * Les deux balises meta sont obligatoires : sans elles, le serveur refuse
 * les ajouts, modifications et suppressions (erreur 403).
 */

// Appelle l'API et renvoie le JSON reçu. Lance une erreur si la réponse n'est pas un succès.
async function callApi(url, method = "GET", data = null) {
    const options = { method: method, headers: { Accept: "application/json" } };

    if (data !== null) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(data);
    }

    // Jeton CSRF : prouve au serveur que la demande vient bien de nos pages
    const token = document.querySelector('meta[name="_csrf"]');
    const header = document.querySelector('meta[name="_csrf_header"]');
    if (method !== "GET" && token && header) {
        options.headers[header.content] = token.content;
    }

    let response;
    try {
        response = await fetch(url, options);
    } catch (networkError) {
        throw new Error("Le serveur ne répond pas. Vérifiez votre connexion.");
    }

    if (!response.ok) {
        throw await createError(response);
    }
    // 204 : suppression réussie, il n'y a pas de contenu à lire
    return response.status === 204 ? null : response.json();
}

// Construit l'erreur à partir de la réponse de RestExceptionHandler (voir ErrorDto)
async function createError(response) {
    // La réponse peut être vide ou ne pas être du JSON (ex : erreur 401)
    const body = await response.json().catch(() => ({}));

    let message = body.message;
    if (response.status === 401) {
        message = "Votre session est terminée. Reconnectez-vous.";
    } else if (!message && response.status === 403) {
        message = "Accès refusé. Si votre session est terminée, reconnectez-vous.";
    } else if (!message) {
        message = "Une erreur est survenue. Réessayez.";
    }

    const error = new Error(message);
    error.fieldErrors = body.fieldErrors || {};
    return error;
}

// Affiche un message dans l'élément .api-message du bloc (section, formulaire...)
function showMessage(block, text, isError = false) {
    const element = block.querySelector(".api-message");
    element.textContent = text;
    element.classList.toggle("error", isError);
    element.classList.toggle("success", !isError && text !== "");
}

// Affiche une erreur. Les erreurs de champs sont ajoutées au message, une par ligne.
// Le CSS doit contenir .api-message { white-space: pre-line; } pour garder les retours à la ligne.
function showError(block, error) {
    const details = Object.values(error.fieldErrors || {});
    showMessage(block, [error.message, ...details].join("\n"), true);
}

// Exécute une action en bloquant le bouton, pour éviter un double envoi
async function runWithButton(button, block, action) {
    button.disabled = true;
    try {
        await action();
    } catch (error) {
        showError(block, error);
    } finally {
        button.disabled = false;
    }
}

// Lit un formulaire : { nomDuChamp: valeur }
function readForm(form) {
    return Object.fromEntries(new FormData(form));
}

/*
 * Crée un élément HTML contenant du texte.
 * textContent n'interprète pas le HTML : un texte comme <script> est affiché, jamais exécuté.
 */
function createElement(tag, text = "", className = "") {
    const element = document.createElement(tag);
    element.textContent = text ?? "";
    element.className = className;
    return element;
}

function createButton(text, className, onClick) {
    const button = createElement("button", text, className);
    button.type = "button";
    button.addEventListener("click", () => onClick(button));
    return button;
}

// 2027-02-01 -> 01/02/2027
function formatDate(isoDate) {
    return isoDate ? isoDate.split("-").reverse().join("/") : "";
}
