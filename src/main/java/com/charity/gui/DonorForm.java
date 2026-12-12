package com.charity.gui;

import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.model.Donor;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.util.List;

public class DonorForm extends JPanel {

    private final IDonorDAO dao;

    // خانات الإدخال
    private final JTextField nameField = new JTextField();
    private final JTextField nationalIdField = new JTextField();
    private final JTextField countryField = new JTextField();
    private final JTextField cityField = new JTextField();
    private final JTextField phonesField = new JTextField();
    private final JTextField searchField = new JTextField(15);
    private final JLabel summaryLabel = new JLabel("عدد المتبرعين: ٠");

    // الجدول
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"الرقم", "الاسم", "الرقم القومي", "الدولة", "المدينة", "أرقام الهاتف"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public DonorForm(IDonorDAO dao) {
        this.dao = dao;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "بيانات المتبرع"));
        formPanel.add(new JLabel("الاسم *"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("الرقم القومي *"));
        formPanel.add(nationalIdField);
        formPanel.add(new JLabel("الدولة *"));
        formPanel.add(countryField);
        formPanel.add(new JLabel("المدينة *"));
        formPanel.add(cityField);
        formPanel.add(new JLabel("أرقام الهاتف (مفصولة بفاصلة)"));
        formPanel.add(phonesField);

        JPanel editor = new JPanel(new BorderLayout());
        editor.add(formPanel, BorderLayout.CENTER);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "سجل المتبرعين"));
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
        JButton addBtn = new JButton("إضافة متبرع");
        addBtn.addActionListener(e -> addDonor());

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        searchControls.add(new JLabel("بحث باسم المتبرع:"));
        searchControls.add(searchField);
        searchControls.add(searchBtn);
        searchControls.add(refreshBtn);
        searchControls.add(summaryLabel);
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

    // ---------- Actions ----------

    private void addDonor() {
        try {
            String name = GuiUtil.required(nameField.getText(), "الاسم");
            String nationalId = GuiUtil.required(nationalIdField.getText(), "الرقم القومي");
            String country = GuiUtil.required(countryField.getText(), "الدولة");
            String city = GuiUtil.required(cityField.getText(), "المدينة");
            List<String> phones = GuiUtil.splitCsv(phonesField.getText());

            Donor d = new Donor(0, name, nationalId, country, city, phones);
            dao.insert(d);

            clearForm();
            refresh();
            GuiUtil.showInfo(this, "تمت إضافة المتبرع بنجاح");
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
            String nationalId = GuiUtil.required(nationalIdField.getText(), "الرقم القومي");
            String country = GuiUtil.required(countryField.getText(), "الدولة");
            String city = GuiUtil.required(cityField.getText(), "المدينة");
            List<String> phones = GuiUtil.splitCsv(phonesField.getText());

            Donor d = new Donor(id, name, nationalId, country, city, phones);
            dao.update(d);

            clearForm();
            table.clearSelection();
            refresh();
            GuiUtil.showInfo(this, "تم تحديث بيانات المتبرع بنجاح");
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
            Donor d = dao.findById(id);
            if (d == null) {
                return;
            }
            nameField.setText(d.getName() == null ? "" : d.getName());
            nationalIdField.setText(d.getNationalId() == null ? "" : d.getNationalId());
            countryField.setText(d.getCountry() == null ? "" : d.getCountry());
            cityField.setText(d.getCity() == null ? "" : d.getCity());
            phonesField.setText(d.getPhones() == null ? "" : String.join(", ", d.getPhones()));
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
        if (!GuiUtil.confirm(this, "هل تريد حذف المتبرع رقم " + id + "؟")) {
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
            summaryLabel.setText("عدد المتبرعين: " + dao.count());
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    // ---------- Helpers ----------

    private void loadTable(List<Donor> donors) {
        tableModel.setRowCount(0);
        for (Donor d : donors) {
            tableModel.addRow(new Object[]{
                    d.getId(),
                    d.getName(),
                    d.getNationalId(),
                    d.getCountry(),
                    d.getCity(),
                    String.join(", ", d.getPhones())
            });
        }
    }

    private void clearForm() {
        nameField.setText("");
        nationalIdField.setText("");
        countryField.setText("");
        cityField.setText("");
        phonesField.setText("");
    }
}