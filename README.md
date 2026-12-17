# Hostel Gate Pass Management System (Core Java CLI)

A beginner-friendly, terminal-based **Hostel Gate Pass Management System** built strictly with Core Java (`java.lang` and `java.io` only) for Windows CMD.

## How to Compile and Run in Windows CMD

1. Open **Command Prompt (CMD)** and navigate to the `src` folder:
   ```cmd
   cd "d:\OOPS PROJECT\src"
   ```
2. Compile all Java files:
   ```cmd
   javac *.java
   ```
3. Run the application:
   - With default arguments (`Hostel-A`, max `10` passes):
     ```cmd
     java GatePassApp
     ```
   - Or with custom command-line arguments (`args[0]` = hostel name, `args[1]` = max pass capacity):
     ```cmd
     java GatePassApp "Hostel-B" 15
     ```

## Syllabus Topic Mapping

| Syllabus Concept | File(s) |
| --- | --- |
| `final` class, `public static final` constants, `private` constructor | [PassStatus.java](src/PassStatus.java) |
| Custom checked exception (`extends Exception`), `throw`, `throws` | [InvalidPassException.java](src/InvalidPassException.java), [GatePass.java](src/GatePass.java), [Warden.java](src/Warden.java) |
| Standard, Marker, Functional interfaces & Interface Inheritance | [Approver.java](src/Approver.java) |
| Abstract classes (`User`, `GatePass`) & `final` methods | [User.java](src/User.java), [GatePass.java](src/GatePass.java) |
| `this`, `super`, Default / Parameterized / Copy constructors | [User.java](src/User.java), [Student.java](src/Student.java), [Warden.java](src/Warden.java), [GatePass.java](src/GatePass.java) |
| `getValue()` & `displayValue()` methods, mathematical operations | [User.java](src/User.java), [Student.java](src/Student.java), [Warden.java](src/Warden.java), [GatePass.java](src/GatePass.java) |
| Single & Multilevel inheritance (`User -> Student -> SeniorStudent`) | [Student.java](src/Student.java) |
| Hierarchical, Multiple (interfaces) & Hybrid inheritance | [Warden.java](src/Warden.java), [Student.java](src/Student.java) |
| Method overloading (`setPassDetails`, `calculateFine`) | [GatePass.java](src/GatePass.java) |
| `String`, `StringBuffer`, `StringBuilder` (`length()`, `capacity()`) | [GatePass.java](src/GatePass.java), [PassFileManager.java](src/PassFileManager.java), [GatePassApp.java](src/GatePassApp.java) |
| `finalize()` & Garbage Collection (`null` + `System.gc()`) | [GatePass.java](src/GatePass.java), [GatePassApp.java](src/GatePassApp.java) |
| File handling (`FileWriter`/`BufferedWriter`, `FileReader`/`BufferedReader`), `synchronized`, `finally`, `ready()` | [PassFileManager.java](src/PassFileManager.java) |
| Multithreading (`Thread`, `Runnable`, `sleep()`, `join()`, `setPriority()`, `isAlive()`) | [AutoSaveThread.java](src/AutoSaveThread.java), [GatePassApp.java](src/GatePassApp.java) |
| Command-line arguments (`args[]`), `BufferedReader` console input, Bubble Sort | [GatePassApp.java](src/GatePassApp.java) |
