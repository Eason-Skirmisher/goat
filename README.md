Bubble Tea Shop API

Group: Eason (2024900807), Akali (2024904790), Winham (2024900592).
Our default branch is "master" (the course text calls it "main").

Parts:
Eason: the menu, the customers, the JSON errors, the README.
Akali: the orders and the cups.
Winham: the platform, the Docker image, the order queries, the report, the frontend.

How to start (4 commands):
1. docker compose up -d
2. mvn spring-boot:run
3. cd frontend ; jwebserver -p 5500
4. open http://localhost:5500

The given "docker-compose.yml" starts the database and Metabase; "init.sql" creates the five tables, the drinks and the toppings. We do not push these two given files; take them from the course repository. The API is on "http://localhost:8080/api", Metabase on "http://localhost:3000". "requests.http" runs all our URLs with REST Client. To start the API in a container: docker compose -f docker-compose.yml -f docker-compose.api.yml up -d --build (our "Dockerfile" and "docker-compose.api.yml").

Steps:
1. Spring Boot project, the entities and the given database with "ddl-auto=validate": "Drink", "Topping", "Customer", "Order", "Cup" and the enums.
2. Level 1: the drinks cheapest first, the toppings, the customers. The JSON errors and CORS; the frontend shows the menu and the customers.
3. Level 2: orders, cups, the cup price (size, ice, toppings), pay and cancel, with validation and the JSON errors.
4. 16 JUnit tests without the database: 3 drink prices, 2 cup prices, 5 order states, 6 promotions.
5. Docker: "Dockerfile" builds the API image, "docker-compose.api.yml" runs it with the given database.
6. Metabase on the same database, for the owner's dashboard.
7. The frontend: the given Vue pages, and our changes.

Bonus:
Promotions in pay: STUDENT (10%), DUO (half of the cheapest cup), BIG_ORDER (1500 fen off when the subtotal is 10000 fen or more); the best one, or NONE.
The report: "GET /api/report" gives "revenueFen" and "paidOrders".
The history of a customer: "GET /api/customers/{id}/orders", and a History button on the customers page.

What works:
All the Level 1 and Level 2 URLs, and the JSON errors of the contract.
The frontend: menu, customers (with History), counter, orders, report, API check.
"mvn test": 16 tests, green.
The API in Docker, against the given database.
The Metabase dashboard on our VM.

What does not work:
The CI workflow is in ".gitea/workflows/ci.yml", but Gitee runs CI as a paid service, so it never ran. We ran "mvn test" locally: 16 green.

Q1: The frontend only sends what the customer chose. If the page sent the price, anyone could change it and pay less. The server knows the prices of the drinks, the size and the toppings, so it computes the price again. The order history and Metabase then show the real price.

Q2: "validate" only checks that our classes match the given tables. "create" would drop and recreate the tables at every start, so the drinks, the customers and the orders of the shop would be lost. We create the tables once with "init.sql", then "validate" keeps the data safe.

Q3: Metabase reads the database directly. With text, a chart shows PAID, NEW, CANCELLED without a decoder; with a number we would show 1, 2, 3 and need a mapping. Text is also stable when we add a status at the end of the enum, a number is not.

Q4: One column must contain one value. "PEARL,PUDDING" contains two, so we cannot filter, join or count on a topping, and the database cannot check that the code exists. A clean design is a "cup_topping" table with "cup_id" and "topping_code", one row per topping. We kept the text because the contract and "init.sql" use it.

Q5: An entity is the database row: JPA annotations and links to other tables. Sent directly, the JSON depends on the tables and can loop (an order contains a customer, which contains orders). A DTO is a small record with only the fields of the contract, so we can change the tables without breaking the frontend.

Q6: None of the classes of project 1 was reused without changes: project 1 was a console app without a database. We kept the ideas and the rules: the money in fen, the promotion rules (student 10%, DUO, big order 15.00) and the enums "CustomerType" and "OrderStatus". We rewrote "Drink", "Cup" and "Order" as JPA entities, moved the prices into "PriceRules" and the promotions into "PromotionCalculator". The console is replaced by the API and the frontend.

Q7: We worked on three branches, "menu" (Eason), "orders" (Akali) and "platform" (Winham), and merged into "master" every day. One owner per file helped most; we agreed the JSON contract first, and everyone pulled before editing. Our worst case was "requests.http": two students changed it in the same week, Git merged it, but a comment became wrong after a change, and we fixed it together. We had no conflict that needed a manual merge.

Q8: If the API is stopped, the menu page shows the red error banner: the browser cannot connect to "localhost:8080". CORS is a browser rule: a page from "localhost:5500" may not read an answer from "localhost:8080" unless the server allows it. Our "CorsConfig" sends "Access-Control-Allow-Origin" for "localhost:5500"; without it, REST Client works but the page fails.

Q9: We changed it but did not rewrite it. It is still the same static pages, the same hash router in "router.js" and the same calls in "api.js"; we added no npm. We restyled the pages with new colors and fonts, a home page with a drink of the day, M and L prices on the menu and a receipt on the counter page, added "js/flavors.js" for the drink colors and the small animations, and kept the history panel and the remove-one-cup button. We did it for the demo, and the contract calls did not change, so the API stayed the same.

Q10: In a company, a reverse proxy (nginx) is in front. It serves the frontend files and sends "/api" to the Spring Boot app, so the browser sees one origin and CORS is not needed, and it does HTTPS. Another way is to copy the frontend into "src/main/resources/static", so Spring serves both.
