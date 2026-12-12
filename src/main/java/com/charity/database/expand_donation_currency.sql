-- Run once on existing databases to allow localized currency names.
ALTER TABLE Donation
    MODIFY COLUMN currency VARCHAR(30) NULL;
