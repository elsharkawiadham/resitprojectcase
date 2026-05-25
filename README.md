# Patient Data Analysis System

## Project Overview

This project is a Java-based system developed for academic purposes.  
It allows users to load, manage, and analyze patient medical data from CSV files.

The system enables users to:
- View patient records  
- Analyze measurements  
- Detect trends in data  
- Identify invalid or incomplete data  

## Features

- Load data from CSV files into a SQLite database  
- Display list of patients  
- Search patient by ID  
- Filter valid patients only  
- Detect and block invalid patient data  
- Show measurements over time  
- Perform trend detection (increasing, decreasing, stable)  
- Provide statistical analysis:
  - Average  
  - Minimum  
  - Maximum  

## Technologies Used

- Java (Object-Oriented Programming)  
- SQLite (Database)  
- JDBC  
- Git and GitHub  
- CSV files

## How to Run

1. Install and unzip the folder

2. Open the folder inside the terminal

3. Compile the project and run:(Mac)

```bash
find src -name "*.java" | xargs javac -cp "lib/*" -d bin
java -cp "bin:lib/*" app.Main
```

3. Compile the project and run :(Windows/linux)

```bash
javac -cp "lib/*" -d bin (Get-ChildItem -Recurse src/*.java); java -cp "bin;lib/*" app.Main

chcp 65001; javac -cp "lib/*" -d bin (Get-ChildItem -Recurse src\*.java); java -cp "bin;lib/*" app.Main
 ```
4.	Run the application:(Works for Mac,Linux)

## Team Roles
	•	Adham – Team leader, implementation, report
	•	Mirko – Database management
	•	Justice – Code review and validation
	•	Jacy – Documentation and weekly reports

## Academic Context

This project was developed as part of a Software Engineering course.
The objective was to apply object-oriented programming, database integration, and data analysis in a practical system.

## Conclusion

The system demonstrates how patient data can be processed, validated, and analyzed using a structured approach.
It provides a solid foundation for future extensions such as graphical interfaces and advanced analytics and mathine learning tools.
