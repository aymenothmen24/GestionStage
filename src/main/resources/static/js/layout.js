// Menu et barre du haut du front JavaScript.
// Même affichage que layout.html dans le front Thymeleaf : garder les deux menus identiques.

// Les liens /csr/... restent dans ce front, les autres ouvrent le front Thymeleaf
const menus = {
    admin: [
        { id: "dashboard", url: "/admin", icon: "speedometer2", label: "Tableau de bord" },
        { id: "students", url: "/admin/students", icon: "mortarboard", label: "Étudiants" },
        { id: "teachers", url: "/admin/teachers", icon: "person-workspace", label: "Enseignants" },
        { id: "companies", url: "/csr/companies.html", icon: "building", label: "Entreprises" },
        { id: "internships", url: "/admin/internships", icon: "briefcase", label: "Stages" },
        { id: "assignments", url: "/admin/assignments", icon: "person-check", label: "Affectations" },
        { id: "statistics", url: "/csr/statistics.html", icon: "bar-chart", label: "Statistiques" }
    ],
    teacher: [
        { id: "dashboard", url: "/teacher", icon: "people", label: "Mes étudiants" }
    ],
    student: [
        { id: "dashboard", url: "/student", icon: "briefcase", label: "Mon stage" },
        { id: "progress", url: "/csr/progress.html", icon: "graph-up", label: "Avancement" },
        { id: "deliverables", url: "/csr/deliverables.html", icon: "folder2-open", label: "Livrables" },
        { id: "observations", url: "/student/observations", icon: "chat-left-text", label: "Observations" }
    ]
};
const roleLabels = { admin: "Administrateur", teacher: "Enseignant", student: "Étudiant" };

// Démarre une page : demande qui est connecté, affiche le menu, puis appelle onReady(user)
async function startPage(title, role, active, onReady) {
    try {
        currentUser = await callApi("/api/me");
    } catch (error) {
        showError(error.message);
        return;
    }
    // Page d'un autre rôle, ou étudiant sans stage : "/" ouvre l'espace de l'utilisateur.
    // C'est seulement pour l'affichage : la vraie protection est dans l'API.
    if (currentUser.role !== role || (role === "student" && currentUser.internshipId === null)) {
        window.location.href = "/";
        return;
    }
    document.body.prepend(createSidebar(active));
    document.querySelector(".page").prepend(createTopbar(title));
    await onReady(currentUser);
}

function createSidebar(active) {
    const sidebar = createElement("aside", "", "sidebar offcanvas-lg offcanvas-start");
    sidebar.id = "sidebar";
    sidebar.tabIndex = -1;
    sidebar.appendChild(createMenuLink("/", "mortarboard-fill", "Gestion des stages", "sidebar-brand"));

    const nav = createElement("nav", "", "nav flex-column");
    for (const item of menus[currentUser.role]) {
        const className = item.id === active ? "nav-link active" : "nav-link";
        nav.appendChild(createMenuLink(item.url, item.icon, item.label, className));
    }
    sidebar.appendChild(nav);
    return sidebar;
}

function createMenuLink(url, icon, label, className) {
    const link = createElement("a", "", className);
    link.href = url;
    link.append(createElement("i", "", "bi bi-" + icon), " " + label);
    return link;
}

function createTopbar(title) {
    const menuButton = createElement("button", "", "btn btn-light d-lg-none");
    menuButton.type = "button";
    menuButton.setAttribute("aria-label", "Ouvrir le menu");
    menuButton.dataset.bsToggle = "offcanvas";
    menuButton.dataset.bsTarget = "#sidebar";
    menuButton.appendChild(createElement("i", "", "bi bi-list"));

    const userInfo = createElement("div", "", "user-info");
    userInfo.appendChild(createElement("span", currentUser.name, "user-name"));
    userInfo.appendChild(createElement("span", roleLabels[currentUser.role], "user-role"));

    const topbar = createElement("header", "", "topbar");
    topbar.append(menuButton, createElement("h1", title, "topbar-title"), userInfo, createLogoutForm());
    return topbar;
}

// La déconnexion est un formulaire classique, envoyé à Spring Security avec le jeton CSRF
function createLogoutForm() {
    const token = document.createElement("input");
    token.type = "hidden";
    token.name = "_csrf";
    token.value = currentUser.csrfToken;

    const button = createElement("button", "", "btn btn-light");
    button.title = "Se déconnecter";
    button.setAttribute("aria-label", "Se déconnecter");
    button.appendChild(createElement("i", "", "bi bi-box-arrow-right"));

    const logoutForm = document.createElement("form");
    logoutForm.method = "post";
    logoutForm.action = "/logout";
    logoutForm.append(token, button);
    return logoutForm;
}
