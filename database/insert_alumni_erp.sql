-- =====================================================================
-- insert_alumni_erp.sql
-- Sample / seed data.  Run after create_ and alter_.
--
--
-- =====================================================================

USE alumni_erp;

-- ---------- Organisations (drop-down values) ----------
INSERT INTO organisations (name, address) VALUES
    ('Google India',            'Bagmane Tech Park, Bengaluru, Karnataka'),
    ('Microsoft India',         'Gachibowli, Hyderabad, Telangana'),
    ('Amazon Development Centre', 'Brigade Gateway, Bengaluru, Karnataka'),
    ('Infosys',                 'Electronics City, Bengaluru, Karnataka'),
    ('Tata Consultancy Services', 'Mumbai, Maharashtra'),
    ('Wipro',                   'Sarjapur Road, Bengaluru, Karnataka'),
    ('Flipkart',                'Embassy Tech Village, Bengaluru, Karnataka'),
    ('ISRO',                    'Antariksh Bhavan, Bengaluru, Karnataka'),
    ('Bosch Global Software Technologies', 'Koramangala, Bengaluru, Karnataka'),
    ('Samsung R&D Institute India', 'Bagmane Constellation, Bengaluru, Karnataka');

-- ---------- Students ----------
INSERT INTO students (roll_number, first_name, last_name, email) VALUES
    ('MT2022001', 'Aarav',  'Sharma', 'alumni.one@gmail.com'),
    ('MT2021014', 'Diya',   'Menon',  'alumni.two@gmail.com'),
    ('IMT2019033', 'Rohan', 'Iyer',   'alumni.three@gmail.com');

-- ---------- Alumni ----------
INSERT INTO alumni (email, contact_number, student_id)
    SELECT s.email, '9876543210', s.student_id FROM students s WHERE s.roll_number = 'MT2022001';
INSERT INTO alumni (email, contact_number, student_id)
    SELECT s.email, '9123456780', s.student_id FROM students s WHERE s.roll_number = 'MT2021014';
INSERT INTO alumni (email, contact_number, student_id)
    SELECT s.email, '+919988776655', s.student_id FROM students s WHERE s.roll_number = 'IMT2019033';

-- ---------- Education ----------
INSERT INTO alumni_education (alumni_id, degree, passing_year, joining_year, college_name, address)
    SELECT a.id, 'M.Tech in Computer Science', 2024, 2022, 'IIIT Bangalore', 'Electronic City, Bengaluru'
    FROM alumni a WHERE a.email = 'alumni.one@gmail.com';
INSERT INTO alumni_education (alumni_id, degree, passing_year, joining_year, college_name, address)
    SELECT a.id, 'B.E. in Information Science', 2022, 2018, 'RV College of Engineering', 'Mysore Road, Bengaluru'
    FROM alumni a WHERE a.email = 'alumni.one@gmail.com';
INSERT INTO alumni_education (alumni_id, degree, passing_year, joining_year, college_name, address)
    SELECT a.id, 'M.Tech in Data Science', 2023, 2021, 'IIIT Bangalore', 'Electronic City, Bengaluru'
    FROM alumni a WHERE a.email = 'alumni.two@gmail.com';
INSERT INTO alumni_education (alumni_id, degree, passing_year, joining_year, college_name, address)
    SELECT a.id, 'Integrated M.Tech', 2024, 2019, 'IIIT Bangalore', 'Electronic City, Bengaluru'
    FROM alumni a WHERE a.email = 'alumni.three@gmail.com';

-- ---------- Work history (leaving_date NULL = currently working) ----------
INSERT INTO alumni_organisation (organisation_id, alumni_id, position_title, joining_date, leaving_date)
    SELECT o.id, a.id, 'Software Engineer', '2024-07-01', NULL
    FROM organisations o, alumni a WHERE o.name = 'Google India' AND a.email = 'alumni.one@gmail.com';
INSERT INTO alumni_organisation (organisation_id, alumni_id, position_title, joining_date, leaving_date)
    SELECT o.id, a.id, 'Intern', '2023-05-15', '2023-07-31'
    FROM organisations o, alumni a WHERE o.name = 'Infosys' AND a.email = 'alumni.one@gmail.com';
INSERT INTO alumni_organisation (organisation_id, alumni_id, position_title, joining_date, leaving_date)
    SELECT o.id, a.id, 'Data Scientist', '2023-08-01', NULL
    FROM organisations o, alumni a WHERE o.name = 'Flipkart' AND a.email = 'alumni.two@gmail.com';
INSERT INTO alumni_organisation (organisation_id, alumni_id, position_title, joining_date, leaving_date)
    SELECT o.id, a.id, 'Research Engineer', '2024-06-10', '2025-09-30'
    FROM organisations o, alumni a WHERE o.name = 'Samsung R&D Institute India' AND a.email = 'alumni.three@gmail.com';

-- ---------- Login accounts (RBAC) ----------
INSERT INTO app_user (email, user_role) VALUES
    ('lavanyasinghit@gmail.com',  'ADMIN'),
    ('22it3023@gmail.com',  'ALUMNI'),
    ('alumni.two@gmail.com',  'ALUMNI'),
    ('alumni.three@gmail.com','ALUMNI');
