Our default branch is `master` (the course text calls it `main`).

Parts:
- Eason (2024900807) - the menu, the customers, the errors, the README
- Akali (2024904790) - the orders and the cups
- Winham (2024900592) - the platform, the dashboard, the frontend, the order queries

How to run (draft):
1. start the database with the given docker-compose.yml and init.sql
2. mvn spring-boot:run
3. cd frontend && jwebserver -p 5500
4. open http://localhost:5500