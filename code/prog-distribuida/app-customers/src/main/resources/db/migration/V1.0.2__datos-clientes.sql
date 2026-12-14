insert into customer (name, email, version) values
    ('Ana Torres', 'ana.torres@example.com', 0),
    ('Luis Andrade', 'luis.andrade@example.com', 0),
    ('Maria Cevallos', 'maria.cevallos@example.com', 0);

insert into purchaseorder (placedon, status, total, customer_id)
select timestamp '2026-12-01 10:30:00', 0, 125, id from customer where email = 'ana.torres@example.com';

insert into lineitem (order_id, idx, quantity, book_isbn)
select id, 0, 1, '978-0134686097' from purchaseorder
union all
select id, 1, 2, '978-0596009205' from purchaseorder;
