# README — Gestion des Étudiants (NetBeans JavaFX Project)

## 📋 Default Login Credentials

| Role          | Email               | Mot de passe |
|---------------|---------------------|--------------|
| Administrateur| admin@school.tn     | admin123     |
| Étudiant 1    | mahmoud@school.tn   | pass123      |
| Étudiant 2    | sara@school.tn      | pass123      |
| Étudiant 3    | ahmed@school.tn     | pass123      |
| Étudiant 4    | nour@school.tn      | pass123      |
| Étudiant 5    | rami@school.tn      | pass123      |

> The SQLite database is created automatically at first launch:  
> `%USERPROFILE%\gestion_etudiants.db`  
> (e.g., `C:\Users\Lenovo\gestion_etudiants.db`)

---

## 🚀 How to Open in NetBeans 17+

1. Launch **Apache NetBeans 17+**
2. Go to **File → Open Project**
3. Navigate to and select the `GestionEtudiants` folder (the one containing `pom.xml`)
4. NetBeans detects it as a **Maven project** — click **Open Project**
5. Wait for Maven to download dependencies (first time may take a few minutes)
6. Right-click project → **Build** to compile

---

## 🔧 How to Link Scene Builder in NetBeans

1. Download **Scene Builder** from: https://gluonhq.com/products/scene-builder/
2. In NetBeans: **Tools → Options → Java → JavaFX**
3. Set the **Scene Builder Home** field to your Scene Builder installation folder  
   e.g., `C:\Program Files\SceneBuilder`
4. Right-click any `.fxml` file in the project → **Open in Scene Builder**

---

## ▶️ How to Run

### From NetBeans
- Right-click project → **Run** (or press `F6`)

### From Terminal / Command Prompt
```bash
cd "c:\Users\Lenovo\Desktop\projet mnii projet\GestionEtudiants"
mvn javafx:run
```

### Clean and Rebuild
```bash
mvn clean javafx:run
```

---

## 🗂️ Project Structure

```
GestionEtudiants/
├── pom.xml                          ← Maven build configuration
└── src/main/
    ├── java/com/gestionetudiants/
    │   ├── MainApp.java             ← Application entry point
    │   ├── models/                  ← Data model classes (POJOs)
    │   │   ├── Utilisateur.java
    │   │   ├── Administrateur.java
    │   │   ├── Etudiant.java
    │   │   ├── Module.java
    │   │   ├── Note.java
    │   │   └── DashboardStats.java
    │   ├── dao/                     ← Database access layer
    │   │   ├── DatabaseConnection.java  ← SQLite singleton + schema + seed
    │   │   ├── EtudiantDAO.java
    │   │   ├── ModuleDAO.java
    │   │   └── NoteDAO.java
    │   ├── controllers/             ← JavaFX FXML controllers
    │   │   ├── LoginController.java
    │   │   ├── AdminController.java
    │   │   ├── DashboardController.java
    │   │   ├── EtudiantsController.java
    │   │   ├── ModulesController.java
    │   │   ├── NotesController.java
    │   │   └── StudentController.java
    │   └── utils/
    │       └── SessionManager.java  ← Singleton session store
    └── resources/com/gestionetudiants/
        ├── fxml/
        │   ├── Login.fxml
        │   ├── Admin.fxml           ← Main layout (sidebar + content area)
        │   ├── Dashboard.fxml       ← Loaded inside Admin content area
        │   ├── Etudiants.fxml
        │   ├── Modules.fxml
        │   ├── Notes.fxml
        │   └── Student.fxml
        └── css/
            └── style.css
```

---

## 🏗️ Architecture Overview

| Layer       | Technologies                      |
|-------------|-----------------------------------|
| View        | JavaFX 17 + FXML (Scene Builder)  |
| Controller  | Java 17 `@FXML` controllers       |
| Model       | Plain Java POJOs                  |
| DAO         | JDBC + SQLite                     |
| Session     | `SessionManager` singleton        |
| Build       | Maven + javafx-maven-plugin       |

---

## ⚙️ Average Calculation (Weighted)

```sql
SELECT SUM(n.valeur * m.coefficient) / SUM(m.coefficient) AS moyenne
FROM notes n
JOIN modules m ON n.id_module = m.id
WHERE n.id_etudiant = ?
```

---

## 🛠️ Troubleshooting

| Problem | Solution |
|---------|----------|
| `ClassNotFoundException: org.sqlite.JDBC` | Run `mvn clean install` to download sqlite-jdbc |
| FXML not found at runtime | Verify resource path starts with `/com/gestionetudiants/fxml/` |
| Scene Builder shows blank FXML | Check `fx:controller` package name is correct |
| DB already has data but is wrong | Delete `%USERPROFILE%\gestion_etudiants.db` and relaunch |
| `mvn javafx:run` fails | Ensure Java 17+ is on `PATH`: `java -version` |
