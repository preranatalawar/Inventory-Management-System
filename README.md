# Inventory-Management-System
 
## Installation Requirements
1. **Java Development Kit (JDK) 11**
2. **MySQL Server 8.0**
3. **Maven**
   
## How to Run the Project

1. **Clone the Project**
   ```bash
   git clone https://github.com/bhavana9635/Inventory-Management-System.git
   cd Inventory-Management-System
   ```

2. **Set Up Database**
   - Open Command Prompt
   - Navigate to MySQL bin directory:
     ```bash
  
   - Connect to MySQL:
     ```bash
     mysql -u root -p
     
   - Enter your root password when prompted
   - Create and set up the database:
     ```sql
   
3. **Configure Database Connection**
   - Open `src/main/resources/application.properties` in a text editor
   - Update these lines with your MySQL credentials:
     ```properties
    
4. **Build and Run the Application**
   - Open Command Prompt in the project directory
   - Build the project:
     ```bash
     mvn clean install
     ```
   - Run the application:
     ```bash
     mvn spring-boot:run
     ```
   - Wait for the application to start (you'll see "Started PossessionManagerApplication" in the console)

5. **Access the Application**
   - Open your web browser
   - Go to: http://localhost:8080
   - You should see the application's home page

## Features
- Possession Management
  - Add, edit, and delete possessions
  - Track possession details (name, serial number, category, location, value, etc.)
  - View possession list and details

- Reminder Management
  - Create reminders for possessions
  - Set reminder dates and descriptions
  - Mark reminders as completed

- Duplicate Detection
  - System automatically detects duplicate possessions based on serial numbers
  - View duplicate possession groups
