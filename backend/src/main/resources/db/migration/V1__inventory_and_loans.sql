CREATE TABLE device (
    id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    inventory_code varchar(24)  NOT NULL UNIQUE,
    name           varchar(100) NOT NULL,
    category       varchar(60)  NOT NULL
);

CREATE TABLE loan (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    device_id     bigint      NOT NULL REFERENCES device (id),
    borrower_name varchar(80) NOT NULL CHECK (btrim(borrower_name) <> ''),
    borrowed_on   date        NOT NULL,
    due_on        date        NOT NULL,
    returned_on   date,
    CONSTRAINT loan_due_date CHECK (due_on BETWEEN borrowed_on AND borrowed_on + 27),
    CONSTRAINT loan_return_date CHECK (returned_on >= borrowed_on)
);

CREATE UNIQUE INDEX loan_one_open_per_device ON loan (device_id) WHERE returned_on IS NULL;
CREATE INDEX loan_borrowed_on_idx ON loan (borrowed_on);
