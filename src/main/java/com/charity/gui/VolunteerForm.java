package com.charity.gui;

import com.charity.dao.Interfaces.IVolunteerDAO;
import com.charity.model.Volunteer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class VolunteerForm extends JPanel {

    private final IVolunteerDAO dao;

    private final JTextField nameField = new JTextField();
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"", "ذكر", "أنثى"});
    private final JTextField phoneField = new JTextField();
    private final JTextField roleField = new JTextField();
    private final JTextField searchField = new JTextField(15);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"الرقم", "الاسم", "النوع", "الهاتف", "الدور"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public VolunteerForm(IVolunteerDAO dao) {
        this.dao = dao;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "بيانات المتطوع"));
        formPanel.add(new JLabel("الاسم *"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("النوع"));
        formPanel.add(genderBox);
        formPanel.add(new JLabel("الهاتف"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("الدور"));
        formPanel.add(roleField);

        JPanel editor = new JPanel(new BorderLayout());
        editor.add(formPanel, BorderLayout.CENTER);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "سجل المتطوعين"));
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, editor, tableScroll);
        splitPane.setResizeWeight(0.42);
        splitPane.setOneTouchExpandable(true);
        splitPane.setDividerSize(9);
        add(splitPane, BorderLayout.CENTER);

        JButton searchBtn = new JButton("بحث");
        searchBtn.addActionListener(e -> search());
        JButton refreshBtn = new JButton("تحديث");
        refreshBtn.addActionListener(e -> refresh());
        JButton deleteBtn = new JButton("حذف المحدد");
        deleteBtn.addActionListener(e -> deleteSelected());

        JButton updateBtn = new JButton("تعديل المحدد");
        updateBtn.addActionListener(e -> updateSelected());
        JButton clearBtn = new JButton("مسح الحقول");
        clearBtn.addActionListener(e -> {
            clearForm();
            table.clearSelection();
        });
        JButton addBtn = new JButton("إضافة متطوع");
        addBtn.addActionListener(e -> addVolunteer());

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        searchControls.add(new JLabel("بحث باسم المتطوع:"));
        searchControls.add(searchField);
        searchControls.add(searchBtn);
        searchControls.add(refreshBtn);
        JPanel recordControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        recordControls.add(addBtn);
        recordControls.add(updateBtn);
        recordControls.add(deleteBtn);
        recordControls.add(clearBtn);
        JPanel south = new JPanel(new GridLayout(2, 1, 0, 3));
        south.add(searchControls);
        south.add(recordControls);
        add(south, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener((ListSelectionListener) e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
                updateBtn.setEnabled(table.getSelectedRow() >= 0);
                deleteBtn.setEnabled(table.getSelectedRow() >= 0);
            }
        });
        updateBtn.setEnabled(false);
        deleteBtn.setEnabled(false);

        applyComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        refresh();
    }

    private void addVolunteer() {
        try {
            String name = GuiUtil.required(nameField.getText(), "الاسم");

            Volunteer v = new Volunteer();
            v.setName(name);
            v.setGender(selectedGender());
            v.setPhone(GuiUtil.emptyToNull(phoneField.getText()));
            v.setRole(GuiUtil.emptyToNull(roleField.getText()));

            dao.insert(v);

            clearForm();
            refresh();
            GuiUtil.showInfo(this, "تمت إضافة المتطوع بنجاح");
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void updateSelected() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            GuiUtil.showInfo(this, "اختر سجلًا من الجدول أولًا");
            return;
        }
        try {
            String name = GuiUtil.required(nameField.getText(), "الاسم");
            Volunteer v = dao.findById(id);
            if (v == null) {
                throw new IllegalArgumentException("لم يتم العثور على المتطوع");
            }
            v.setName(name);
            v.setGender(selectedGender());
            v.setPhone(GuiUtil.emptyToNull(phoneField.getText()));
            v.setRole(GuiUtil.emptyToNull(roleField.getText()));

            dao.update(v);
            clearForm();
            table.clearSelection();
            refresh();
            GuiUtil.showInfo(this, "تم تحديث بيانات المتطوع بنجاح");
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void fillFormFromSelection() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            return;
        }
        try {
            Volunteer v = dao.findById(id);
            if (v == null) {
                return;
            }
            nameField.setText(v.getName() == null ? "" : v.getName());
            if (v.getGender() == null) {
                genderBox.setSelectedIndex(0);
            } else {
                genderBox.setSelectedIndex(v.getGender() == Volunteer.Gender.MALE ? 1 : 2);
            }
            phoneField.setText(v.getPhone() == null ? "" : v.getPhone());
            roleField.setText(v.getRole() == null ? "" : v.getRole());
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void deleteSelected() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            GuiUtil.showInfo(this, "اختر سجلًا من الجدول أولًا");
            return;
        }
        if (!GuiUtil.confirm(this, "هل تريد حذف المتطوع رقم " + id + "؟")) {
            return;
        }
        try {
            dao.delete(id);
            refresh();
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void search() {
        try {
            String keyword = searchField.getText().trim();
            if (keyword.isEmpty()) {
                refresh();
            } else {
                loadTable(dao.searchByName(keyword));
            }
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    public void refresh() {
        try {
            loadTable(dao.findAll());
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void loadTable(List<Volunteer> volunteers) {
        tableModel.setRowCount(0);
        for (Volunteer v : volunteers) {
            tableModel.addRow(new Object[]{
                    v.getId(),
                    v.getName(),
                    v.getGender() == null ? "" : v.getGender() == Volunteer.Gender.MALE ? "ذكر" : "أنثى",
                    v.getPhone(),
                    v.getRole()
            });
        }
    }

    private void clearForm() {
        nameField.setText("");
        genderBox.setSelectedIndex(0);
        phoneField.setText("");
        roleField.setText("");
    }

    private Volunteer.Gender selectedGender() {
        return switch (genderBox.getSelectedIndex()) {
            case 1 -> Volunteer.Gender.MALE;
            case 2 -> Volunteer.Gender.FEMALE;
            default -> null;
        };
    }
}