CREATE INDEX IF NOT EXISTS idx_students_search ON students(graduation_year,name);
CREATE INDEX IF NOT EXISTS idx_education_alumni ON education(alumni_id);
CREATE INDEX IF NOT EXISTS idx_employment_alumni ON employment(alumni_id);
