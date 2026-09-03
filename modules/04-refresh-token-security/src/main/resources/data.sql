INSERT INTO bank_accounts (id, user_id, account_number_masked, account_type, balance, currency_code)
SELECT 101, 1, 'XXXX-XXXX-XXXX-4821', 'SAVINGS', 125430.75, 'INR'
WHERE NOT EXISTS (SELECT 1 FROM bank_accounts WHERE id = 101);

INSERT INTO bank_accounts (id, user_id, account_number_masked, account_type, balance, currency_code)
SELECT 102, 2, 'XXXX-XXXX-XXXX-1974', 'SALARY', 28450.10, 'INR'
WHERE NOT EXISTS (SELECT 1 FROM bank_accounts WHERE id = 102);
