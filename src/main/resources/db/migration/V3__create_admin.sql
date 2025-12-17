merge into users (email, password_hash, role, full_name, created_at)
    key(email)
    values (
    'admin@admin.com',
    '$2a$10$AMn7K0/8Bnxrg1mydttrtO7kZFQzDsf3dQ5KE4VT1cv0hot.QK1Iy',
    'ADMIN',
    'Администратор',
    current_timestamp
    );
