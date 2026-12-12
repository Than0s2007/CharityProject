-- Run once on existing SQL Server databases to allow localized currency names.
ALTER TABLE dbo.Donation
    ALTER COLUMN currency NVARCHAR(30) NULL;
