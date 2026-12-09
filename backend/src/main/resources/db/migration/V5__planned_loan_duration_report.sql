CREATE FUNCTION average_planned_loan_days(p_from date, p_until date)
RETURNS numeric
LANGUAGE sql STABLE
AS $$
    SELECT avg(d.duration)
    FROM loan_durations d
    WHERE d.borrowed_on >= p_from AND d.borrowed_on < p_until;
$$;
