import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.nio.file.*;

/*
 * ATTENDANCE AND HELPDESK MANAGEMENT SYSTEM
 * BSIT 1A - CC 202 | Computer Programming I
 *
 * Console-based Java project using local pipe-delimited text files.
 * All people, accounts, subjects, classes, and records in this project
 * are fictional sample data created for classroom demonstration.
 *
 * This is an academic prototype, not an official university system.
 */

public class AttendanceHelpDeskSystem {
    private static final Scanner input = new Scanner(System.in);
    private static final String DATA_DIR = "data";

    private static final String STUDENTS = DATA_DIR + "/students.txt";
    private static final String FACULTY = DATA_DIR + "/faculty.txt";
    private static final String ADMINS = DATA_DIR + "/admins.txt";
    private static final String SESSIONS = DATA_DIR + "/sessions.txt";
    private static final String ATTENDANCE = DATA_DIR + "/attendance.txt";
    private static final String TICKETS = DATA_DIR + "/tickets.txt";

    private static final String STUDENT_HEADER = "studentNumber|firstName|lastName|course|yearLevel|section|password";
    private static final String FACULTY_HEADER = "facultyId|firstName|lastName|department|password";
    private static final String ADMIN_HEADER = "adminId|firstName|lastName|office|password";
    private static final String SESSION_HEADER = "sessionCode|subjectCode|subjectName|facultyId|section|classDate";
    private static final String ATTENDANCE_HEADER = "attendanceId|sessionCode|studentNumber|status|recordedAt";
    private static final String TICKET_HEADER = "ticketId|studentNumber|category|description|assignedTo|status|createdAt";

    public static void main(String[] args) {
        if (!setupData()) {
            System.out.println("The system could not prepare its data files. Check folder permissions.");
            return;
        }

        System.out.println("==========================================================");
        System.out.println("       ATTENDANCE AND HELPDESK MANAGEMENT SYSTEM");
        System.out.println("                    BSIT 1A - CC 202");
        System.out.println("==========================================================");
        System.out.println("Academic demonstration system | Fictional sample records only");

        boolean running = true;
        while (running) {
            System.out.println("\nMAIN MENU");
            System.out.println("[1] Student");
            System.out.println("[2] Faculty");
            System.out.println("[3] Admin");
            System.out.println("[0] Exit");
            int choice = readInt("Choose your role: ");

            switch (choice) {
                case 1: studentLogin(); break;
                case 2: facultyLogin(); break;
                case 3: adminLogin(); break;
                case 0:
                    running = false;
                    System.out.println("Thank you for using the system.");
                    break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // --------------------------- FILE SETUP ---------------------------

    private static boolean setupData() {
        File folder = new File(DATA_DIR);
        if (!folder.exists() && !folder.mkdirs()) return false;

        try {
            createFile(STUDENTS, STUDENT_HEADER);
            createFile(FACULTY, FACULTY_HEADER);
            createFile(ADMINS, ADMIN_HEADER);
            createFile(SESSIONS, SESSION_HEADER);
            createFile(ATTENDANCE, ATTENDANCE_HEADER);
            createFile(TICKETS, TICKET_HEADER);

            seedStudents();
            seedFaculty();
            seedAdmins();
            seedSessions();
            return true;
        } catch (IOException e) {
            System.out.println("Data setup error: " + e.getMessage());
            return false;
        }
    }

    private static void createFile(String path, String header) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
                out.println(header);
            }
        } else if (file.length() == 0) {
            try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
                out.println(header);
            }
        }
    }

    private static List<String> readRecords(String path) {
        List<String> records = new ArrayList<String>();
        File file = new File(path);
        if (!file.exists()) {
            System.out.println("Missing data file: " + path);
            return records;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) { first = false; continue; }
                if (!line.trim().isEmpty()) records.add(line);
            }
        } catch (IOException e) {
            System.out.println("Could not read " + path + ": " + e.getMessage());
        }
        return records;
    }

    private static boolean saveRecords(String path, String header, List<String> records) {
        File target = new File(path);
        File temp = new File(path + ".tmp");
        try (PrintWriter out = new PrintWriter(new FileWriter(temp))) {
            out.println(header);
            for (String record : records) out.println(record);
            if (out.checkError()) throw new IOException("Could not write all records.");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
            temp.delete();
            return false;
        }
        try {
            try {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            System.out.println("Could not finish saving " + path + ": " + e.getMessage());
            temp.delete();
            return false;
        }
    }

    private static String[] fields(String line) {
        return line.split("\\|", -1);
    }

    private static String clean(String value) {
        if (value == null) return "";
        return value.trim().replace("|", "/").replace("\n", " ").replace("\r", " ");
    }

    private static String pack(String... values) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) result.append("|");
            result.append(clean(values[i]));
        }
        return result.toString();
    }

    private static String today() {
        return LocalDate.now().toString();
    }

    private static void seedStudents() throws IOException {
        List<String> rows = readRecords(STUDENTS);
        if (!rows.isEmpty()) return;
        String[][] people = {
            {"Aiden","Santos"},{"Althea","Reyes"},{"Amara","Cruz"},{"Andrea","Villanueva"},{"Angelo","Garcia"},
            {"Arielle","Mendoza"},{"Beatrice","Flores"},{"Benjamin","Ramos"},{"Bianca","Torres"},{"Caleb","Bautista"},
            {"Camille","Navarro"},{"Carlos","Dela Cruz"},{"Chloe","Rivera"},{"Christian","Aquino"},{"Clarisse","Castillo"},
            {"Daniel","Gonzales"},{"Danica","Fernandez"},{"David","Lopez"},{"Diana","Morales"},{"Dominic","Perez"},
            {"Elijah","Diaz"},{"Ella","Castro"},{"Emmanuel","Mercado"},{"Erika","Pascual"},{"Ethan","Valdez"},
            {"Faith","Salazar"},{"Gabriel","Aguilar"},{"Hannah","Santiago"},{"Isaac","Domingo"},{"Isabelle","Soriano"},
            {"Jasmine","Cabrera"},{"Joaquin","Manalo"},{"Joshua","Padilla"},{"Katherine","Lim"},{"Lance","Ocampo"},
            {"Leah","Tan"},{"Lucas","Francisco"},{"Mikaela","Gutierrez"},{"Nathan","Velasco"},{"Nicole","David"},
            {"Paolo","Serrano"},{"Patricia","Abad"},{"Rafael","Enriquez"},{" Samantha","Uy"},{"Samuel","Luna"},
            {"Sofia","Robles"},{"Theodore","Natividad"},{"Trisha","Co"},{"Victor","Beltran"},{"Zoe","Marquez"}
        };
        for (int i = 0; i < people.length; i++) {
            String number = String.format("2026%04d", i + 1);
            String section = (i % 2 == 0) ? "BSIT 1A" : "BSIT 1A";
            rows.add(pack(number, people[i][0].trim(), people[i][1], "BSIT", "1", section, "student123"));
        }
        if (!saveRecords(STUDENTS, STUDENT_HEADER, rows)) throw new IOException("Could not seed students.");
    }

    private static void seedFaculty() throws IOException {
        List<String> rows = readRecords(FACULTY);
        if (!rows.isEmpty()) return;
        String[][] faculty = {
            {"F001","Morgan","Teacher","Computer Studies"},
            {"F002","Avery","Johnson","Computer Studies"},
            {"F003","Cameron","Dela Cruz","Computer Studies"},
            {"F004","Skyler","Rivera","Computer Studies"},
            {"F005","Parker","Bautista","Computer Studies"},
            {"F006","Quinn","Navarro","Mathematics"},
            {"F007","Jordan","Garcia","Mathematics"},
            {"F008","Reese","Villanueva","General Education"},
            {"F009","Drew","Anderson","General Education"},
            {"F010","Rowan","Flores","Computer Studies"},
            {"F011","Finley","Ramos","Computer Studies"},
            {"F012","Emerson","Torres","General Education"},
            {"F013","Taylor","Reyes","Mathematics"},
            {"F014","Casey","Mendoza","Computer Studies"},
            {"F015","Riley","Cruz","General Education"}
        };
        for (String[] f : faculty) rows.add(pack(f[0], f[1], f[2], f[3], "faculty123"));
        if (!saveRecords(FACULTY, FACULTY_HEADER, rows)) throw new IOException("Could not seed faculty.");
    }

    private static void seedAdmins() throws IOException {
        List<String> rows = readRecords(ADMINS);
        if (!rows.isEmpty()) return;
        String[][] admins = {
            {"A001","Alexis","Morgan","System Administration"},
            {"A002","Jamie","Carter","Student Services"},
            {"A003","Taylor","Brooks","Records Office"},
            {"A004","Jordan","Bennett","Technical Support"},
            {"A005","Riley","Parker","Facilities Office"},
            {"A006","Casey","Reed","System Administration"},
            {"A007","Drew","Bailey","Student Services"},
            {"A008","Avery","Cooper","Records Office"},
            {"A009","Reese","Howard","Technical Support"},
            {"A010","Finley","Ward","Facilities Office"}
        };
        for (String[] a : admins) rows.add(pack(a[0], a[1], a[2], a[3], "admin123"));
        if (!saveRecords(ADMINS, ADMIN_HEADER, rows)) throw new IOException("Could not seed admins.");
    }

    private static void seedSessions() throws IOException {
        List<String> rows = readRecords(SESSIONS);
        if (!rows.isEmpty()) return;
        String[][] offerings = {
            {"F001","CC101","Introduction to Computing","BSIT 1A"},
            {"F001","CC102","Computer Programming Fundamentals","BSIT 1A"},
            {"F002","CC201","Computer Programming I","BSIT 1A"},
            {"F002","CC202","Computer Programming I Laboratory","BSIT 1A"},
            {"F003","CIT201","Microcontroller Systems","BSIT 1A"},
            {"F003","CC103","Discrete Structures","BSIT 1A"},
            {"F004","IT101","Digital Literacy","BSIT 1A"},
            {"F004","CC104","Information Management Fundamentals","BSIT 1A"},
            {"F005","CC105","Computer Organization","BSIT 1A"},
            {"F005","IT102","Ethics in Information Technology","BSIT 1A"},
            {"F006","MATH101","Mathematics in the Modern World","BSIT 1A"},
            {"F006","STAT101","Introduction to Statistics","BSIT 1A"},
            {"F007","MATH102","College Algebra","BSIT 1A"},
            {"F007","MATH103","Logic and Set Theory","BSIT 1A"},
            {"F008","GE101","Purposive Communication","BSIT 1A"},
            {"F008","GE102","Readings in Philippine History","BSIT 1A"},
            {"F009","GE103","Understanding the Self","BSIT 1A"},
            {"F009","GE104","The Contemporary World","BSIT 1A"},
            {"F010","CC106","Data and Information","BSIT 1A"},
            {"F010","CC107","Object-Oriented Programming","BSIT 1A"},
            {"F011","CC108","Web Technology Fundamentals","BSIT 1A"},
            {"F011","IT103","Computer Systems Servicing","BSIT 1A"},
            {"F012","GE105","Art Appreciation","BSIT 1A"},
            {"F012","GE106","Science, Technology and Society","BSIT 1A"},
            {"F013","MATH104","Quantitative Reasoning","BSIT 1A"},
            {"F013","STAT102","Statistical Methods","BSIT 1A"},
            {"F014","CC109","Data Structures Fundamentals","BSIT 1A"},
            {"F014","IT104","Networking Fundamentals","BSIT 1A"},
            {"F015","GE107","Life and Works of Rizal","BSIT 1A"},
            {"F015","GE108","Physical Education","BSIT 1A"}
        };
        for (String[] o : offerings) {
            String code = o[1] + "-" + LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("MMdd"));
            rows.add(pack(code, o[1], o[2], o[0], o[3], today()));
        }
        if (!saveRecords(SESSIONS, SESSION_HEADER, rows)) throw new IOException("Could not seed sessions.");
    }

    // --------------------------- INPUT HELPERS ---------------------------

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException e) { System.out.println("Enter a valid whole number."); }
        }
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return clean(input.nextLine());
    }

    private static String askRequired(String prompt) {
        while (true) {
            String value = ask(prompt);
            if (!value.isEmpty()) return value;
            System.out.println("This field is required.");
        }
    }

    private static boolean confirm(String prompt) {
        return ask(prompt + " (Y/N): ").equalsIgnoreCase("Y");
    }

    private static String nextId(List<String> rows, String prefix, int keyIndex) {
        int highest = 1000;
        for (String row : rows) {
            String[] f = fields(row);
            if (f.length <= keyIndex || !f[keyIndex].startsWith(prefix)) continue;
            try {
                int n = Integer.parseInt(f[keyIndex].substring(prefix.length()));
                if (n > highest) highest = n;
            } catch (NumberFormatException ignored) { }
        }
        return prefix + (highest + 1);
    }

    private static int findIndex(List<String> rows, String key, int column) {
        // Build an in-memory index for the current file contents.
        // Unique IDs become keys, so the requested record can be retrieved directly.
        Map<String, Integer> recordIndex = new HashMap<String, Integer>();
        for (int i = 0; i < rows.size(); i++) {
            String[] f = fields(rows.get(i));
            if (f.length > column) {
                recordIndex.put(f[column].toLowerCase(), i);
            }
        }
        Integer position = recordIndex.get(key.trim().toLowerCase());
        return position == null ? -1 : position;
    }

    private static String[] findById(String path, String id, int column) {
        List<String> rows = readRecords(path);
        int index = findIndex(rows, id, column);
        return index >= 0 ? fields(rows.get(index)) : null;
    }

    private static boolean validDate(String date) {
        try { LocalDate.parse(date); return true; }
        catch (DateTimeParseException e) { return false; }
    }

    private static void printTableHeader(String title) {
        System.out.println("\n" + title);
        System.out.println("--------------------------------------------------------------------------");
    }

    // --------------------------- LOGIN ---------------------------

    private static void studentLogin() {
        String number = askRequired("\nStudent number: ");
        String[] s = findById(STUDENTS, number, 0);
        if (s == null) { System.out.println("Student record not found."); return; }
        String password = askRequired("Password: ");
        if (!s[6].equals(password)) { System.out.println("Incorrect password."); return; }
        studentMenu(s);
    }

    private static void facultyLogin() {
        String id = askRequired("\nFaculty ID: ");
        String password = askRequired("Password: ");
        String[] f = findById(FACULTY, id, 0);
        if (f == null || !f[4].equals(password)) { System.out.println("Invalid faculty ID or password."); return; }
        facultyMenu(f);
    }

    private static void adminLogin() {
        String id = askRequired("\nAdmin ID: ");
        String password = askRequired("Password: ");
        String[] a = findById(ADMINS, id, 0);
        if (a == null || !a[4].equals(password)) { System.out.println("Invalid admin ID or password."); return; }
        adminMenu(a);
    }

    // --------------------------- STUDENT ---------------------------

    private static void studentMenu(String[] student) {
        boolean active = true;
        while (active) {
            System.out.println("\nSTUDENT MENU - " + student[1] + " " + student[2]);
            System.out.println("[1] View available class sessions");
            System.out.println("[2] Record attendance");
            System.out.println("[3] View my attendance");
            System.out.println("[4] Submit HelpDesk ticket");
            System.out.println("[5] View my tickets");
            System.out.println("[0] Log out");
            switch (readInt("Choose: ")) {
                case 1: listSessions(null); break;
                case 2: recordAttendance(student[0]); break;
                case 3: viewStudentAttendance(student[0]); break;
                case 4: submitTicket(student[0]); break;
                case 5: viewStudentTickets(student[0]); break;
                case 0: active = false; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void listSessions(String facultyId) {
        List<String> rows = readRecords(SESSIONS);
        printTableHeader("AVAILABLE CLASS SESSIONS");
        System.out.printf("%-20s %-10s %-32s %-8s %-12s%n", "SESSION CODE", "SUBJECT", "SUBJECT NAME", "FACULTY", "DATE");
        boolean found = false;
        for (String row : rows) {
            String[] f = fields(row);
            if (f.length < 6 || (facultyId != null && !f[3].equalsIgnoreCase(facultyId))) continue;
            System.out.printf("%-20s %-10s %-32s %-8s %-12s%n", f[0], f[1], shorten(f[2], 31), f[3], f[5]);
            found = true;
        }
        if (!found) System.out.println("No sessions found.");
    }

    private static String shorten(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 3) + "...";
    }

    private static void recordAttendance(String studentNumber) {
        listSessions(null);
        String code = askRequired("\nEnter session code: ");
        String[] session = findById(SESSIONS, code, 0);
        if (session == null) { System.out.println("Session code not found."); return; }
        if (!session[5].equals(today())) { System.out.println("Attendance can only be recorded for a session dated today."); return; }
        List<String> rows = readRecords(ATTENDANCE);
        for (String row : rows) {
            String[] f = fields(row);
            if (f.length >= 5 && f[1].equalsIgnoreCase(session[0]) && f[2].equals(studentNumber)) {
                System.out.println("Attendance has already been recorded for this session.");
                return;
            }
        }
        String id = nextId(rows, "AT-", 0);
        rows.add(pack(id, session[0], studentNumber, "PRESENT", today()));
        if (saveRecords(ATTENDANCE, ATTENDANCE_HEADER, rows)) System.out.println("Attendance recorded. Record ID: " + id);
    }

    private static void viewStudentAttendance(String studentNumber) {
        List<String> rows = readRecords(ATTENDANCE);
        printTableHeader("MY ATTENDANCE");
        System.out.printf("%-12s %-20s %-12s %-12s%n", "RECORD ID", "SESSION", "STATUS", "DATE");
        boolean found = false;
        for (String row : rows) {
            String[] f = fields(row);
            if (f.length >= 5 && f[2].equals(studentNumber)) {
                System.out.printf("%-12s %-20s %-12s %-12s%n", f[0], f[1], f[3], f[4]);
                found = true;
            }
        }
        if (!found) System.out.println("No attendance records yet.");
    }

    private static void submitTicket(String studentNumber) {
        System.out.println("\nTICKET CATEGORY");
        System.out.println("[1] Attendance concern");
        System.out.println("[2] Technical concern");
        System.out.println("[3] Facilities concern");
        System.out.println("[4] Student services / other concern");
        int choice = readInt("Category: ");
        String category;
        String assigned;
        if (choice == 1) {
            category = "Attendance";
            listSessions(null);
            String sessionCode = askRequired("Related session code: ");
            String[] session = findById(SESSIONS, sessionCode, 0);
            if (session == null) { System.out.println("Invalid session code. Ticket not created."); return; }
            assigned = session[3];
        } else if (choice == 2) { category = "Technical"; assigned = "A004/A009"; }
        else if (choice == 3) { category = "Facilities"; assigned = "A005/A010"; }
        else if (choice == 4) { category = "Student Services"; assigned = "A002/A007"; }
        else { System.out.println("Invalid category."); return; }

        String description = askRequired("Describe your concern: ");
        List<String> rows = readRecords(TICKETS);
        String id = nextId(rows, "HD-", 0);
        rows.add(pack(id, studentNumber, category, description, assigned, "PENDING", today()));
        if (saveRecords(TICKETS, TICKET_HEADER, rows)) {
            System.out.println("Ticket submitted successfully. Ticket ID: " + id);
            System.out.println("Assigned to: " + assigned);
        }
    }

    private static void viewStudentTickets(String studentNumber) {
        List<String> rows = readRecords(TICKETS);
        printTableHeader("MY HELPDESK TICKETS");
        boolean found = false;
        for (String row : rows) {
            String[] f = fields(row);
            if (f.length >= 7 && f[1].equals(studentNumber)) { printTicket(f); found = true; }
        }
        if (!found) System.out.println("You have not submitted any tickets.");
    }

    // --------------------------- FACULTY ---------------------------

    private static void facultyMenu(String[] faculty) {
        boolean active = true;
        while (active) {
            System.out.println("\nFACULTY MENU - " + faculty[1] + " " + faculty[2] + " (" + faculty[0] + ")");
            System.out.println("[1] View my class sessions");
            System.out.println("[2] Create class session");
            System.out.println("[3] View attendance for my sessions");
            System.out.println("[4] Update attendance record");
            System.out.println("[5] Delete attendance record");
            System.out.println("[6] View tickets assigned to me");
            System.out.println("[7] Update ticket status");
            System.out.println("[0] Log out");
            switch (readInt("Choose: ")) {
                case 1: listSessions(faculty[0]); break;
                case 2: createSession(faculty[0]); break;
                case 3: viewFacultyAttendance(faculty[0]); break;
                case 4: updateAttendance(faculty[0]); break;
                case 5: deleteAttendance(faculty[0]); break;
                case 6: viewAssignedTickets(faculty[0]); break;
                case 7: updateTicketStatus(faculty[0]); break;
                case 0: active = false; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void createSession(String facultyId) {
        System.out.println("\nCREATE CLASS SESSION");
        String subjectCode = askRequired("Subject code: ").toUpperCase().replace(" ", "");
        String subjectName = askRequired("Subject name: ");
        String section = askRequired("Section: ");
        String date = askRequired("Class date (YYYY-MM-DD): ");
        if (!validDate(date)) { System.out.println("Invalid date. Use YYYY-MM-DD."); return; }
        String code = subjectCode + "-" + date.replace("-", "");
        List<String> rows = readRecords(SESSIONS);
        if (findIndex(rows, code, 0) >= 0) { System.out.println("A session with that code already exists."); return; }
        rows.add(pack(code, subjectCode, subjectName, facultyId, section, date));
        if (saveRecords(SESSIONS, SESSION_HEADER, rows)) System.out.println("Session created. Code: " + code);
    }

    private static boolean facultyOwnsSession(String sessionCode, String facultyId) {
        String[] session = findById(SESSIONS, sessionCode, 0);
        return session != null && session[3].equalsIgnoreCase(facultyId);
    }

    private static void viewFacultyAttendance(String facultyId) {
        List<String> sessions = readRecords(SESSIONS);
        Set<String> owned = new HashSet<String>();
        for (String row : sessions) {
            String[] s = fields(row);
            if (s.length >= 6 && s[3].equalsIgnoreCase(facultyId)) owned.add(s[0]);
        }
        List<String> rows = readRecords(ATTENDANCE);
        printTableHeader("ATTENDANCE FOR MY CLASS SESSIONS");
        System.out.printf("%-12s %-20s %-14s %-12s %-12s%n", "RECORD ID", "SESSION", "STUDENT NO.", "STATUS", "DATE");
        boolean found = false;
        for (String row : rows) {
            String[] f = fields(row);
            if (f.length >= 5 && owned.contains(f[1])) {
                System.out.printf("%-12s %-20s %-14s %-12s %-12s%n", f[0], f[1], f[2], f[3], f[4]);
                found = true;
            }
        }
        if (!found) System.out.println("No attendance records for your sessions.");
    }

    private static void updateAttendance(String facultyId) {
        List<String> rows = readRecords(ATTENDANCE);
        String id = askRequired("Attendance record ID: ");
        int index = findIndex(rows, id, 0);
        if (index < 0) { System.out.println("Attendance record not found."); return; }
        String[] f = fields(rows.get(index));
        if (!facultyOwnsSession(f[1], facultyId)) { System.out.println("You cannot edit another faculty member's session."); return; }
        System.out.println("[1] PRESENT  [2] ABSENT  [3] LATE");
        int choice = readInt("New status: ");
        String status = choice == 1 ? "PRESENT" : choice == 2 ? "ABSENT" : choice == 3 ? "LATE" : "";
        if (status.isEmpty()) { System.out.println("Invalid status."); return; }
        f[3] = status;
        rows.set(index, pack(f));
        if (saveRecords(ATTENDANCE, ATTENDANCE_HEADER, rows)) System.out.println("Attendance updated.");
    }

    private static void deleteAttendance(String facultyId) {
        List<String> rows = readRecords(ATTENDANCE);
        String id = askRequired("Attendance record ID: ");
        int index = findIndex(rows, id, 0);
        if (index < 0) { System.out.println("Attendance record not found."); return; }
        String[] f = fields(rows.get(index));
        if (!facultyOwnsSession(f[1], facultyId)) { System.out.println("You cannot delete another faculty member's session record."); return; }
        if (!confirm("Delete attendance record " + id + "?")) return;
        rows.remove(index);
        if (saveRecords(ATTENDANCE, ATTENDANCE_HEADER, rows)) System.out.println("Attendance record deleted.");
    }

    private static void viewAssignedTickets(String facultyId) {
        List<String> rows = readRecords(TICKETS);
        boolean found = false;
        printTableHeader("TICKETS ASSIGNED TO " + facultyId);
        for (String row : rows) {
            String[] f = fields(row);
            if (f.length >= 7 && f[4].equalsIgnoreCase(facultyId)) { printTicket(f); found = true; }
        }
        if (!found) System.out.println("No tickets assigned to you.");
    }

    private static void updateTicketStatus(String facultyId) {
        updateTicketStatusCommon(facultyId, false);
    }

    // --------------------------- ADMIN ---------------------------

    private static void adminMenu(String[] admin) {
        boolean active = true;
        while (active) {
            System.out.println("\nADMIN MENU - " + admin[1] + " " + admin[2] + " (" + admin[0] + ")");
            System.out.println("[1] Manage students");
            System.out.println("[2] Manage faculty");
            System.out.println("[3] Manage admin accounts");
            System.out.println("[4] Manage class sessions");
            System.out.println("[5] View all attendance");
            System.out.println("[6] Manage HelpDesk tickets");
            System.out.println("[7] Data summary");
            System.out.println("[0] Log out");
            switch (readInt("Choose: ")) {
                case 1: managePeople("STUDENT"); break;
                case 2: managePeople("FACULTY"); break;
                case 3: managePeople("ADMIN"); break;
                case 4: manageSessions(); break;
                case 5: viewAllAttendance(); break;
                case 6: manageTickets(); break;
                case 7: showDataSummary(); break;
                case 0: active = false; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void managePeople(String type) {
        String path = type.equals("STUDENT") ? STUDENTS : type.equals("FACULTY") ? FACULTY : ADMINS;
        String header = type.equals("STUDENT") ? STUDENT_HEADER : type.equals("FACULTY") ? FACULTY_HEADER : ADMIN_HEADER;
        int keyColumn = 0;
        boolean back = false;
        while (!back) {
            System.out.println("\nMANAGE " + type + " RECORDS");
            System.out.println("[1] Add  [2] View all  [3] Search  [4] Update  [5] Delete  [0] Back");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1: addPerson(type, path, header); break;
                case 2: displayPeople(type, readRecords(path)); break;
                case 3:
                    String search = askRequired("Enter " + keyName(type) + ": ");
                    String[] found = findById(path, search, keyColumn);
                    if (found == null) System.out.println("Record not found.");
                    else displayPerson(type, found);
                    break;
                case 4: updatePerson(type, path, header); break;
                case 5: deletePerson(type, path, header); break;
                case 0: back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static String keyName(String type) {
        return type.equals("STUDENT") ? "student number" : type.equals("FACULTY") ? "faculty ID" : "admin ID";
    }

    private static void addPerson(String type, String path, String header) {
        List<String> rows = readRecords(path);
        String id = askRequired(keyName(type) + ": ");
        if (findIndex(rows, id, 0) >= 0) { System.out.println("That ID already exists."); return; }
        String first = askRequired("First name: ");
        String last = askRequired("Last name: ");
        String row;
        if (type.equals("STUDENT")) {
            String course = askRequired("Course: ").toUpperCase();
            String year = askRequired("Year level: ");
            if (!year.matches("[1-4]")) { System.out.println("Year level must be from 1 to 4."); return; }
            String section = askRequired("Section: ");
            String password = askRequired("Set password: ");
            row = pack(id, first, last, course, year, section, password);
        } else if (type.equals("FACULTY")) {
            row = pack(id, first, last, askRequired("Department: "), askRequired("Set password: "));
        } else {
            row = pack(id, first, last, askRequired("Office: "), askRequired("Set password: "));
        }
        rows.add(row);
        if (saveRecords(path, header, rows)) System.out.println(type + " record added.");
    }

    private static void displayPeople(String type, List<String> rows) {
        printTableHeader(type + " DIRECTORY");
        for (String row : rows) displayPerson(type, fields(row));
        if (rows.isEmpty()) System.out.println("No records found.");
    }

    private static void displayPerson(String type, String[] f) {
        if (type.equals("STUDENT") && f.length >= 7)
            System.out.printf("%-12s %-15s %-15s %-8s %-6s %-10s%n", f[0], f[1], f[2], f[3], f[4], f[5]);
        else if (type.equals("FACULTY") && f.length >= 5)
            System.out.printf("%-8s %-15s %-15s %-25s%n", f[0], f[1], f[2], f[3]);
        else if (type.equals("ADMIN") && f.length >= 5)
            System.out.printf("%-8s %-15s %-15s %-25s%n", f[0], f[1], f[2], f[3]);
    }

    private static void updatePerson(String type, String path, String header) {
        List<String> rows = readRecords(path);
        String id = askRequired("Enter " + keyName(type) + " to update: ");
        int index = findIndex(rows, id, 0);
        if (index < 0) { System.out.println("Record not found."); return; }
        String[] f = fields(rows.get(index));
        System.out.println("Leave a field blank to keep its current value.");
        f[1] = optional("First name", f[1]);
        f[2] = optional("Last name", f[2]);
        if (type.equals("STUDENT")) {
            f[3] = optional("Course", f[3]);
            String year = optional("Year level (1-4)", f[4]);
            if (!year.matches("[1-4]")) { System.out.println("Invalid year level. No changes saved."); return; }
            f[4] = year;
            f[5] = optional("Section", f[5]);
            f[6] = optional("Password", f[6]);
        } else {
            f[3] = optional(type.equals("FACULTY") ? "Department" : "Office", f[3]);
            f[4] = optional("Password", f[4]);
        }
        rows.set(index, pack(f));
        if (saveRecords(path, header, rows)) System.out.println("Record updated.");
    }

    private static String optional(String label, String current) {
        String value = ask(label + " [" + current + "]: ");
        return value.isEmpty() ? current : value;
    }

    private static void deletePerson(String type, String path, String header) {
        List<String> rows = readRecords(path);
        String id = askRequired("Enter " + keyName(type) + " to delete: ");
        int index = findIndex(rows, id, 0);
        if (index < 0) { System.out.println("Record not found."); return; }
        if (type.equals("STUDENT") && hasStudentHistory(id)) {
            System.out.println("This student has attendance or ticket history.");
            System.out.println("Deletion is blocked to preserve linked records. Update the record instead.");
            return;
        }
        if (!confirm("Delete " + id + "?")) return;
        rows.remove(index);
        if (saveRecords(path, header, rows)) System.out.println("Record deleted.");
    }

    private static boolean hasStudentHistory(String studentNumber) {
        for (String row : readRecords(ATTENDANCE)) {
            String[] f = fields(row);
            if (f.length >= 3 && f[2].equals(studentNumber)) return true;
        }
        for (String row : readRecords(TICKETS)) {
            String[] f = fields(row);
            if (f.length >= 2 && f[1].equals(studentNumber)) return true;
        }
        return false;
    }

    // --------------------------- SESSION MANAGEMENT ---------------------------

    private static void manageSessions() {
        boolean back = false;
        while (!back) {
            System.out.println("\nCLASS SESSION MANAGEMENT");
            System.out.println("[1] View all sessions");
            System.out.println("[2] Search session");
            System.out.println("[3] Add session");
            System.out.println("[4] Update session");
            System.out.println("[5] Delete session");
            System.out.println("[0] Back");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1: listSessions(null); break;
                case 2:
                    String code = askRequired("Session code: ");
                    String[] s = findById(SESSIONS, code, 0);
                    if (s == null) System.out.println("Session not found."); else printSession(s);
                    break;
                case 3: addSession(); break;
                case 4: updateSession(); break;
                case 5: deleteSession(); break;
                case 0: back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void addSession() {
        String facultyId = askRequired("Faculty ID: ");
        if (findById(FACULTY, facultyId, 0) == null) { System.out.println("Faculty ID does not exist."); return; }
        String subjectCode = askRequired("Subject code: ").toUpperCase().replace(" ", "");
        String subjectName = askRequired("Subject name: ");
        String section = askRequired("Section: ");
        String date = askRequired("Date (YYYY-MM-DD): ");
        if (!validDate(date)) { System.out.println("Invalid date."); return; }
        String code = subjectCode + "-" + date.replace("-", "");
        List<String> rows = readRecords(SESSIONS);
        if (findIndex(rows, code, 0) >= 0) { System.out.println("Session code already exists."); return; }
        rows.add(pack(code, subjectCode, subjectName, facultyId, section, date));
        if (saveRecords(SESSIONS, SESSION_HEADER, rows)) System.out.println("Session added: " + code);
    }

    private static void updateSession() {
        List<String> rows = readRecords(SESSIONS);
        String code = askRequired("Session code to update: ");
        int index = findIndex(rows, code, 0);
        if (index < 0) { System.out.println("Session not found."); return; }
        String[] f = fields(rows.get(index));
        String facultyId = optional("Faculty ID", f[3]);
        if (findById(FACULTY, facultyId, 0) == null) { System.out.println("Faculty ID does not exist."); return; }
        f[2] = optional("Subject name", f[2]);
        f[3] = facultyId;
        f[4] = optional("Section", f[4]);
        String date = optional("Date", f[5]);
        if (!validDate(date)) { System.out.println("Invalid date."); return; }
        f[5] = date;
        rows.set(index, pack(f));
        if (saveRecords(SESSIONS, SESSION_HEADER, rows)) System.out.println("Session updated.");
    }

    private static void deleteSession() {
        List<String> rows = readRecords(SESSIONS);
        String code = askRequired("Session code to delete: ");
        int index = findIndex(rows, code, 0);
        if (index < 0) { System.out.println("Session not found."); return; }
        for (String row : readRecords(ATTENDANCE)) {
            String[] f = fields(row);
            if (f.length >= 2 && f[1].equalsIgnoreCase(code)) {
                System.out.println("Cannot delete: attendance records are linked to this session.");
                return;
            }
        }
        if (!confirm("Delete session " + code + "?")) return;
        rows.remove(index);
        if (saveRecords(SESSIONS, SESSION_HEADER, rows)) System.out.println("Session deleted.");
    }

    private static void printSession(String[] f) {
        System.out.println("Session: " + f[0] + " | " + f[1] + " - " + f[2] + " | Faculty: " + f[3] + " | " + f[4] + " | " + f[5]);
    }

    // --------------------------- ATTENDANCE ADMIN VIEW ---------------------------

    private static void viewAllAttendance() {
        List<String> rows = readRecords(ATTENDANCE);
        printTableHeader("ALL ATTENDANCE RECORDS");
        System.out.printf("%-12s %-20s %-14s %-12s %-12s%n", "RECORD ID", "SESSION", "STUDENT NO.", "STATUS", "DATE");
        for (String row : rows) {
            String[] f = fields(row);
            if (f.length >= 5) System.out.printf("%-12s %-20s %-14s %-12s %-12s%n", f[0], f[1], f[2], f[3], f[4]);
        }
        if (rows.isEmpty()) System.out.println("No attendance records.");
    }

    // --------------------------- TICKETS ---------------------------

    private static void manageTickets() {
        boolean back = false;
        while (!back) {
            System.out.println("\nHELPDESK TICKET MANAGEMENT");
            System.out.println("[1] View all tickets");
            System.out.println("[2] Search ticket");
            System.out.println("[3] Update ticket status");
            System.out.println("[4] Delete ticket");
            System.out.println("[0] Back");
            switch (readInt("Choose: ")) {
                case 1: viewAllTickets(); break;
                case 2:
                    String id = askRequired("Ticket ID: ");
                    String[] ticket = findById(TICKETS, id, 0);
                    if (ticket == null) System.out.println("Ticket not found."); else printTicket(ticket);
                    break;
                case 3: updateTicketStatusCommon("ADMIN", true); break;
                case 4: deleteTicket(); break;
                case 0: back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void updateTicketStatusCommon(String assignedTo, boolean admin) {
        List<String> rows = readRecords(TICKETS);
        String id = askRequired("Ticket ID: ");
        int index = findIndex(rows, id, 0);
        if (index < 0) { System.out.println("Ticket not found."); return; }
        String[] f = fields(rows.get(index));
        if (!admin && !f[4].equalsIgnoreCase(assignedTo)) {
            System.out.println("This ticket is not assigned to your faculty account.");
            return;
        }
        System.out.println("[1] PENDING  [2] IN PROGRESS  [3] RESOLVED");
        int choice = readInt("New status: ");
        String status = choice == 1 ? "PENDING" : choice == 2 ? "IN PROGRESS" : choice == 3 ? "RESOLVED" : "";
        if (status.isEmpty()) { System.out.println("Invalid status."); return; }
        f[5] = status;
        rows.set(index, pack(f));
        if (saveRecords(TICKETS, TICKET_HEADER, rows)) System.out.println("Ticket status updated.");
    }

    private static void viewAllTickets() {
        List<String> rows = readRecords(TICKETS);
        printTableHeader("ALL HELPDESK TICKETS");
        for (String row : rows) printTicket(fields(row));
        if (rows.isEmpty()) System.out.println("No tickets submitted.");
    }

    private static void deleteTicket() {
        List<String> rows = readRecords(TICKETS);
        String id = askRequired("Ticket ID to delete: ");
        int index = findIndex(rows, id, 0);
        if (index < 0) { System.out.println("Ticket not found."); return; }
        if (!confirm("Delete ticket " + id + "?")) return;
        rows.remove(index);
        if (saveRecords(TICKETS, TICKET_HEADER, rows)) System.out.println("Ticket deleted.");
    }

    private static void printTicket(String[] f) {
        if (f.length < 7) { System.out.println("Invalid ticket record."); return; }
        System.out.println("-----------------------------------------------");
        System.out.println("Ticket ID : " + f[0]);
        System.out.println("Student   : " + f[1]);
        System.out.println("Category  : " + f[2]);
        System.out.println("Concern   : " + f[3]);
        System.out.println("Assigned  : " + f[4]);
        System.out.println("Status    : " + f[5]);
        System.out.println("Created   : " + f[6]);
        System.out.println("-----------------------------------------------");
    }

    // --------------------------- DATA SUMMARY ---------------------------

    private static void showDataSummary() {
        System.out.println("\nDATA SUMMARY");
        System.out.println("Students          : " + readRecords(STUDENTS).size());
        System.out.println("Faculty           : " + readRecords(FACULTY).size());
        System.out.println("Administrators    : " + readRecords(ADMINS).size());
        System.out.println("Class sessions    : " + readRecords(SESSIONS).size());
        System.out.println("Attendance records: " + readRecords(ATTENDANCE).size());
        System.out.println("HelpDesk tickets  : " + readRecords(TICKETS).size());
        System.out.println("\nRecords are stored in separate files inside the data folder.");
    }
}
