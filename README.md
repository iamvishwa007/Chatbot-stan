Stan Chatbot - Full Project

Backend:
- Import backend/ as Maven project into Eclipse.
- Edit backend/src/main/resources/application.yml to set llm.apiKey (if using Gemini) or keep 'mock'.
- Run StanChatApplication.java (Run As -> Spring Boot App).

Frontend:
- cd frontend
- npm install
- npm start

Start DB (Docker):
- docker compose up -d

Run tests:
- mvn test -Dspring.profiles.active=test
