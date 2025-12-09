# Hospital Queue Management System

## Overview
This project is a **console-based Hospital Queue Management System** implemented in Java. It efficiently manages **normal** and **emergency** patients using a combination of **Queue (FIFO)** and **Stack (LIFO)** data structures. The system prioritizes emergency cases, tracks waiting times, and provides an easy-to-use menu for hospital staff to manage patients.

---

## Features
- **Add Patients**: Enter patient details and categorize as normal or emergency.
- **Serve Patients**: Serve emergency patients first (LIFO) and normal patients in arrival order (FIFO).
- **View Queues**: Display current emergency and normal patient lists.
- **Search Patient**: Search for a patient by ID across both emergency and normal lists.
- **Update Patient Info**: Modify patient details such as name, age, or ailment.
- **Remove Patient**: Remove a patient from the system by ID.
- **Statistics**: Show total patients served, average waiting time, and current queue counts.
- **Automatic ID Generation**: Generates unique patient IDs automatically.
- **Timestamp Tracking**: Records the time each patient was added to calculate waiting time.

---

## Data Structures Used
- **Queue (LinkedList)** for normal patients – FIFO (First-In, First-Out)  
- **Stack** for emergency patients – LIFO (Last-In, First-Out)

---

## Requirements
- Java JDK 8 or above
- Command-line interface (CLI) or IDE like Eclipse/IntelliJ

---

## How to Run
1. Save the project as `HospitalQueueApp.java`.
2. Open a terminal or command prompt.
3. Compile the program:

```bash
javac HospitalQueueApp.java
