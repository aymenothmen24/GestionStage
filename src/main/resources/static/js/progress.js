/*
 * Avancement d'un stage : affichage pour tous, déclaration par l'étudiant.
 *
 * HTML attendu (le formulaire est présent seulement dans l'espace étudiant) :
 *   <section id="progress" th:data-internship-id="${internship.id}">
 *     <p class="api-message" role="status"></p>
 *     <progress max="100"></progress> <span data-field="progress"></span> %
 *     <span data-field="statusLabel"></span>
 *     <span data-field="currentStepLabel"></span>
 *     <p data-field="progressNote"></p>
 *     <form>
 *       <input type="number" name="progress" min="0" max="100" required>
 *       <textarea name="note" maxlength="2000"></textarea>
 *       <button type="submit">Enregistrer</button>
 *     </form>
 *   </section>
 */
const progressSection = document.getElementById("progress");

if (progressSection) {
    const url = `/api/internships/${progressSection.dataset.internshipId}`;
    const form = progressSection.querySelector("form");

    function showInternship(internship) {
        progressSection.querySelector("progress").value = internship.progress;
        // data-field contient le nom du champ de InternshipDto
        progressSection.querySelectorAll("[data-field]").forEach(element => {
            element.textContent = internship[element.dataset.field] ?? "";
        });
        if (form) {
            form.elements.progress.value = internship.progress;
            form.elements.note.value = internship.progressNote ?? "";
        }
    }

    if (form) {
        form.addEventListener("submit", event => {
            event.preventDefault();
            runWithButton(event.submitter ?? form.querySelector("[type=submit]"), progressSection, async () => {
                const data = readForm(form);
                // Un champ vide donne null, et non 0 : le serveur répond que l'avancement est obligatoire
                data.progress = data.progress === "" ? null : Number(data.progress);
                showInternship(await callApi(`${url}/progress`, "PUT", data));
                showMessage(progressSection, "Avancement enregistré");
            });
        });
    }

    callApi(url).then(showInternship).catch(error => showError(progressSection, error));
}
