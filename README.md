# Java Quiz Application

A Java Swing quiz application with user registration and login. Users take topic-based multiple-choice quizzes, and the questions, users and results are stored in MySQL through JDBC.

The question bank has 50 MCQs, 10 in each of five topics: Arrays, Loops, Conditional Statements, Functions / Methods, and Object-Oriented Programming Basics.

## Requirements

- JDK 17 or newer
- Maven (IntelliJ IDEA ships with one)
- A running MySQL server (8.x or newer)

## Setup

1. **Start MySQL.** If you don't have MySQL installed, run it with Docker or Podman:
   ```
   docker run -d --name quiz-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=change-me mysql:latest
   ```
2. **Configure the connection.** Copy `db.properties.example` to `db.properties` in the project root and set your MySQL user and password. `db.properties` is git-ignored, so passwords are never committed.
3. **Run the app.**
   - **IntelliJ:** run `com.quizapp.Main`.
   - **Maven:** `mvn compile exec:java`
   - **Jar:** `mvn package`, then `java -jar target/GUIQuizApplication-1.0-SNAPSHOT.jar`

Always run it from the project root, so that `db.properties` and `data/` are found.

On first start, the application:
- creates the database `quiz_app` and the tables `Users`, `Questions` and `QuizResults` (see `src/main/resources/schema.sql`);
- imports the questions from `data/Java_Quiz_Question_Bank.csv`.

Restarting does not create duplicate questions.

### Command-line options

```
--csv <file>      question bank CSV  (default: data/Java_Quiz_Question_Bank.csv)
--config <file>   database settings  (default: db.properties)
```

If the external CSV file is missing, the copy bundled in the jar is used instead. If an argument is unknown, the app shows a warning and starts with the default settings.

## How to use

1. **Register** an account on the *Register* tab, then **log in** on the *Log in* tab.
2. Pick one of the five topics in the **main menu**.
3. Answer the questions one at a time. **Previous** and **Next** move between questions, and your earlier answers are kept.
4. Press **Submit** on the last question (it replaces **Next** there). Unanswered questions count as wrong, and you're asked to confirm first.
5. The **result screen** shows your score, percentage, correct and wrong answers as tiles, next to the result block:
   ```
   Quiz Completed!
   Topic: Loops
   Total Questions: 10
   Correct Answers: 8
   Wrong Answers: 2
   Final Score: 8 / 10
   ```
   The result is saved in `QuizResults`.
6. **Export report** writes a text report with the result and your full history to `reports/`.
7. **My results** shows all your previous attempts.
8. **Log out** goes back to the login screen. **Exit** closes the database connection and quits.

Every screen has a **Use dark theme** / **Use light theme** button at the top right. The app remembers your choice.

## Project structure

```
src/main/java/com/quizapp
├── Main.java               entry point: parses arguments, starts the GUI
├── AppArguments.java       command-line argument parsing
├── AppContext.java         wires together the database, DAOs and services
├── model/                  Question, User, QuizResult
├── db/                     DatabaseConfig (db.properties), DatabaseManager (connect/close, create DB and tables)
├── dao/                    Repository<T,ID>, AbstractDao<T,ID>, RowMapper<R>, UserDao, QuestionDao, QuizResultDao
├── service/                AuthService, PasswordHasher, QuestionImporter, QuizSession, ReportExporter, TxtReportExporter
├── util/                   CSVReader, QuestionNavigator<T>, CollectionUtils, ResultFormatter
└── gui/                    QuizAppFrame, BaseScreen, LoginScreen, MainMenuScreen, QuizScreen, ResultScreen, HistoryScreen,
                            CardPanel, Dialogs, ThemeToggleButton, UiStyle
    └── theme/              PurrimerTheme, PurrimerFonts, PurrimerBlancLaf, PurrimerNoirLaf
```

## Look and feel

The GUI follows the **Purrimer** design system. It is built on [FlatLaf](https://www.formdev.com/flatlaf/), which Maven downloads with the other dependencies.

- **Themes.** Blanc (ink on paper) is the default, and Noir is its dark twin. Each theme's colours are in `src/main/resources/com/quizapp/gui/theme/PurrimerBlancLaf.properties` and `PurrimerNoirLaf.properties`. The shared `FlatLaf.properties` next to them maps those colours onto the Swing components, so no other file contains a colour value.
- **Fonts.** Mona Sans for text, Quicksand for titles, Mona Sans Mono for the result block, and JetBrains Mono for figures. They are bundled under `src/main/resources/fonts/`, each with its SIL Open Font License (`OFL.txt`). Quicksand's authors publish no 600-weight static file, so titles use Quicksand Medium (500).
- **Writing style.** Labels and titles use sentence case, and dialog buttons name what they do ("Submit anyway", "Keep answering") instead of Yes and No. Messages say what happened and what to do next.

## Where each requirement is met

| Requirement | Implementation |
|---|---|
| **Task 1 – GUI (Swing)** | `gui/QuizAppFrame` (one window, CardLayout) |
| Login and registration screen | `gui/LoginScreen` |
| Main menu with five topics and an Exit option | `gui/MainMenuScreen` (topics are loaded from the database) |
| Questions shown one at a time, with Next / Previous | `gui/QuizScreen` + `util/QuestionNavigator<T>` |
| Result screen (correct, wrong, percentage, score) | `gui/ResultScreen` (score tiles, and the result block from `util/ResultFormatter.summary()`, which also goes into the report) |
| **Task 2 – JDBC database** | `db/DatabaseManager` (`connect()` / `close()`) |
| `Users` table | `schema.sql`, `dao/UserDao.save()` (inserts new users) |
| `QuizResults` table | `schema.sql`, `dao/QuizResultDao.save()` (saves completed results), `findByUserId()` |
| **Task 3 – File handling** | `util/CSVReader` reads the CSV; `service/QuestionImporter` stores it in `Questions` in one transaction; `service/TxtReportExporter` writes reports |
| **Task 4 – Exception handling** | see below |
| **Task 5 – Generics** | Generic classes: `QuestionNavigator<T>`, `AbstractDao<T,ID>`. Generic interfaces: `Repository<T,ID>`, `RowMapper<R>`. Generic methods: `CollectionUtils.groupBy()`, `countMatching()` and `requireNonNull()`; `AbstractDao.query()` and `queryOne()`; `BaseScreen.callSafely()` |
| **Task 6 – Answer checking** | `Question.isCorrect()`, `QuizSession.checkAnswer()`, `getScore()` and `finish()` |
| Abstract classes | `dao/AbstractDao`, `gui/BaseScreen` |
| Interfaces | `dao/Repository`, `dao/RowMapper`, `service/ReportExporter` |
| Inheritance and polymorphism | The DAOs extend `AbstractDao` and override `mapRow()`, `tableName()` and `save()`. The screens extend `BaseScreen` and override `onShow()`. `TxtReportExporter` implements `ReportExporter`. |
| Password storage | `service/PasswordHasher` (salted SHA-256, stored in `password_hash`) |

### Exception handling

| Exception | Where |
|---|---|
| `FileNotFoundException` | `CSVReader.loadQuestions()` throws it for a missing question file; `loadQuestionsWithFallback()` catches it and uses the bundled copy |
| `IOException` | reading the CSV (bad rows include their line number), reading `schema.sql`, writing reports (`TxtReportExporter`) |
| `SQLException` | every DAO method (`throws`); `QuestionImporter` rolls back on failure; the startup dialog offers Retry/Exit; `BaseScreen.callSafely()` shows an error dialog |
| `NumberFormatException` | `DatabaseConfig.load()` when `db.port` is not a number |
| `IllegalArgumentException` | invalid program arguments (`AppArguments.parse`), invalid question data (`Question` constructor), registration validation (`AuthService`) |

Where each construct appears:
- `try` / `catch` / `finally`: `QuestionImporter.importQuestions()` (finally restores auto-commit), `DatabaseManager.close()`, and `QuizAppFrame.exitApplication()`.
- `try`-with-resources: every `PreparedStatement`, `ResultSet` and file stream.
- `throw` / `throws`: the DAOs, `CSVReader` and `DatabaseConfig`.

The GUI catches errors and shows them in dialogs, so the application never terminates unexpectedly.
