/**
 * Base URL of the Spring Boot backend. The backend runs on port 8080 by
 * default (see backend/src/main/resources/application.yml) while the
 * Angular dev server runs on 4200 - CORS is opened up for that origin in
 * the backend's CorsConfig.
 */
export const API_BASE_URL = 'http://localhost:8080/api';
