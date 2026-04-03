create sequence announcement_seq start with 1 increment by 50;

create sequence assignment_progress_review_seq start with 1 increment by 50;

create sequence assignment_seq start with 1 increment by 50;

create sequence faq_seq start with 1 increment by 50;

create sequence inbox_seq start with 1 increment by 50;

create sequence label_seq start with 1 increment by 50;

create sequence message_seq start with 1 increment by 50;

create sequence milestone_seq start with 1 increment by 50;

create sequence processed_message_seq start with 1 increment by 50;

create sequence project_seq start with 1 increment by 50;

create sequence request_seq start with 1 increment by 50;

create sequence resource_seq start with 1 increment by 50;

create sequence space_member_seq start with 1 increment by 50;

create sequence space_seq start with 1 increment by 50;

create sequence task_seq start with 1 increment by 50;

create sequence team_member_seq start with 1 increment by 50;

create sequence team_seq start with 1 increment by 50;

create sequence topic_seq start with 1 increment by 50;

create sequence update_seq start with 1 increment by 50;

create sequence users_seq start with 1 increment by 50;

create table announcement (
    id bigint not null,
    announcement_id_ext uuid not null unique,
    created_at timestamp(6) with time zone not null,
    message varchar(255),
    modified_at timestamp(6) with time zone not null,
    title varchar(90),
    space_id bigint not null,
    primary key (id)
);

create table assignment (
    id bigint not null,
    assignment_id_ext uuid not null unique,
    created_at timestamp(6) with time zone not null,
    ended_at timestamp(6) with time zone,
    last_active_at timestamp(6) with time zone not null,
    pending_review_request_id uuid,
    progress smallint,
    published boolean not null,
    honors boolean,
    score numeric(38,2),
    space_id_ext uuid,
    task_id bigint not null unique,
    team_id bigint not null unique,
    primary key (id)
);

create table assignment_advisor (
    assignment_id_ext bigint not null,
    space_member_id_ext bigint not null,
    primary key (assignment_id_ext, space_member_id_ext)
);

create table assignment_progress_review (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    message varchar(500),
    assignment_progress_review_id_ext uuid not null unique,
    updated_progress smallint,
    assignment_id bigint not null,
    primary key (id)
);

create table assignment_progress_review_request (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    message varchar(255),
    reason_of_denial varchar(255),
    request_id_ext uuid not null unique,
    reviewed_at timestamp(6) with time zone,
    status varchar(255) not null check ((status in ('PENDING','ACCEPTED','DENIED','CANCELLED'))),
    type varchar(255) not null check ((type in ('ASSIGNMENT_PROGRESS_REVIEW','TEAM_JOIN','TASK_ASSIGNMENT','TEAM_VERIFICATION'))),
    requester_id bigint not null,
    reviewer_id bigint,
    space_id bigint not null,
    assignment_id_ext uuid not null unique,
    progress_review_message varchar(500),
    updated_progress smallint,
    primary key (id)
);

create table faq (
    id bigint not null,
    answer varchar(2500),
    created_at timestamp(6) with time zone not null,
    drafted boolean not null,
    faq_id_ext uuid unique,
    label_count integer not null,
    modified_at timestamp(6) with time zone not null,
    question varchar(50),
    space_id bigint not null,
    primary key (id),
    unique (question, space_id)
);

create table faq_label (
    faq_id bigint not null,
    label_id bigint not null,
    primary key (faq_id, label_id)
);

create table inbox (
    id bigint not null,
    inbox_id_ext uuid not null unique,
    user_id_ext varchar(255),
    user_id bigint not null unique,
    unseen_updates_count integer not null,
    primary key (id)
);

create table inbox_update_preference (
    inbox_id bigint not null,
    enabled boolean,
    preference_type varchar(255) not null check ((preference_type in ('TEAM_VERIFICATION_REQUESTED','TASK_ASSIGNMENT_REQUESTED','ASSIGNMENT_PROGRESS_REVIEW_REQUESTED','TEAM_JOIN_REQUESTED','REQUEST_DENIED','REQUEST_ACCEPTED','REQUEST_CANCELLED','TEAM_VERIFIED','ASSIGNMENT_CREATED','ASSIGNMENT_PROGRESS_REVIEWED','STUDENT_JOINED_SPACE','ASSIGNMENT_MILESTONE_CREATED','TOPIC_CREATED','RESOURCE_CREATED'))),
    primary key (inbox_id, preference_type)
);

create table label (
    id bigint not null,
    children_count integer not null,
    color varchar(9),
    created_at timestamp(6) with time zone not null,
    description varchar(100),
    label_id_ext uuid not null unique,
    modified_at timestamp(6) with time zone not null,
    name varchar(25),
    parent_label_id bigint,
    space_id bigint not null,
    primary key (id),
    unique (name, space_id)
);

create table message (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    user_id_ext varchar(255),
    message_id_ext uuid not null unique,
    modified_at timestamp(6) with time zone not null,
    text varchar(1000),
    creator_id bigint not null,
    parent_message_id bigint,
    topic_id bigint not null,
    primary key (id)
);

create table milestone (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    description varchar(255),
    milestone_id_ext uuid not null unique,
    title varchar(50),
    assignment_id bigint not null,
    creator_id bigint not null,
    primary key (id)
);

create table outbox_event (
    id uuid not null,
    aggregatetype varchar(255) not null,
    aggregateid varchar(255) not null,
    type varchar(255) not null,
    timestamp timestamp(6) with time zone not null,
    payload varchar(8000),
    tracingspancontext varchar(256),
    primary key (id)
);

create table processed_message (
    id bigint not null,
    message_id varchar(255) not null,
    processed_at timestamp(6) with time zone not null,
    subscriber_id varchar(255) not null,
    primary key (id),
    unique (message_id, subscriber_id)
);

create table project (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    description varchar(500),
    project_id_ext uuid not null unique,
    status varchar(255) check ((status in ('INACTIVE','ACTIVE','ARCHIVED'))),
    title varchar(50),
    creator_id bigint not null,
    primary key (id),
    unique (title, creator_id)
);

create table project_task (
    project_id bigint not null,
    task_id bigint not null,
    primary key (project_id, task_id)
);

create table resource (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    creator_user_id_ext varchar(255),
    bytes oid,
    media_type varchar(50),
    size integer,
    folder boolean not null,
    name varchar(255),
    path varchar(50),
    resource_id_ext uuid not null unique,
    assignment_id bigint not null,
    creator_id bigint not null,
    parent_folder_id bigint,
    primary key (id),
    unique (path, name, assignment_id)
);

create table resource_label (
    resource_id bigint not null,
    label_id bigint not null,
    primary key (resource_id, label_id)
);

create table space (
    id bigint not null,
    advisor_password_hash varchar(255) not null,
    candidate_password_hash varchar(255) not null,
    created_at timestamp(6) with time zone not null,
    description varchar(2000),
    discoverable boolean not null,
    locked boolean not null,
    members_count bigint not null,
    name varchar(50),
    organizer_user_id_ext varchar(255),
    space_id_ext uuid not null unique,
    organizer_id bigint unique,
    primary key (id),
    unique (name, id)
);

create table space_preference (
    space_id bigint not null,
    enabled boolean,
    preference_type varchar(255) not null check ((preference_type in ('ALLOW_TASK_PROPOSAL','ALLOW_REQUIRING_ADVISOR'))),
    primary key (space_id, preference_type)
);

create table space_member (
    id bigint not null,
    space_member_about varchar(500),
    actively_advised_tasks_count integer,
    joined_at timestamp(6) with time zone not null,
    max_advisable_tasks integer check ((max_advisable_tasks<=100)),
    role varchar(255) not null check ((role in ('ADVISOR','CANDIDATE','ORGANIZER'))),
    space_member_id_ext uuid not null unique,
    user_id_ext varchar(255),
    space_id bigint not null,
    user_id bigint not null,
    primary key (id),
    unique (user_id, space_id)
);

create table task (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    creator_user_id_ext varchar(255),
    drafted boolean not null,
    label_count integer not null,
    modified_at timestamp(6) with time zone not null,
    statement varchar(2500),
    task_id_ext uuid not null unique,
    title varchar(50),
    creator_id bigint not null,
    space_id bigint not null,
    primary key (id),
    unique (title, space_id)
);

create table task_label (
    task_id bigint not null,
    label_id bigint not null,
    primary key (task_id, label_id)
);

create table task_assignment_request (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    message varchar(255),
    reason_of_denial varchar(255),
    request_id_ext uuid not null unique,
    reviewed_at timestamp(6) with time zone,
    status varchar(255) not null check ((status in ('PENDING','ACCEPTED','DENIED','CANCELLED'))),
    type varchar(255) not null check ((type in ('ASSIGNMENT_PROGRESS_REVIEW','TEAM_JOIN','TASK_ASSIGNMENT','TEAM_VERIFICATION'))),
    requester_id bigint not null,
    reviewer_id bigint,
    space_id bigint not null,
    assignment_id_ext uuid,
    task_id_ext uuid,
    team_id_ext uuid not null unique,
    primary key (id)
);

create table team (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    discoverable boolean not null,
    last_active_at timestamp(6) with time zone not null,
    leader_user_id_ext varchar(255),
    members_count integer not null,
    team_id_ext uuid not null unique,
    verified boolean not null,
    space_id bigint not null,
    primary key (id)
);

create table team_join_request (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    message varchar(255),
    reason_of_denial varchar(255),
    request_id_ext uuid not null unique,
    reviewed_at timestamp(6) with time zone,
    status varchar(255) not null check ((status in ('PENDING','ACCEPTED','DENIED','CANCELLED'))),
    type varchar(255) not null check ((type in ('ASSIGNMENT_PROGRESS_REVIEW','TEAM_JOIN','TASK_ASSIGNMENT','TEAM_VERIFICATION'))),
    requester_id bigint not null,
    reviewer_id bigint,
    space_id bigint not null,
    publishing_consent boolean not null,
    team_id_ext uuid,
    primary key (id)
);

create table team_member (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    leader boolean not null,
    publishing_consent boolean not null,
    team_member_id_ext uuid not null unique,
    user_id_ext varchar(255),
    space_member_id bigint not null,
    team_id bigint not null,
    primary key (id),
    unique (space_member_id, team_id)
);

create table team_verification_request (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    message varchar(255),
    reason_of_denial varchar(255),
    request_id_ext uuid not null unique,
    reviewed_at timestamp(6) with time zone,
    status varchar(255) not null check ((status in ('PENDING','ACCEPTED','DENIED','CANCELLED'))),
    type varchar(255) not null check ((type in ('ASSIGNMENT_PROGRESS_REVIEW','TEAM_JOIN','TASK_ASSIGNMENT','TEAM_VERIFICATION'))),
    requester_id bigint not null,
    reviewer_id bigint,
    space_id bigint not null,
    team_id_ext uuid not null unique,
    primary key (id)
);

create table topic (
    id bigint not null,
    body varchar(500),
    created_at timestamp(6) with time zone not null,
    locked boolean not null,
    modified_at timestamp(6) with time zone not null,
    title varchar(50),
    topic_id_ext uuid not null unique,
    urgency varchar(255) not null check ((urgency in ('HIGH','NORMAL','LOW'))),
    assignment_id bigint not null,
    creator_id bigint not null,
    primary key (id),
    unique (title, assignment_id)
);

create table topic_label (
    topic_id bigint not null,
    label_id bigint not null,
    primary key (topic_id, label_id)
);

create table update (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    payload jsonb not null,
    seen_at timestamp(6) with time zone,
    type varchar(255) not null check ((type in ('TEAM_VERIFICATION_REQUESTED','TASK_ASSIGNMENT_REQUESTED','ASSIGNMENT_PROGRESS_REVIEW_REQUESTED','TEAM_JOIN_REQUESTED','REQUEST_DENIED','REQUEST_ACCEPTED','REQUEST_CANCELLED','TEAM_VERIFIED','ASSIGNMENT_CREATED','ASSIGNMENT_PROGRESS_REVIEWED','STUDENT_JOINED_SPACE','ASSIGNMENT_MILESTONE_CREATED','TOPIC_CREATED','RESOURCE_CREATED'))),
    update_id_ext uuid not null unique,
    user_id_ext varchar(255),
    inbox_id bigint not null,
    primary key (id)
);

create table user_roles (
    user_id bigint not null,
    role varchar(255) check ((role in ('ADMIN','PROFESSOR','STUDENT')))
);

create table users (
    id bigint not null,
    created_at timestamp(6) with time zone not null,
    email varchar(255) not null,
    email_verified boolean not null,
    enabled boolean not null,
    first_name varchar(255) not null,
    last_name varchar(255) not null,
    user_about varchar(2500),
    contact_email varchar(255),
    contact_phone_number varchar(25),
    profile_picture_url bytea,
    user_summary varchar(250),
    user_id_ext varchar(255) not null unique,
    username varchar(255) not null,
    primary key (id)
);

alter table if exists announcement
   add constraint FKdbr3wrqeeq136x9a2b50oj5c0
   foreign key (space_id)
   references space;

alter table if exists assignment
   add constraint FKt7msoii5rqpuobstthas07btt
   foreign key (task_id)
   references task;

alter table if exists assignment
   add constraint FKdetrh6pu9ojx5htmct8jirhof
   foreign key (team_id)
   references team;

alter table if exists assignment_advisor
   add constraint FKrjjwq48yfuut23wjnxghq711x
   foreign key (space_member_id_ext)
   references space_member;

alter table if exists assignment_advisor
   add constraint FKguaiptlpmk71gy8vi7wf0lw4u
   foreign key (assignment_id_ext)
   references assignment;

alter table if exists assignment_progress_review
   add constraint FKiy7n560kc4slntitnu0rfa8om
   foreign key (assignment_id)
   references assignment;

alter table if exists assignment_progress_review_request
   add constraint FKbo8nru5cojy8dwwptbhy6foq4
   foreign key (requester_id)
   references space_member;

alter table if exists assignment_progress_review_request
   add constraint FKd2tdh92m08jupm14su23unl8d
   foreign key (reviewer_id)
   references space_member;

alter table if exists assignment_progress_review_request
   add constraint FKf8nnhopesruwwb2hiu7n730kw
   foreign key (space_id)
   references space;

alter table if exists faq
   add constraint FK3rc4vigs0cherqow9xy234bma
   foreign key (space_id)
   references space;

alter table if exists faq_label
   add constraint FKcikx8bktoxw8pgiokbsd59s1e
   foreign key (label_id)
   references label;

alter table if exists faq_label
   add constraint FKbxgylfdwcdjjag311bb35msa
   foreign key (faq_id)
   references faq;

alter table if exists inbox
   add constraint FKexegonld7qri1m5krjsr1r2op
   foreign key (user_id)
   references users;

alter table if exists inbox_update_preference
   add constraint FKj7s681msbwsv7mahmcj0j7qjo
   foreign key (inbox_id)
   references inbox;

alter table if exists label
   add constraint FKsxvtduypbfujlwjw8ytkt9dp
   foreign key (parent_label_id)
   references label;

alter table if exists label
   add constraint FK74hwklw8fa14a4a8n76rmu99p
   foreign key (space_id)
   references space;

alter table if exists message
   add constraint FK4topuy8gfc6hq73mugk5lgd8g
   foreign key (creator_id)
   references space_member;

alter table if exists message
   add constraint FKt4gjpvxlwdkb0tonr9pd5ftw1
   foreign key (parent_message_id)
   references message;

alter table if exists message
   add constraint FKkjoquerqtrcvqgnxlkfn7iwv0
   foreign key (topic_id)
   references topic;

alter table if exists milestone
   add constraint FKt1w7o1uerrjp571umbijbtsaq
   foreign key (assignment_id)
   references assignment;

alter table if exists milestone
   add constraint FKmw6qe7lt23hdx4oet886xacna
   foreign key (creator_id)
   references space_member;

alter table if exists project
   add constraint FK72vv0j94v0dslpswg4qxk04lb
   foreign key (creator_id)
   references users;

alter table if exists project_task
   add constraint FKp29w9fu0wsxl6y6y8561c2e3c
   foreign key (task_id)
   references task;

alter table if exists project_task
   add constraint FKoki9jr57ykahgi2wve418pxvi
   foreign key (project_id)
   references project;

alter table if exists resource
   add constraint FKa2045sqy7q6gwioif6nid69t9
   foreign key (assignment_id)
   references assignment;

alter table if exists resource
   add constraint FKbjn6gr5fvma99qrp83dlr164l
   foreign key (creator_id)
   references space_member;

alter table if exists resource
   add constraint FKr2px9ewj62tlohp2pq3hmtk81
   foreign key (parent_folder_id)
   references resource;

alter table if exists resource_label
   add constraint FK3h18ma5v92u35uske676cd08x
   foreign key (label_id)
   references label;

alter table if exists resource_label
   add constraint FKp5vxpythg2whrxyeggyo04woh
   foreign key (resource_id)
   references resource;

alter table if exists space
   add constraint FKjmfsj167ye2cvtorl1fgo5ssk
   foreign key (organizer_id)
   references space_member;

alter table if exists space_preference
   add constraint FK6hwl3rj2eyg61e02sq20g4cwc
   foreign key (space_id)
   references space;

alter table if exists space_member
   add constraint FK3d4g0h3ks6nt43881qftd4p87
   foreign key (space_id)
   references space;

alter table if exists space_member
   add constraint FKdtggkyvp6onrgo2xfyv2g4agg
   foreign key (user_id)
   references users;

alter table if exists task
   add constraint FK32ql5lomn7kn47m3b5owy4saa
   foreign key (creator_id)
   references space_member;

alter table if exists task
   add constraint FKe6m3e5625asfu59r4doayop1o
   foreign key (space_id)
   references space;

alter table if exists task_label
   add constraint FKn6qyae58igryi4ky0li4cmdd6
   foreign key (label_id)
   references label;

alter table if exists task_label
   add constraint FKbp361h72empe2dgbbv3fc6n4n
   foreign key (task_id)
   references task;

alter table if exists task_assignment_request
   add constraint FKbblv888vms015fqdmlk00xgcc
   foreign key (requester_id)
   references space_member;

alter table if exists task_assignment_request
   add constraint FKo6pm26y4yiimkxmqmm9i3qvee
   foreign key (reviewer_id)
   references space_member;

alter table if exists task_assignment_request
   add constraint FKfg7ynivgnao3fes678n03q1vx
   foreign key (space_id)
   references space;

alter table if exists team
   add constraint FKrde3157jctrfp07yi59s2evah
   foreign key (space_id)
   references space;

alter table if exists team_join_request
   add constraint FK4lcpa4rbf4gu9uw4arbsi0isa
   foreign key (requester_id)
   references space_member;

alter table if exists team_join_request
   add constraint FK2mqyqmnhwxt2jxim9o4aiiri6
   foreign key (reviewer_id)
   references space_member;

alter table if exists team_join_request
   add constraint FKdi62igg6r21jtfg20ryymkn0c
   foreign key (space_id)
   references space;

alter table if exists team_member
   add constraint FKf2tonwos28hxcq4jxujdpw2nf
   foreign key (space_member_id)
   references space_member;

alter table if exists team_member
   add constraint FK9ubp79ei4tv4crd0r9n7u5i6e
   foreign key (team_id)
   references team;

alter table if exists team_verification_request
   add constraint FKela3f5o3a6ppgdm009shqhxni
   foreign key (requester_id)
   references space_member;

alter table if exists team_verification_request
   add constraint FKk2wltwhlo489nj2ge3trjc0yk
   foreign key (reviewer_id)
   references space_member;

alter table if exists team_verification_request
   add constraint FK2g6g2h9iupd50dco27ahn2951
   foreign key (space_id)
   references space;

alter table if exists topic
   add constraint FK4kos6dcgaq3dr0l93l9xvbl3r
   foreign key (assignment_id)
   references assignment;

alter table if exists topic
   add constraint FKorknagt67rresbhne1fmeipsm
   foreign key (creator_id)
   references space_member;

alter table if exists topic_label
   add constraint FKjqjunv2x1nswf1jtxd7drjdkq
   foreign key (label_id)
   references label;

alter table if exists topic_label
   add constraint FK5l16ojkh70cs0prg25on6b9sj
   foreign key (topic_id)
   references topic;

alter table if exists update
   add constraint FK1thcfb3a9wwuotv8mmjkt4677
   foreign key (inbox_id)
   references inbox;

alter table if exists user_roles
   add constraint FKhfh9dx7w3ubf1co1vdev94g3f
   foreign key (user_id)
   references users;