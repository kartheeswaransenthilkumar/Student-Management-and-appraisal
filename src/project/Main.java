package project;

import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;

class Student {
    private String name;
    private int rollNo;
    private ArrayList<Integer> marks;

    public Student(String name, int rollNo) {
        this.name = name;
        this.rollNo = rollNo;
        this.marks = new ArrayList<>();
    }

    public String getName() { return name; }
    public int getRollNo() { return rollNo; }
    public ArrayList<Integer> getMarks() { return marks; }

    public void addMark(int mark) { marks.add(mark); }

    public double getAverageMark() {
        if (marks.isEmpty()) return 0;
        int total = 0;
        for (int m : marks) total += m;
        return total / (double) marks.size();
    }

    public String getAppraisal() {
        double avg = getAverageMark();
        if (avg >= 90) return "Excellent";
        else if (avg >= 75) return "Very Good";
        else if (avg >= 60) return "Good";
        else if (avg >= 40) return "Needs Improvement";
        else return "Poor";
    }

    public void displayInfo() {
        System.out.println("Name: " + name);
        System.out.println("Roll No: " + rollNo);
        System.out.println("Marks: " + marks);
        System.out.printf("Average: %.2f\n", getAverageMark());
        System.out.println("Appraisal: " + getAppraisal());
    }

    public String toDataString() {
        StringBuilder sb = new StringBuilder();
        sb.append(rollNo).append(",").append(name);
        for (int m : marks) sb.append(",").append(m);
        return sb.toString();
    }
}

public class Main {

    private static ArrayList<Student> students = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static final String DATA_DIRECTORY = "student_data";

    public static void main(String[] args) {
        loadStudents();

        boolean running = true;

        while (running) {
            printMenu();

            int choice = getIntInput("Enter choice: ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> addMarks();
                case 3 -> displayRanking();
                case 4 -> displayAppraisal();
                case 5 -> generateReport();
                case 6 -> {
                    saveStudents();
                    System.out.println("All data saved. Exiting...");
                    running = false;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Student Management Appraisal System ---");
        System.out.println("1. Student Management (Add Students)");
        System.out.println("2. Marks and Evaluation (Add Marks)");
        System.out.println("3. Ranking");
        System.out.println("4. Appraisal");
        System.out.println("5. Report Generation");
        System.out.println("6. Exit");
    }

    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (Exception e) {
                System.out.println("Enter a valid numeric value.");
            }
        }
    }

    private static void addStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();

        int rollNo = getIntInput("Enter roll number: ");

        if (findStudentByRollNo(rollNo) != null) {
            System.out.println("Roll number already exists.");
            return;
        }

        students.add(new Student(name, rollNo));
        System.out.println("Student added successfully.");
    }

    private static void addMarks() {
        int rollNo = getIntInput("Enter roll number: ");

        Student s = findStudentByRollNo(rollNo);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        int n = getIntInput("Enter number of subjects: ");
        if (n <= 0) {
            System.out.println("Invalid number of subjects.");
            return;
        }

        for (int i = 1; i <= n; i++) {
            int mark;
            while (true) {
                mark = getIntInput("Enter mark " + i + ": ");
                if (mark >= 0 && mark <= 100) break;
                System.out.println("Marks must be 0–100.");
            }
            s.addMark(mark);
        }

        System.out.println("Marks added.");
    }

    private static void displayRanking() {
        if (students.isEmpty()) {
            System.out.println("No students available.");
            return;
        }

        ArrayList<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparingDouble(Student::getAverageMark).reversed());

        System.out.println("\n--- Rankings ---");
        int rank = 1;
        for (Student s : sorted) {
            System.out.printf("%d. %s (Roll %d) — Avg: %.2f\n",
                    rank++, s.getName(), s.getRollNo(), s.getAverageMark());
        }
    }

    private static void displayAppraisal() {
        int rollNo = getIntInput("Enter roll number: ");

        Student s = findStudentByRollNo(rollNo);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("\n--- Appraisal ---");
        s.displayInfo();
    }

    private static void generateReport() {
        if (students.isEmpty()) {
            System.out.println("No students.");
            return;
        }

        System.out.println("\n--- Summary Report ---");
        for (Student s : students) {
            System.out.printf("Roll: %d | Name: %s | Avg: %.2f | %s\n",
                    s.getRollNo(), s.getName(), s.getAverageMark(), s.getAppraisal());
        }
    }

    private static Student findStudentByRollNo(int rollNo) {
        for (Student s : students)
            if (s.getRollNo() == rollNo)
                return s;
        return null;
    }

    private static void saveStudents() {
        File dir = new File(DATA_DIRECTORY);
        if (!dir.exists()) dir.mkdir();

        for (Student s : students) {
            String fileName = DATA_DIRECTORY + "/" + s.getRollNo() + ".txt";

            try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
                pw.println(s.toDataString());
            } catch (IOException e) {
                System.err.println("Error saving roll " + s.getRollNo());
            }
        }

        System.out.println("Saved to folder: " + DATA_DIRECTORY);
    }

    private static void loadStudents() {
        File dir = new File(DATA_DIRECTORY);

        if (!dir.exists()) {
            System.out.println("No previous data found.");
            return;
        }

        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (!file.getName().endsWith(".txt")) continue;

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {

                String line = br.readLine();
                if (line == null) continue;

                String[] parts = line.split(",");

                int rollNo = Integer.parseInt(parts[0]);
                String name = parts[1];

                Student s = new Student(name, rollNo);

                for (int i = 2; i < parts.length; i++)
                    s.addMark(Integer.parseInt(parts[i]));

                students.add(s);

            } catch (Exception e) {
                System.err.println("Error loading file: " + file.getName());
            }
        }

        System.out.println(students.size() + " student(s) loaded.");
    }
}
