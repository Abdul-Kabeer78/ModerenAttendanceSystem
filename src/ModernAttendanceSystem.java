import com.formdev.flatlaf.FlatDarkLaf;
import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Base64;
import javax.swing.Timer;
import java.util.List;
import java.util.UUID;

/* =========================
   ENUMERATIONS
========================= */
enum Role { ADMIN, TEACHER, STUDENT }
enum AttendanceStatus { PRESENT, ABSENT, LATE, EXCUSED, ON_LEAVE }
enum CourseType { LECTURE, LAB, TUTORIAL, SEMINAR }
enum Gender { MALE, FEMALE, OTHER }

/* =========================
   DATA MODELS
========================= */
class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username;
    private String passwordHash;
    private Role role;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate joinDate;
    private boolean active;
    private String department;

    public User(String username, String passwordHash, Role role, String fullName,
                String email, String phone, String department) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.joinDate = LocalDate.now();
        this.active = true;
        this.department = department;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}

class Student extends User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String studentId;
    private int semester;
    private String program;
    private LocalDate dateOfBirth;
    private Gender gender;
    private List<String> enrolledCourses;
    private double cgpa;

    public Student(String username, String passwordHash, String fullName, String email,
                   String phone, String department, String studentId, int semester,
                   String program, LocalDate dateOfBirth, Gender gender) {
        super(username, passwordHash, Role.STUDENT, fullName, email, phone, department);
        this.studentId = studentId;
        this.semester = semester;
        this.program = program;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.enrolledCourses = new ArrayList<>();
        this.cgpa = 0.0;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public List<String> getEnrolledCourses() { return enrolledCourses; }
    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }

    public void enrollCourse(String courseCode) {
        if (!enrolledCourses.contains(courseCode)) {
            enrolledCourses.add(courseCode);
        }
    }

    public void dropCourse(String courseCode) {
        enrolledCourses.remove(courseCode);
    }
}

class AttendanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String studentId;
    private String courseCode;
    private LocalDate date;
    private LocalTime time;
    private AttendanceStatus status;
    private String remarks;
    private LocalDateTime timestamp;
    private boolean markedBySystem;
    private String markedBy;

    public AttendanceRecord(String studentId, String courseCode, LocalDate date,
                            AttendanceStatus status, String remarks, String markedBy) {
        this.id = UUID.randomUUID().toString();
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.date = date;
        this.time = LocalTime.now();
        this.status = status;
        this.remarks = remarks;
        this.timestamp = LocalDateTime.now();
        this.markedBySystem = false;
        this.markedBy = markedBy;
    }

    public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getCourseCode() { return courseCode; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public AttendanceStatus getStatus() { return status; }
    public String getRemarks() { return remarks; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public boolean isMarkedBySystem() { return markedBySystem; }
    public String getMarkedBy() { return markedBy; }
}

class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private String code;
    private String name;
    private String description;
    private int credits;
    private String instructor;
    private CourseType type;
    private List<String> schedule;
    private String room;
    private int maxStudents;
    private List<String> enrolledStudents;

    public Course(String code, String name, String description, int credits,
                  String instructor, CourseType type, String room, int maxStudents) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.credits = credits;
        this.instructor = instructor;
        this.type = type;
        this.room = room;
        this.maxStudents = maxStudents;
        this.schedule = new ArrayList<>();
        this.enrolledStudents = new ArrayList<>();
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getCredits() { return credits; }
    public String getInstructor() { return instructor; }
    public CourseType getType() { return type; }
    public String getRoom() { return room; }
    public int getMaxStudents() { return maxStudents; }
    public List<String> getSchedule() { return schedule; }
    public List<String> getEnrolledStudents() { return enrolledStudents; }

    public void addSchedule(String dayTime) {
        schedule.add(dayTime);
    }

    public boolean enrollStudent(String studentId) {
        if (enrolledStudents.size() < maxStudents && !enrolledStudents.contains(studentId)) {
            enrolledStudents.add(studentId);
            return true;
        }
        return false;
    }

    public void dropStudent(String studentId) {
        enrolledStudents.remove(studentId);
    }
}

class Department implements Serializable {
    private static final long serialVersionUID = 1L;
    private String code;
    private String name;
    private String head;
    private String location;
    private List<String> programs;

    public Department(String code, String name, String head, String location) {
        this.code = code;
        this.name = name;
        this.head = head;
        this.location = location;
        this.programs = new ArrayList<>();
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getHead() { return head; }
    public String getLocation() { return location; }
    public List<String> getPrograms() { return programs; }

    public void addProgram(String program) {
        programs.add(program);
    }
}

/* =========================
   MAIN APPLICATION
========================= */
public class ModernAttendanceSystem extends JFrame {

    private static final String USERS_FILE = "users.dat";
    private static final String STUDENTS_FILE = "students.dat";
    private static final String COURSES_FILE = "courses.dat";
    private static final String ATTENDANCE_FILE = "attendance.dat";
    private static final String DEPARTMENTS_FILE = "departments.dat";

    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, Course> courses = new HashMap<>();
    private final Map<String, Department> departments = new HashMap<>();
    private final List<AttendanceRecord> attendanceRecords = new ArrayList<>();

    private User currentUser;
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private JLabel statusBar = new JLabel("Ready");
    private Timer autoSaveTimer;

    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    private JTextField studentSearchField;

    private JTable attendanceTable;
    private DefaultTableModel attendanceTableModel;
    private JTextField attendanceSearchField;

    private JTable courseTable;
    private DefaultTableModel courseTableModel;
    private JTextField courseSearchField;

    private JComboBox<String> attendanceCourseCombo;
    private JDateChooser attendanceDateChooser;
    private JTable markingTable;
    private DefaultTableModel markingTableModel;

    public ModernAttendanceSystem() {
        initializeData();
        setupLookAndFeel();
        setupUI();
        setupAutoSave();

        // Auto-login as admin (kabeer)
        currentUser = users.get("kabeer");
        if (currentUser != null) {
            firePropertyChange("currentUser", null, currentUser);
            showDashboard();
            statusBar.setText("Auto-logged in as " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        }
    }

    private void initializeData() {
        loadAllData();
        createDefaultDataIfNeeded();
    }

    private void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
            UIManager.put("TitlePane.unifiedBackground", true);
            UIManager.put("TitlePane.background", new Color(30, 30, 40));
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 12);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupUI() {
        setTitle("Advanced Attendance Management System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setJMenuBar(createMenuBar());

        mainPanel.add(createDashboardPanel(), "DASHBOARD");
        mainPanel.add(createStudentManagementPanel(), "STUDENT_MGMT");
        mainPanel.add(createCourseManagementPanel(), "COURSE_MGMT");
        mainPanel.add(createAttendanceMarkingPanel(), "ATTENDANCE_MARK");
        mainPanel.add(createAttendanceReportsPanel(), "ATTENDANCE_REPORTS");
        mainPanel.add(createSettingsPanel(), "SETTINGS");

        add(mainPanel, BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        cardLayout.show(mainPanel, "DASHBOARD");
    }

    private void setupAutoSave() {
        autoSaveTimer = new Timer(300000, e -> saveAllData());
        autoSaveTimer.start();
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(35, 35, 45));
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JMenu fileMenu = new JMenu("File");
        fileMenu.setForeground(Color.WHITE);
        JMenuItem saveItem = new JMenuItem("Save Data");
        JMenuItem exitItem = new JMenuItem("Exit");

        saveItem.addActionListener(e -> saveAllData());
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu viewMenu = new JMenu("View");
        viewMenu.setForeground(Color.WHITE);
        JMenuItem dashboardItem = new JMenuItem("Dashboard");
        JMenuItem studentsItem = new JMenuItem("Student Management");
        JMenuItem coursesItem = new JMenuItem("Course Management");
        JMenuItem attendanceMarkItem = new JMenuItem("Mark Attendance");
        JMenuItem attendanceReportsItem = new JMenuItem("Attendance Reports");

        dashboardItem.addActionListener(e -> showDashboard());
        studentsItem.addActionListener(e -> showStudentManagement());
        coursesItem.addActionListener(e -> showCourseManagement());
        attendanceMarkItem.addActionListener(e -> showAttendanceMarking());
        attendanceReportsItem.addActionListener(e -> showAttendanceReports());

        viewMenu.add(dashboardItem);
        viewMenu.add(studentsItem);
        viewMenu.add(coursesItem);
        viewMenu.add(attendanceMarkItem);
        viewMenu.add(attendanceReportsItem);

        JMenu toolsMenu = new JMenu("Tools");
        toolsMenu.setForeground(Color.WHITE);
        JMenuItem settingsItem = new JMenuItem("Settings");
        settingsItem.addActionListener(e -> showSettings());
        toolsMenu.add(settingsItem);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setForeground(Color.WHITE);
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(toolsMenu);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(helpMenu);

        return menuBar;
    }

    private JPanel createStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        statusPanel.setBackground(new Color(45, 45, 55));

        statusBar.setForeground(Color.CYAN);
        statusBar.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel userLabel = new JLabel("Not logged in");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel timeLabel = new JLabel();
        timeLabel.setForeground(Color.LIGHT_GRAY);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        Timer timer = new Timer(1000, e -> timeLabel.setText("Today: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy | HH:mm:ss"))));
        timer.start();

        statusPanel.add(statusBar, BorderLayout.WEST);
        statusPanel.add(userLabel, BorderLayout.CENTER);
        statusPanel.add(timeLabel, BorderLayout.EAST);

        addPropertyChangeListener("currentUser", evt -> {
            if (currentUser != null) {
                userLabel.setText("Logged in as: " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
            } else {
                userLabel.setText("Not logged in");
            }
        });

        return statusPanel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 30, 40));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 120, 215));
        header.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel welcome = new JLabel("Welcome back, " + (currentUser != null ? currentUser.getFullName() : "User"));
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 36));
        welcome.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Advanced Attendance Management System");
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        subtitle.setForeground(new Color(200, 230, 255));

        JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 10));
        headerText.setOpaque(false);
        headerText.add(welcome);
        headerText.add(subtitle);

        header.add(headerText, BorderLayout.WEST);

        // Quick Stats Cards
        JPanel stats = new JPanel(new GridLayout(1, 4, 20, 0));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        stats.add(createModernCard("Total Students", String.valueOf(students.size()), "👥", new Color(52, 152, 219)));
        stats.add(createModernCard("Active Courses", String.valueOf(courses.size()), "📚", new Color(39, 174, 96)));
        stats.add(createModernCard("Departments", String.valueOf(departments.size()), "🏢", new Color(155, 89, 182)));
        stats.add(createModernCard("Attendance Records", String.valueOf(attendanceRecords.size()), "📊", new Color(241, 196, 15)));

        // Navigation Buttons
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        navPanel.setOpaque(false);

        JButton studentBtn = createModernButton("Student Management", new Color(41, 128, 185));
        studentBtn.addActionListener(e -> showStudentManagement());

        JButton courseBtn = createModernButton("Course Management", new Color(155, 89, 182));
        courseBtn.addActionListener(e -> showCourseManagement());

        JButton attendanceBtn = createModernButton("Mark Attendance", new Color(39, 174, 96));
        attendanceBtn.addActionListener(e -> showAttendanceMarking());

        JButton reportsBtn = createModernButton("Attendance Reports", new Color(241, 196, 15));
        reportsBtn.addActionListener(e -> showAttendanceReports());

        navPanel.add(studentBtn);
        navPanel.add(courseBtn);
        navPanel.add(attendanceBtn);
        navPanel.add(reportsBtn);

        panel.add(header, BorderLayout.NORTH);
        panel.add(stats, BorderLayout.CENTER);
        panel.add(navPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createModernCard(String title, String value, String icon, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(45, 45, 55));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 3),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setPreferredSize(new Dimension(250, 150));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        iconLabel.setForeground(accent);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        valueLabel.setForeground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.LIGHT_GRAY);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(valueLabel, BorderLayout.NORTH);
        content.add(titleLabel, BorderLayout.SOUTH);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    private JPanel createStudentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 35, 45));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Student Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JButton addButton = createModernButton("Add Student", new Color(39, 174, 96));
        addButton.addActionListener(e -> showStudentDialog(null));

        JButton editButton = createModernButton("Edit Student", new Color(241, 196, 15));
        editButton.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row >= 0) {
                String username = (String) studentTableModel.getValueAt(row, 0);
                showStudentDialog(students.get(username));
            } else {
                JOptionPane.showMessageDialog(this, "Select a student to edit.");
            }
        });

        JButton deleteButton = createModernButton("Delete Student", new Color(231, 76, 60));
        deleteButton.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row >= 0) {
                String username = (String) studentTableModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Delete " + username + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    Student s = students.remove(username);
                    if (s != null) {
                        for (Course c : courses.values()) {
                            c.dropStudent(s.getStudentId());
                        }
                        saveAllData();
                        loadStudentTableData("");
                        statusBar.setText("Student deleted");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a student to delete.");
            }
        });

        JButton viewButton = createModernButton("View Details", new Color(52, 152, 219));
        viewButton.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row >= 0) {
                String username = (String) studentTableModel.getValueAt(row, 0);
                Student s = students.get(username);
                if (s != null) {
                    showStudentDetails(s);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a student to view.");
            }
        });

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setOpaque(false);
        header.add(title);
        header.add(addButton);
        header.add(editButton);
        header.add(deleteButton);
        header.add(viewButton);

        studentSearchField = new JTextField(30);
        studentSearchField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JButton searchBtn = createModernButton("Search", new Color(52, 152, 219));
        searchBtn.addActionListener(e -> loadStudentTableData(studentSearchField.getText()));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(studentSearchField);
        searchPanel.add(searchBtn);

        String[] columns = {"Username", "Full Name", "Student ID", "Email", "Phone", "Department", "Semester", "Program", "DOB", "Gender", "CGPA", "Status"};
        studentTableModel = new DefaultTableModel(columns, 0);
        studentTable = new JTable(studentTableModel);
        studentTable.setRowHeight(35);
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        studentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        studentTable.getTableHeader().setBackground(new Color(50, 50, 60));
        studentTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.getViewport().setBackground(new Color(40, 40, 50));

        loadStudentTableData("");

        panel.add(header, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.CENTER);
        panel.add(scroll, BorderLayout.SOUTH);

        studentSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { loadStudentTableData(studentSearchField.getText()); }
            public void removeUpdate(DocumentEvent e) { loadStudentTableData(studentSearchField.getText()); }
            public void changedUpdate(DocumentEvent e) { loadStudentTableData(studentSearchField.getText()); }
        });

        return panel;
    }

    private void loadStudentTableData(String query) {
        studentTableModel.setRowCount(0);
        String lowerQuery = query.toLowerCase();
        for (Student s : students.values()) {
            if (lowerQuery.isEmpty() || s.getFullName().toLowerCase().contains(lowerQuery) ||
                    s.getStudentId().toLowerCase().contains(lowerQuery) || s.getUsername().toLowerCase().contains(lowerQuery)) {
                studentTableModel.addRow(new Object[]{
                        s.getUsername(), s.getFullName(), s.getStudentId(), s.getEmail(),
                        s.getPhone(), s.getDepartment(), s.getSemester(), s.getProgram(),
                        s.getDateOfBirth(), s.getGender(), s.getCgpa(), s.isActive() ? "Active" : "Inactive"
                });
            }
        }
    }

    private void showStudentDialog(Student student) {
        boolean isNew = (student == null);
        JDialog dialog = new JDialog(this, isNew ? "Add Student" : "Edit Student", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridLayout(0, 2, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField usernameField = new JTextField(isNew ? "" : student.getUsername());
        JPasswordField passwordField = new JPasswordField();
        JTextField fullNameField = new JTextField(isNew ? "" : student.getFullName());
        JTextField emailField = new JTextField(isNew ? "" : student.getEmail());
        JTextField phoneField = new JTextField(isNew ? "" : student.getPhone());
        JTextField departmentField = new JTextField(isNew ? "" : student.getDepartment());
        JTextField studentIdField = new JTextField(isNew ? "" : student.getStudentId());
        JTextField semesterField = new JTextField(isNew ? "" : String.valueOf(student.getSemester()));
        JTextField programField = new JTextField(isNew ? "" : student.getProgram());
        JDateChooser dobChooser = new JDateChooser(isNew ? null : Date.from(student.getDateOfBirth().atStartOfDay().atZone(java.time.ZoneId.systemDefault()).toInstant()));
        JComboBox<Gender> genderCombo = new JComboBox<>(Gender.values());
        if (!isNew) genderCombo.setSelectedItem(student.getGender());
        JTextField cgpaField = new JTextField(isNew ? "0.0" : String.valueOf(student.getCgpa()));
        JCheckBox activeCheck = new JCheckBox("Active", isNew ? true : student.isActive());

        p.add(new JLabel("Username:"));
        p.add(usernameField);
        p.add(new JLabel("Password (new):"));
        p.add(passwordField);
        p.add(new JLabel("Full Name:"));
        p.add(fullNameField);
        p.add(new JLabel("Email:"));
        p.add(emailField);
        p.add(new JLabel("Phone:"));
        p.add(phoneField);
        p.add(new JLabel("Department:"));
        p.add(departmentField);
        p.add(new JLabel("Student ID:"));
        p.add(studentIdField);
        p.add(new JLabel("Semester:"));
        p.add(semesterField);
        p.add(new JLabel("Program:"));
        p.add(programField);
        p.add(new JLabel("Date of Birth:"));
        p.add(dobChooser);
        p.add(new JLabel("Gender:"));
        p.add(genderCombo);
        p.add(new JLabel("CGPA:"));
        p.add(cgpaField);
        p.add(new JLabel("Active:"));
        p.add(activeCheck);

        JButton saveBtn = createModernButton("Save", new Color(39, 174, 96));
        saveBtn.addActionListener(e -> {
            try {
                String username = usernameField.getText().trim();
                if (username.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Username required");
                    return;
                }
                if (isNew && students.containsKey(username)) {
                    JOptionPane.showMessageDialog(dialog, "Username exists");
                    return;
                }
                String password = new String(passwordField.getPassword());
                String hash = password.isEmpty() ? (isNew ? PasswordUtil.hash("default") : student.getPasswordHash()) : PasswordUtil.hash(password);
                String fullName = fullNameField.getText();
                String email = emailField.getText();
                String phone = phoneField.getText();
                String dept = departmentField.getText();
                String sid = studentIdField.getText();
                int sem = Integer.parseInt(semesterField.getText());
                String prog = programField.getText();
                LocalDate dob = dobChooser.getDate() != null ? LocalDate.ofInstant(dobChooser.getDate().toInstant(), java.time.ZoneId.systemDefault()) : LocalDate.now();
                Gender gender = (Gender) genderCombo.getSelectedItem();
                double cgpa = Double.parseDouble(cgpaField.getText());
                boolean active = activeCheck.isSelected();

                Student newStudent = new Student(username, hash, fullName, email, phone, dept, sid, sem, prog, dob, gender);
                newStudent.setCgpa(cgpa);
                newStudent.setActive(active);

                students.put(username, newStudent);
                saveAllData();
                loadStudentTableData("");
                dialog.dispose();
                statusBar.setText("Student " + (isNew ? "added" : "updated"));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        p.add(saveBtn);

        dialog.add(p);
        dialog.setVisible(true);
    }

    private void showStudentDetails(Student student) {
        String details = "Username: " + student.getUsername() + "\n" +
                "Full Name: " + student.getFullName() + "\n" +
                "Student ID: " + student.getStudentId() + "\n" +
                "Email: " + student.getEmail() + "\n" +
                "Phone: " + student.getPhone() + "\n" +
                "Department: " + student.getDepartment() + "\n" +
                "Semester: " + student.getSemester() + "\n" +
                "Program: " + student.getProgram() + "\n" +
                "DOB: " + student.getDateOfBirth() + "\n" +
                "Gender: " + student.getGender() + "\n" +
                "CGPA: " + student.getCgpa() + "\n" +
                "Enrolled Courses: " + student.getEnrolledCourses() + "\n" +
                "Active: " + student.isActive();
        JOptionPane.showMessageDialog(this, details, "Student Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createCourseManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 35, 45));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Course Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JButton addButton = createModernButton("Add Course", new Color(39, 174, 96));
        addButton.addActionListener(e -> showCourseDialog(null));

        JButton editButton = createModernButton("Edit Course", new Color(241, 196, 15));
        editButton.addActionListener(e -> {
            int row = courseTable.getSelectedRow();
            if (row >= 0) {
                String code = (String) courseTableModel.getValueAt(row, 0);
                showCourseDialog(courses.get(code));
            } else {
                JOptionPane.showMessageDialog(this, "Select a course to edit.");
            }
        });

        JButton deleteButton = createModernButton("Delete Course", new Color(231, 76, 60));
        deleteButton.addActionListener(e -> {
            int row = courseTable.getSelectedRow();
            if (row >= 0) {
                String code = (String) courseTableModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Delete " + code + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    courses.remove(code);
                    for (Student s : students.values()) {
                        s.dropCourse(code);
                    }
                    saveAllData();
                    loadCourseTableData("");
                    statusBar.setText("Course deleted");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a course to delete.");
            }
        });

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setOpaque(false);
        header.add(title);
        header.add(addButton);
        header.add(editButton);
        header.add(deleteButton);

        courseSearchField = new JTextField(30);
        JButton searchBtn = createModernButton("Search", new Color(52, 152, 219));
        searchBtn.addActionListener(e -> loadCourseTableData(courseSearchField.getText()));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search Courses:"));
        searchPanel.add(courseSearchField);
        searchPanel.add(searchBtn);

        String[] columns = {"Code", "Name", "Description", "Credits", "Instructor", "Type", "Room", "Max Students", "Enrolled"};
        courseTableModel = new DefaultTableModel(columns, 0);
        courseTable = new JTable(courseTableModel);
        courseTable.setRowHeight(35);
        courseTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        courseTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        courseTable.getTableHeader().setBackground(new Color(50, 50, 60));
        courseTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(courseTable);
        scroll.getViewport().setBackground(new Color(40, 40, 50));

        loadCourseTableData("");

        panel.add(header, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.CENTER);
        panel.add(scroll, BorderLayout.SOUTH);

        return panel;
    }

    private void loadCourseTableData(String query) {
        courseTableModel.setRowCount(0);
        String lowerQuery = query.toLowerCase();
        for (Course c : courses.values()) {
            if (lowerQuery.isEmpty() || c.getName().toLowerCase().contains(lowerQuery) || c.getCode().toLowerCase().contains(lowerQuery)) {
                courseTableModel.addRow(new Object[]{
                        c.getCode(), c.getName(), c.getDescription(), c.getCredits(),
                        c.getInstructor(), c.getType(), c.getRoom(), c.getMaxStudents(),
                        c.getEnrolledStudents().size()
                });
            }
        }
    }

    private void showCourseDialog(Course course) {
        boolean isNew = (course == null);
        JDialog dialog = new JDialog(this, isNew ? "Add Course" : "Edit Course", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridLayout(0, 2, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField codeField = new JTextField(isNew ? "" : course.getCode());
        JTextField nameField = new JTextField(isNew ? "" : course.getName());
        JTextField descField = new JTextField(isNew ? "" : course.getDescription());
        JTextField creditsField = new JTextField(isNew ? "" : String.valueOf(course.getCredits()));
        JTextField instructorField = new JTextField(isNew ? "" : course.getInstructor());
        JComboBox<CourseType> typeCombo = new JComboBox<>(CourseType.values());
        if (!isNew) typeCombo.setSelectedItem(course.getType());
        JTextField roomField = new JTextField(isNew ? "" : course.getRoom());
        JTextField maxStudentsField = new JTextField(isNew ? "" : String.valueOf(course.getMaxStudents()));

        p.add(new JLabel("Code:"));
        p.add(codeField);
        p.add(new JLabel("Name:"));
        p.add(nameField);
        p.add(new JLabel("Description:"));
        p.add(descField);
        p.add(new JLabel("Credits:"));
        p.add(creditsField);
        p.add(new JLabel("Instructor:"));
        p.add(instructorField);
        p.add(new JLabel("Type:"));
        p.add(typeCombo);
        p.add(new JLabel("Room:"));
        p.add(roomField);
        p.add(new JLabel("Max Students:"));
        p.add(maxStudentsField);

        JButton saveBtn = createModernButton("Save", new Color(39, 174, 96));
        saveBtn.addActionListener(e -> {
            try {
                String code = codeField.getText().trim();
                if (code.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Code required");
                    return;
                }
                if (isNew && courses.containsKey(code)) {
                    JOptionPane.showMessageDialog(dialog, "Code exists");
                    return;
                }
                String name = nameField.getText();
                String desc = descField.getText();
                int credits = Integer.parseInt(creditsField.getText());
                String instructor = instructorField.getText();
                CourseType type = (CourseType) typeCombo.getSelectedItem();
                String room = roomField.getText();
                int max = Integer.parseInt(maxStudentsField.getText());

                Course newCourse = new Course(code, name, desc, credits, instructor, type, room, max);
                courses.put(code, newCourse);
                saveAllData();
                loadCourseTableData("");
                dialog.dispose();
                statusBar.setText("Course " + (isNew ? "added" : "updated"));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        p.add(saveBtn);

        dialog.add(p);
        dialog.setVisible(true);
    }

    private JPanel createAttendanceMarkingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 35, 45));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Mark Attendance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        attendanceCourseCombo = new JComboBox<>();
        for (Course c : courses.values()) {
            attendanceCourseCombo.addItem(c.getCode());
        }

        attendanceDateChooser = new JDateChooser();
        attendanceDateChooser.setDate(Date.from(LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));

        JButton loadBtn = createModernButton("Load Students", new Color(52, 152, 219));
        loadBtn.addActionListener(e -> loadMarkingTable());

        JButton saveBtn = createModernButton("Save Attendance", new Color(39, 174, 96));
        saveBtn.addActionListener(e -> saveAttendance());

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setOpaque(false);
        header.add(title);
        header.add(new JLabel("Course:"));
        header.add(attendanceCourseCombo);
        header.add(new JLabel("Date:"));
        header.add(attendanceDateChooser);
        header.add(loadBtn);
        header.add(saveBtn);

        String[] columns = {"Student ID", "Name", "Status"};
        markingTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };
        markingTable = new JTable(markingTableModel);
        markingTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(new JComboBox<>(AttendanceStatus.values())));
        markingTable.setRowHeight(35);

        JScrollPane scroll = new JScrollPane(markingTable);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void loadMarkingTable() {
        markingTableModel.setRowCount(0);
        String courseCode = (String) attendanceCourseCombo.getSelectedItem();
        Course course = courses.get(courseCode);
        if (course != null) {
            for (String sid : course.getEnrolledStudents()) {
                Student s = findStudentByStudentId(sid);
                if (s != null) {
                    markingTableModel.addRow(new Object[]{sid, s.getFullName(), AttendanceStatus.PRESENT});
                }
            }
        }
    }

    private Student findStudentByStudentId(String sid) {
        for (Student s : students.values()) {
            if (s.getStudentId().equals(sid)) {
                return s;
            }
        }
        return null;
    }

    private void saveAttendance() {
        String courseCode = (String) attendanceCourseCombo.getSelectedItem();
        LocalDate date = attendanceDateChooser.getDate() != null ?
                LocalDate.ofInstant(attendanceDateChooser.getDate().toInstant(), java.time.ZoneId.systemDefault()) : LocalDate.now();
        String markedBy = currentUser.getUsername();

        for (int row = 0; row < markingTableModel.getRowCount(); row++) {
            String sid = (String) markingTableModel.getValueAt(row, 0);
            AttendanceStatus status = (AttendanceStatus) markingTableModel.getValueAt(row, 2);
            AttendanceRecord record = new AttendanceRecord(sid, courseCode, date, status, "", markedBy);
            attendanceRecords.add(record);
        }
        saveAllData();
        statusBar.setText("Attendance saved");
    }

    private JPanel createAttendanceReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 35, 45));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Attendance Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        attendanceSearchField = new JTextField(30);
        JButton searchBtn = createModernButton("Search", new Color(52, 152, 219));
        searchBtn.addActionListener(e -> loadAttendanceTableData(attendanceSearchField.getText()));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setOpaque(false);
        header.add(title);
        header.add(new JLabel("Search (Student ID/Course/Date):"));
        header.add(attendanceSearchField);
        header.add(searchBtn);

        String[] columns = {"ID", "Student ID", "Course", "Date", "Status", "Remarks", "Marked By"};
        attendanceTableModel = new DefaultTableModel(columns, 0);
        attendanceTable = new JTable(attendanceTableModel);
        attendanceTable.setRowHeight(35);

        JScrollPane scroll = new JScrollPane(attendanceTable);

        loadAttendanceTableData("");

        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void loadAttendanceTableData(String query) {
        attendanceTableModel.setRowCount(0);
        String lowerQuery = query.toLowerCase();
        for (AttendanceRecord r : attendanceRecords) {
            String dateStr = r.getDate().toString();
            if (lowerQuery.isEmpty() || r.getStudentId().toLowerCase().contains(lowerQuery) ||
                    r.getCourseCode().toLowerCase().contains(lowerQuery) || dateStr.contains(lowerQuery)) {
                attendanceTableModel.addRow(new Object[]{
                        r.getId(), r.getStudentId(), r.getCourseCode(), dateStr, r.getStatus(), r.getRemarks(), r.getMarkedBy()
                });
            }
        }
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(35, 35, 45));
        panel.add(new JLabel("Settings - Configure system settings here."));
        return panel;
    }

    private JButton createModernButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bgColor.brighter()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bgColor); }
        });
        return btn;
    }

    @SuppressWarnings("unchecked")
    private void loadAllData() {
        try {
            if (Files.exists(Paths.get(USERS_FILE))) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
                    users.putAll((Map<String, User>) ois.readObject());
                }
            }
            if (Files.exists(Paths.get(STUDENTS_FILE))) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(STUDENTS_FILE))) {
                    students.putAll((Map<String, Student>) ois.readObject());
                }
            }
            if (Files.exists(Paths.get(COURSES_FILE))) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(COURSES_FILE))) {
                    courses.putAll((Map<String, Course>) ois.readObject());
                }
            }
            if (Files.exists(Paths.get(ATTENDANCE_FILE))) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ATTENDANCE_FILE))) {
                    attendanceRecords.addAll((List<AttendanceRecord>) ois.readObject());
                }
            }
            if (Files.exists(Paths.get(DEPARTMENTS_FILE))) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DEPARTMENTS_FILE))) {
                    departments.putAll((Map<String, Department>) ois.readObject());
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Data load error: " + e.getMessage());
        }
    }

    private void saveAllData() {
        try {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) { oos.writeObject(users); }
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(STUDENTS_FILE))) { oos.writeObject(students); }
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(COURSES_FILE))) { oos.writeObject(courses); }
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ATTENDANCE_FILE))) { oos.writeObject(attendanceRecords); }
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DEPARTMENTS_FILE))) { oos.writeObject(departments); }
            statusBar.setText("All data saved successfully");
        } catch (Exception e) {
            statusBar.setText("Save error: " + e.getMessage());
        }
    }

    private void createDefaultDataIfNeeded() {
        if (users.isEmpty()) {
            users.put("kabeer", new User("kabeer", PasswordUtil.hash("shahani"), Role.ADMIN,
                    "Kabeer Shahani", "kabeer@example.com", "000-000-0000", "Administration"));

            users.put("teacher", new User("teacher", PasswordUtil.hash("shahani"), Role.TEACHER,
                    "Dr. John Smith", "teacher@example.com", "111-111-1111", "Computer Science"));

            // Add more students
            Student student1 = new Student("student1", PasswordUtil.hash("shahani"),
                    "Alice Johnson", "alice@example.com", "222-222-2222", "Computer Science",
                    "S001", 3, "BSc Computer Science", LocalDate.of(2002, 5, 15), Gender.FEMALE);
            students.put("student1", student1);

            Student student2 = new Student("student2", PasswordUtil.hash("shahani"),
                    "Bob Smith", "bob@example.com", "333-333-3333", "Computer Science",
                    "S002", 4, "BSc Computer Science", LocalDate.of(2001, 8, 20), Gender.MALE);
            students.put("student2", student2);

            Student student3 = new Student("student3", PasswordUtil.hash("shahani"),
                    "Carol Davis", "carol@example.com", "444-444-4444", "Mechanical Engineering",
                    "S003", 2, "BSc Mechanical Engineering", LocalDate.of(2003, 2, 10), Gender.FEMALE);
            students.put("student3", student3);

            // Courses
            Course course1 = new Course("CS101", "Intro to Programming", "Basic concepts", 3, "teacher", CourseType.LECTURE, "A101", 50);
            course1.enrollStudent("S001");
            course1.enrollStudent("S002");
            courses.put("CS101", course1);

            Course course2 = new Course("ME201", "Mechanics", "Engineering mechanics", 4, "teacher", CourseType.LAB, "B201", 30);
            course2.enrollStudent("S003");
            courses.put("ME201", course2);

            saveAllData();
        }
    }

    private void showDashboard() { cardLayout.show(mainPanel, "DASHBOARD"); statusBar.setText("Dashboard"); }
    private void showStudentManagement() { cardLayout.show(mainPanel, "STUDENT_MGMT"); statusBar.setText("Student Management"); }
    private void showCourseManagement() { cardLayout.show(mainPanel, "COURSE_MGMT"); statusBar.setText("Course Management"); }
    private void showAttendanceMarking() { cardLayout.show(mainPanel, "ATTENDANCE_MARK"); statusBar.setText("Mark Attendance"); }
    private void showAttendanceReports() { cardLayout.show(mainPanel, "ATTENDANCE_REPORTS"); statusBar.setText("Attendance Reports"); }
    private void showSettings() { cardLayout.show(mainPanel, "SETTINGS"); statusBar.setText("Settings"); }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this, "Modern Attendance System v1.0 - © 2026", "About", JOptionPane.INFORMATION_MESSAGE);
    }

    static class PasswordUtil {
        static String hash(String password) {
            try {
                byte[] salt = new byte[16];
                new SecureRandom().nextBytes(salt);
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                md.update(salt);
                byte[] hashed = md.digest(password.getBytes());
                return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hashed);
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }
        }

        static boolean verify(String password, String stored) {
            try {
                String[] parts = stored.split(":");
                byte[] salt = Base64.getDecoder().decode(parts[0]);
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                md.update(salt);
                byte[] hashed = md.digest(password.getBytes());
                return parts[1].equals(Base64.getEncoder().encodeToString(hashed));
            } catch (Exception e) {
                return false;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ModernAttendanceSystem().setVisible(true));
    }
}