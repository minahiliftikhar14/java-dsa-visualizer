# Interactive Data Structures & Algorithms (DSA) Visualizer

A comprehensive, desktop-based interactive GUI application built in **Java Swing** and **Java 2D**. This project provides hands-on visual demonstrations of fundamental **Data Structures and Algorithms (DSA)**, including Graphs, Shortest Path Routing, Binary Search Trees, Stacks, and Queues.

---

## Features & DSA Concepts Demonstrated

### 1. Graph Data Structure & Dijkstra's Algorithm
- **Weighted Directed Graph**: Visualizes nodes and directed edges with custom weights.
- **Shortest Path Computation**: Implements **Dijkstra's Algorithm** using a `PriorityQueue` to dynamically highlight the lowest-cost path from source to target nodes.

### 2. Binary Search Tree (BST)
- **Hierarchical Tree Rendering**: Displays a structured BST for stationery items sorted by price.
- **BST Properties**: Demonstrates root selection and left/right subtree logic based on comparative values.

### 3. Stack Data Structure (Shopping Cart)
- **LIFO (Last-In-First-Out)** logic for Push and Pop operations.
- Built-in **Stack Overflow** visual boundary and limit checks (`STACK_LIMIT = 4`).

### 4. Queue Data Structure (Library System)
- **FIFO (First-In-First-Out)** ordering for managing library book issue requests.
- Front-of-queue tracking and automated due-date scheduling.

### 5. Ice Cream Billing Module
- Uses hash mapping (`HashMap`) for dynamic inventory and bill calculation.

---

## Tech Stack & Highlights

- **Language**: Java
- **GUI Engine**: Java Swing & AWT (`Graphics2D`, `RenderingHints`, `BasicStroke`)
- **Core Algorithms**: Dijkstra's Shortest Path Algorithm
- **Data Structures**: `PriorityQueue`, `Queue` (`LinkedList`), `Map` (`HashMap`, `LinkedHashMap`), Graphs, Trees

---

## How to Run

### Prerequisites
- **Java Development Kit (JDK 8 or higher)** installed.

### Execution Steps

1. **Clone the repository**:
   ```bash
   git clone [https://github.com/YOUR_USERNAME/java-dsa-visualizer.git](https://github.com/minahiliftikhar14/java-dsa-visualizer.git)
   cd java-dsa-visualizer
   javac -d bin src/DSAProject.java
   java -cp bin DSAProject
   Developed during Semester 1 | Software Engineering Program, University of Gujrat
