-- Runs inside the test transaction, so the deletion is rolled back together with the test:
-- the test starts with empty tables, and the data of the database remains untouched.
delete from enrollments;
delete from courses;
delete from employees;
