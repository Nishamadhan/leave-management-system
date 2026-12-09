USE leave_db;

-- 1) Department-wise leave summary (LEFT JOIN keeps departments with no leave)
SELECT d.dept_name,
       COUNT(lr.request_id) AS total_requests,
       COALESCE(SUM(CASE WHEN lr.status = 'APPROVED' THEN lr.days END), 0) AS approved_days
FROM departments d
LEFT JOIN employees e       ON e.dept_id = d.dept_id
LEFT JOIN leave_requests lr ON lr.emp_id = e.emp_id
GROUP BY d.dept_id, d.dept_name
ORDER BY approved_days DESC;

-- 2) Employees who have taken more than 1 approved leave day (GROUP BY + HAVING)
SELECT e.name, d.dept_name, SUM(lr.days) AS approved_days, e.leave_balance
FROM employees e
JOIN departments d   ON d.dept_id = e.dept_id
JOIN leave_requests lr ON lr.emp_id = e.emp_id
WHERE lr.status = 'APPROVED'
GROUP BY e.emp_id, e.name, d.dept_name, e.leave_balance
HAVING SUM(lr.days) > 1;
