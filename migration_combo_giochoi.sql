-- ============================================================
--  MIGRATION: Thêm giờ chơi vào Combo
--  Chạy script này trong SQL Server Management Studio (SSMS)
--  hoặc dùng lệnh: sqlcmd -S ... -d ... -i migration_combo_giochoi.sql
-- ============================================================

-- 1. Thêm cột GioChoi vào DICHVU (số giờ chơi kèm theo mỗi combo)
IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_NAME = 'DICHVU' AND COLUMN_NAME = 'GioChoi'
)
    ALTER TABLE DICHVU ADD GioChoi INT NOT NULL DEFAULT 0;

-- 2. Thêm cột GioConLai vào KHACHHANG (tổng phút combo còn lại, tích lũy nhiều combo)
IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_NAME = 'KHACHHANG' AND COLUMN_NAME = 'GioConLai'
)
    ALTER TABLE KHACHHANG ADD GioConLai INT NOT NULL DEFAULT 0;

PRINT 'Migration hoàn tất!';
