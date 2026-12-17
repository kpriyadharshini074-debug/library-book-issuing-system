package library.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import library.dao.StudentDAO;
import library.model.Student;
import library.util.Dialogs;
import library.util.UITheme;
import library.util.Validators;

public class StudentPanel extends JPanel {
    private final StudentDAO studentDAO = new StudentDAO();
    private final JTextField idField = UITheme.textField();
    private final JTextField nameField = UITheme.textField();
    private final JTextField departmentField = UITheme.textField();
    private final JTextField contactField = UITheme.textField();
    private final JTextField emailField = UITheme.textField();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Student ID", "Name", "Department", "Contact", "Email"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public StudentPanel() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        add(header(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(formCard(), BorderLayout.NORTH);
        UITheme.applyTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFromSelection();
            }
        });
    }

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel title = new JLabel("Student Management");
        title.setFont(UITheme.font(28, true));
        title.setForeground(UITheme.NAVY);
        JLabel subtitle = new JLabel("Register students and keep their department and contact details current.");
        subtitle.setFont(UITheme.font(14, false));
        subtitle.setForeground(UITheme.MUTED);
        panel.add(title, BorderLayout.NORTH);
        panel.add(subtitle, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel formCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(16, 16, 12, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        place(card, gbc, 0, 0, "Student ID", idField);
        place(card, gbc, 2, 0, "Name", nameField);
        place(card, gbc, 0, 1, "Department", departmentField);
        place(card, gbc, 2, 1, "Contact", contactField);
        place(card, gbc, 0, 2, "Email", emailField);

        JButton addButton = UITheme.primaryButton("Register");
        JButton updateButton = UITheme.primaryButton("Update");
        JButton deleteButton = UITheme.dangerButton("Delete");
        JButton clearButton = UITheme.quietButton("Clear");
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearForm());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;
        card.add(actions, gbc);
        return card;
    }

    private void place(JPanel card, GridBagConstraints gbc, int x, int y, String label, JTextField field) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        card.add(UITheme.label(label), gbc);
        gbc.gridx = x + 1;
        gbc.weightx = 1;
        card.add(field, gbc);
    }

    public void refresh() {
        try {
            List<Student> students = studentDAO.findAll();
            model.setRowCount(0);
            for (Student student : students) {
                model.addRow(new Object[]{
                        student.getStudentId(),
                        student.getName(),
                        student.getDepartment(),
                        student.getContact(),
                        student.getEmail()
                });
            }
        } catch (SQLException ex) {
            Dialogs.error(this, "Could not load students. " + ex.getMessage());
        }
    }

    private void addStudent() {
        if (!idField.isEnabled()) {
            Dialogs.error(this, "Clear the form before registering a new student.");
            return;
        }
        try {
            studentDAO.add(readStudent());
            Dialogs.info(this, "Student registered.");
            clearForm();
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void updateStudent() {
        if (idField.isEnabled()) {
            Dialogs.error(this, "Select a student from the table before updating.");
            return;
        }
        try {
            studentDAO.update(readStudent());
            Dialogs.info(this, "Student record updated.");
            clearForm();
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Select a student from the table before deleting.");
            return;
        }
        String studentId = String.valueOf(model.getValueAt(row, 0));
        String name = String.valueOf(model.getValueAt(row, 1));
        if (!Dialogs.confirm(this, "Delete " + name + " (" + studentId + ")?")) {
            return;
        }
        try {
            studentDAO.delete(studentId);
            Dialogs.info(this, "Student deleted.");
            clearForm();
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private Student readStudent() {
        return new Student(
                Validators.requireCode(idField.getText(), "Student ID"),
                Validators.requireText(nameField.getText(), "Name", 150),
                Validators.requireText(departmentField.getText(), "Department", 100),
                Validators.requireContact(contactField.getText()),
                Validators.optionalEmail(emailField.getText()));
    }

    private void fillFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(String.valueOf(model.getValueAt(row, 0)));
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        departmentField.setText(String.valueOf(model.getValueAt(row, 2)));
        contactField.setText(String.valueOf(model.getValueAt(row, 3)));
        Object email = model.getValueAt(row, 4);
        emailField.setText(email == null ? "" : String.valueOf(email));
        idField.setEnabled(false);
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        departmentField.setText("");
        contactField.setText("");
        emailField.setText("");
        idField.setEnabled(true);
        table.clearSelection();
    }
}
