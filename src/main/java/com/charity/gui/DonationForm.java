package com.charity.gui;

import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.dao.Interfaces.IVolunteerDAO;
import com.charity.model.Donation;
import com.charity.model.Donor;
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
import java.time.LocalDate;
import java.util.List;

public class DonationForm extends JPanel {

    private final IDonationDAO dao;
    private final IDonorDAO donorDAO;
    private final IVolunteerDAO volunteerDAO;

    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"مالي", "عيني"});
    private final JComboBox<DonorChoice> donorBox = new JComboBox<>();
    private final JComboBox<VolunteerChoice> volunteerBox = new JComboBox<>();
    private final JTextField amountField = new JTextField();
    private final JTextField currencyField = new JTextField();
    private final JTextField paymentField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final JTextField searchField = new JTextField(15);
    private final JLabel summaryLabel = new JLabel();
    private final JLabel remainingAmountLabel = new JLabel();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"الرقم", "النوع", "المتبرع", "المتطوع", "المبلغ", "العملة",
                    "طريقة الدفع", "التاريخ", "الوصف"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public DonationForm(IDonationDAO dao, IDonorDAO donorDAO, IVolunteerDAO volunteerDAO) {
        this.dao = dao;
        this.donorDAO = donorDAO;
        this.volunteerDAO = volunteerDAO;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "بيانات التبرع"));
        formPanel.add(new JLabel("النوع *"));
        formPanel.add(typeBox);
        formPanel.add(new JLabel("المتبرع *"));
        formPanel.add(donorBox);
        formPanel.add(new JLabel("المتطوع (اختياري)"));
        formPanel.add(volunteerBox);
        formPanel.add(new JLabel("المبلغ (للتبرع المالي فقط) *"));
        formPanel.add(amountField);
        formPanel.add(new JLabel("العملة (للتبرع المالي فقط) *"));
        formPanel.add(currencyField);
        formPanel.add(new JLabel("طريقة الدفع (للتبرع المالي فقط) *"));
        formPanel.add(paymentField);
        formPanel.add(new JLabel("الوصف (مطلوب للتبرع العيني)"));
        formPanel.add(descriptionField);

        JPanel editor = new JPanel(new BorderLayout());
        editor.add(formPanel, BorderLayout.CENTER);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "سجل التبرعات"));
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, editor, tableScroll);
        splitPane.setResizeWeight(0.52);
        splitPane.setOneTouchExpandable(true);
        splitPane.setDividerSize(9);
        add(splitPane, BorderLayout.CENTER);

        JButton searchBtn = new JButton("بحث بالاسم");
        searchBtn.addActionListener(e -> search());
        JButton donorIdBtn = new JButton("بحث برقم المتبرع");
        donorIdBtn.addActionListener(e -> searchByDonorId());
        JButton availableBtn = new JButton("المتاح للمساعدات");
        availableBtn.addActionListener(e -> showAvailableForAid());
        JButton refreshBtn = new JButton("تحديث");
        refreshBtn.addActionListener(e -> refresh());
        JButton deleteBtn = new JButton("حذف المحدد");
        deleteBtn.addActionListener(e -> deleteSelected());

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        searchControls.add(new JLabel("اسم المتبرع / رقمه:"));
        searchControls.add(searchField);
        searchControls.add(searchBtn);
        searchControls.add(donorIdBtn);
        searchControls.add(availableBtn);

        JPanel recordControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        recordControls.add(refreshBtn);
        JButton updateBtn = new JButton("تعديل المحدد");
        updateBtn.addActionListener(e -> updateSelected());
        updateBtn.setEnabled(false);
        recordControls.add(updateBtn);
        deleteBtn.setEnabled(false);
        recordControls.add(deleteBtn);
        JButton clearBtn = new JButton("مسح الحقول");
        clearBtn.addActionListener(e -> {
            clearForm();
            table.clearSelection();
        });
        JButton addBtn = new JButton("إضافة تبرع");
        addBtn.addActionListener(e -> addDonation());
        recordControls.add(addBtn, 0);
        recordControls.add(clearBtn);

        JPanel summaries = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 3));
        summaries.add(summaryLabel);
        summaries.add(remainingAmountLabel);

        JPanel south = new JPanel(new GridLayout(3, 1, 0, 2));
        south.add(searchControls);
        south.add(recordControls);
        south.add(summaries);
        add(south, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener((ListSelectionListener) e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
                updateBtn.setEnabled(table.getSelectedRow() >= 0);
                deleteBtn.setEnabled(table.getSelectedRow() >= 0);
            }
        });

        applyComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        refresh();
    }

    private void addDonation() {
        try {
            Donation.DonationType type = selectedDonationType();

            DonorChoice selectedDonor = (DonorChoice) donorBox.getSelectedItem();
            if (selectedDonor == null || selectedDonor.id == 0) {
                throw new IllegalArgumentException("اختر متبرعًا");
            }
            int donorId = selectedDonor.id;
            VolunteerChoice selectedVolunteer = (VolunteerChoice) volunteerBox.getSelectedItem();
            Integer volunteerId = selectedVolunteer == null || selectedVolunteer.id == 0
                    ? null : selectedVolunteer.id;

            if (donorDAO.findById(donorId) == null) {
                throw new IllegalArgumentException("لم يتم العثور على المتبرع رقم " + donorId);
            }
            if (volunteerId != null && volunteerDAO.findById(volunteerId) == null) {
                throw new IllegalArgumentException("لم يتم العثور على المتطوع رقم " + volunteerId);
            }

            Donation d = new Donation();
            d.settype(type);
            d.setdonorId(donorId);
            d.setvolunteerId(volunteerId);
            d.setdate(LocalDate.now());
            d.setdescription(GuiUtil.emptyToNull(descriptionField.getText()));

            if (type == Donation.DonationType.FINANCIAL) {
                d.setamount(GuiUtil.parseDecimal(amountField.getText(), "المبلغ"));
                d.setcurrency(requiredCurrency());
                d.setpaymentMethod(GuiUtil.required(paymentField.getText(), "طريقة الدفع"));
            } else {
                GuiUtil.required(descriptionField.getText(), "الوصف");
                d.setamount(null);
                d.setcurrency(null);
                d.setpaymentMethod(null);
            }

            d.validate();      // مهم: الـ DAO مش بيعملها
            dao.insert(d);

            clearForm();
            refresh();
            GuiUtil.showInfo(this, "تمت إضافة التبرع بنجاح");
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
            Donation d = dao.findById(id);
            if (d == null) {
                throw new IllegalArgumentException("لم يتم العثور على التبرع");
            }

            Donation.DonationType type = selectedDonationType();
            DonorChoice selectedDonor = (DonorChoice) donorBox.getSelectedItem();
            if (selectedDonor == null || selectedDonor.id == 0) {
                throw new IllegalArgumentException("اختر متبرعًا");
            }
            int donorId = selectedDonor.id;
            VolunteerChoice selectedVolunteer = (VolunteerChoice) volunteerBox.getSelectedItem();
            Integer volunteerId = selectedVolunteer == null || selectedVolunteer.id == 0
                    ? null : selectedVolunteer.id;

            if (donorDAO.findById(donorId) == null) {
                throw new IllegalArgumentException("لم يتم العثور على المتبرع رقم " + donorId);
            }
            if (volunteerId != null && volunteerDAO.findById(volunteerId) == null) {
                throw new IllegalArgumentException("لم يتم العثور على المتطوع رقم " + volunteerId);
            }

            d.settype(type);
            d.setdonorId(donorId);
            d.setvolunteerId(volunteerId);
            d.setdescription(GuiUtil.emptyToNull(descriptionField.getText()));

            if (type == Donation.DonationType.FINANCIAL) {
                d.setamount(GuiUtil.parseDecimal(amountField.getText(), "المبلغ"));
                d.setcurrency(requiredCurrency());
                d.setpaymentMethod(GuiUtil.required(paymentField.getText(), "طريقة الدفع"));
            } else {
                GuiUtil.required(descriptionField.getText(), "الوصف");
                d.setamount(null);
                d.setcurrency(null);
                d.setpaymentMethod(null);
            }

            d.validate();
            dao.update(d);
            clearForm();
            table.clearSelection();
            refresh();
            GuiUtil.showInfo(this, "تم تحديث التبرع بنجاح");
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
            Donation d = dao.findById(id);
            if (d == null) {
                return;
            }
            if (d.gettype() != null) {
                typeBox.setSelectedIndex(d.gettype() == Donation.DonationType.FINANCIAL ? 0 : 1);
            }
            selectDonor(d.getdonorId());
            selectVolunteer(d.getvolunteerID());
            amountField.setText(d.getamount() == null ? "" : d.getamount().toPlainString());
            currencyField.setText(d.getcurrency() == null ? "" : d.getcurrency());
            paymentField.setText(d.getpaymentMethod() == null ? "" : d.getpaymentMethod());
            descriptionField.setText(d.getdescription() == null ? "" : d.getdescription());
            java.math.BigDecimal remainingAmount = dao.getRemainingAmount(id);
            remainingAmountLabel.setText(remainingAmount == null
                    ? "المبلغ المتبقي: غير متاح"
                    : "المبلغ المتبقي: " + remainingAmount.toPlainString());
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
        if (!GuiUtil.confirm(this, "هل تريد حذف التبرع رقم " + id + "؟")) {
            return;
        }
        try {
            dao.delete(id);   // بيترفض لو التبرع مربوط بمساعدة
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
                loadTable(dao.searchByDonorName(keyword));
            }
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void searchByDonorId() {
        try {
            int donorId = GuiUtil.parseInt(searchField.getText(), "رقم المتبرع");
            loadTable(dao.findByDonorId(donorId));
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void showAvailableForAid() {
        try {
            loadTable(dao.findAvailableForAid());
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    public void refresh() {
        try {
            refreshPeopleChoices();
            loadTable(dao.findAll());
            updateSummary();
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void updateSummary() {
        summaryLabel.setText("عدد التبرعات: " + dao.count()
                + " | إجمالي التبرعات المالية الاسمي: " + dao.sumFinancial());
    }

    private void loadTable(List<Donation> list) {
        tableModel.setRowCount(0);
        for (Donation d : list) {
            tableModel.addRow(new Object[]{
                    d.getid(),
                    d.gettype() == Donation.DonationType.FINANCIAL ? "مالي" : "عيني",
                    d.getdonorName(),
                    d.getvolunteerName(),
                    d.getamount(),
                    d.getcurrency(),
                    d.getpaymentMethod(),
                    d.getdate(),
                    d.getdescription()
            });
        }
    }

    private void clearForm() {
        typeBox.setSelectedIndex(0);
        donorBox.setSelectedIndex(donorBox.getItemCount() > 0 ? 0 : -1);
        volunteerBox.setSelectedIndex(volunteerBox.getItemCount() > 0 ? 0 : -1);
        amountField.setText("");
        currencyField.setText("");
        paymentField.setText("");
        descriptionField.setText("");
        remainingAmountLabel.setText("");
    }

    private Donation.DonationType selectedDonationType() {
        return typeBox.getSelectedIndex() == 0
                ? Donation.DonationType.FINANCIAL : Donation.DonationType.IN_KIND;
    }

    private String requiredCurrency() {
        String currency = GuiUtil.required(currencyField.getText(), "العملة");
        if (currency.length() > 30) {
            throw new IllegalArgumentException("اسم العملة يجب ألا يتجاوز 30 حرفًا");
        }
        return currency;
    }

    private void refreshPeopleChoices() {
        DonorChoice selectedDonor = (DonorChoice) donorBox.getSelectedItem();
        VolunteerChoice selectedVolunteer = (VolunteerChoice) volunteerBox.getSelectedItem();
        donorBox.removeAllItems();
        donorBox.addItem(new DonorChoice(0, "اختر المتبرع"));
        for (Donor donor : donorDAO.findAll()) {
            donorBox.addItem(new DonorChoice(donor.getId(), donor.getName()));
        }
        volunteerBox.removeAllItems();
        volunteerBox.addItem(new VolunteerChoice(0, "بدون متطوع"));
        for (Volunteer volunteer : volunteerDAO.findAll()) {
            volunteerBox.addItem(new VolunteerChoice(volunteer.getId(), volunteer.getName()));
        }
        if (selectedDonor != null) {
            selectDonor(selectedDonor.id);
        }
        if (selectedVolunteer != null) {
            selectVolunteer(selectedVolunteer.id == 0 ? null : selectedVolunteer.id);
        }
    }

    private void selectDonor(int donorId) {
        for (int i = 0; i < donorBox.getItemCount(); i++) {
            if (donorBox.getItemAt(i).id == donorId) {
                donorBox.setSelectedIndex(i);
                return;
            }
        }
        donorBox.setSelectedIndex(donorBox.getItemCount() > 0 ? 0 : -1);
    }

    private void selectVolunteer(Integer volunteerId) {
        if (volunteerId == null) {
            volunteerBox.setSelectedIndex(volunteerBox.getItemCount() > 0 ? 0 : -1);
            return;
        }
        for (int i = 0; i < volunteerBox.getItemCount(); i++) {
            if (volunteerBox.getItemAt(i).id == volunteerId) {
                volunteerBox.setSelectedIndex(i);
                return;
            }
        }
        volunteerBox.setSelectedIndex(volunteerBox.getItemCount() > 0 ? 0 : -1);
    }

    private static final class DonorChoice {
        private final int id;
        private final String name;

        private DonorChoice(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return id == 0 ? name : name + " (رقم " + id + ")";
        }
    }

    private static final class VolunteerChoice {
        private final int id;
        private final String name;

        private VolunteerChoice(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return id == 0 ? name : name + " (رقم " + id + ")";
        }
    }
}