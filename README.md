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
* generate a config for openapi
* generate models form the given jsons
* generate a skeletoon for an angular app
* generate a design and layout using these screenshots 
* use the given open api yaml to integrate the frontend to the api
* make a logic for start a game and handle basic section-to-section navigation and apply consequences, track HP, and handle game end and display current HP and progression through the book, use the given BookValidator class logic
* create validation for this rules: Book has none, or more than one beginning, Book has no ending (but can have multiple) ,Book has invalid next section id, A non-ending section has no options
* implement functionality for the frontend to play and resume a saved game using the games api to list, start, pause and resume games
* add header to display pause play game in homescreen


* make a validator for my adventure books given that every section needs unique id and only one begin. also make sure goto ids exists return all errors in a list dont throw exception
BookValidator that validates an adventure book after loading it.
check that:

* the bookvalidator shoudl have sections and every section has an id and one BEGIN section
* and may have multiple END section and everyone has options and every option goto points to an existing section
* return a string list with all validation errors and don't throw exceptions
split the validation into private methods if possible
* improve validator  component for books if there are duplicates or missing beginor end tell me exactly which section has the problem
* dont put validation in one method, use  methods like validateSectionId or validateBeginAndEnd or  validateOptions

* i have json books inside resources and i want to load them automaticly if one json is broken dont stop the application just mark that book invalid and use postconstruct also keep books in memory
* use the given Bookvalidator 
* dont reject invalid books keep them with validation errors

