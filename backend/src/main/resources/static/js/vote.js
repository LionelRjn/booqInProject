// permet de voter et mettre à jour les éléments upVotes- et downVotes- pour afficher le nombre de votes sans recharger la page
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
            document.getElementById(`upVotes-${commentId}`).textContent = data.upVotes;
            document.getElementById(`downVotes-${commentId}`).textContent = data.downVotes;

            // récupération des boutons UPVOTE et DOWNVOTE
            const upvoteButton = document.querySelector(`button[data-comment-id="${commentId}"][onclick*="UPVOTE"]`);
            const downvoteButton = document.querySelector(`button[data-comment-id="${commentId}"][onclick*="DOWNVOTE"]`);

            // reset des classes
            upvoteButton.classList.remove("text-blue-600", "font-bold", "text-gray-500", "hover:text-blue-500");
            downvoteButton.classList.remove("text-red-600", "font-bold", "text-gray-500", "hover:text-red-500");

            // appliquer les nouvelles classes selon le vote de l'utilisateur
            if (data.userVote === "UPVOTE") {
                upvoteButton.classList.add("text-blue-600", "font-bold");
                downvoteButton.classList.add("text-gray-500", "hover:text-red-500");
            } else if (data.userVote === "DOWNVOTE") {
                downvoteButton.classList.add("text-red-600", "font-bold");
                upvoteButton.classList.add("text-gray-500", "hover:text-blue-500");
            } else {
                // si l'utilisateur a annulé son vote
                upvoteButton.classList.add("text-gray-500", "hover:text-blue-500");
                downvoteButton.classList.add("text-gray-500", "hover:text-red-500");
            }
        }
    })
    .catch(error => console.error("Erreur:", error));
}