-- Insert các permission mặc định
INSERT INTO permission (name, description)
VALUES ('user:filter', 'Filter users'),
       ('user:viewProfile', 'View user profile'),
       ('user:save', 'Save user'),
       ('user:create', 'Create user'),
       ('user:delete', 'Delete user');

-- Insert role mặc định
INSERT INTO role (name, description)
VALUES ('ROLE_ADMIN', 'Administrator role with all permissions'),
       ('ROLE_USER', 'Basic user role with limited permissions');

-- Gán permission cho ADMIN (có tất cả quyền)
INSERT INTO role_permissions (role_name, permissions_name)
SELECT 'ROLE_ADMIN', name
FROM permission;

-- Gán quyền cơ bản cho USER (chỉ filter, viewProfile)
INSERT INTO role_permissions (role_name, permissions_name)
VALUES ('ROLE_USER', 'user:save'),
       ('ROLE_USER', 'user:viewProfile');