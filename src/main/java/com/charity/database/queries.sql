/* =====================================================
   Charity Management System - MariaDB schema
   المطلوب: MariaDB 10.2.1 أو أحدث (عشان CHECK constraints و DEFAULT expressions)
   شغّله كامل من mysql client أو HeidiSQL أو DBeaver
   ===================================================== */

CREATE DATABASE IF NOT EXISTS CharityDB
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE CharityDB;

SET NAMES utf8mb4;

/* ---------- Drop (عشان تقدر تشغل الـ script أكتر من مرة) ---------- */
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS Aid_Beneficiary;
DROP TABLE IF EXISTS Aid_Donation;
DROP TABLE IF EXISTS Beneficiary_Phone;
DROP TABLE IF EXISTS Donor_Phone;
DROP TABLE IF EXISTS Aid;
DROP TABLE IF EXISTS Donation;
DROP TABLE IF EXISTS Beneficiary;
DROP TABLE IF EXISTS Volunteer;
DROP TABLE IF EXISTS Donor;

SET FOREIGN_KEY_CHECKS = 1;

/* ---------- 1. Donor ---------- */
CREATE TABLE Donor (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    nationalId  VARCHAR(14)  NOT NULL,
    country     VARCHAR(60)  NULL,
    city        VARCHAR(60)  NULL,
    CONSTRAINT UQ_Donor_NationalId UNIQUE (nationalId)
) ENGINE=InnoDB;

/* ---------- 2. Volunteer ---------- */
CREATE TABLE Volunteer (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    gender  VARCHAR(10)  NULL,
    phone   VARCHAR(20)  NULL,
    `role`  VARCHAR(60)  NULL,
    CONSTRAINT CK_Volunteer_Gender CHECK (gender IN ('Male', 'Female'))
) ENGINE=InnoDB;

/* ---------- 3. Beneficiary ---------- */
CREATE TABLE Beneficiary (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    casteType  VARCHAR(100) NULL,          -- نص حر
    city       VARCHAR(60)  NULL,
    street     VARCHAR(150) NULL,
    report     TEXT         NULL           -- وصف حالة المستفيد واحتياجاته
) ENGINE=InnoDB;

/* ---------- 4. Donation ----------
   مالي  : `type` = 'Financial' + amount > 0 + currency + paymentMethod
   عيني : `type` = اسم الصنف ومواصفاته (مثلا: بطانية صوف مقاس كبير) + amount = NULL
*/
CREATE TABLE Donation (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    `type`         VARCHAR(200)  NOT NULL,
    amount         DECIMAL(12,2) NULL,
    description    VARCHAR(500)  NULL,
    paymentMethod  VARCHAR(50)   NULL,
    currency       VARCHAR(10)   NULL,
    `date`         DATE          NOT NULL DEFAULT (CURDATE()),
    donorId        INT           NOT NULL,
    volunteerId    INT           NULL,

    CONSTRAINT FK_Donation_Donor
        FOREIGN KEY (donorId) REFERENCES Donor(id),
    CONSTRAINT FK_Donation_Volunteer
        FOREIGN KEY (volunteerId) REFERENCES Volunteer(id),
    CONSTRAINT CK_Donation_TypeAmount CHECK (
        (amount IS NULL AND `type` <> 'Financial')
        OR
        (amount > 0 AND `type` = 'Financial'
                    AND currency IS NOT NULL
                    AND paymentMethod IS NOT NULL)
    )
) ENGINE=InnoDB;

/* ---------- 5. Aid ---------- */
CREATE TABLE Aid (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    `type`       VARCHAR(200)  NOT NULL,
    amount       DECIMAL(12,2) NULL,
    description  VARCHAR(500)  NULL,
    `date`       DATE          NOT NULL DEFAULT (CURDATE()),

    CONSTRAINT CK_Aid_TypeAmount CHECK (
        (amount IS NULL AND `type` <> 'Financial')
        OR
        (amount > 0 AND `type` = 'Financial')
    )
) ENGINE=InnoDB;

/* ---------- 6. Donor_Phone ---------- */
CREATE TABLE Donor_Phone (
    donorId  INT         NOT NULL,
    phone    VARCHAR(20) NOT NULL,
    PRIMARY KEY (donorId, phone),
    CONSTRAINT FK_DonorPhone_Donor
        FOREIGN KEY (donorId) REFERENCES Donor(id) ON DELETE CASCADE
) ENGINE=InnoDB;

/* ---------- 7. Beneficiary_Phone ---------- */
CREATE TABLE Beneficiary_Phone (
    beneficiaryId  INT         NOT NULL,
    phone          VARCHAR(20) NOT NULL,
    PRIMARY KEY (beneficiaryId, phone),
    CONSTRAINT FK_BenPhone_Beneficiary
        FOREIGN KEY (beneficiaryId) REFERENCES Beneficiary(id) ON DELETE CASCADE
) ENGINE=InnoDB;

/* ---------- 8. Aid_Donation (M:N) ----------
   usedAmount: المبلغ اللي اتاخد من التبرع ده للمساعدة دي
   (NULL لو التبرع عيني)
*/
CREATE TABLE Aid_Donation (
    aidId       INT           NOT NULL,
    donationId  INT           NOT NULL,
    usedAmount  DECIMAL(12,2) NULL,
    PRIMARY KEY (aidId, donationId),
    CONSTRAINT FK_AidDonation_Aid
        FOREIGN KEY (aidId) REFERENCES Aid(id) ON DELETE CASCADE,
    CONSTRAINT FK_AidDonation_Donation
        FOREIGN KEY (donationId) REFERENCES Donation(id),
    CONSTRAINT CK_AidDonation_Used CHECK (usedAmount IS NULL OR usedAmount > 0)
) ENGINE=InnoDB;

/* ---------- 9. Aid_Beneficiary (M:N) ---------- */
CREATE TABLE Aid_Beneficiary (
    aidId          INT NOT NULL,
    beneficiaryId  INT NOT NULL,
    PRIMARY KEY (aidId, beneficiaryId),
    CONSTRAINT FK_AidBen_Aid
        FOREIGN KEY (aidId) REFERENCES Aid(id) ON DELETE CASCADE,
    CONSTRAINT FK_AidBen_Beneficiary
        FOREIGN KEY (beneficiaryId) REFERENCES Beneficiary(id)
) ENGINE=InnoDB;

/* ---------- Indexes ----------
   InnoDB بيعمل index تلقائي لكل Foreign Key
   (donorId, volunteerId, donationId, beneficiaryId)
   فمحتاجين index يدوي على التاريخ بس.
*/
CREATE INDEX IX_Donation_Date ON Donation(`date`);

/* =====================================================
   Sample data (اختياري - للتجربة بس)
   ===================================================== */
INSERT INTO Donor (name, nationalId, country, city) VALUES
    ('أحمد محمود', '29001011234567', 'مصر', 'المنيا'),
    ('سارة علي',   '29505051234568', 'مصر', 'القاهرة');

INSERT INTO Donor_Phone (donorId, phone) VALUES (1, '01012345678'), (1, '01112345678'), (2, '01212345678');

INSERT INTO Volunteer (name, gender, phone, `role`) VALUES
    ('محمد حسن', 'Male',   '01098765432', 'جامع تبرعات'),
    ('منى خالد', 'Female', '01198765432', 'منسقة');

INSERT INTO Beneficiary (name, casteType, city, street, report) VALUES
    ('أم يوسف', 'أرملة', 'المنيا', 'شارع النيل', 'أرملة تعول 3 أطفال، محتاجة مساعدة شهرية وبطاطين للشتاء.');

INSERT INTO Beneficiary_Phone (beneficiaryId, phone) VALUES (1, '01055555555');

INSERT INTO Donation (`type`, amount, description, paymentMethod, currency, donorId, volunteerId) VALUES
    ('Financial', 5000, NULL, 'Cash', 'EGP', 1, 1),
    ('بطانية صوف مقاس كبير', NULL, 'عدد 10', NULL, NULL, 2, 2);

INSERT INTO Aid (`type`, amount, description) VALUES
    ('Financial', 2000, 'مساعدة شهرية'),
    ('بطانية صوف مقاس كبير', NULL, 'عدد 3');

INSERT INTO Aid_Donation (aidId, donationId, usedAmount) VALUES (1, 1, 2000), (2, 2, NULL);
INSERT INTO Aid_Beneficiary (aidId, beneficiaryId) VALUES (1, 1), (2, 1);