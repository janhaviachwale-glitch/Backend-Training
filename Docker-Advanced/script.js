const learnButton = document.getElementById("learnButton");
const message = document.getElementById("message");

learnButton.addEventListener("click", function () {
    message.textContent =
        "Great! You are ready to explore Docker images, containers and Compose.";
});
