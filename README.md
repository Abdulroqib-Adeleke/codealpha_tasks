# Student Grade Tracker

A lightweight, console-based Java application designed to input and manage student grades. It allows users to store student records in memory, calculate class statistics, and generate formatted grade reports.

## Features

* **Add Student Records:** Input student names and scores with built-in validation (scores must be between 0 and 100).
* **View All Students:** Display a tabular list of all current students and their raw scores.
* **Calculate Statistics:** Instantly compute the total number of students, the class average, and identify the highest and lowest scoring students.
* **Summary Report:** Generate a comprehensive report that automatically assigns standard letter grades (A, B, C, D, or F) based on the numerical scores.
* **Remove Students:** Delete specific student records by referencing their index number in the list.

## Prerequisites

* **Java Development Kit (JDK) 21 or higher:** This application uses the `getFirst()` method, which is part of the Sequenced Collections API introduced in Java 21.

## How to Run

1. Save the provided code into a file named `StudentGradeManager.java`.
2. Open your terminal or command prompt and navigate to the folder where you saved the file.
3. Compile the Java code using the `javac` command:
```bash
javac StudentGradeManager.java

```


4. Run the compiled application using the `java` command:
```bash
java StudentGradeManager

```



## Usage

When you launch the program, you will be greeted with an interactive text menu:

```text
----------------- MENU -----------------
1. Add student grade
2. View all students
3. Show statistics (avg / highest / lowest)
4. Display summary report
5. Remove a student
0. Exit

```

Type the number corresponding to the action you wish to perform and press **Enter**. The program will guide you through prompts for any required inputs (like names and scores).

## Grading Scale

When generating the **Summary Report (Option 4)**, the application assigns letter grades based on the following standard scale:

| Score Range | Letter Grade |
| --- | --- |
| 90 - 100 | **A** |
| 80 - 89.99 | **B** |
| 70 - 79.99 | **C** |
| 60 - 69.99 | **D** |
| 0 - 59.99 | **F** |