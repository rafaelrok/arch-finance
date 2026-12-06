create table if not exists investments (
    subject varchar(40) not null,
    ticker varchar(40) not null,
    quantity numeric(20,6) not null,
    amount_brl numeric(20,2) not null,
    transferable boolean not null,
    primary key (subject, ticker)
);
