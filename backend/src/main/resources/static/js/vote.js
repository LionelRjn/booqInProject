// permet de voter et mettre à jour les éléments upvotes- et downvotes- pour afficher le nombre de votes sans recharger la page
function voteComment(button, voteType) {
    const commentId = button.getAttribute("data-comment-id");
    const basePath = button.getAttribute("data-base-path");

    fetch(`/${basePath}/voteComment/${commentId}?voteType=${voteType}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        }
    })
    .then(response => {
        if (response.status === 401) {
            window.location.href = "/login"; // redirige vers login si user non authentifié
        } else {
            return response.json();
        }
    })
    .then(data => {
        if (data) {
            document.getElementById(`upvotes-${commentId}`).textContent = data.upvotes;
            document.getElementById(`downvotes-${commentId}`).textContent = data.downvotes;
        }
    })
    .catch(error => console.error("Erreur:", error));
}