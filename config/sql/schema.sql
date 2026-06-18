create table if not exists rapidcue_reference (
    member_id varchar(100) primary key,
    active boolean not null default true,
    created_at timestamp not null default current_timestamp
);

insert into rapidcue_reference (member_id, active)
values ('M12345', true)
on conflict (member_id) do update set active = excluded.active;
