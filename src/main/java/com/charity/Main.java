package com.charity;

import com.charity.dao.Implementations.AidDAO;
import com.charity.dao.Implementations.BeneficiaryDAO;
import com.charity.dao.Implementations.DonationDAO;
import com.charity.dao.Implementations.DonorDAO;
import com.charity.dao.Implementations.VolunteerDAO;
import com.charity.database.DBConnection;
import com.charity.model.Aid;
import com.charity.model.Beneficiary;
import com.charity.model.Donation;
import com.charity.model.Donor;
import com.charity.model.Volunteer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * تجربة سريعة من الـ Console لكل الـ DAOs.
 *
 * شغّل الكلاس ده واختار من القائمة. كل العمليات بتمر على الـ DAO
 * الحقيقي، يعني أي Validation أو Business Rule هتشتغل زي الـ GUI بالظبط.
 */
public class Main {

    private static final Scanner INPUT = new Scanner(System.in);

    private static final DonorDAO donorDAO = new DonorDAO();
    private static final VolunteerDAO volunteerDAO = new VolunteerDAO();
    private static final BeneficiaryDAO beneficiaryDAO = new BeneficiaryDAO();
    private static final DonationDAO donationDAO = new DonationDAO();
    private static final AidDAO aidDAO = new AidDAO();

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("   Charity Management System - DAO Demo");
        System.out.println("==========================================");

        if (DBConnection.getConnection() == null) {
            System.out.println("تعذر الاتصال بالداتابيز. راجع بيانات DBConnection.");
            return;
        }

        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("اختر رقم: ", 0, 21);

            try {
                switch (choice) {
                    case 1 -> listDonors();
                    case 2 -> addDonor();
                    case 3 -> searchDonors();
                    case 4 -> deleteDonor();

                    case 5 -> listVolunteers();
                    case 6 -> addVolunteer();
                    case 7 -> deleteVolunteer();

                    case 8 -> listBeneficiaries();
                    case 9 -> addBeneficiary();
                    case 10 -> deleteBeneficiary();

                    case 11 -> listDonations();
                    case 12 -> addFinancialDonation();
                    case 13 -> addInKindDonation();
                    case 14 -> deleteDonation();

                    case 15 -> listAids();
                    case 16 -> addFinancialAid();
                    case 17 -> addInKindAid();
                    case 18 -> deleteAid();

                    case 19 -> donationsOfDonor();
                    case 20 -> aidsOfBeneficiary();
                    case 21 -> printStats();

                    case 0 -> running = false;
                    default -> System.out.println("اختيار غير صحيح.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(">> " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println(">> خطأ غير متوقع: " + e.getMessage());
            }

            if (running) {
                System.out.println();
                readLine("اضغط Enter للمتابعة...");
            }
        }

        System.out.println("إلى اللقاء.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("================ القائمة ================");
        System.out.println(" 1) عرض المتبرعين");
        System.out.println(" 2) إضافة متبرع");
        System.out.println(" 3) البحث عن متبرع بالاسم");
        System.out.println(" 4) حذف متبرع");
        System.out.println(" 5) عرض المتطوعين");
        System.out.println(" 6) إضافة متطوع");
        System.out.println(" 7) حذف متطوع");
        System.out.println(" 8) عرض المستفيدين");
        System.out.println(" 9) إضافة مستفيد");
        System.out.println("10) حذف مستفيد");
        System.out.println("11) عرض التبرعات");
        System.out.println("12) إضافة تبرع مالي");
        System.out.println("13) إضافة تبرع عيني");
        System.out.println("14) حذف تبرع");
        System.out.println("15) عرض المساعدات");
        System.out.println("16) إضافة مساعدة مالية");
        System.out.println("17) إضافة مساعدة عينية");
        System.out.println("18) حذف مساعدة");
        System.out.println("19) تبرعات متبرع معين");
        System.out.println("20) مساعدات مستفيد معين");
        System.out.println("21) إحصائيات سريعة");
        System.out.println(" 0) خروج");
        System.out.println("=========================================");
    }

    // ================= Donors =================

    private static void listDonors() {
        List<Donor> donors = donorDAO.findAll();

        System.out.println("\n--- المتبرعون (" + donors.size() + ") ---");
        if (donors.isEmpty()) {
            System.out.println("لا يوجد متبرعون.");
            return;
        }

        for (Donor donor : donors) {
            System.out.println("ID: " + donor.getId()
                    + " | الاسم: " + donor.getName()
                    + " | الرقم القومي: " + donor.getNationalId()
                    + " | الدولة: " + valueOrDash(donor.getCountry())
                    + " | المدينة: " + valueOrDash(donor.getCity())
                    + " | التليفونات: " + String.join(", ", donor.getPhones()));
        }
    }

    private static void addDonor() {
        System.out.println("\n--- إضافة متبرع ---");
        String name = readRequired("الاسم: ");
        String nationalId = readRequired("الرقم القومي: ");
        String country = readLine("الدولة (اختياري): ");
        String city = readLine("المدينة (اختياري): ");
        String phones = readLine("أرقام التليفونات مفصولة بفاصلة (اختياري): ");

        Donor donor = new Donor();
        donor.setName(name);
        donor.setNationalId(nationalId);

        if (!country.isBlank()) {
            donor.setCountry(country);
        }
        if (!city.isBlank()) {
            donor.setCity(city);
        }

        for (String phone : splitValues(phones)) {
            donor.addPhone(phone);
        }

        int id = donorDAO.insert(donor);
        System.out.println("تمت إضافة المتبرع. ID = " + id);
    }

    private static void searchDonors() {
        String keyword = readLine("اكتب جزء من الاسم: ");
        List<Donor> donors = donorDAO.searchByName(keyword);

        System.out.println("\n--- نتائج البحث (" + donors.size() + ") ---");
        if (donors.isEmpty()) {
            System.out.println("لا توجد نتائج.");
            return;
        }

        for (Donor donor : donors) {
            System.out.println(donor.getId() + " - " + donor.getName()
                    + " - " + donor.getNationalId()
                    + " - " + String.join(", ", donor.getPhones()));
        }
    }

    private static void deleteDonor() {
        int id = readInt("ID المتبرع: ", 1, Integer.MAX_VALUE);
        Donor donor = donorDAO.findById(id);

        if (donor == null) {
            System.out.println("المتبرع غير موجود.");
            return;
        }

        if (!confirm("تأكيد حذف المتبرع " + donor.getName() + "؟")) {
            return;
        }

        donorDAO.delete(id);
        System.out.println("تم الحذف.");
    }

    // ================= Volunteers =================

    private static void listVolunteers() {
        List<Volunteer> volunteers = volunteerDAO.findAll();

        System.out.println("\n--- المتطوعون (" + volunteers.size() + ") ---");
        if (volunteers.isEmpty()) {
            System.out.println("لا يوجد متطوعون.");
            return;
        }

        for (Volunteer volunteer : volunteers) {
            System.out.println("ID: " + volunteer.getId()
                    + " | الاسم: " + volunteer.getName()
                    + " | النوع: " + valueOrDash(volunteer.getGender())
                    + " | التليفون: " + valueOrDash(volunteer.getPhone())
                    + " | الدور: " + valueOrDash(volunteer.getRole()));
        }
    }

    private static void addVolunteer() {
        System.out.println("\n--- إضافة متطوع ---");
        String name = readRequired("الاسم: ");
        String gender = readLine("النوع (Male / Female أو اتركه فاضي): ");
        String phone = readLine("التليفون: ");
        String role = readLine("الدور: ");

        Volunteer volunteer = new Volunteer();
        volunteer.setName(name);
        volunteer.setGender(gender.isBlank()
                ? null
                : Volunteer.Gender.valueOf(gender.trim().toUpperCase()));
        volunteer.setPhone(phone.isBlank() ? null : phone);
        volunteer.setRole(role.isBlank() ? null : role);

        int id = volunteerDAO.insert(volunteer);
        System.out.println("تمت إضافة المتطوع. ID = " + id);
    }

    private static void deleteVolunteer() {
        int id = readInt("ID المتطوع: ", 1, Integer.MAX_VALUE);
        Volunteer volunteer = volunteerDAO.findById(id);

        if (volunteer == null) {
            System.out.println("المتطوع غير موجود.");
            return;
        }

        if (!confirm("تأكيد حذف المتطوع " + volunteer.getName() + "؟")) {
            return;
        }

        volunteerDAO.delete(id);
        System.out.println("تم الحذف.");
    }

    // ================= Beneficiaries =================

    private static void listBeneficiaries() {
        List<Beneficiary> beneficiaries = beneficiaryDAO.findAll();

        System.out.println("\n--- المستفيدون (" + beneficiaries.size() + ") ---");
        if (beneficiaries.isEmpty()) {
            System.out.println("لا يوجد مستفيدون.");
            return;
        }

        for (Beneficiary beneficiary : beneficiaries) {
            System.out.println("ID: " + beneficiary.getId()
                    + " | الاسم: " + beneficiary.getName()
                    + " | الحالة: " + valueOrDash(beneficiary.getCasteType())
                    + " | المدينة: " + valueOrDash(beneficiary.getCity())
                    + " | الشارع: " + valueOrDash(beneficiary.getStreet())
                    + " | التقرير: " + valueOrDash(beneficiary.getReport())
                    + " | التليفونات: " + String.join(", ", beneficiary.getPhones()));
        }
    }

    private static void addBeneficiary() {
        System.out.println("\n--- إضافة مستفيد ---");
        String name = readRequired("الاسم: ");
        String casteType = readLine("نوع الحالة (اختياري): ");
        String city = readLine("المدينة (اختياري): ");
        String street = readLine("الشارع (اختياري): ");
        String report = readLine("تقرير الحالة والاحتياجات (اختياري): ");
        String phones = readLine("أرقام التليفونات مفصولة بفاصلة (اختياري): ");

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setName(name);
        beneficiary.setCasteType(blankToNull(casteType));
        beneficiary.setCity(blankToNull(city));
        beneficiary.setStreet(blankToNull(street));
        beneficiary.setReport(blankToNull(report));

        for (String phone : splitValues(phones)) {
            beneficiary.getPhones().add(phone);
        }

        int id = beneficiaryDAO.insert(beneficiary);
        System.out.println("تمت إضافة المستفيد. ID = " + id);
    }

    private static void deleteBeneficiary() {
        int id = readInt("ID المستفيد: ", 1, Integer.MAX_VALUE);
        Beneficiary beneficiary = beneficiaryDAO.findById(id);

        if (beneficiary == null) {
            System.out.println("المستفيد غير موجود.");
            return;
        }

        if (!confirm("تأكيد حذف المستفيد " + beneficiary.getName() + "؟")) {
            return;
        }

        beneficiaryDAO.delete(id);
        System.out.println("تم الحذف.");
    }

    // ================= Donations =================

    private static void listDonations() {
        List<Donation> donations = donationDAO.findAll();

        System.out.println("\n--- التبرعات (" + donations.size() + ") ---");
        if (donations.isEmpty()) {
            System.out.println("لا يوجد تبرعات.");
            return;
        }

        for (Donation donation : donations) {
            System.out.println("ID: " + donation.getid()
                    + " | النوع: " + donationTypeLabel(donation.gettype())
                    + " | القيمة/الوصف: " + donationValue(donation)
                    + " | المتبرع: " + valueOrDash(donation.getdonorName())
                    + " | المتطوع: " + valueOrDash(donation.getvolunteerName())
                    + " | التاريخ: " + valueOrDash(donation.getdate())
                    + " | العملة: " + valueOrDash(donation.getcurrency())
                    + " | الدفع: " + valueOrDash(donation.getpaymentMethod()));

            if (donation.gettype() == Donation.DonationType.FINANCIAL) {
                BigDecimal remaining = donationDAO.getRemainingAmount(donation.getid());
                System.out.println("     المتبقي من التبرع: " + formatAmount(remaining));
            }
        }
    }

    private static void addFinancialDonation() {
        System.out.println("\n--- إضافة تبرع مالي ---");
        listDonorsCompact();

        int donorId = readInt("ID المتبرع: ", 1, Integer.MAX_VALUE);
        if (donorDAO.findById(donorId) == null) {
            System.out.println("المتبرع غير موجود.");
            return;
        }

        Integer volunteerId = readOptionalId("ID المتطوع (Enter للتخطي): ");
        if (volunteerId != null && volunteerDAO.findById(volunteerId) == null) {
            System.out.println("المتطوع غير موجود.");
            return;
        }

        BigDecimal amount = readAmount("المبلغ: ");
        String currency = readLine("العملة (Enter = EGP): ");
        if (currency.isBlank()) {
            currency = "EGP";
        }
        String paymentMethod = readRequired("وسيلة الدفع (Cash / Visa / ...): ");
        String description = readLine("وصف اختياري: ");

        Donation donation = new Donation();
        donation.settype(Donation.DonationType.FINANCIAL);
        donation.setamount(amount);
        donation.setcurrency(currency);
        donation.setpaymentMethod(paymentMethod);
        donation.setdescription(blankToNull(description));
        donation.setdate(LocalDate.now());
        donation.setdonorId(donorId);
        donation.setvolunteerId(volunteerId);

        int id = donationDAO.insert(donation);
        System.out.println("تم تسجيل التبرع المالي. ID = " + id);
    }

    private static void addInKindDonation() {
        System.out.println("\n--- إضافة تبرع عيني ---");
        listDonorsCompact();

        int donorId = readInt("ID المتبرع: ", 1, Integer.MAX_VALUE);
        if (donorDAO.findById(donorId) == null) {
            System.out.println("المتبرع غير موجود.");
            return;
        }

        Integer volunteerId = readOptionalId("ID المتطوع (Enter للتخطي): ");
        if (volunteerId != null && volunteerDAO.findById(volunteerId) == null) {
            System.out.println("المتطوع غير موجود.");
            return;
        }

        String description = readRequired("اسم الصنف ومواصفاته (مثال: بطانية صوف كبيرة - عدد 10): ");

        Donation donation = new Donation();
        donation.settype(Donation.DonationType.IN_KIND);
        donation.setamount(null);
        donation.setdescription(description);
        donation.setdate(LocalDate.now());
        donation.setdonorId(donorId);
        donation.setvolunteerId(volunteerId);

        int id = donationDAO.insert(donation);
        System.out.println("تم تسجيل التبرع العيني. ID = " + id);
    }

    private static void deleteDonation() {
        listDonationsCompact();

        int id = readInt("ID التبرع: ", 1, Integer.MAX_VALUE);
        Donation donation = donationDAO.findById(id);

        if (donation == null) {
            System.out.println("التبرع غير موجود.");
            return;
        }

        if (!confirm("تأكيد حذف التبرع رقم " + id + "؟")) {
            return;
        }

        donationDAO.delete(id);
        System.out.println("تم الحذف.");
    }

    private static void donationsOfDonor() {
        listDonorsCompact();

        int donorId = readInt("ID المتبرع: ", 1, Integer.MAX_VALUE);
        List<Donation> donations = donationDAO.findByDonorId(donorId);

        System.out.println("\n--- تبرعات المتبرع (" + donations.size() + ") ---");
        if (donations.isEmpty()) {
            System.out.println("لا يوجد تبرعات لهذا المتبرع.");
            return;
        }

        for (Donation donation : donations) {
            System.out.println(donation.getid() + " - "
                    + donationTypeLabel(donation.gettype()) + " - "
                    + donationValue(donation) + " - " + donation.getdate());
        }
    }

    // ================= Aids =================

    private static void listAids() {
        List<Aid> aids = aidDAO.findAll();

        System.out.println("\n--- المساعدات (" + aids.size() + ") ---");
        if (aids.isEmpty()) {
            System.out.println("لا يوجد مساعدات.");
            return;
        }

        for (Aid aid : aids) {
            System.out.println("ID: " + aid.getId()
                    + " | النوع: " + aidTypeLabel(aid.getType())
                    + " | القيمة/الوصف: " + aidValue(aid)
                    + " | التاريخ: " + valueOrDash(aid.getDate())
                    + " | المستفيدون: " + aid.getBeneficiaryIds()
                    + " | التبرعات: " + formatLinks(aid.getDonationLinks()));
        }
    }

    private static void addFinancialAid() {
        System.out.println("\n--- إضافة مساعدة مالية ---");
        listBeneficiariesCompact();

        List<Integer> beneficiaryIds = readIds(
                "IDs المستفيدين مفصولة بفاصلة: ");
        if (beneficiaryIds.isEmpty()) {
            System.out.println("لازم مستفيد واحد على الأقل.");
            return;
        }
        for (Integer beneficiaryId : beneficiaryIds) {
            if (beneficiaryDAO.findById(beneficiaryId) == null) {
                System.out.println("المستفيد " + beneficiaryId + " غير موجود.");
                return;
            }
        }

        BigDecimal amount = readAmount("مبلغ المساعدة: ");
        String description = readLine("وصف اختياري: ");

        List<Aid.DonationLink> links = new ArrayList<>();
        List<Donation> available = donationDAO.findAvailableForAid();

        System.out.println("\n--- تبرعات متاحة للربط ---");
        if (available.isEmpty()) {
            System.out.println("لا يوجد تبرعات مالية متاحة.");
        } else {
            for (Donation donation : available) {
                System.out.println("تبرع " + donation.getid()
                        + " | متاح: " + formatAmount(
                                donationDAO.getRemainingAmount(donation.getid()))
                        + " | المتبرع: " + valueOrDash(donation.getdonorName()));
            }
        }

        while (confirm("هل تريد ربط مبلغ من تبرع؟")) {
            int donationId = readInt("ID التبرع: ", 1, Integer.MAX_VALUE);
            BigDecimal usedAmount = readAmount("المبلغ المستخدم من التبرع: ");
            links.add(new Aid.DonationLink(donationId, usedAmount));
        }

        Aid aid = new Aid(
                Aid.AidType.FINANCIAL,
                amount,
                blankToNull(description),
                LocalDate.now(),
                beneficiaryIds,
                links
        );

        int id = aidDAO.insert(aid);
        System.out.println("تم تسجيل المساعدة المالية. ID = " + id);
    }

    private static void addInKindAid() {
        System.out.println("\n--- إضافة مساعدة عينية ---");
        listBeneficiariesCompact();

        List<Integer> beneficiaryIds = readIds("IDs المستفيدين مفصولة بفاصلة: ");
        if (beneficiaryIds.isEmpty()) {
            System.out.println("لازم مستفيد واحد على الأقل.");
            return;
        }
        for (Integer beneficiaryId : beneficiaryIds) {
            if (beneficiaryDAO.findById(beneficiaryId) == null) {
                System.out.println("المستفيد " + beneficiaryId + " غير موجود.");
                return;
            }
        }

        String description = readRequired("وصف المساعدة العينية: ");

        List<Aid.DonationLink> links = new ArrayList<>();

        System.out.println("\n--- تبرعات عينية متاحة ---");
        boolean hasInKind = false;
        for (Donation donation : donationDAO.findAll()) {
            if (donation.gettype() == Donation.DonationType.IN_KIND) {
                hasInKind = true;
                System.out.println("تبرع " + donation.getid()
                        + " | " + valueOrDash(donation.getdescription()));
            }
        }
        if (!hasInKind) {
            System.out.println("لا يوجد تبرعات عينية.");
        }

        if (confirm("هل تريد ربط تبرعات عينية بالمساعدة؟")) {
            for (Integer donationId : readIds("IDs التبرعات مفصولة بفاصلة: ")) {
                if (donationDAO.findById(donationId) == null) {
                    System.out.println("التبرع " + donationId + " غير موجود.");
                    return;
                }
                links.add(new Aid.DonationLink(donationId, null));
            }
        }

        Aid aid = new Aid(
                Aid.AidType.IN_KIND,
                null,
                description,
                LocalDate.now(),
                beneficiaryIds,
                links
        );

        int id = aidDAO.insert(aid);
        System.out.println("تم تسجيل المساعدة العينية. ID = " + id);
    }

    private static void deleteAid() {
        listAidsCompact();

        int id = readInt("ID المساعدة: ", 1, Integer.MAX_VALUE);
        if (aidDAO.findById(id) == null) {
            System.out.println("المساعدة غير موجودة.");
            return;
        }

        if (!confirm("تأكيد حذف المساعدة رقم " + id + "؟")) {
            return;
        }

        aidDAO.delete(id);
        System.out.println("تم الحذف.");
    }

    private static void aidsOfBeneficiary() {
        listBeneficiariesCompact();

        int beneficiaryId = readInt("ID المستفيد: ", 1, Integer.MAX_VALUE);
        List<Aid> aids = aidDAO.findByBeneficiaryId(beneficiaryId);

        System.out.println("\n--- مساعدات المستفيد (" + aids.size() + ") ---");
        if (aids.isEmpty()) {
            System.out.println("لا يوجد مساعدات لهذا المستفيد.");
            return;
        }

        for (Aid aid : aids) {
            System.out.println(aid.getId() + " - " + aidTypeLabel(aid.getType())
                    + " - " + aidValue(aid) + " - " + aid.getDate());
        }
    }

    private static void printStats() {
        System.out.println("\n--- إحصائيات سريعة ---");
        System.out.println("عدد المتبرعين: " + donorDAO.count());
        System.out.println("عدد المستفيدين: " + beneficiaryDAO.count());
        System.out.println("عدد التبرعات: " + donationDAO.count());
        System.out.println("عدد المساعدات: " + aidDAO.count());
        System.out.println("إجمالي التبرعات المالية: "
                + formatAmount(donationDAO.sumFinancial()));
    }

    // ================= Helpers =================

    private static void listDonorsCompact() {
        List<Donor> donors = donorDAO.findAll();
        System.out.println("المتبرعون:");
        for (Donor donor : donors) {
            System.out.println("  " + donor.getId() + " - " + donor.getName());
        }
    }

    private static void listBeneficiariesCompact() {
        List<Beneficiary> beneficiaries = beneficiaryDAO.findAll();
        System.out.println("المستفيدون:");
        for (Beneficiary beneficiary : beneficiaries) {
            System.out.println("  " + beneficiary.getId() + " - " + beneficiary.getName());
        }
    }

    private static void listDonationsCompact() {
        List<Donation> donations = donationDAO.findAll();
        System.out.println("التبرعات:");
        for (Donation donation : donations) {
            System.out.println("  " + donation.getid() + " - "
                    + donationTypeLabel(donation.gettype()) + " - "
                    + donationValue(donation));
        }
    }

    private static void listAidsCompact() {
        List<Aid> aids = aidDAO.findAll();
        System.out.println("المساعدات:");
        for (Aid aid : aids) {
            System.out.println("  " + aid.getId() + " - "
                    + aidTypeLabel(aid.getType()) + " - " + aidValue(aid));
        }
    }

    private static String donationValue(Donation donation) {
        if (donation.gettype() == Donation.DonationType.FINANCIAL) {
            return formatAmount(donation.getamount());
        }
        return valueOrDash(donation.getdescription());
    }

    private static String aidValue(Aid aid) {
        if (aid.getType() == Aid.AidType.FINANCIAL) {
            return formatAmount(aid.getAmount());
        }
        return valueOrDash(aid.getDescription());
    }

    private static String donationTypeLabel(Donation.DonationType type) {
        return type == null ? "-"
                : type == Donation.DonationType.FINANCIAL ? "مالي" : "عيني";
    }

    private static String aidTypeLabel(Aid.AidType type) {
        return type == null ? "-"
                : type == Aid.AidType.FINANCIAL ? "مالي" : "عيني";
    }

    private static String formatLinks(List<Aid.DonationLink> links) {
        if (links == null || links.isEmpty()) {
            return "لا يوجد";
        }

        List<String> parts = new ArrayList<>();
        for (Aid.DonationLink link : links) {
            parts.add("تبرع " + link.getDonationId()
                    + (link.getUsedAmount() == null
                    ? "" : " بمبلغ " + formatAmount(link.getUsedAmount())));
        }
        return String.join("، ", parts);
    }

    private static String formatAmount(BigDecimal amount) {
        return amount == null ? "-" : amount.toPlainString();
    }

    private static String valueOrDash(Object value) {
        return value == null || value.toString().isBlank() ? "-" : value.toString();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static Set<String> splitValues(String input) {
        Set<String> values = new LinkedHashSet<>();

        if (input == null || input.isBlank()) {
            return values;
        }

        for (String part : input.split("\\s*[,،]\\s*")) {
            if (!part.isBlank()) {
                values.add(part.trim());
            }
        }
        return values;
    }

    private static List<Integer> readIds(String prompt) {
        String line = readLine(prompt);
        Set<Integer> ids = new LinkedHashSet<>();

        for (String part : splitValues(line)) {
            try {
                ids.add(Integer.parseInt(part));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "قيمة غير صحيحة: " + part);
            }
        }
        return new ArrayList<>(ids);
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("لازم الرقم يكون بين " + min + " و " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("من فضلك اكتب رقم صحيح.");
            }
        }
    }

    private static Integer readOptionalId(String prompt) {
        String line = readLine(prompt);
        if (line.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID غير صحيح: " + line);
        }
    }

    private static BigDecimal readAmount(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                BigDecimal value = new BigDecimal(line);
                if (value.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("المبلغ لازم يكون أكبر من صفر.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("من فضلك اكتب مبلغ صحيح.");
            }
        }
    }

    private static String readRequired(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isBlank()) {
                return line;
            }
            System.out.println("القيمة مطلوبة.");
        }
    }

    private static boolean confirm(String prompt) {
        while (true) {
            String answer = readLine(prompt + " (y/n): ").toLowerCase();
            if (answer.equals("y") || answer.equals("yes") || answer.equals("نعم")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no") || answer.equals("لا")
                    || answer.isBlank()) {
                return false;
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return INPUT.nextLine().trim();
    }
}
