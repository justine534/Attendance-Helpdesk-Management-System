
import java.io.*;
import java.util.*;

/*
 * Attendance and HelpDesk Management System — BSIT 1A - CC 202
 * Mari Kimnee R. Custodio
 * Ylle Gabrielle Villavert
 * Mark Justine Balanay
 * Gio Amatac
 * Ismael Jalbuena
 * Console-based Java project using CSV-style text files.


 * IMPORTANT:
 * This is a prototype. The sample login system is not suitable
 * for real university records or real-world deployment.
 * 
 * Student accounts
Student number
20240001
20240002
20240003


Faculty account
- ID: F001
- Password: faculty123

Admin account
- ID: A001
- Password: admin123
 */
public class AttendanceHelpDeskSystem {

    private static final Scanner input = new Scanner(System.in);
    private static final String DATA_FOLDER = "data";

    private static final String STUDENTS_FILE = DATA_FOLDER + "/students.csv";
    private static final String FACULTY_FILE = DATA_FOLDER + "/faculty.csv";
    private static final String ADMINS_FILE = DATA_FOLDER + "/admins.csv";
    private static final String SESSIONS_FILE = DATA_FOLDER + "/sessions.csv";
    private static final String ATTENDANCE_FILE = DATA_FOLDER + "/attendance.csv";
    private static final String TICKETS_FILE = DATA_FOLDER + "/tickets.csv";

    public static void main(String[] args) {
        createDataFolder();
        initializeFiles();

        System.out.println("==============================================");
        System.out.println("   ATTENDANCE AND HELPDESK MANAGEMENT SYSTEM");
        System.out.println("                 BSIT 1A - CC 202");
        System.out.println("==============================================");

        boolean running = true;

        while (running) {
            System.out.println("\nMAIN MENU");
            System.out.println("[1] Student");
            System.out.println("[2] Faculty");
            System.out.println("[3] Admin");
            System.out.println("[0] Exit");

            int choice = readInt("Choose your role: ");

            switch (choice) {
                case 1:
                    studentLogin();
                    break;
                case 2:
                    facultyLogin();
                    break;
                case 3:
                    adminLogin();
                    break;
                case 0:
                    running = false;
                    System.out.println("Thank you for using the system!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // FILE SETUP

    private static void createDataFolder() {
        File folder = new File(DATA_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    private static void initializeFiles() {
        createFileIfMissing(STUDENTS_FILE,
                "studentNumber|firstName|lastName|course|yearLevel");
        createFileIfMissing(FACULTY_FILE,
                "facultyId|firstName|lastName|password");
        createFileIfMissing(ADMINS_FILE,
                "adminId|firstName|lastName|password");
        createFileIfMissing(SESSIONS_FILE,
                "sessionCode|subject|facultyId|date");
        createFileIfMissing(ATTENDANCE_FILE,
                "attendanceId|sessionCode|studentNumber|status");
        createFileIfMissing(TICKETS_FILE,
                "ticketId|studentNumber|category|description|assignedTo|status");

       
        if (readDataLines(STUDENTS_FILE).isEmpty()) {
            List<String> sampleStudents = new ArrayList<String>();
            sampleStudents.add("20240001|Alex|Santos|BSIT|1");
            sampleStudents.add("20240002|Jamie|Cruz|BSIT|1");
            sampleStudents.add("20240003|Taylor|Reyes|BSIT|1");
            writeDataLines(STUDENTS_FILE, sampleStudents);
        }

        if (readDataLines(FACULTY_FILE).isEmpty()) {
            List<String> sampleFaculty = new ArrayList<String>();
            sampleFaculty.add("F001|Morgan|Teacher|faculty123");
            writeDataLines(FACULTY_FILE, sampleFaculty);
        }

        if (readDataLines(ADMINS_FILE).isEmpty()) {
            List<String> sampleAdmins = new ArrayList<String>();
            sampleAdmins.add("A001|Casey|Admin|admin123");
            writeDataLines(ADMINS_FILE, sampleAdmins);
            
        // Initialize sample attendance sessions
        if (readDataLines(SESSIONS_FILE).isEmpty()) {
            List<String> sampleSessions = new ArrayList<String>();

            sampleSessions.add("CC201-1207|CC 201|F001|2026-12-07");
            sampleSessions.add("CC202-1207|CC 202|F001|2026-12-07");
            sampleSessions.add("CIT201-1207|CIT 201|F001|2026-12-07");

            writeDataLines(SESSIONS_FILE, sampleSessions);
        }

        }
    }

    private static void createFileIfMissing(String fileName, String header) {
        File file = new File(fileName);
        if (!file.exists()) {
            try {
                PrintWriter writer = new PrintWriter(new FileWriter(file));
                writer.println(header);
                writer.close();
            } catch (IOException e) {
                System.out.println("Could not create file: " + fileName);
            }
        }
    }

    private static List<String> readDataLines(String fileName) {
        List<String> lines = new ArrayList<String>();

        try {
            BufferedReader reader = new BufferedReader(new FileReader(fileName));
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false; 
                } else if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }

            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading " + fileName);
        }

        return lines;
    }

    private static void writeDataLines(String fileName, List<String> lines) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(fileName));
            writer.println(getHeader(fileName));

            for (String line : lines) {
                writer.println(line);
            }

            writer.close();
        } catch (IOException e) {
            System.out.println("Error saving " + fileName);
        }
    }

    private static String getHeader(String fileName) {
        if (fileName.equals(STUDENTS_FILE)) {
            return "studentNumber|firstName|lastName|course|yearLevel";
        }
        if (fileName.equals(FACULTY_FILE)) {
            return "facultyId|firstName|lastName|password";
        }
        if (fileName.equals(ADMINS_FILE)) {
            return "adminId|firstName|lastName|password";
        }
        if (fileName.equals(SESSIONS_FILE)) {
            return "sessionCode|subject|facultyId|date";
        }
        if (fileName.equals(ATTENDANCE_FILE)) {
            return "attendanceId|sessionCode|studentNumber|status";
        }
        return "ticketId|studentNumber|category|description|assignedTo|status";
    }

    private static String[] split(String line) {
        return line.split("\\|", -1);
    }

    private static String clean(String value) {
        // Prevent the file separator from breaking the record format.
        return value.trim().replace("|", "/").replace("\n", " ");
    }

    // INPUT HELPERS
    
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return clean(input.nextLine());
    }

    private static String readRequiredText(String prompt) {
        while (true) {
            String value = readText(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static boolean confirm(String prompt) {
        String answer = readText(prompt + " (Y/N): ");
        return answer.equalsIgnoreCase("Y");
    }

    private static String today() {
        return java.time.LocalDate.now().toString();
    }

    // STUDENT LOGIN AND MENU

    private static void studentLogin() {
        String studentNumber = readRequiredText("\nEnter student number: ");
        Student student = findStudent(studentNumber);

        if (student == null) {
            System.out.println("Student record not found.");
            return;
        }

        System.out.println("\nWelcome, " + student.firstName + " " + student.lastName + "!");

        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\nSTUDENT MENU");
            System.out.println("[1] Record attendance");
            System.out.println("[2] View my attendance");
            System.out.println("[3] Submit a HelpDesk ticket");
            System.out.println("[4] View my tickets");
            System.out.println("[0] Log out");

            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    studentRecordAttendance(studentNumber);
                    break;
                case 2:
                    viewStudentAttendance(studentNumber);
                    break;
                case 3:
                    submitTicket(studentNumber);
                    break;
                case 4:
                    viewStudentTickets(studentNumber);
                    break;
                case 0:
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void studentRecordAttendance(String studentNumber) {
        String code = readRequiredText("\nEnter the class session code: ");
        Session session = findSession(code);

        if (session == null) {
            System.out.println("Session not found. Check the code with your faculty member.");
            return;
        }

        List<String> records = readDataLines(ATTENDANCE_FILE);

        for (String line : records) {
            String[] data = split(line);
            if (data.length >= 4
                    && data[1].equalsIgnoreCase(code)
                    && data[2].equals(studentNumber)) {
                System.out.println("You have already recorded attendance for this session.");
                return;
            }
        }

        String attendanceId = nextId(records, "AT-", 0);
        records.add(attendanceId + "|" + code + "|" + studentNumber + "|PRESENT");
        writeDataLines(ATTENDANCE_FILE, records);

        System.out.println("Attendance recorded successfully!");
    }

    private static void viewStudentAttendance(String studentNumber) {
        List<String> records = readDataLines(ATTENDANCE_FILE);
        boolean found = false;

        System.out.println("\nMY ATTENDANCE");
        System.out.printf("%-12s %-15s %-12s%n", "ID", "SESSION CODE", "STATUS");

        for (String line : records) {
            String[] data = split(line);
            if (data.length >= 4 && data[2].equals(studentNumber)) {
                System.out.printf("%-12s %-15s %-12s%n", data[0], data[1], data[3]);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No attendance records found.");
        }
    }

    private static void submitTicket(String studentNumber) {
        System.out.println("\nHELPDESK CATEGORIES");
        System.out.println("[1] Attendance concern");
        System.out.println("[2] Technical concern");
        System.out.println("[3] Facilities concern");
        System.out.println("[4] Other concern");

        int choice = readInt("Choose category: ");
        String category;
        String assignedTo;

        switch (choice) {
            case 1:
                category = "Attendance";
                assignedTo = "FACULTY";
                break;
            case 2:
                category = "Technical";
                assignedTo = "ADMIN";
                break;
            case 3:
                category = "Facilities";
                assignedTo = "ADMIN";
                break;
            case 4:
                category = "Other";
                assignedTo = "ADMIN";
                break;
            default:
                System.out.println("Invalid category.");
                return;
        }

        String description = readRequiredText("Describe your concern: ");
        List<String> tickets = readDataLines(TICKETS_FILE);
        String ticketId = nextId(tickets, "HD-", 0);

        tickets.add(ticketId + "|" + studentNumber + "|" + category + "|"
                + description + "|" + assignedTo + "|PENDING");
        writeDataLines(TICKETS_FILE, tickets);

        System.out.println("Ticket submitted successfully!");
        System.out.println("Your ticket ID is: " + ticketId);
        System.out.println("Assigned to: " + assignedTo);
    }

    private static void viewStudentTickets(String studentNumber) {
        List<String> tickets = readDataLines(TICKETS_FILE);
        boolean found = false;

        System.out.println("\nMY HELPDESK TICKETS");
        for (String line : tickets) {
            String[] data = split(line);
            if (data.length >= 6 && data[1].equals(studentNumber)) {
                printTicket(data);
                found = true;
            }
        }

        if (!found) {
            System.out.println("You have not submitted any tickets.");
        }
    }

    // FACULTY LOGIN AND MENU
   
    private static void facultyLogin() {
        String id = readRequiredText("\nFaculty ID: ");
        String password = readRequiredText("Password: ");
        String[] faculty = findAccount(FACULTY_FILE, id, password);

        if (faculty == null) {
            System.out.println("Invalid faculty ID or password.");
            return;
        }

        System.out.println("\nWelcome, " + faculty[1] + " " + faculty[2] + "!");

        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\nFACULTY MENU");
            System.out.println("[1] Create attendance session");
            System.out.println("[2] View attendance records");
            System.out.println("[3] Update attendance record");
            System.out.println("[4] Delete attendance record");
            System.out.println("[5] View attendance tickets");
            System.out.println("[6] Update ticket status");
            System.out.println("[0] Log out");

            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    createSession(id);
                    break;
                case 2:
                    viewAllAttendance();
                    break;
                case 3:
                    updateAttendance();
                    break;
                case 4:
                    deleteAttendance();
                    break;
                case 5:
                    viewTicketsByAssignment("FACULTY");
                    break;
                case 6:
                    updateTicketStatus("FACULTY");
                    break;
                case 0:
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void createSession(String facultyId) {
        String code = readRequiredText("\nEnter a unique session code: ");

        if (findSession(code) != null) {
            System.out.println("That session code already exists.");
            return;
        }

        String subject = readRequiredText("Enter subject/class name: ");
        String date = readText("Enter date (YYYY-MM-DD), or press Enter for today: ");

        if (date.isEmpty()) {
            date = today();
        }

        List<String> sessions = readDataLines(SESSIONS_FILE);
        sessions.add(code + "|" + subject + "|" + facultyId + "|" + date);
        writeDataLines(SESSIONS_FILE, sessions);

        System.out.println("Attendance session created!");
        System.out.println("Share this session code with your students: " + code);
    }

    private static void viewAllAttendance() {
        List<String> records = readDataLines(ATTENDANCE_FILE);

        System.out.println("\nALL ATTENDANCE RECORDS");
        System.out.printf("%-12s %-15s %-15s %-12s%n",
                "ID", "SESSION", "STUDENT NO.", "STATUS");

        if (records.isEmpty()) {
            System.out.println("No attendance records found.");
            return;
        }

        for (String line : records) {
            String[] data = split(line);
            if (data.length >= 4) {
                System.out.printf("%-12s %-15s %-15s %-12s%n",
                        data[0], data[1], data[2], data[3]);
            }
        }
    }

    private static void updateAttendance() {
        List<String> records = readDataLines(ATTENDANCE_FILE);
        String id = readRequiredText("\nEnter attendance ID to update: ");
        boolean found = false;

        for (int i = 0; i < records.size(); i++) {
            String[] data = split(records.get(i));

            if (data.length >= 4 && data[0].equalsIgnoreCase(id)) {
                System.out.println("Current status: " + data[3]);
                System.out.println("[1] PRESENT");
                System.out.println("[2] ABSENT");
                System.out.println("[3] LATE");

                int choice = readInt("Choose new status: ");
                String status;

                if (choice == 1) {
                    status = "PRESENT";
                } else if (choice == 2) {
                    status = "ABSENT";
                } else if (choice == 3) {
                    status = "LATE";
                } else {
                    System.out.println("Invalid status.");
                    return;
                }

                data[3] = status;
                records.set(i, join(data));
                writeDataLines(ATTENDANCE_FILE, records);
                System.out.println("Attendance updated successfully.");
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("Attendance ID not found.");
        }
    }

    private static void deleteAttendance() {
        List<String> records = readDataLines(ATTENDANCE_FILE);
        String id = readRequiredText("\nEnter attendance ID to delete: ");

        for (int i = 0; i < records.size(); i++) {
            String[] data = split(records.get(i));

            if (data.length >= 4 && data[0].equalsIgnoreCase(id)) {
                if (confirm("Are you sure you want to delete this attendance record?")) {
                    records.remove(i);
                    writeDataLines(ATTENDANCE_FILE, records);
                    System.out.println("Attendance record deleted.");
                } else {
                    System.out.println("Deletion cancelled.");
                }
                return;
            }
        }

        System.out.println("Attendance ID not found.");
    }

    // ADMIN LOGIN AND MENU
   
    private static void adminLogin() {
        String id = readRequiredText("\nAdmin ID: ");
        String password = readRequiredText("Password: ");
        String[] admin = findAccount(ADMINS_FILE, id, password);

        if (admin == null) {
            System.out.println("Invalid admin ID or password.");
            return;
        }

        System.out.println("\nWelcome, " + admin[1] + " " + admin[2] + "!");

        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\nADMIN MENU");
            System.out.println("[1] Add student");
            System.out.println("[2] View students");
            System.out.println("[3] Update student");
            System.out.println("[4] Delete student");
            System.out.println("[5] View all attendance");
            System.out.println("[6] View all HelpDesk tickets");
            System.out.println("[7] Update ticket status");
            System.out.println("[8] Delete ticket");
            System.out.println("[0] Log out");

            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    viewStudents();
                    break;
                case 3:
                    updateStudent();
                    break;
                case 4:
                    deleteStudent();
                    break;
                case 5:
                    viewAllAttendance();
                    break;
                case 6:
                    viewAllTickets();
                    break;
                case 7:
                    updateTicketStatus("ADMIN");
                    break;
                case 8:
                    deleteTicket();
                    break;
                case 0:
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void addStudent() {
        List<String> students = readDataLines(STUDENTS_FILE);

        String number = readRequiredText("\nStudent number: ");
        if (findStudent(number) != null) {
            System.out.println("A student with that number already exists.");
            return;
        }

        String firstName = readRequiredText("First name: ");
        String lastName = readRequiredText("Last name: ");
        String course = readRequiredText("Course: ");
        String year = readRequiredText("Year level: ");

        students.add(number + "|" + firstName + "|" + lastName + "|" + course + "|" + year);
        writeDataLines(STUDENTS_FILE, students);

        System.out.println("Student added successfully.");
    }

    private static void viewStudents() {
        List<String> students = readDataLines(STUDENTS_FILE);

        System.out.println("\nSTUDENT RECORDS");
        System.out.printf("%-15s %-15s %-15s %-12s %-10s%n",
                "STUDENT NO.", "FIRST NAME", "LAST NAME", "COURSE", "YEAR");

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        for (String line : students) {
            String[] data = split(line);
            if (data.length >= 5) {
                System.out.printf("%-15s %-15s %-15s %-12s %-10s%n",
                        data[0], data[1], data[2], data[3], data[4]);
            }
        }
    }

    private static void updateStudent() {
        List<String> students = readDataLines(STUDENTS_FILE);
        String number = readRequiredText("\nEnter student number to update: ");

        for (int i = 0; i < students.size(); i++) {
            String[] data = split(students.get(i));

            if (data.length >= 5 && data[0].equals(number)) {
                System.out.println("Leave a field blank to keep its current value.");

                String firstName = readText("First name (" + data[1] + "): ");
                String lastName = readText("Last name (" + data[2] + "): ");
                String course = readText("Course (" + data[3] + "): ");
                String year = readText("Year level (" + data[4] + "): ");

                if (!firstName.isEmpty()) {
                    data[1] = firstName;
                }
                if (!lastName.isEmpty()) {
                    data[2] = lastName;
                }
                if (!course.isEmpty()) {
                    data[3] = course;
                }
                if (!year.isEmpty()) {
                    data[4] = year;
                }

                students.set(i, join(data));
                writeDataLines(STUDENTS_FILE, students);
                System.out.println("Student record updated.");
                return;
            }
        }

        System.out.println("Student not found.");
    }

    private static void deleteStudent() {
        List<String> students = readDataLines(STUDENTS_FILE);
        String number = readRequiredText("\nEnter student number to delete: ");

        for (int i = 0; i < students.size(); i++) {
            String[] data = split(students.get(i));

            if (data.length >= 5 && data[0].equals(number)) {
                if (!confirm("Delete this student record?")) {
                    System.out.println("Deletion cancelled.");
                    return;
                }

                students.remove(i);
                writeDataLines(STUDENTS_FILE, students);
                System.out.println("Student record deleted.");
                System.out.println("Note: Related attendance and ticket history were kept.");
                return;
            }
        }

        System.out.println("Student not found.");
    }

    // ---------------------------------------------------------
    // HELPDESK TICKET MANAGEMENT
    // ---------------------------------------------------------
    private static void viewAllTickets() {
        List<String> tickets = readDataLines(TICKETS_FILE);

        System.out.println("\nALL HELPDESK TICKETS");

        if (tickets.isEmpty()) {
            System.out.println("No tickets found.");
            return;
        }

        for (String line : tickets) {
            String[] data = split(line);
            if (data.length >= 6) {
                printTicket(data);
            }
        }
    }

    private static void viewTicketsByAssignment(String assignment) {
        List<String> tickets = readDataLines(TICKETS_FILE);
        boolean found = false;

        System.out.println("\nTICKETS ASSIGNED TO " + assignment);

        for (String line : tickets) {
            String[] data = split(line);
            if (data.length >= 6 && data[4].equalsIgnoreCase(assignment)) {
                printTicket(data);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No tickets found for this category.");
        }
    }

    private static void updateTicketStatus(String allowedAssignment) {
        List<String> tickets = readDataLines(TICKETS_FILE);
        String id = readRequiredText("\nEnter ticket ID: ");

        for (int i = 0; i < tickets.size(); i++) {
            String[] data = split(tickets.get(i));

            if (data.length >= 6 && data[0].equalsIgnoreCase(id)) {
                if (!allowedAssignment.equals("ADMIN")
                        && !data[4].equalsIgnoreCase(allowedAssignment)) {
                    continue;
                }

                System.out.println("Current status: " + data[5]);
                System.out.println("[1] PENDING");
                System.out.println("[2] IN PROGRESS");
                System.out.println("[3] RESOLVED");

                int choice = readInt("Choose new status: ");
                String status;

                if (choice == 1) {
                    status = "PENDING";
                } else if (choice == 2) {
                    status = "IN PROGRESS";
                } else if (choice == 3) {
                    status = "RESOLVED";
                } else {
                    System.out.println("Invalid status.");
                    return;
                }

                data[5] = status;
                tickets.set(i, join(data));
                writeDataLines(TICKETS_FILE, tickets);
                System.out.println("Ticket status updated.");
                return;
            }
        }

        System.out.println("Ticket not found or you are not assigned to it.");
    }

    private static void deleteTicket() {
        List<String> tickets = readDataLines(TICKETS_FILE);
        String id = readRequiredText("\nEnter ticket ID to delete: ");

        for (int i = 0; i < tickets.size(); i++) {
            String[] data = split(tickets.get(i));

            if (data.length >= 6 && data[0].equalsIgnoreCase(id)) {
                if (confirm("Are you sure you want to delete this ticket?")) {
                    tickets.remove(i);
                    writeDataLines(TICKETS_FILE, tickets);
                    System.out.println("Ticket deleted.");
                } else {
                    System.out.println("Deletion cancelled.");
                }
                return;
            }
        }

        System.out.println("Ticket not found.");
    }

    private static void printTicket(String[] data) {
        System.out.println("----------------------------------------------");
        System.out.println("Ticket ID : " + data[0]);
        System.out.println("Student   : " + data[1]);
        System.out.println("Category  : " + data[2]);
        System.out.println("Concern   : " + data[3]);
        System.out.println("Assigned  : " + data[4]);
        System.out.println("Status    : " + data[5]);
        System.out.println("----------------------------------------------");
    }

    // ---------------------------------------------------------
    // SEARCH AND ID HELPERS
    // ---------------------------------------------------------
    private static Student findStudent(String studentNumber) {
        List<String> students = readDataLines(STUDENTS_FILE);

        for (String line : students) {
            String[] data = split(line);
            if (data.length >= 5 && data[0].equals(studentNumber)) {
                return new Student(data[0], data[1], data[2], data[3], data[4]);
            }
        }

        return null;
    }

    private static Session findSession(String code) {
        List<String> sessions = readDataLines(SESSIONS_FILE);

        for (String line : sessions) {
            String[] data = split(line);
            if (data.length >= 4 && data[0].equalsIgnoreCase(code)) {
                return new Session(data[0], data[1], data[2], data[3]);
            }
        }

        return null;
    }

    private static String[] findAccount(String fileName, String id, String password) {
        List<String> accounts = readDataLines(fileName);

        for (String line : accounts) {
            String[] data = split(line);
            if (data.length >= 4
                    && data[0].equalsIgnoreCase(id)
                    && data[3].equals(password)) {
                return data;
            }
        }

        return null;
    }

    private static String nextId(List<String> records, String prefix, int position) {
        int highest = 1000;

        for (String line : records) {
            String[] data = split(line);

            if (data.length > position && data[position].startsWith(prefix)) {
                try {
                    int number = Integer.parseInt(data[position].substring(prefix.length()));
                    if (number > highest) {
                        highest = number;
                    }
                } catch (NumberFormatException e) {
                   
                }
            }
        }

        return prefix + (highest + 1);
    }

    private static String join(String[] data) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < data.length; i++) {
            if (i > 0) {
                result.append("|");
            }
            result.append(clean(data[i]));
        }

        return result.toString();
    }

    // ---------------------------------------------------------
    // SIMPLE RECORD CLASSES
    // ---------------------------------------------------------
    private static class Student {

        String studentNumber;
        String firstName;
        String lastName;
        String course;
        String yearLevel;

        Student(String studentNumber, String firstName, String lastName,
                String course, String yearLevel) {
            this.studentNumber = studentNumber;
            this.firstName = firstName;
            this.lastName = lastName;
            this.course = course;
            this.yearLevel = yearLevel;
        }
    }

    private static class Session {

        String code;
        String subject;
        String facultyId;
        String date;

        Session(String code, String subject, String facultyId, String date) {
            this.code = code;
            this.subject = subject;
            this.facultyId = facultyId;
            this.date = date;
        }
    }
}
