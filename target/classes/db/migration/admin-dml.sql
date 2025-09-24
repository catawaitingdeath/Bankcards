WITH new_user AS (
    INSERT INTO users (username, password, full_name, enabled)
    VALUES ('admin_user', '$2a$10$bhX89Oz9ELL6bWGnnU3tOuD3xGEIdSfWZGsuflM2JK0uM.4KDRVp.', 'Администратор', TRUE)
    RETURNING id
)
INSERT INTO user_roles (user_id, role_id)
SELECT new_user.id, roles.id
FROM new_user
         JOIN roles ON roles.name = 'ADMIN';