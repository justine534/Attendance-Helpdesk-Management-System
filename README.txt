ATTENDANCE AND HELPDESK MANAGEMENT SYSTEM
BSIT 1A - CC 202 | Computer Programming I

PROJECT TYPE
Console-based Java application. It uses separate local text files for persistent
storage. No SQL, MySQL, external database, or external Java library is required.

IMPORTANT DATA NOTICE
Every person, account, subject, section, class offering, and record included in
this project is fictional sample information created only for academic testing.
The records are not copied from WVSU or any real student, faculty member, or
administrator. This is not an official university system.

HOW TO RUN (MAC / WINDOWS / LINUX)
1. Install a Java Development Kit (JDK).
2. Open Terminal or Command Prompt in this project folder.
3. Compile:
       javac AttendanceHelpDeskSystem.java
4. Run:
       java AttendanceHelpDeskSystem

The application creates the data folder and its files if they do not exist.
The supplied data folder already contains the fictional sample records.
Keep the data folder beside AttendanceHelpDeskSystem.java when running the
program. Do not move the Java file away from the data folder unless you also
move the data folder with it.

DEMONSTRATION LOGIN ACCOUNTS
Students:
  Student numbers: 20260001 through 20260050
  Password for all sample student accounts: student123

Faculty:
  Faculty IDs: F001 through F015
  Password for all sample faculty accounts: faculty123

Administrators:
  Admin IDs: A001 through A010
  Password for all sample admin accounts: admin123

The shared passwords are for classroom demonstration only. They are not secure
for real-world use and must not be used for actual university accounts.

SAMPLE DATA INVENTORY
  students.txt    50 fictional BSIT 1A student profiles
  faculty.txt    15 fictional faculty profiles
  admins.txt     10 fictional administrator profiles
  sessions.txt   30 fictional subject/class sessions (two per faculty member)
  attendance.txt Starts empty; attendance records are added through the program
  tickets.txt    Starts empty; HelpDesk tickets are added through the program

DATA FILE FORMAT
The .txt files use a pipe (|) between fields. The first line of each file is a
header describing the fields. This is a simple delimited text-file format, not
an SQL database and not a comma-separated CSV file.

DATA DIRECTORY
  data/students.txt
  data/faculty.txt
  data/admins.txt
  data/sessions.txt
  data/attendance.txt
  data/tickets.txt

MAIN FUNCTIONS
STUDENT
  - View available class sessions
  - Record attendance for a valid session dated today
  - View own attendance history
  - Submit a HelpDesk ticket
  - View own tickets and ticket status

FACULTY
  - View own class sessions
  - Create class sessions
  - View attendance for own sessions
  - Update and delete attendance records for own sessions
  - View tickets assigned to the faculty account
  - Update assigned ticket status

ADMIN
  - Add, view, search, update, and delete student records
  - Add, view, search, update, and delete faculty records
  - Add, view, search, update, and delete admin records
  - Add, view, search, update, and delete class sessions
  - View all attendance records
  - View, search, update, and delete HelpDesk tickets
  - View a data summary

DATA HANDLING NOTES
- Each record type has its own file to keep information organized.
- The program checks unique IDs before adding records.
- Searches use an in-memory HashMap index built from the selected file's records.
- Changes are written to a temporary file and then moved into place to reduce
  the chance of leaving a partially written data file.
- The program validates required fields, date format, year level, and status.
- A student record with attendance or ticket history cannot be deleted, so
  linked history is not accidentally orphaned.
- A class session with attendance records cannot be deleted.
- The sample data is seeded only when the corresponding file is empty. Existing
  data is not reset each time the program starts.

ATTENDANCE SESSION NOTE
The 30 sample sessions are linked to the 15 fictional faculty accounts, with
two sample subject offerings per faculty member. Their date is generated using
the computer's current date when the data files are first created. Students
can record attendance only for a session dated today. Faculty can create
additional dated sessions from their menu.

LIMITATIONS
- This is a local, single-computer classroom prototype. It does not synchronize
  records between different computers.
- Passwords are stored as plain text in fictional sample files. This is only
  acceptable for a classroom demonstration and is not secure authentication.
- File-based storage is suitable for this small demonstration dataset, but it
  is not a replacement for a managed database in a real multi-user deployment.
- The system does not connect to WVSU systems or use official university data.

PROJECT TEAM
Mari Kimnee R. Custodio
Ylle Gabrielle Villavert
Mark Justine V. Balanay
Gio Patrick Amatac
Ismael Jalbuena
