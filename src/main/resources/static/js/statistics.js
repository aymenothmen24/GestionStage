/*
 * Statistiques des stages, pour l'administrateur.
 *
 * HTML attendu :
 *   <section id="statistics">
 *     <p class="api-message" role="status"></p>
 *     <span data-stat="total"></span>
 *     <span data-stat="planned"></span>
 *     <span data-stat="inProgress"></span>
 *     <span data-stat="completed"></span>
 *   </section>
 */
const statisticsSection = document.getElementById("statistics");

if (statisticsSection) {
    callApi("/api/internships/statistics")
        .then(statistics => {
            // data-stat contient le nom du champ de StatisticsDto
            statisticsSection.querySelectorAll("[data-stat]").forEach(element => {
                element.textContent = statistics[element.dataset.stat];
            });
        })
        .catch(error => showError(statisticsSection, error));
}
