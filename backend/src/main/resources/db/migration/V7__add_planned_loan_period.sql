CREATE OR REPLACE VIEW loan_durations AS
SELECT borrowed_on,
       due_on - borrowed_on + 1 AS duration,
       daterange(borrowed_on, due_on, '[]') AS planned_period
FROM loan;
