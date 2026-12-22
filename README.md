Tic-Tac-Toe Web Application (Spring Boot + Minimax AI)

A full-stack Tic-Tac-Toe web application built with Java 21 and Spring Boot, featuring a RESTful backend, multiple AI difficulty levels powered by the Minimax algorithm, and a responsive HTML5/CSS3/JavaScript frontend.
Live Demo: https://mayank-tictactoe-app.onrender.com/

Features

• Multiple Game Modes:
	• vs Computer: Choose between Easy (random moves), Intermediate (tactical blocking + positional play), and Hard (unbeatable Minimax algorithm).
	• 2 Players: Classic local pass-and-play mode.
• RESTful Backend Architecture: Stateless-style JSON API endpoints (GET /api/game/state, POST /api/game/move, POST /api/game/reset) managing board state, turn validation, and win/draw detection.
• Custom UI & Celebration Effects: Clean vector-styled game board with a built-in HTML5 <canvas> confetti animation on victory.
• Containerized Cloud Deployment: Packaged with a multi-stage Dockerfile and deployed on Render.

Tech Stack

• Backend: Java 21, Spring Boot (Spring Web / REST)
• Frontend: HTML5, CSS3, Vanilla JavaScript (Fetch API, HTML5 Canvas)
• Build & Containerization: Maven, Docker
• Deployment: Render

API Endpoints


Method	Endpoint	Description
GET
	/api/game/state	Fetches the current 3×3 board state, active player, and game status.
POST
	/api/game/move?row={r}&col={c}	Submits a player move and triggers the AI response if in single-player mode.
POST
	/api/game/reset?mode={MODE}	Resets the board and sets the game mode (EASY, INTERMEDIATE, HARD, or 2P).

API EndpointsExport to Sheets

Run Locally

1. Clone the repository:bash
git clone https://github.com/mayankvishwakarma86437-wq/spring-boot-tictactoe-app.git
cd spring-boot-tictactoe-app/tictactoe-app
Use code with caution.
2. Run using Maven:bash
./mvnw spring-boot:run
Use code with caution.
3. Open in browser:
Navigate to http://localhost:8080/
