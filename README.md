# Salesforce CRUD Management Application
[[Open]](https://salesforce-crud-application-site.onrender.com/)
A full-stack web application built using React.js and Spring Boot that allows users to perform CRUD (Create, Read, Update, Delete) operations on Salesforce standard objects without using the native Salesforce interface.

# 🚀 Features
* Salesforce login using OAuth 2.0 authentication.
* Select Salesforce objects from a dropdown:
        * Account
        * Opportunity
        * Lead
        * Contact
        * Case
* Dynamically display object fields and records.
* Create new Salesforce records.
* View existing records.
* Update existing records.
* Delete records.
* Infinite scrolling with 20 records loaded at a time.
# 🛠️ Tech Stack
* Frontend: React.js, JavaScript, HTML, CSS
* Backend: Java, Spring Boot
* Authentication: Salesforce OAuth 2.0
* Integration: Salesforce REST API
* Build Tool: Maven, Salesforce External Client APP Managager

# ⚙️ Setup Instructions
# <sub> 1. Clone the Repository
* git clone https://github.com/ankit5183/Salesforce_Application_CRUD.git
* cd Salesforce_Application_CRUD;
* git push
# <sub> 2. Run Backend
* cd CRUD
* mvn spring-boot:run
# <sub> 3. Run Frontend
* cd Salesforce-frontend
* npm install
* npm run dev
# <sub> 4. Salesforce Configuration
* Create a Salesforce Developer Account.
* Create and configure a Salesforce External Client App.
* Enable OAuth 2.0 authentication.
* Configure the required callback URL and OAuth scopes.
* Add Salesforce credentials to the backend environment variables.
# 🔐 Authentication
The application uses Salesforce OAuth 2.0 to securely authenticate users and obtain access tokens. The Spring Boot backend uses these tokens to communicate with Salesforce REST APIs.
# 🌐 Deployment
* Deploy on Render
* Configure Environmental variable
* Connect Backend with Frontend
  
👨‍💻 Author
Ankit Kumar
Software Engineer
📌 Java | Spring Boot | React | Python | AWS | SQL | FastAPI
 [Linkedin](www.linkedin.com/in/ankit-kumar-52830922a)
  
