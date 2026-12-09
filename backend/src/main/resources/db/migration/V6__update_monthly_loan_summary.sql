CREATE OR REPLACE FUNCTION loan_monthly_summary(p_from date, p_until date)
RETURNS TABLE (month_start date, loan_count bigint, returned_count bigint, late_return_count bigint)
LANGUAGE sql STABLE
AS $$
    WITH monthly AS (
        SELECT date_trunc('month', borrowed_on::timestamp)::date AS month_start,
               count(*) AS loan_count,
               count(returned_on) AS returned_count,
               count(*) FILTER (WHERE returned_on >= due_on) AS late_return_count
        FROM loan
        WHERE borrowed_on >= p_from AND borrowed_on < p_until
        GROUP BY 1
    )
    SELECT months.month_start::date,
           coalesce(monthly.loan_count, 0),
           coalesce(monthly.returned_count, 0),
           coalesce(monthly.late_return_count, 0)
    FROM generate_series(p_from::timestamp, (p_until - 1)::timestamp, interval '1 month') AS months(month_start)
    LEFT JOIN monthly ON monthly.month_start = months.month_start::date
    ORDER BY months.month_start;
$$;
