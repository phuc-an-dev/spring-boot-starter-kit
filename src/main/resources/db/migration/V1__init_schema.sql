drop table if exists user;
drop table if exists user_verification;
create table user
(
    is_deleted      bit,
    is_verified     bit,
    created_at      datetime(6)  not null,
    updated_at      datetime(6),
    created_by      varchar(255),
    email           varchar(255),
    id              varchar(255) not null,
    modified_by     varchar(255),
    organization_id varchar(255),
    password        varchar(255),
    role            enum ('ADMIN','MANAGER','USER'),
    primary key (id)
) engine = InnoDB;
create table user_verification
(
    verification_expires_at datetime(6),
    verification_sent_at    datetime(6),
    email                   varchar(255) not null,
    verified_code           varchar(255),
    primary key (email)
) engine = InnoDB;
alter table user
    add constraint UK_user_email unique (email);