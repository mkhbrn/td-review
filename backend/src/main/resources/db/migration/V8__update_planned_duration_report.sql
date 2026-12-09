CREATE OR REPLACE FUNCTION average_planned_loan_days(p_from date, p_until date)
RETURNS numeric
LANGUAGE sql STABLE
AS $$
    SELECT avg(upper(d.planned_period) - lower(d.planned_period)) / 24
    FROM loan_durations d
    WHERE d.borrowed_on >= p_from AND d.borrowed_on < p_until;
$$;
