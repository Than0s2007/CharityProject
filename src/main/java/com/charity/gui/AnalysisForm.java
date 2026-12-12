package com.charity.gui;

import com.charity.dao.Interfaces.IAidDAO;
import com.charity.dao.Interfaces.IBeneficiaryDAO;
import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.dao.Interfaces.IVolunteerDAO;
import com.charity.model.Aid;
import com.charity.model.Donation;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.ComponentOrientation;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnalysisForm extends JPanel {

    private final IDonorDAO donorDAO;
    private final IVolunteerDAO volunteerDAO;
    private final IBeneficiaryDAO beneficiaryDAO;
    private final IDonationDAO donationDAO;
    private final IAidDAO aidDAO;

    private final JLabel donorsValue = new JLabel("—", JLabel.CENTER);
    private final JLabel volunteersValue = new JLabel("—", JLabel.CENTER);
    private final JLabel beneficiariesValue = new JLabel("—", JLabel.CENTER);
    private final JLabel donationsValue = new JLabel("—", JLabel.CENTER);
    private final JLabel aidsValue = new JLabel("—", JLabel.CENTER);
    private final JLabel donationAmountValue = new JLabel("—", JLabel.CENTER);
    private final JLabel aidAmountValue = new JLabel("—", JLabel.CENTER);
    private final JTextArea insights = new JTextArea(7, 40);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"التصنيف", "العدد", "إجمالي المبلغ المسجل"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public AnalysisForm(IDonorDAO donorDAO, IVolunteerDAO volunteerDAO,
                        IBeneficiaryDAO beneficiaryDAO, IDonationDAO donationDAO,
                        IAidDAO aidDAO) {
        this.donorDAO = donorDAO;
        this.volunteerDAO = volunteerDAO;
        this.beneficiaryDAO = beneficiaryDAO;
        this.donationDAO = donationDAO;
        this.aidDAO = aidDAO;

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel cards = new JPanel(new GridLayout(0, 4, 10, 10));
        cards.add(createCard("المتبرعون", donorsValue));
        cards.add(createCard("المتطوعون", volunteersValue));
        cards.add(createCard("المستفيدون", beneficiariesValue));
        cards.add(createCard("إجمالي التبرعات", donationsValue));
        cards.add(createCard("إجمالي المساعدات", aidsValue));
        cards.add(createCard("التبرعات المالية الاسمية*", donationAmountValue));
        cards.add(createCard("المساعدات المالية", aidAmountValue));

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);

        insights.setEditable(false);
        insights.setLineWrap(true);
        insights.setWrapStyleWord(true);
        insights.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
        insights.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel detailPanel = new JPanel(new BorderLayout(8, 8));
        detailPanel.add(new JLabel("تفصيل التبرعات والمساعدات"), BorderLayout.NORTH);
        detailPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel insightPanel = new JPanel(new BorderLayout(8, 8));
        insightPanel.add(new JLabel("ملخص وتحليل"), BorderLayout.NORTH);
        insightPanel.add(new JScrollPane(insights), BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.add(cards, BorderLayout.NORTH);
        JPanel lower = new JPanel(new GridLayout(1, 2, 10, 10));
        lower.add(detailPanel);
        lower.add(insightPanel);
        content.add(lower, BorderLayout.CENTER);
        content.add(new JLabel("* الإجمالي الاسمي يجمع القيم كما سُجلت؛ لا يتم تحويل العملات المختلفة."), BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);

        JButton refreshButton = new JButton("تحديث التحليل");
        refreshButton.addActionListener(event -> refresh());
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controls.add(refreshButton);
        add(controls, BorderLayout.SOUTH);

        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        refresh();
    }

    public void refresh() {
        try {
            int donorCount = donorDAO.count();
            int volunteerCount = volunteerDAO.findAll().size();
            int beneficiaryCount = beneficiaryDAO.count();
            List<Donation> donations = donationDAO.findAll();
            List<Aid> aids = aidDAO.findAll();

            int financialDonations = 0;
            int inKindDonations = 0;
            for (Donation donation : donations) {
                if (donation.gettype() == Donation.DonationType.FINANCIAL) {
                    financialDonations++;
                } else if (donation.gettype() == Donation.DonationType.IN_KIND) {
                    inKindDonations++;
                }
            }

            int financialAids = 0;
            int inKindAids = 0;
            BigDecimal financialAidAmount = BigDecimal.ZERO;
            for (Aid aid : aids) {
                if (aid.getType() == Aid.AidType.FINANCIAL) {
                    financialAids++;
                    if (aid.getAmount() != null) {
                        financialAidAmount = financialAidAmount.add(aid.getAmount());
                    }
                } else if (aid.getType() == Aid.AidType.IN_KIND) {
                    inKindAids++;
                }
            }

            BigDecimal financialDonationAmount = donationDAO.sumFinancial();
            donorsValue.setText(formatCount(donorCount));
            volunteersValue.setText(formatCount(volunteerCount));
            beneficiariesValue.setText(formatCount(beneficiaryCount));
            donationsValue.setText(formatCount(donationDAO.count()));
            aidsValue.setText(formatCount(aidDAO.count()));
            donationAmountValue.setText(formatAmount(financialDonationAmount));
            aidAmountValue.setText(formatAmount(financialAidAmount));

            tableModel.setRowCount(0);
            tableModel.addRow(new Object[]{"تبرعات مالية", financialDonations, formatAmount(financialDonationAmount)});
            tableModel.addRow(new Object[]{"تبرعات عينية", inKindDonations, "—"});
            tableModel.addRow(new Object[]{"مساعدات مالية", financialAids, formatAmount(financialAidAmount)});
            tableModel.addRow(new Object[]{"مساعدات عينية", inKindAids, "—"});

            insights.setText(buildInsights(donorCount, volunteerCount, beneficiaryCount,
                    donations.size(), aids.size(), financialDonationAmount,
                    financialAidAmount, donations));
            insights.setCaretPosition(0);
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private JPanel createCard(String title, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(4, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(10, 6, 10, 6)));
        JLabel heading = new JLabel(title, JLabel.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD));
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));
        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private String buildInsights(int donorCount, int volunteerCount, int beneficiaryCount,
                                 int donationCount, int aidCount, BigDecimal donationAmount,
                                 BigDecimal aidAmount, List<Donation> donations) {
        StringBuilder text = new StringBuilder();
        text.append("تضم الجمعية ")
                .append(formatCount(donorCount)).append(" متبرعًا، و")
                .append(formatCount(volunteerCount)).append(" متطوعًا، وتخدم ")
                .append(formatCount(beneficiaryCount)).append(" مستفيدًا.\n");
        text.append("سُجل ")
                .append(formatCount(donationCount)).append(" تبرعًا و")
                .append(formatCount(aidCount)).append(" مساعدة.\n");
        text.append("إجمالي المساعدات المالية: ")
                .append(formatAmount(aidAmount)).append(".\n");

        if (beneficiaryCount > 0) {
            text.append("نسبة المتبرعين إلى المستفيدين: ")
                    .append(formatRatio(donorCount, beneficiaryCount))
                    .append(" متبرع لكل مستفيد.\n");
        } else {
            text.append("لا توجد بيانات مستفيدين لحساب النسبة.\n");
        }

        if (donationCount > 0 && donorCount > 0) {
            text.append("متوسط عدد التبرعات لكل متبرع: ")
                    .append(formatRatio(donationCount, donorCount))
                    .append(".\n");
        } else if (donationCount > 0) {
            text.append("لا يمكن حساب متوسط التبرعات لكل متبرع لعدم وجود متبرعين مسجلين.\n");
        }
        text.append("إجمالي التبرعات المالية الاسمي: ")
                .append(formatAmount(donationAmount))
                .append("؛ تُجمع القيم دون تحويل العملات.\n");

        List<String> remainingByCurrency = new ArrayList<>();
        for (Donation donation : donations) {
            if (donation.gettype() != Donation.DonationType.FINANCIAL) {
                continue;
            }
            String currency = donation.getcurrency() == null || donation.getcurrency().isBlank()
                    ? "عملة غير محددة" : donation.getcurrency();
            BigDecimal remaining = donationDAO.getRemainingAmount(donation.getid());
            if (remaining != null) {
                remainingByCurrency.add(currency + ": " + formatAmount(remaining));
            }
        }
        if (remainingByCurrency.isEmpty()) {
            text.append("لا توجد تبرعات مالية متاحة حاليًا.");
        } else {
            text.append("المبالغ المتبقية للتبرعات المالية: ")
                    .append(String.join("، ", remainingByCurrency))
                    .append(" (كل تبرع معروض على حدة).");
        }
        return text.toString();
    }

    private String formatCount(int value) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("ar-EG")).format(value);
    }

    private String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "—";
        }
        return NumberFormat.getNumberInstance(Locale.forLanguageTag("ar-EG"))
                .format(amount);
    }

    private String formatRatio(int numerator, int denominator) {
        return NumberFormat.getNumberInstance(Locale.forLanguageTag("ar-EG"))
                .format((double) numerator / denominator);
    }
}
