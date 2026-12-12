package com.charity.gui;

import com.charity.dao.Implementations.AidDAO;
import com.charity.dao.Implementations.BeneficiaryDAO;
import com.charity.dao.Implementations.DonationDAO;
import com.charity.dao.Implementations.DonorDAO;
import com.charity.dao.Implementations.VolunteerDAO;
import com.charity.dao.Interfaces.IAidDAO;
import com.charity.dao.Interfaces.IBeneficiaryDAO;
import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.dao.Interfaces.IVolunteerDAO;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.awt.ComponentOrientation;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("جمعية عباد الرحمن الخيرية");

        // DAO واحد لكل جدول، بنمرره للـ Forms
        IDonorDAO donorDAO = new DonorDAO();
        IVolunteerDAO volunteerDAO = new VolunteerDAO();
        IBeneficiaryDAO beneficiaryDAO = new BeneficiaryDAO();
        IDonationDAO donationDAO = new DonationDAO();
        IAidDAO aidDAO = new AidDAO();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("المتبرعون", new DonorForm(donorDAO));
        tabs.addTab("المتطوعون", new VolunteerForm(volunteerDAO));
        tabs.addTab("المستفيدون", new BeneficiaryForm(beneficiaryDAO));
        tabs.addTab("التبرعات", new DonationForm(donationDAO, donorDAO, volunteerDAO));
        tabs.addTab("المساعدات", new AidForm(aidDAO, beneficiaryDAO, donationDAO));
        AnalysisForm analysisForm = new AnalysisForm(
                donorDAO, volunteerDAO, beneficiaryDAO, donationDAO, aidDAO);
        tabs.addTab("تحليل الجمعية", analysisForm);
        tabs.addChangeListener(event -> {
            if (tabs.getSelectedComponent() == analysisForm) {
                analysisForm.refresh();
            }
        });
        tabs.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        add(tabs);
        GuiUtil.styleComponentTree(this);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 800);
        setMinimumSize(new java.awt.Dimension(1000, 700));
        setLocationRelativeTo(null);
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }
}