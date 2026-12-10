-- Existing grants stay on the same rows; only the stored name changes.

UPDATE permissions
SET name = 'user-service.users.read', resource = 'user-service.users', action = 'read'
WHERE name = 'users:read';

UPDATE permissions
SET name = 'user-service.users.create', resource = 'user-service.users', action = 'create'
WHERE name = 'users:create';

UPDATE permissions
SET name = 'user-service.users.update', resource = 'user-service.users', action = 'update'
WHERE name = 'users:update';

UPDATE permissions
SET name = 'user-service.users.delete', resource = 'user-service.users', action = 'delete'
WHERE name = 'users:delete';

UPDATE permissions
SET name = 'authz-service.roles.manage', resource = 'authz-service.roles', action = 'manage'
WHERE name = 'roles:manage';
