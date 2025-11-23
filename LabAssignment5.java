import java.io.*;
import java.util.*;

// ==============================
// PERSON (ABSTRACT CLASS)
// ==============================
abstract class Person {
    protected String name;
    protected String email;

    public Person(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public abstract void displayInfo();
}

// ==============================
// STUDENT CLASS (INHERITANCE)
// ==============================
class Student extends Person {
    int rollNo;
    String course;
    double marks;
    String grade;

    public Student(int rollNo, String name, String email, String course, double marks) {
        super(name, email);
        this.rollNo = rollNo;
        this.course = course;
        this.marks = marks;
        calculateGrade();
    }

    public void calculateGrade() {
        if (marks >= 90) grade = "A";
        else if (marks >= 75) grade = "B";
        else if (marks >= 60) grade = "C";
        else grade = "D";
    }

    @Override
    public void displayInfo() {
        System.out.println("Roll No: " + rollNo);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Course: " + course);
        System.out.println("Marks: " + marks);
        System.out.println("Grade: " + grade);
    }

    public String toCSV() {
        return rollNo + "," + name + "," + email + "," + course + "," + marks;
    }

    public static Student fromCSV(String line) {
        String[] p = line.split(",", -1);
        int r = Integer.parseInt(p[0].trim());
        String n = p[1].trim();
        String e = p[2].trim();
        String c = p[3].trim();
        double m = Double.parseDouble(p[4].trim());
        return new Student(r, n, e, c, m);
    }
}

// ==============================
// CUSTOM EXCEPTION
// ==============================
class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String msg) {
        super(msg);
    }
}

// ==============================
// LOADER THREAD
// ==============================
class Loader implements Runnable {
    private String message;

    public Loader(String msg) {
        this.message = msg;
    }

    @Override
    public void run() {
        try {
            System.out.print(message);
            for (int i = 0; i < 4; i++) {
                Thread.sleep(300);
                System.out.print(".");
            }
            System.out.println();
        } catch (InterruptedException e) {
            System.out.println("Loading interrupted.");
        }
    }
}

// ==============================
// FILE HANDLING CLASS
// ==============================
class StudentFileHandler {
    private final File file;

    public StudentFileHandler(String filename) {
        this.file = new File(filename);
    }

    public List<Student> readStudents() {
        List<Student> list = new ArrayList<>();
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    list.add(Student.fromCSV(line));
                }
            }
        } catch (IOException e) {
            System.out.println("Error Reading File");
        }
        return list;
    }

    public void writeStudents(List<Student> students) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (Student s : students) {
                bw.write(s.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error Writing File");
        }
    }
}

// ==============================
// INTERFACE (REQUIRED BY ASSIGNMENT)
// ==============================
interface RecordActions {
    void addStudent();
    void viewAll();
    void searchByName() throws StudentNotFoundException;
    void deleteByName() throws StudentNotFoundException;
    void sortByMarks();
    void saveAndExit();
}

// ==============================
// CONTROLLER (implements interface)
// ==============================
class StudentRecordController implements RecordActions {
    private final ArrayList<Student> students;
    private final StudentFileHandler fileHandler;
    private final Scanner sc;

    public StudentRecordController(String filename, Scanner sc) {
        this.sc = sc;
        this.fileHandler = new StudentFileHandler(filename);
        this.students = new ArrayList<>(fileHandler.readStudents());

        if (!students.isEmpty()) {
            System.out.println("Loaded students from file:");
            for (Student s : students) {
                s.displayInfo();
                System.out.println();
            }
        }
    }

    @Override
    public void addStudent() {
        try {
            System.out.print("Enter Roll No: ");
            int roll = Integer.parseInt(sc.nextLine().trim());

            for (Student s : students) {
                if (s.rollNo == roll) {
                    System.out.println("Duplicate Roll No Not Allowed!");
                    return;
                }
            }

            System.out.print("Enter Name: ");
            String name = sc.nextLine().trim();
            System.out.print("Enter Email: ");
            String email = sc.nextLine().trim();
            System.out.print("Enter Course: ");
            String course = sc.nextLine().trim();
            System.out.print("Enter Marks: ");
            double marks = Double.parseDouble(sc.nextLine().trim());

            if (marks < 0 || marks > 100) {
                System.out.println("Marks must be between 0 and 100!");
                return;
            }

            Thread t = new Thread(new Loader("Saving"));
            t.start();
            t.join();

            students.add(new Student(roll, name, email, course, marks));

        } catch (Exception e) {
            System.out.println("Invalid Input!");
        }
    }

    @Override
    public void viewAll() {
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            System.out.println();
            it.next().displayInfo();
        }
    }

    @Override
    public void searchByName() throws StudentNotFoundException {
        System.out.print("Enter Name to Search: ");
        String q = sc.nextLine().trim().toLowerCase();

        for (Student s : students) {
            if (s.name.toLowerCase().contains(q)) {
                System.out.println("\nStudent Info:");
                s.displayInfo();
                return;
            }
        }
        throw new StudentNotFoundException("Student Not Found.");
    }

    @Override
    public void deleteByName() throws StudentNotFoundException {
        System.out.print("Enter Name to Delete: ");
        String q = sc.nextLine().trim();

        boolean removed = students.removeIf(s -> s.name.equalsIgnoreCase(q));
        if (!removed) throw new StudentNotFoundException("Name not found.");
        System.out.println("Student record deleted.");
    }

    @Override
    public void sortByMarks() {
        students.sort((a, b) -> Double.compare(b.marks, a.marks));

        System.out.println("Sorted Student List by Marks:");
        for (Student s : students) System.out.println("\n" + s.toCSV());
    }

    @Override
    public void saveAndExit() {
        Thread t = new Thread(new Loader("Saving"));
        t.start();
        try { t.join(); } catch (Exception ignored) {}

        fileHandler.writeStudents(students);
        System.out.println("Saved and exiting...");
    }
}

// ==============================
// MAIN CLASS
// ==============================
public class LabAssignment5 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StudentRecordController controller = new StudentRecordController("students.txt", sc);

        while (true) {
            System.out.println("\n===== Capstone Student Menu =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search by Name");
            System.out.println("4. Delete by Name");
            System.out.println("5. Sort by Marks");
            System.out.println("6. Save and Exit");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> controller.addStudent();
                    case "2" -> controller.viewAll();
                    case "3" -> controller.searchByName();
                    case "4" -> controller.deleteByName();
                    case "5" -> controller.sortByMarks();
                    case "6" -> {
                        controller.saveAndExit();
                        sc.close();
                        return;
                    }
                    default -> System.out.println("Invalid Choice!");
                }
            } catch (StudentNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
