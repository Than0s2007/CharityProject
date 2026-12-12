/* Charity Management System - SQL Server schema */

IF DB_ID(N'CharityDB') IS NULL
BEGIN
    CREATE DATABASE CharityDB;
END
GO

USE CharityDB;
GO

DROP TABLE IF EXISTS dbo.Aid_Beneficiary;
DROP TABLE IF EXISTS dbo.Aid_Donation;
DROP TABLE IF EXISTS dbo.Beneficiary_Phone;
DROP TABLE IF EXISTS dbo.Donor_Phone;
DROP TABLE IF EXISTS dbo.Aid;
DROP TABLE IF EXISTS dbo.Donation;
DROP TABLE IF EXISTS dbo.Beneficiary;
DROP TABLE IF EXISTS dbo.Volunteer;
DROP TABLE IF EXISTS dbo.Donor;
GO

CREATE TABLE dbo.Donor (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    name       NVARCHAR(100) NOT NULL,
    nationalId NVARCHAR(14)  NOT NULL,
    country    NVARCHAR(60)  NULL,
    city       NVARCHAR(60)  NULL,
    CONSTRAINT UQ_Donor_NationalId UNIQUE (nationalId)
);

CREATE TABLE dbo.Volunteer (
    id     INT IDENTITY(1,1) PRIMARY KEY,
    name   NVARCHAR(100) NOT NULL,
    gender NVARCHAR(10)  NULL,
    phone  NVARCHAR(20)  NULL,
    [role] NVARCHAR(60)  NULL,
    CONSTRAINT CK_Volunteer_Gender CHECK (gender IN (N'Male', N'Female'))
);

CREATE TABLE dbo.Beneficiary (
    id        INT IDENTITY(1,1) PRIMARY KEY,
    name      NVARCHAR(100) NOT NULL,
    casteType NVARCHAR(100) NULL,
    city      NVARCHAR(60)  NULL,
    street    NVARCHAR(150) NULL,
    report    NVARCHAR(MAX) NULL
);

CREATE TABLE dbo.Donation (
    id            INT IDENTITY(1,1) PRIMARY KEY,
    [type]        NVARCHAR(20)   NOT NULL,
    amount        DECIMAL(12,2)  NULL,
    description   NVARCHAR(500) NULL,
    paymentMethod NVARCHAR(50)  NULL,
    currency      NVARCHAR(30)  NULL,
    [date]        DATE          NOT NULL
        CONSTRAINT DF_Donation_Date DEFAULT (CONVERT(date, GETDATE())),
    donorId       INT           NOT NULL,
    volunteerId   INT           NULL,
    CONSTRAINT FK_Donation_Donor
        FOREIGN KEY (donorId) REFERENCES dbo.Donor(id),
    CONSTRAINT FK_Donation_Volunteer
        FOREIGN KEY (volunteerId) REFERENCES dbo.Volunteer(id),
    CONSTRAINT CK_Donation_TypeAmount CHECK (
        ([type] = N'FINANCIAL'
            AND amount IS NOT NULL AND amount > 0
            AND currency IS NOT NULL
            AND paymentMethod IS NOT NULL)
        OR
        ([type] = N'IN_KIND' AND amount IS NULL)
    )
);

CREATE TABLE dbo.Aid (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    [type]      NVARCHAR(20)   NOT NULL,
    amount      DECIMAL(12,2)  NULL,
    description NVARCHAR(500) NULL,
    [date]      DATE          NOT NULL
        CONSTRAINT DF_Aid_Date DEFAULT (CONVERT(date, GETDATE())),
    CONSTRAINT CK_Aid_TypeAmount CHECK (
        ([type] = N'FINANCIAL' AND amount IS NOT NULL AND amount > 0)
        OR
        ([type] = N'IN_KIND' AND amount IS NULL)
    )
);

CREATE TABLE dbo.Donor_Phone (
    donorId INT          NOT NULL,
    phone   NVARCHAR(20) NOT NULL,
    CONSTRAINT PK_Donor_Phone PRIMARY KEY (donorId, phone),
    CONSTRAINT FK_DonorPhone_Donor
        FOREIGN KEY (donorId) REFERENCES dbo.Donor(id) ON DELETE CASCADE
);

CREATE TABLE dbo.Beneficiary_Phone (
    beneficiaryId INT          NOT NULL,
    phone         NVARCHAR(20) NOT NULL,
    CONSTRAINT PK_Beneficiary_Phone PRIMARY KEY (beneficiaryId, phone),
    CONSTRAINT FK_BenPhone_Beneficiary
        FOREIGN KEY (beneficiaryId) REFERENCES dbo.Beneficiary(id) ON DELETE CASCADE
);

CREATE TABLE dbo.Aid_Donation (
    aidId      INT           NOT NULL,
    donationId INT           NOT NULL,
    usedAmount DECIMAL(12,2) NULL,
    CONSTRAINT PK_Aid_Donation PRIMARY KEY (aidId, donationId),
    CONSTRAINT FK_AidDonation_Aid
        FOREIGN KEY (aidId) REFERENCES dbo.Aid(id) ON DELETE CASCADE,
    CONSTRAINT FK_AidDonation_Donation
        FOREIGN KEY (donationId) REFERENCES dbo.Donation(id),
    CONSTRAINT CK_AidDonation_Used CHECK (usedAmount IS NULL OR usedAmount > 0)
);

CREATE TABLE dbo.Aid_Beneficiary (
    aidId         INT NOT NULL,
    beneficiaryId INT NOT NULL,
    CONSTRAINT PK_Aid_Beneficiary PRIMARY KEY (aidId, beneficiaryId),
    CONSTRAINT FK_AidBen_Aid
        FOREIGN KEY (aidId) REFERENCES dbo.Aid(id) ON DELETE CASCADE,
    CONSTRAINT FK_AidBen_Beneficiary
        FOREIGN KEY (beneficiaryId) REFERENCES dbo.Beneficiary(id)
);

CREATE INDEX IX_Donation_Date ON dbo.Donation([date]);
