# Adventure Book Application


## Requirements

- Java 21+ and Maven 3.6+ for the backend (Spring Boot 4.1.0).
- Node.js 22.22.3+ and npm for the frontend (Angular 22).

## Running The app
docker compose up --build

The API listens on `http://localhost:8080/api`

H2 console available at `http://localhost:8080/h2-console`

Link to swagger: `http://localhost:8080/swagger-ui/index.html`


## Prompts
generate a config for openapi
generate models form the given jsons
the Frontend uses Angular and the design aÒnd layout is AI generated using the given prompts:μ
generate a skeletoon for an angular app
generate a design and layout using these screenshots 
use the given open api yaml to integrate the frontend to the api
make a logic for start a game and handle basic section-to-section navigation and apply consequences, track HP, and handle game end and display current HP and progression through the book
implement functionality for the frontend to play and resume a saved game using the games api to list, start, pause and resume games
