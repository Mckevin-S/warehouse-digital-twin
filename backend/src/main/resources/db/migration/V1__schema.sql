create table scenario (
    id          uuid primary key,
    name        varchar(80)  not null,
    description varchar(500) not null default '',
    parameters  text         not null,
    created_at  timestamptz  not null
);

-- Deux scénarios ne peuvent pas porter le même nom, à la casse près.
create unique index scenario_name_unique on scenario (lower(name));

create table simulation_run (
    id               uuid primary key,
    scenario_id      uuid         not null references scenario (id) on delete cascade,
    scenario_name    varchar(80)  not null,
    parameters       text         not null,
    kpis             text         not null,
    timeline         text         not null,
    processed_events bigint       not null,
    executed_at      timestamptz  not null,
    compute_millis   bigint       not null
);

create index simulation_run_by_scenario on simulation_run (scenario_id, executed_at desc);
