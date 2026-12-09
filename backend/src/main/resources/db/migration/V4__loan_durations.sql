CREATE VIEW loan_durations AS
SELECT borrowed_on, due_on - borrowed_on + 1 AS duration
FROM loan;
