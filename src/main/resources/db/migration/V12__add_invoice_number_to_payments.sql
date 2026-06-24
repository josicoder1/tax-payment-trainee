-- Add invoice_number column to payments table
ALTER TABLE payments ADD COLUMN invoice_number VARCHAR(50);

-- Add index for faster lookups by invoice number
CREATE INDEX idx_payments_invoice_number ON payments(invoice_number);
