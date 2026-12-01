INSERT INTO teams (name) VALUES ('Team A'), ('Team B');

INSERT INTO employees (keycloak_sub, full_name, email, team_id) VALUES
                                                                    ('00000000-0000-4000-8000-000000000001', 'Alice Admin',      'admin@ems.local',     NULL),
                                                                    ('00000000-0000-4000-8000-000000000002', 'Marta ManagerA',   'manager-a@ems.local', (SELECT id FROM teams WHERE name = 'Team A')),
                                                                    ('00000000-0000-4000-8000-000000000003', 'Mihai ManagerB',   'manager-b@ems.local', (SELECT id FROM teams WHERE name = 'Team B')),
                                                                    ('00000000-0000-4000-8000-000000000004', 'Elena EmployeeA1', 'emp-a1@ems.local',    (SELECT id FROM teams WHERE name = 'Team A')),
                                                                    ('00000000-0000-4000-8000-000000000005', 'Eugen EmployeeB1', 'emp-b1@ems.local',    (SELECT id FROM teams WHERE name = 'Team B'));

UPDATE teams
SET manager_id = (SELECT id FROM employees WHERE email = 'manager-a@ems.local')
WHERE name = 'Team A';

UPDATE teams
SET manager_id = (SELECT id FROM employees WHERE email = 'manager-b@ems.local')
WHERE name = 'Team B';

INSERT INTO tasks (title, description, status, team_id, assignee_id) VALUES
                                                                         ('Prepare quarterly report',
                                                                          'Collect figures and draft the Q4 summary.',
                                                                          'IN_PROGRESS',
                                                                          (SELECT id FROM teams WHERE name = 'Team A'),
                                                                          (SELECT id FROM employees WHERE email = 'emp-a1@ems.local')),
                                                                         ('Review security checklist',
                                                                          'Review the team security checklist before the audit.',
                                                                          'TODO',
                                                                          (SELECT id FROM teams WHERE name = 'Team A'),
                                                                          (SELECT id FROM employees WHERE email = 'manager-a@ems.local')),
                                                                         ('Migrate legacy database',
                                                                          'Plan and test the migration of the legacy reporting database.',
                                                                          'TODO',
                                                                          (SELECT id FROM teams WHERE name = 'Team B'),
                                                                          (SELECT id FROM employees WHERE email = 'emp-b1@ems.local')),
                                                                         ('Update onboarding guide',
                                                                          'Refresh the onboarding guide for new hires.',
                                                                          'IN_PROGRESS',
                                                                          (SELECT id FROM teams WHERE name = 'Team B'),
                                                                          (SELECT id FROM employees WHERE email = 'manager-b@ems.local'));