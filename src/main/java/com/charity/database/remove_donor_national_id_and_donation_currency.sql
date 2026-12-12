-- Run once on existing SQL Server databases after backing up any values to retain.
SET XACT_ABORT ON;

BEGIN TRY
    BEGIN TRANSACTION;

    ALTER TABLE dbo.Donor
        DROP CONSTRAINT UQ_Donor_NationalId;
    ALTER TABLE dbo.Donor
        DROP COLUMN nationalId;

    ALTER TABLE dbo.Donation
        DROP CONSTRAINT CK_Donation_TypeAmount;
    ALTER TABLE dbo.Donation
        DROP COLUMN currency;
    ALTER TABLE dbo.Donation
        ADD CONSTRAINT CK_Donation_TypeAmount CHECK (
            ([type] = N'FINANCIAL'
                AND amount IS NOT NULL AND amount > 0
                AND paymentMethod IS NOT NULL)
            OR
            ([type] = N'IN_KIND' AND amount IS NULL)
        );

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
