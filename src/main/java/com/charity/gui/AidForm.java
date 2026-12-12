package com.charity.gui;

import com.charity.dao.Interfaces.IAidDAO;
import com.charity.dao.Interfaces.IBeneficiaryDAO;
import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.model.Aid;
import com.charity.model.Donation;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AidForm extends JPanel {

    private final IAidDAO dao;
    private final IBeneficiaryDAO beneficiaryDAO;
    private final IDonationDAO donationDAO;

    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"مالي", "عيني"});
    private final JTextField amountField = new JTextField();
    private final JTextArea descriptionField = new JTextArea(3, 24);
    private final JTextField filterField = new JTextField(8);
    private final JTextField beneficiarySearchField = new JTextField(12);
    private final JTextField donationSearchField = new JTextField(12);
    private final JLabel summaryLabel = new JLabel("عدد المساعدات: ٠");
    private final JLabel beneficiarySelectionLabel = new JLabel("لم يتم اختيار مستفيدين");
    private final JLabel donationSelectionLabel = new JLabel("لم يتم اختيار تبرعات");
    private final JLabel allocationSummaryLabel = new JLabel("المبلغ المخصص: ٠");
    private final JLabel noBeneficiaryResultsLabel = new JLabel();
    private final JLabel noDonationResultsLabel = new JLabel();
    private final JButton updateButton = new JButton("تعديل المحدد");
    private final JButton deleteButton = new JButton("حذف المحدد");
    private final JButton allocateAmountButton = new JButton("توزيع المبلغ تلقائيًا");
    private final JPanel beneficiaryChoicesPanel = new JPanel();
    private final JPanel donationChoicesPanel = new JPanel();
    private final List<BeneficiaryChoiceRow> beneficiaryChoiceRows = new ArrayList<>();
    private final List<DonationChoiceRow> donationChoiceRows = new ArrayList<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"الرقم", "النوع", "المبلغ", "الوصف", "التاريخ",
                    "المستفيدون", "التبرعات المرتبطة"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public AidForm(IAidDAO dao, IBeneficiaryDAO beneficiaryDAO, IDonationDAO donationDAO) {
        this.dao = dao;
        this.beneficiaryDAO = beneficiaryDAO;
        this.donationDAO = donationDAO;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel detailsPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        detailsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "تفاصيل المساعدة"));
        detailsPanel.add(createLabeledField("نوع المساعدة *", typeBox));
        detailsPanel.add(createLabeledField("المبلغ (للمساعدة المالية)", amountField));
        descriptionField.setLineWrap(true);
        descriptionField.setWrapStyleWord(true);
        JScrollPane descriptionScroll = new JScrollPane(descriptionField);
        descriptionScroll.setPreferredSize(new Dimension(260, 74));
        detailsPanel.add(createLabeledField("الوصف / تفاصيل الحالة", descriptionScroll));

        beneficiaryChoicesPanel.setLayout(new BoxLayout(beneficiaryChoicesPanel, BoxLayout.Y_AXIS));
        JPanel beneficiaryPanel = new JPanel(new BorderLayout(6, 6));
        beneficiaryPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "المستفيدون (يمكن اختيار أكثر من مستفيد)"));
        JPanel beneficiarySearchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 2));
        beneficiarySearchPanel.add(new JLabel("بحث بالاسم:"));
        beneficiarySearchPanel.add(beneficiarySearchField);
        beneficiaryPanel.add(beneficiarySearchPanel, BorderLayout.NORTH);
        JScrollPane beneficiaryChoicesScroll = new JScrollPane(beneficiaryChoicesPanel);
        beneficiaryChoicesScroll.setPreferredSize(new Dimension(300, 180));
        beneficiaryPanel.add(beneficiaryChoicesScroll, BorderLayout.CENTER);
        beneficiaryPanel.add(beneficiarySelectionLabel, BorderLayout.SOUTH);

        donationChoicesPanel.setLayout(new BoxLayout(donationChoicesPanel, BoxLayout.Y_AXIS));
        JPanel donationPanel = new JPanel(new BorderLayout(6, 6));
        donationPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "التبرعات المرتبطة (اختيار متعدد)"));
        JPanel donationSearchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 2));
        donationSearchField.setToolTipText("بحث برقم التبرع أو اسم المتبرع");
        donationSearchPanel.add(new JLabel("بحث:"));
        donationSearchPanel.add(donationSearchField);
        allocateAmountButton.setToolTipText(
                "يوزع مبلغ المساعدة على التبرعات المختارة حسب الرصيد المتاح");
        allocateAmountButton.addActionListener(event -> allocateAidAmount());
        donationSearchPanel.add(allocateAmountButton);
        donationPanel.add(donationSearchPanel, BorderLayout.NORTH);
        JScrollPane donationChoicesScroll = new JScrollPane(donationChoicesPanel);
        donationChoicesScroll.setPreferredSize(new Dimension(440, 180));
        donationPanel.add(donationChoicesScroll, BorderLayout.CENTER);
        JPanel donationSummaryPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        donationSummaryPanel.add(donationSelectionLabel);
        donationSummaryPanel.add(allocationSummaryLabel);
        donationPanel.add(donationSummaryPanel, BorderLayout.SOUTH);

        JPanel associationsPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        associationsPanel.add(beneficiaryPanel);
        associationsPanel.add(donationPanel);

        JPanel editorPanel = new JPanel(new BorderLayout(8, 8));
        editorPanel.add(detailsPanel, BorderLayout.NORTH);
        editorPanel.add(associationsPanel, BorderLayout.CENTER);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "سجل المساعدات"));
        JSplitPane contentSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, editorPanel, tableScroll);
        contentSplit.setResizeWeight(0.54);
        contentSplit.setOneTouchExpandable(true);
        contentSplit.setDividerSize(9);
        add(contentSplit, BorderLayout.CENTER);

        JButton filterBtn = new JButton("تصفية");
        filterBtn.addActionListener(e -> filterByBeneficiary());
        JButton refreshBtn = new JButton("تحديث");
        refreshBtn.addActionListener(e -> refresh());
        updateButton.addActionListener(e -> updateSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        JButton clearBtn = new JButton("مسح الحقول");
        clearBtn.addActionListener(e -> {
            clearForm();
            table.clearSelection();
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 3));
        filters.add(new JLabel("تصفية برقم المستفيد:"));
        filters.add(filterField);
        filters.add(filterBtn);
        filters.add(refreshBtn);
        filters.add(summaryLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 3));
        JButton addBtn = new JButton("إضافة مساعدة");
        addBtn.addActionListener(e -> addAid());
        actions.add(addBtn);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearBtn);
        JPanel south = new JPanel(new GridLayout(2, 1, 0, 3));
        south.add(filters);
        south.add(actions);
        add(south, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener((ListSelectionListener) e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
                updateSelectionActions();
            }
        });

        typeBox.addActionListener(e -> {
            try {
                amountField.setEnabled(selectedAidType() == Aid.AidType.FINANCIAL);
                refreshDonationChoices(getSelectedAid(), true);
            } catch (Exception exception) {
                GuiUtil.showError(this, exception);
            }
        });
        amountField.getDocument().addDocumentListener(
                new SimpleDocumentListener(this::updateAllocationSummary));
        beneficiarySearchField.getDocument().addDocumentListener(
                new SimpleDocumentListener(this::applyBeneficiaryFilter));
        donationSearchField.getDocument().addDocumentListener(
                new SimpleDocumentListener(this::applyDonationFilter));
        applyComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        updateSelectionActions();
        refreshBeneficiaryChoices(null, false);
        refreshDonationChoices(null, false);
        refresh();
    }

    private void addAid() {
        try {
            Aid.AidType type = selectedAidType();

            List<Integer> beneficiaryIds = selectedBeneficiaryIds();
            if (beneficiaryIds.isEmpty()) {
                throw new IllegalArgumentException("اختر مستفيدًا واحدًا على الأقل");
            }

            Aid a = new Aid();
            if (type == Aid.AidType.FINANCIAL) {
                a.setAmount(GuiUtil.parseDecimal(amountField.getText(), "المبلغ"));
            }
            a.setType(type);
            a.setDate(LocalDate.now());
            a.setDescription(GuiUtil.emptyToNull(descriptionField.getText()));
            a.setBeneficiaryIds(beneficiaryIds);
            a.setDonationLinks(selectedDonationLinks());

            if (type == Aid.AidType.IN_KIND) {
                GuiUtil.required(descriptionField.getText(), "الوصف");
                a.setAmount(null);
            }

            dao.insert(a);   // الـ DAO بيعمل validation للروابط والمبالغ

            clearForm();
            refresh();
            GuiUtil.showInfo(this, "تمت إضافة المساعدة بنجاح");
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
            Aid a = dao.findById(id);
            if (a == null) {
                throw new IllegalArgumentException("لم يتم العثور على المساعدة");
            }

            Aid.AidType type = selectedAidType();
            List<Integer> beneficiaryIds = selectedBeneficiaryIds();
            if (beneficiaryIds.isEmpty()) {
                throw new IllegalArgumentException("اختر مستفيدًا واحدًا على الأقل");
            }
            List<Aid.DonationLink> links = selectedDonationLinks();
            String description = GuiUtil.emptyToNull(descriptionField.getText());

            if (type == Aid.AidType.FINANCIAL) {
                BigDecimal amount = GuiUtil.parseDecimal(amountField.getText(), "المبلغ");
                if (a.getType() == Aid.AidType.IN_KIND) {
                    a.setAmount(amount);
                }
                a.setType(type);
                a.setAmount(amount);
            } else {
                GuiUtil.required(descriptionField.getText(), "الوصف");
                a.setType(type);
                a.setAmount(null);
            }
            a.setDescription(description);
            a.setBeneficiaryIds(beneficiaryIds);
            a.setDonationLinks(links);
            a.validateDonationLinksTotal();

            dao.update(a);
            clearForm();
            table.clearSelection();
            refresh();
            GuiUtil.showInfo(this, "تم تحديث المساعدة بنجاح");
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
            Aid a = dao.findById(id);
            if (a == null) {
                return;
            }
            if (a.getType() != null) {
                typeBox.setSelectedIndex(a.getType() == Aid.AidType.FINANCIAL ? 0 : 1);
            }
            amountField.setText(a.getAmount() == null ? "" : a.getAmount().toPlainString());
            descriptionField.setText(a.getDescription() == null ? "" : a.getDescription());
            refreshBeneficiaryChoices(a, false);
            refreshDonationChoices(a, false);
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private List<Aid.DonationLink> selectedDonationLinks() {
        List<Aid.DonationLink> links = new ArrayList<>();
        for (DonationChoiceRow row : donationChoiceRows) {
            if (row.checkBox.isSelected()) {
                BigDecimal used = GuiUtil.emptyToNull(row.amountField.getText()) == null
                        ? null : GuiUtil.parseDecimal(row.amountField.getText(), "المبلغ المستخدم");
                links.add(new Aid.DonationLink(row.donation.getid(), used));
            }
        }
        return links;
    }

    private void allocateAidAmount() {
        try {
            if (selectedAidType() != Aid.AidType.FINANCIAL) {
                throw new IllegalArgumentException("التوزيع التلقائي متاح للمساعدة المالية فقط");
            }
            BigDecimal amount = GuiUtil.parseDecimal(amountField.getText(), "المبلغ");
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("يجب أن يكون مبلغ المساعدة أكبر من صفر");
            }
            List<DonationChoiceRow> selectedRows = donationChoiceRows.stream()
                    .filter(row -> row.checkBox.isSelected()
                            && row.donation.gettype() == Donation.DonationType.FINANCIAL)
                    .toList();
            if (selectedRows.isEmpty()) {
                throw new IllegalArgumentException("اختر تبرعًا ماليًا واحدًا على الأقل");
            }

            String currency = selectedRows.get(0).donation.getcurrency();
            boolean hasMixedCurrencies = selectedRows.stream()
                    .anyMatch(row -> !nullToEmpty(currency).equalsIgnoreCase(
                            nullToEmpty(row.donation.getcurrency())));
            if (hasMixedCurrencies) {
                throw new IllegalArgumentException(
                        "اختر تبرعات بعملة واحدة فقط لتوزيع المبلغ تلقائيًا");
            }

            BigDecimal remainingToAllocate = amount;
            for (DonationChoiceRow row : selectedRows) {
                BigDecimal available = row.availableAmount == null
                        ? BigDecimal.ZERO : row.availableAmount;
                BigDecimal allocated = remainingToAllocate.min(available);
                if (allocated.signum() > 0) {
                    row.amountField.setText(allocated.toPlainString());
                    remainingToAllocate = remainingToAllocate.subtract(allocated);
                } else {
                    row.checkBox.setSelected(false);
                    row.amountField.setText("");
                    row.amountField.setEnabled(false);
                }
            }
            updateSelectionCounts();
            if (remainingToAllocate.signum() > 0) {
                GuiUtil.showInfo(this, "تم توزيع " + amount.subtract(remainingToAllocate).toPlainString()
                        + " من " + amount.toPlainString() + ". لا يكفي رصيد التبرعات المختارة لتغطية الباقي.");
            } else {
                GuiUtil.showInfo(this, "تم توزيع مبلغ المساعدة على التبرعات المختارة");
            }
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private List<Integer> selectedBeneficiaryIds() {
        List<Integer> ids = new ArrayList<>();
        for (BeneficiaryChoiceRow row : beneficiaryChoiceRows) {
            if (row.checkBox.isSelected()) {
                ids.add(row.beneficiary.getId());
            }
        }
        return ids;
    }

    private void refreshBeneficiaryChoices(Aid existingAid, boolean preserveCurrentSelections) {
        try {
            List<Integer> selectedIds = new ArrayList<>();
            if (preserveCurrentSelections) {
                selectedIds.addAll(selectedBeneficiaryIds());
            } else if (existingAid != null && existingAid.getBeneficiaryIds() != null) {
                selectedIds.addAll(existingAid.getBeneficiaryIds());
            }

            beneficiaryChoiceRows.clear();
            beneficiaryChoicesPanel.removeAll();
            for (com.charity.model.Beneficiary beneficiary : beneficiaryDAO.findAll()) {
                JCheckBox checkBox = new JCheckBox(beneficiary.getName()
                        + " (رقم " + beneficiary.getId() + ")");
                checkBox.setSelected(selectedIds.contains(beneficiary.getId()));
                checkBox.addActionListener(event -> updateSelectionCounts());
                BeneficiaryChoiceRow row = new BeneficiaryChoiceRow(beneficiary, checkBox);
                beneficiaryChoiceRows.add(row);
                checkBox.setAlignmentX(LEFT_ALIGNMENT);
                beneficiaryChoicesPanel.add(checkBox);
            }
            beneficiaryChoicesPanel.add(noBeneficiaryResultsLabel);
            GuiUtil.styleComponentTree(beneficiaryChoicesPanel);
            applyBeneficiaryFilter();
            beneficiaryChoicesPanel.revalidate();
            beneficiaryChoicesPanel.repaint();
            updateSelectionCounts();
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void refreshDonationChoices(Aid existingAid, boolean preserveCurrentSelections) {
        try {
            Map<Integer, String> selectedLinks = new LinkedHashMap<>();
            if (preserveCurrentSelections) {
                for (DonationChoiceRow row : donationChoiceRows) {
                    if (row.checkBox.isSelected()) {
                        selectedLinks.put(row.donation.getid(), row.amountField.getText());
                    }
                }
            } else if (existingAid != null && existingAid.getDonationLinks() != null) {
                for (Aid.DonationLink link : existingAid.getDonationLinks()) {
                    selectedLinks.put(link.getDonationId(), link.getUsedAmount() == null
                            ? "" : link.getUsedAmount().toPlainString());
                }
            }

            donationChoiceRows.clear();
            donationChoicesPanel.removeAll();
            for (Donation donation : donationDAO.findAll()) {
                boolean selected = selectedLinks.containsKey(donation.getid());
                Donation.DonationType requiredDonationType =
                        selectedAidType() == Aid.AidType.FINANCIAL
                                ? Donation.DonationType.FINANCIAL
                                : Donation.DonationType.IN_KIND;
                if (donation.gettype() != requiredDonationType) {
                    continue;
                }

                BigDecimal remaining = donation.gettype() == Donation.DonationType.FINANCIAL
                        ? donationDAO.getRemainingAmount(donation.getid()) : null;
                if (!selected && requiredDonationType == Donation.DonationType.FINANCIAL
                        && (remaining == null || remaining.signum() <= 0)) {
                    continue;
                }
                String selectedAmount = selectedLinks.get(donation.getid());
                BigDecimal selectedUsedAmount = null;
                if (selected && selectedAmount != null
                        && selectedAmount.trim().matches("(?:\\d+(?:\\.\\d*)?|\\.\\d+)")) {
                    selectedUsedAmount = new BigDecimal(selectedAmount.trim());
                }
                if (selectedUsedAmount != null && remaining != null) {
                    remaining = remaining.add(selectedUsedAmount);
                }

                String donorName = donation.getdonorName() == null
                        ? "متبرع غير معروف" : donation.getdonorName();
                String detail = donation.getid() + " " + donorName;
                String amountDetail;
                if (donation.gettype() == Donation.DonationType.FINANCIAL) {
                    amountDetail = donation.getamount() + " " + nullToEmpty(donation.getcurrency());
                    if (remaining != null) {
                        amountDetail += " | المتاح: " + remaining.toPlainString();
                    }
                } else {
                    amountDetail = "تبرع عيني";
                }
                JCheckBox checkBox = new JCheckBox("تبرع رقم " + detail);
                checkBox.setSelected(selected);
                JTextField amountField = new JTextField(9);
                amountField.setToolTipText("المبلغ المستخدم من هذا التبرع للمساعدة");
                amountField.setText(selectedAmount == null ? "" : selectedAmount);
                BigDecimal availableAmount = remaining;
                amountField.setEnabled(checkBox.isSelected()
                        && donation.gettype() == Donation.DonationType.FINANCIAL);
                amountField.getDocument().addDocumentListener(
                        new SimpleDocumentListener(this::updateAllocationSummary));
                checkBox.addActionListener(event -> {
                    amountField.setEnabled(checkBox.isSelected()
                            && donation.gettype() == Donation.DonationType.FINANCIAL);
                    updateSelectionCounts();
                });

                JPanel rowPanel = new JPanel(new BorderLayout(6, 2));
                JPanel choiceDetails = new JPanel();
                choiceDetails.setLayout(new BoxLayout(choiceDetails, BoxLayout.Y_AXIS));
                choiceDetails.add(checkBox);
                choiceDetails.add(new JLabel(amountDetail));
                rowPanel.add(choiceDetails, BorderLayout.CENTER);
                JPanel amountPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
                amountPanel.add(new JLabel("المستخدم:"));
                amountPanel.add(amountField);
                rowPanel.add(amountPanel, BorderLayout.WEST);
                rowPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(225, 231, 236)),
                        BorderFactory.createEmptyBorder(3, 5, 3, 5)));
                rowPanel.setAlignmentX(LEFT_ALIGNMENT);
                donationChoicesPanel.add(rowPanel);
                donationChoiceRows.add(
                        new DonationChoiceRow(donation, checkBox, amountField, rowPanel, availableAmount));
            }
            donationChoicesPanel.add(noDonationResultsLabel);
            GuiUtil.styleComponentTree(donationChoicesPanel);
            applyDonationFilter();
            donationChoicesPanel.revalidate();
            donationChoicesPanel.repaint();
            updateSelectionCounts();
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void applyBeneficiaryFilter() {
        String filter = beneficiarySearchField.getText().trim().toLowerCase(Locale.ROOT);
        int visibleCount = 0;
        for (BeneficiaryChoiceRow row : beneficiaryChoiceRows) {
            boolean visible = filter.isEmpty()
                    || row.beneficiary.getName().toLowerCase(Locale.ROOT).contains(filter);
            row.checkBox.setVisible(visible);
            if (visible) {
                visibleCount++;
            }
        }
        noBeneficiaryResultsLabel.setText(beneficiaryChoiceRows.isEmpty()
                ? "لا يوجد مستفيدون مسجلون" : "لا توجد نتائج مطابقة");
        noBeneficiaryResultsLabel.setVisible(visibleCount == 0);
        beneficiaryChoicesPanel.revalidate();
    }

    private void applyDonationFilter() {
        String filter = donationSearchField.getText().trim().toLowerCase(Locale.ROOT);
        int visibleCount = 0;
        for (DonationChoiceRow row : donationChoiceRows) {
            String donorName = row.donation.getdonorName() == null
                    ? "" : row.donation.getdonorName().toLowerCase(Locale.ROOT);
            boolean visible = filter.isEmpty()
                    || Integer.toString(row.donation.getid()).contains(filter)
                    || donorName.contains(filter);
            row.rowPanel.setVisible(visible);
            if (visible) {
                visibleCount++;
            }
        }
        noDonationResultsLabel.setText(donationChoiceRows.isEmpty()
                ? "لا توجد تبرعات مناسبة لهذا النوع من المساعدة" : "لا توجد نتائج مطابقة");
        noDonationResultsLabel.setVisible(visibleCount == 0);
        donationChoicesPanel.revalidate();
    }

    private Aid getSelectedAid() {
        int id = GuiUtil.getSelectedId(table);
        return id < 0 ? null : dao.findById(id);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private void updateSelectionCounts() {
        long beneficiaryCount = beneficiaryChoiceRows.stream()
                .filter(row -> row.checkBox.isSelected()).count();
        long donationCount = donationChoiceRows.stream()
                .filter(row -> row.checkBox.isSelected()).count();
        beneficiarySelectionLabel.setText("تم اختيار " + beneficiaryCount + " مستفيد");
        donationSelectionLabel.setText("تم اختيار " + donationCount + " تبرع");
        updateAllocationSummary();
    }

    private void updateAllocationSummary() {
        BigDecimal allocated = BigDecimal.ZERO;
        for (DonationChoiceRow row : donationChoiceRows) {
            if (row.checkBox.isSelected()
                    && row.donation.gettype() == Donation.DonationType.FINANCIAL) {
                String text = row.amountField.getText().trim();
                if (text.matches("(?:\\d+(?:\\.\\d*)?|\\.\\d+)")) {
                    allocated = allocated.add(new BigDecimal(text));
                }
            }
        }
        String totalText = allocated.stripTrailingZeros().toPlainString();
        if (selectedAidType() == Aid.AidType.FINANCIAL
                && amountField.getText().trim().matches("(?:\\d+(?:\\.\\d*)?|\\.\\d+)")) {
            BigDecimal aidAmount = new BigDecimal(amountField.getText().trim());
            BigDecimal remaining = aidAmount.subtract(allocated).max(BigDecimal.ZERO);
            allocationSummaryLabel.setText("المخصص: " + totalText
                    + " | المتبقي من مبلغ المساعدة: "
                    + remaining.stripTrailingZeros().toPlainString());
        } else {
            allocationSummaryLabel.setText("إجمالي المبلغ المخصص: " + totalText);
        }
    }

    private void updateSelectionActions() {
        boolean selected = GuiUtil.getSelectedId(table) >= 0;
        updateButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private void deleteSelected() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            GuiUtil.showInfo(this, "اختر سجلًا من الجدول أولًا");
            return;
        }
        if (!GuiUtil.confirm(this, "هل تريد حذف المساعدة رقم " + id + "؟")) {
            return;
        }
        try {
            dao.delete(id);
            refresh();
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void filterByBeneficiary() {
        try {
            String text = filterField.getText().trim();
            if (text.isEmpty()) {
                refresh();
            } else {
                int beneficiaryId = GuiUtil.parseInt(text, "رقم المستفيد");
                loadTable(dao.findByBeneficiaryId(beneficiaryId));
            }
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    public void refresh() {
        try {
            int selectedId = GuiUtil.getSelectedId(table);
            Aid selectedAid = selectedId < 0 ? null : dao.findById(selectedId);
            loadTable(dao.findAll());
            summaryLabel.setText("عدد المساعدات: " + dao.count());
            if (selectedId >= 0) {
                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    if (Integer.parseInt(tableModel.getValueAt(row, 0).toString()) == selectedId) {
                        table.setRowSelectionInterval(row, row);
                        break;
                    }
                }
            }
            refreshBeneficiaryChoices(selectedAid, true);
            refreshDonationChoices(selectedAid, true);
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void loadTable(List<Aid> list) {
        Map<Integer, String> beneficiaryNames = new LinkedHashMap<>();
        for (com.charity.model.Beneficiary beneficiary : beneficiaryDAO.findAll()) {
            beneficiaryNames.put(beneficiary.getId(), beneficiary.getName());
        }
        tableModel.setRowCount(0);
        for (Aid a : list) {
            tableModel.addRow(new Object[]{
                    a.getId(),
                    a.getType() == Aid.AidType.FINANCIAL ? "مالي" : "عيني",
                    a.getAmount(),
                    a.getDescription(),
                    a.getDate(),
                    beneficiaryNamesToText(a.getBeneficiaryIds(), beneficiaryNames),
                    linksToText(a.getDonationLinks())
            });
        }
    }

    private String beneficiaryNamesToText(List<Integer> ids, Map<Integer, String> beneficiaryNames) {
        List<String> names = new ArrayList<>();
        for (Integer id : ids) {
            names.add(beneficiaryNames.getOrDefault(id, "مستفيد رقم " + id));
        }
        return String.join("، ", names);
    }

    private String linksToText(List<Aid.DonationLink> links) {
        StringBuilder sb = new StringBuilder();
        for (Aid.DonationLink link : links) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(link.getDonationId());
            if (link.getUsedAmount() != null) {
                sb.append(":").append(link.getUsedAmount());
            }
        }
        return sb.toString();
    }

    private void clearForm() {
        table.clearSelection();
        typeBox.setSelectedIndex(0);
        amountField.setEnabled(true);
        amountField.setText("");
        allocateAmountButton.setEnabled(true);
        descriptionField.setText("");
        beneficiarySearchField.setText("");
        donationSearchField.setText("");
        refreshBeneficiaryChoices(null, false);
        refreshDonationChoices(null, false);
    }

    private Aid.AidType selectedAidType() {
        return typeBox.getSelectedIndex() == 0 ? Aid.AidType.FINANCIAL : Aid.AidType.IN_KIND;
    }

    private static final class DonationChoiceRow {
        private final Donation donation;
        private final JCheckBox checkBox;
        private final JTextField amountField;
        private final JPanel rowPanel;
        private final BigDecimal availableAmount;

        private DonationChoiceRow(Donation donation, JCheckBox checkBox,
                                  JTextField amountField, JPanel rowPanel, BigDecimal availableAmount) {
            this.donation = donation;
            this.checkBox = checkBox;
            this.amountField = amountField;
            this.rowPanel = rowPanel;
            this.availableAmount = availableAmount;
        }
    }

    private JPanel createLabeledField(String title, JComponent field) {
        JPanel group = new JPanel(new BorderLayout(4, 6));
        group.add(new JLabel(title), BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private static final class BeneficiaryChoiceRow {
        private final com.charity.model.Beneficiary beneficiary;
        private final JCheckBox checkBox;

        private BeneficiaryChoiceRow(com.charity.model.Beneficiary beneficiary, JCheckBox checkBox) {
            this.beneficiary = beneficiary;
            this.checkBox = checkBox;
        }
    }

    private static final class SimpleDocumentListener implements DocumentListener {
        private final Runnable onChange;

        private SimpleDocumentListener(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void insertUpdate(DocumentEvent event) {
            onChange.run();
        }

        @Override
        public void removeUpdate(DocumentEvent event) {
            onChange.run();
        }

        @Override
        public void changedUpdate(DocumentEvent event) {
            onChange.run();
        }
    }
}