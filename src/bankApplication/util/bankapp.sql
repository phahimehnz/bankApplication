create table if not exists users
(
    id       SERIAL PRIMARY KEY,
    username varchar(20) not null unique,
    password varchar(15) not null
    );
create table if not exists banks
(
    id   serial primary key,
    name varchar(20) not null unique
    );
create table if not exists cards
(
    id     serial primary key,
    card_number varchar        not null unique,
    user_id     integer        not null references users (id),
    bank_id     integer        not null references banks (id),
    balance     numeric(18, 3) not null default 0
    );
create table transactions
(
    id             serial primary key,
    tr_type        varchar not null,
    from_card_id   integer not null ,
    to_card_id     integer not null ,
    to_card_number varchar not null ,
    amount         numeric(18, 3) not null default 0,
    fee            numeric(18, 3) not null default 0,
    status         varchar not null,
    reason         text
);

insert into banks(name) values ('Parsian') on conflict (name) do nothing ;
insert into banks(name) values ('Tejarat') on conflict (name) do nothing ;

