--liquibase formatted sql

-- changeset alfredo:1
CREATE TABLE public.confirmation_token (
   token character varying(255) NOT NULL,
   confirmed_at timestamp without time zone,
   created_at timestamp without time zone NOT NULL,
   expires_at timestamp without time zone NOT NULL,
   token_type integer,
   user_id bigint
);

-- changeset alfredo:2
CREATE TABLE public.contact_message (
    id bigint NOT NULL,
    company character varying(255),
    email character varying(255),
    message character varying(255),
    name character varying(255)
);

-- changeset alfredo:3
CREATE SEQUENCE public.contactmsg_sequence
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- changeset alfredo:4
CREATE TABLE public.session_token (
    id bigint NOT NULL,
    expiry_date timestamp without time zone,
    student_id bigint,
    token character varying(255),
    tutor_id bigint
);

-- changeset alfredo:5
CREATE SEQUENCE public.session_token_sequence
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- changeset alfredo:6
CREATE TABLE public.subject (
    id bigint NOT NULL,
    name character varying(255)
);

-- changeset alfredo:7
CREATE SEQUENCE public.subject_sequence
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- changeset alfredo:8
CREATE SEQUENCE public.tutor_sequence
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- changeset alfredo:9
CREATE SEQUENCE public.user_sequence
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- changeset alfredo:10
CREATE TABLE public.zen_user (
     is_tutor integer NOT NULL,
     id bigint NOT NULL,
     birth_date date,
     creation_date timestamp without time zone,
     email character varying(255),
     enabled boolean,
     last_update timestamp without time zone,
     locked boolean,
     name character varying(255),
     password character varying(255),
     phone_number character varying(255),
     profile_picture_name character varying(255),
     surname character varying(255),
     user_role character varying(255),
     bio character varying(255)
);

-- changeset alfredo:11
CREATE TABLE public.zen_user_subjects (
    tutor_id bigint NOT NULL,
    subjects_id bigint NOT NULL
);

-- changeset alfredo:12
INSERT INTO public.subject (id, name) VALUES
    (1, 'Physics'),
    (2, 'Computer Science'),
    (3, 'Math');

-- changeset alfredo:13
INSERT INTO public.zen_user (is_tutor, id, birth_date, creation_date, email, enabled, last_update, locked, name, password, phone_number, profile_picture_name, surname, user_role, bio) VALUES
    (1, 1, '2000-10-12', NULL, 'thecatura.ad@gmail.com', TRUE, NULL, FALSE, 'Alfredo', '$2a$10$3cnUGXWkS4rX62u5pQQ.q.se6O1hDEv6di3SA9RLF6M8X8Idi1YXm', '9025492709', 'Alfredo-2024-07-20-Selfie.jpg', 'Dominguez', 'TUTOR', NULL),
    (0, 2, '2024-07-26', '2024-07-21 12:20:50.4', 'acosta_astrid@hotmail.com', TRUE, '2024-07-21 12:20:50.4', FALSE, 'Astrid', '$2a$10$41ZaV7Iod0M5jNIMQbFzy.StkcU8XVKoSaysgCfzJ/19j16Wuxmde', '9024120536', NULL, 'Acosta', 'STUDENT', NULL),
    (0, 3, '2024-07-22', '2024-07-22 23:32:31.685', 'haloloha220066@gmail.com', TRUE, '2024-07-22 23:32:31.685', FALSE, 'Angelon', '$2a$10$9g4TJQnFuJtj4otmmy7bLOOdesDW68xhRyONgQAa1NFLlRTJRrJTm', '6199396319', NULL, 'gamer', 'STUDENT', NULL),
    (0, 4, '1975-01-23', '2024-07-24 17:15:33.033', 'juridicofiscalhgo@gmail.com', FALSE, '2024-07-24 17:15:33.033', FALSE, 'Ivonne', '$2a$10$bbj8E./uMbizYg9YIHsI3.L6sNtWsfjbvgplNd6xwEn3D6MztPPWG', '5277115011', NULL, 'Acosta', 'STUDENT', NULL);

-- changeset alfredo:14
INSERT INTO public.zen_user_subjects (tutor_id, subjects_id) VALUES
    (1, 1),
    (1, 2),
    (1, 3);

-- changeset alfredo:15
ALTER TABLE ONLY public.confirmation_token
    ADD CONSTRAINT confirmation_token_pkey PRIMARY KEY (token);

-- changeset alfredo:16
ALTER TABLE ONLY public.contact_message
    ADD CONSTRAINT contact_message_pkey PRIMARY KEY (id);

-- changeset alfredo:17
ALTER TABLE ONLY public.zen_user
    ADD CONSTRAINT email_unique UNIQUE (email);

-- changeset alfredo:18
ALTER TABLE ONLY public.session_token
    ADD CONSTRAINT session_token_pkey PRIMARY KEY (id);

-- changeset alfredo:19
ALTER TABLE ONLY public.subject
    ADD CONSTRAINT subject_name_unique UNIQUE (name);

-- changeset alfredo:20
ALTER TABLE ONLY public.subject
    ADD CONSTRAINT subject_pkey PRIMARY KEY (id);

-- changeset alfredo:21
ALTER TABLE ONLY public.zen_user_subjects
    ADD CONSTRAINT uk_j0vu5wx6mqr0jlihk2q6pu52k UNIQUE (subjects_id);

-- changeset alfredo:22
ALTER TABLE ONLY public.zen_user
    ADD CONSTRAINT zen_user_pkey PRIMARY KEY (id);

-- changeset alfredo:23
ALTER TABLE ONLY public.confirmation_token
    ADD CONSTRAINT fkjmckqd1f0yh9gg1dg54a3wy3o FOREIGN KEY (user_id) REFERENCES public.zen_user(id);

-- changeset alfredo:24
ALTER TABLE ONLY public.zen_user_subjects
    ADD CONSTRAINT fkjuf4p71n76jwi5acnkvb3slf9 FOREIGN KEY (subjects_id) REFERENCES public.subject(id);

-- changeset alfredo:25
ALTER TABLE ONLY public.zen_user_subjects
    ADD CONSTRAINT fkqm6wv6ch5twkdwwkds457auwk FOREIGN KEY (tutor_id) REFERENCES public.zen_user(id);