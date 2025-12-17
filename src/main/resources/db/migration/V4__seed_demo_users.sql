-- DEMO USERS (password = 123)
-- bcrypt hash for "123"
-- IMPORTANT: same hash is ok for demo
-- $2a$10$7EqJtq98hPqEX7fNZaFWoOhi5o9n5iG0XyHcJr7sQhF1K0lYbq3a2
-- (if you already have another working hash, you can reuse it)

merge into users (email, password_hash, role, full_name, created_at)
    key(email)
    values ('tutor1@demo.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5o9n5iG0XyHcJr7sQhF1K0lYbq3a2', 'TUTOR', 'Иван Петров', current_timestamp);

merge into users (email, password_hash, role, full_name, created_at)
    key(email)
    values ('tutor2@demo.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5o9n5iG0XyHcJr7sQhF1K0lYbq3a2', 'TUTOR', 'Мария Смирнова', current_timestamp);

merge into users (email, password_hash, role, full_name, created_at)
    key(email)
    values ('tutor3@demo.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5o9n5iG0XyHcJr7sQhF1K0lYbq3a2', 'TUTOR', 'Алексей Кузнецов', current_timestamp);

merge into users (email, password_hash, role, full_name, created_at)
    key(email)
    values ('tutor4@demo.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5o9n5iG0XyHcJr7sQhF1K0lYbq3a2', 'TUTOR', 'Екатерина Орлова', current_timestamp);

merge into users (email, password_hash, role, full_name, created_at)
    key(email)
    values ('tutor5@demo.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5o9n5iG0XyHcJr7sQhF1K0lYbq3a2', 'TUTOR', 'Дмитрий Волков', current_timestamp);

merge into users (email, password_hash, role, full_name, created_at)
    key(email)
    values ('student1@demo.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5o9n5iG0XyHcJr7sQhF1K0lYbq3a2', 'STUDENT', 'Анна Иванова', current_timestamp);

merge into users (email, password_hash, role, full_name, created_at)
    key(email)
    values ('student2@demo.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5o9n5iG0XyHcJr7sQhF1K0lYbq3a2', 'STUDENT', 'Павел Соколов', current_timestamp);

-- create tutor profiles
merge into tutors (user_id, bio, hourly_rate, avg_rating)
    key(user_id)
    values ((select id from users where email='tutor1@demo.com'), 'Опыт 3 года. Подготовка к экзаменам.', 20.00, null);

merge into tutors (user_id, bio, hourly_rate, avg_rating)
    key(user_id)
    values ((select id from users where email='tutor2@demo.com'), 'Просто объясняю сложные темы.', 25.00, null);

merge into tutors (user_id, bio, hourly_rate, avg_rating)
    key(user_id)
    values ((select id from users where email='tutor3@demo.com'), 'Помогу закрыть пробелы и поднять оценку.', 18.00, null);

merge into tutors (user_id, bio, hourly_rate, avg_rating)
    key(user_id)
    values ((select id from users where email='tutor4@demo.com'), 'Подготовка к ОГЭ/ЕГЭ.', 30.00, null);

merge into tutors (user_id, bio, hourly_rate, avg_rating)
    key(user_id)
    values ((select id from users where email='tutor5@demo.com'), 'Индивидуальный план занятий.', 22.00, null);

-- create student profiles
merge into students (user_id, level)
    key(user_id)
    values ((select id from users where email='student1@demo.com'), '10 класс');

merge into students (user_id, level)
    key(user_id)
    values ((select id from users where email='student2@demo.com'), '1 курс');

-- link tutor subjects (use existing subjects from V1 inserts)
insert into tutor_subjects(tutor_id, subject_id)
select t.id, s.id
from tutors t, subjects s
where t.user_id = (select id from users where email='tutor1@demo.com')
  and s.name in ('Математика', 'Физика');

insert into tutor_subjects(tutor_id, subject_id)
select t.id, s.id
from tutors t, subjects s
where t.user_id = (select id from users where email='tutor2@demo.com')
  and s.name in ('Английский язык');

insert into tutor_subjects(tutor_id, subject_id)
select t.id, s.id
from tutors t, subjects s
where t.user_id = (select id from users where email='tutor3@demo.com')
  and s.name in ('Информатика', 'Математика');

insert into tutor_subjects(tutor_id, subject_id)
select t.id, s.id
from tutors t, subjects s
where t.user_id = (select id from users where email='tutor4@demo.com')
  and s.name in ('История');

insert into tutor_subjects(tutor_id, subject_id)
select t.id, s.id
from tutors t, subjects s
where t.user_id = (select id from users where email='tutor5@demo.com')
  and s.name in ('Физика', 'Информатика');
