USE leave_db;

INSERT INTO departments (dept_name) VALUES ('Testing'), ('Development'), ('HR');

INSERT INTO employees (name, email, dept_id) VALUES
('Arun Kumar',  'arun@example.com',  1),
('Priya Devi',  'priya@example.com', 1),
('Karthik R',   'karthik@example.com', 2),
('Meena S',     'meena@example.com', 3);

INSERT INTO leave_requests (emp_id, start_date, end_date, days, reason, status) VALUES
(1, '2026-11-03', '2026-11-04', 2, 'Family function', 'APPROVED'),
(2, '2026-11-10', '2026-11-10', 1, 'Medical visit',   'APPROVED'),
(3, '2026-12-01', '2026-12-03', 3, 'Vacation',        'PENDING');
