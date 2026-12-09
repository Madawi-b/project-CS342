Campus Lost-and-Found Management System
CS342 Project

How to run the project

1. Install MySQL and MySQL Workbench.
2. Open schema.sql in MySQL Workbench and run the whole script.
   It creates the campus_lost_found database with all tables.
3. In the project folder (next to pom.xml), copy db.properties.example
   to a new file named db.properties, and enter your own MySQL
   username and password.
4. Open the project in NetBeans, then Clean and Build, then Run.
   The application starts at the Login screen.
5. Click "Create account" to register a student (QU email ending
   with @qu.edu.sa and a 9-digit student number).

Creating an admin account
Register a normal account first, then run this in MySQL Workbench:
   UPDATE students SET role = 'Admin' WHERE email = 'your_email@qu.edu.sa';
Log in with that account to open the Admin Panel.
