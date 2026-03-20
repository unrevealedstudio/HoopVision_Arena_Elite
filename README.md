# HoopVision_Arena_Elite
HoopVison Arena Elite - Basketball Scoreboard
Project Overview
This is a JavaFX-based basketball scoring and timing system designed to handle high-stakes amateur and professional league games. It features a synchronized dual-clock system, foul tracking, and a robust "Undo" mechanism to ensure data integrity during live operation.

Core OOP Features
Encapsulation: Individual player stats (points, fouls) are managed through private attributes and public methods in the Player class.

Composition: The Team class manages a collection of Player objects, demonstrating a "has-a" relationship.

State Management: The Play class tracks game events, allowing for a stack-based Undo system.

How to Run
IDE: Open the project in IntelliJ IDEA.

SDK: Ensure you are using JDK 17 or higher.

JavaFX: Add the JavaFX library to your project structure and add the following VM options:
--module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml

Main Class: Run HoopVison.java.

Controls
Spacebar: Start / Pause Game Clock.

R Key: Reset Shot Clock to 24 seconds.

Undo Button: Reverses the last logged point or foul
