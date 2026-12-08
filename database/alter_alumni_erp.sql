-- =====================================================================
-- alter_alumni_erp.sql
-- Adds foreign keys, business-rule checks and composite uniqueness.
-- Run after create_alumni_erp.sql.
-- =====================================================================

USE alumni_erp;

-- ---------- Foreign keys ----------
ALTER TABLE alumni
    ADD CONSTRAINT fk_alumni_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON DELETE RESTRICT ON UPDATE CASCADE;

-- Deleting an alumnus removes their education and work history
ALTER TABLE alumni_education
    ADD CONSTRAINT fk_alumni_education_alumni
        FOREIGN KEY (alumni_id) REFERENCES alumni (id)
        ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE alumni_organisation
    ADD CONSTRAINT fk_alumni_organisation_alumni
        FOREIGN KEY (alumni_id) REFERENCES alumni (id)
        ON DELETE CASCADE ON UPDATE CASCADE;

-- An organisation that alumni still refer to cannot be deleted
ALTER TABLE alumni_organisation
    ADD CONSTRAINT fk_alumni_organisation_organisation
        FOREIGN KEY (organisation_id) REFERENCES organisations (id)
        ON DELETE RESTRICT ON UPDATE CASCADE;

-- ---------- Business-rule checks ----------
ALTER TABLE alumni_education
    ADD CONSTRAINT ck_alumni_education_years CHECK (passing_year >= joining_year);

ALTER TABLE alumni_organisation
    ADD CONSTRAINT ck_alumni_organisation_dates
        CHECK (leaving_date IS NULL OR leaving_date >= joining_date);

-- ---------- No duplicate entries for the same alumnus ----------
ALTER TABLE alumni_education
    ADD CONSTRAINT uq_alumni_education_entry
        UNIQUE (alumni_id, degree, college_name, passing_year);

ALTER TABLE alumni_organisation
    ADD CONSTRAINT uq_alumni_organisation_entry
        UNIQUE (alumni_id, organisation_id, position_title, joining_date);
