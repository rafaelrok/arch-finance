insert into investments (subject, ticker, quantity, amount_brl, transferable)
values ('alice', 'DEMO11', 15, 1500.00, true), ('alice', 'DEMO-BLOQUEADO', 10, 500.00, false),
       ('bob', 'DEMO22', 5, 450.00, true)
on conflict (subject, ticker) do nothing;
