// L'administrateur consulte les statistiques des stages

async function loadStatistics() {
    try {
        const statistics = await callApi("/api/internships/statistics");
        document.getElementById("stat-total").textContent = statistics.total;
        document.getElementById("stat-planned").textContent = statistics.planned;
        document.getElementById("stat-in-progress").textContent = statistics.inProgress;
        document.getElementById("stat-completed").textContent = statistics.completed;
    } catch (error) {
        showError(error.message);
    }
}

startPage("Statistiques", "admin", "statistics", loadStatistics);
