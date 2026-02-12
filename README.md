🍽️ Recipe Management Web Application
📌 About

This is a full-stack Recipe Management web application built using:

Spring Boot

PostgreSQL

Spring Security + JWT

HTML, CSS, JavaScript (Vanilla JS)

The application allows users to register, log in, create recipes, add ingredients and steps, update recipes, and delete them.

✨ Features

User Registration & Login (JWT Authentication)

Create Recipe

Add Ingredients

Add Cooking Steps

View All Recipes

View My Recipes

Update Recipe

Delete Recipe

🛠 Technologies Used

Java 17+

Spring Boot

Spring Security

Spring Data JPA

PostgreSQL

HTML / CSS / JavaScript

⚙️ How to Run the Application
1️⃣ Clone the Project
git clone <your-repo-url>
cd your-project-folder

2️⃣ Setup PostgreSQL

Make sure PostgreSQL is installed and running.

Create a database:

CREATE DATABASE recipe_app;


Update your application.properties:

spring.datasource.url=jdbc:postgresql://localhost:5432/recipe_app
spring.datasource.username=your_username
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

3️⃣ Run Backend (Spring Boot)

Open the project in IntelliJ IDEA (or any IDE).

Run the main application class:

RecipeApplication.java


Or using terminal:

mvn spring-boot:run


The backend will start at:

http://localhost:8081

4️⃣ Run Frontend

If your frontend is inside the project:

Open:

index.html


Using:

VS Code (Live Server recommended)

Or directly in browser

Make sure your JS file has:

const API_BASE_URL = "http://localhost:8081";

🔐 How to Use

Open index.html

Register a new account

Login

Click “Add Recipe”

Fill in recipe details

Add ingredients

Add steps

Save

You can edit or delete your recipes from the “My Recipes” section.

📌 Notes

JWT token is stored in browser localStorage

All protected endpoints require Bearer token

Only authenticated users can create, update, or delete recipes
