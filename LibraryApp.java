import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import com.toedter.calendar.JDateChooser;
import net.proteanit.sql.DbUtils;
import javax.swing.table.DefaultTableModel;

public class LibraryApp extends JFrame {
    Connection conn;
    int loggedInUserId = -1;

    public LibraryApp() {
        connectDB();
        showStartPage();
    }

    void connectDB() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/library_db", "USER NAME", "PASSWORD");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Reusable button styling
    JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setPreferredSize(new Dimension(180, 45));
        return btn;
    }

    void showStartPage() {
        JFrame frame = new JFrame("Library System");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(null);

        JLabel title = new JLabel("📚 LIBRARY MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBounds(300, 100, 800, 80);
        frame.add(title);

        JButton userBtn = createButton("Login as User");
        JButton hostBtn = createButton("Login as Host");

        userBtn.setBounds(500, 250, 250, 60);
        hostBtn.setBounds(500, 350, 250, 60);

        frame.add(userBtn);
        frame.add(hostBtn);

        userBtn.addActionListener(e -> {
            frame.dispose();
            showLoginPage("user");
        });

        hostBtn.addActionListener(e -> {
            frame.dispose();
            showLoginPage("host");
        });

        frame.setVisible(true);
    }

    void showLoginPage(String type) {
        JFrame login = new JFrame("Login - " + type.toUpperCase());
        login.setExtendedState(JFrame.MAXIMIZED_BOTH);
        login.setLayout(null);

        JLabel uLabel = new JLabel("Username:");
        JLabel pLabel = new JLabel("Password:");
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton loginBtn = createButton("Login");
        JButton signUpBtn = createButton("Sign Up");

        uLabel.setBounds(500, 250, 100, 30);
        pLabel.setBounds(500, 300, 100, 30);
        userField.setBounds(620, 250, 200, 30);
        passField.setBounds(620, 300, 200, 30);
        loginBtn.setBounds(500, 370, 140, 40);
        signUpBtn.setBounds(670, 370, 140, 40);

        login.add(uLabel);
        login.add(pLabel);
        login.add(userField);
        login.add(passField);
        login.add(loginBtn);
        login.add(signUpBtn);

        loginBtn.addActionListener(e -> {
            try {
                String table = type.equals("host") ? "host" : "user";
                PreparedStatement pst = conn.prepareStatement("SELECT * FROM " + table + " WHERE username=? AND password=?");
                pst.setString(1, userField.getText());
                pst.setString(2, new String(passField.getPassword()));
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    loggedInUserId = rs.getInt("id");
                    JOptionPane.showMessageDialog(null, "Login Successful!");
                    login.dispose();
                    if (type.equals("host")) showHostDashboard();
                    else showUserHome();
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid credentials!");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        signUpBtn.addActionListener(e -> {
            login.dispose();
            showSignupPage(type);
        });

        login.setVisible(true);
    }

    void showSignupPage(String type) {
        JFrame signup = new JFrame("Sign Up - " + type.toUpperCase());
        signup.setExtendedState(JFrame.MAXIMIZED_BOTH);
        signup.setLayout(null);

        String[] labels = {"Name", "Age", "Address", "Username", "Password", "Contact"};
        JTextField[] fields = new JTextField[6];
        for (int i = 0; i < 6; i++) fields[i] = new JTextField();

        int y = 200;
        for (int i = 0; i < 6; i++) {
            JLabel lbl = new JLabel(labels[i] + ":");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lbl.setBounds(500, y, 120, 30);
            fields[i].setBounds(640, y, 200, 30);
            signup.add(lbl);
            signup.add(fields[i]);
            y += 50;
        }

        JButton submit = createButton("Submit");
        submit.setBounds(580, y, 150, 45);
        signup.add(submit);

        submit.addActionListener(e -> {
            try {
                String table = type.equals("host") ? "host" : "user";
                PreparedStatement pst = conn.prepareStatement(
                        "INSERT INTO " + table + " (name, age, address, username, password, contact) VALUES (?, ?, ?, ?, ?, ?)");
                pst.setString(1, fields[0].getText());
                pst.setInt(2, Integer.parseInt(fields[1].getText()));
                pst.setString(3, fields[2].getText());
                pst.setString(4, fields[3].getText());
                pst.setString(5, fields[4].getText());
                pst.setString(6, fields[5].getText());
                pst.executeUpdate();
                JOptionPane.showMessageDialog(null, "Registered Successfully!");
                signup.dispose();
                showLoginPage(type);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        signup.setVisible(true);
    }

    // ✅ HOST DASHBOARD
    void showHostDashboard() {
        JFrame host = new JFrame("Host - Manage Library Books");
        host.setExtendedState(JFrame.MAXIMIZED_BOTH);
        host.setLocationRelativeTo(null);
        host.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));

        JButton addBtn = createButton("➕ Add Book");
        JButton returnBtn = createButton("♻️ Mark as Returned");
        JButton deleteBtn = createButton("🗑️ Delete Book");
        JButton refreshBtn = createButton("🔄 Refresh");
        JButton backBtn = createButton("⬅ Back to Main Menu");

        topPanel.add(addBtn);
        topPanel.add(returnBtn);
        topPanel.add(deleteBtn);
        topPanel.add(refreshBtn);
        topPanel.add(backBtn);

        JTable table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));

        host.add(topPanel, BorderLayout.NORTH);
        host.add(scrollPane, BorderLayout.CENTER);

        loadBooksIntoTable(table, "");

        addBtn.addActionListener(e -> showAddBookDialog(table));
        refreshBtn.addActionListener(e -> loadBooksIntoTable(table, ""));

        returnBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(host, "Select a book first!");
                return;
            }
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            int bookId = Integer.parseInt(model.getValueAt(row, 0).toString());
            String status = model.getValueAt(row, 7).toString();

            if (status.equalsIgnoreCase("Not Booked")) {
                JOptionPane.showMessageDialog(host, "Already returned!");
                return;
            }

            try {
                PreparedStatement pst1 = conn.prepareStatement("DELETE FROM bookings WHERE book_id=?");
                pst1.setInt(1, bookId);
                pst1.executeUpdate();

                PreparedStatement pst2 = conn.prepareStatement("UPDATE books SET booked_status='Not Booked' WHERE id=?");
                pst2.setInt(1, bookId);
                pst2.executeUpdate();

                JOptionPane.showMessageDialog(host, "Book marked as returned!");
                loadBooksIntoTable(table, "");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(host, "Select a book to delete!");
                return;
            }
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            int bookId = Integer.parseInt(model.getValueAt(row, 0).toString());

            int confirm = JOptionPane.showConfirmDialog(host, "Are you sure?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    PreparedStatement pst = conn.prepareStatement("DELETE FROM books WHERE id=?");
                    pst.setInt(1, bookId);
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(host, "Book deleted!");
                    loadBooksIntoTable(table, "");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        backBtn.addActionListener(e -> {
            host.dispose();
            showStartPage();
        });

        host.setVisible(true);
    }

    void showAddBookDialog(JTable table) {
        JDialog dialog = new JDialog();
        dialog.setTitle("Add New Book");
        dialog.setSize(400, 450);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(null);

        String[] labels = {"Name", "Author", "Price", "Category", "Theme", "Language"};
        JTextField[] fields = new JTextField[6];

        int y = 40;
        for (int i = 0; i < 6; i++) {
            JLabel lbl = new JLabel(labels[i] + ":");
            lbl.setBounds(40, y, 100, 30);
            fields[i] = new JTextField();
            fields[i].setBounds(150, y, 180, 30);
            dialog.add(lbl);
            dialog.add(fields[i]);
            y += 50;
        }

        JButton add = createButton("Add Book");
        add.setBounds(120, y, 150, 40);
        dialog.add(add);

        add.addActionListener(e -> {
            try {
                PreparedStatement pst = conn.prepareStatement(
                    "INSERT INTO books (name, author, price, category, theme, language, booked_status) VALUES (?, ?, ?, ?, ?, ?, 'Not Booked')");
                for (int i = 0; i < 6; i++) pst.setString(i + 1, fields[i].getText());
                pst.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Book added!");
                dialog.dispose();
                loadBooksIntoTable(table, "");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        dialog.setVisible(true);
    }

    // ✅ USER HOME PAGE
    void showUserHome() {
        JFrame user = new JFrame("Library - User Home");
        user.setExtendedState(JFrame.MAXIMIZED_BOTH);
        user.setLocationRelativeTo(null);
        user.setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));

        JButton searchBtn = createButton("🔍 Search Book");
        JButton refreshBtn = createButton("🔄 Refresh");
        JButton bookBtn = createButton("📘 Book Selected");
        JButton backBtn = createButton("⬅ Back to Main Menu");

        top.add(searchBtn);
        top.add(refreshBtn);
        top.add(bookBtn);
        top.add(backBtn);

        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        top.add(new JLabel("Search:"));
        top.add(searchField);

        JTable table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));

        JPanel bookPanel = new JPanel() {
            private Image bg = new ImageIcon("bookshelf.jpg").getImage();
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
        bookPanel.setLayout(new BorderLayout());
        bookPanel.add(scrollPane, BorderLayout.CENTER);

        user.add(top, BorderLayout.NORTH);
        user.add(bookPanel, BorderLayout.CENTER);

        loadBooksIntoTable(table, "");

        searchBtn.addActionListener(e -> loadBooksIntoTable(table, searchField.getText().trim()));
        refreshBtn.addActionListener(e -> loadBooksIntoTable(table, ""));

        bookBtn.addActionListener(e -> showBookingPage());

        backBtn.addActionListener(e -> {
            user.dispose();
            showStartPage();
        });

        user.setVisible(true);
    }

    // ✅ BOOKING PAGE
    void showBookingPage() {
        JFrame booking = new JFrame("Book Booking");
        booking.setSize(500, 350);
        booking.setLayout(null);
        booking.setLocationRelativeTo(null);

        JLabel bLabel = new JLabel("Booking Date:");
        JLabel rLabel = new JLabel("Return Date:");
        JDateChooser bDate = new JDateChooser();
        JDateChooser rDate = new JDateChooser();
        JButton submit = createButton("Submit");

        bLabel.setBounds(80, 70, 150, 30);
        rLabel.setBounds(80, 130, 150, 30);
        bDate.setBounds(220, 70, 150, 30);
        rDate.setBounds(220, 130, 150, 30);
        submit.setBounds(160, 200, 150, 40);

        booking.add(bLabel);
        booking.add(rLabel);
        booking.add(bDate);
        booking.add(rDate);
        booking.add(submit);

        submit.addActionListener(e -> {
            try {
                LocalDate start = new java.sql.Date(bDate.getDate().getTime()).toLocalDate();
                LocalDate end = new java.sql.Date(rDate.getDate().getTime()).toLocalDate();
                long days = ChronoUnit.DAYS.between(start, end);

                if (days > 30) {
                    JOptionPane.showMessageDialog(null, "It is not possible to keep the booking for more than 30 days");
                } else {
                    JOptionPane.showMessageDialog(null, "Booked Successfully!");
                    booking.dispose();
                    showUserHome();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Select both dates!");
            }
        });

        booking.setVisible(true);
    }

    void loadBooksIntoTable(JTable table, String search) {
        try {
            String sql = "SELECT id AS 'ID', name AS 'NAME', author AS 'AUTHOR', category AS 'CATEGORY', theme AS 'THEME', language AS 'LANGUAGE', price AS 'PRICE', booked_status AS 'STATUS' FROM books";
            if (search != null && !search.isEmpty()) {
                sql += " WHERE name LIKE '%" + search + "%' OR author LIKE '%" + search + "%'";
            }
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            table.setModel(DbUtils.resultSetToTableModel(rs));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new LibraryApp();
    }
}


