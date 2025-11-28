
INSERT INTO usuarios (nombrecompleto, email, password, telefono, direccion, tipousuario, activo)
SELECT * FROM (
    SELECT 
        'Admin Sistema' as nombrecompleto,
        'admin@sistema.com' as email,
        '$2a$10$TU_HASH_AQUI' as password,
        '3001234567' as telefono,
        'Armenia' as direccion,
        'ADMIN' as tipousuario,
        1 as activo
) AS tmp
WHERE NOT EXISTS (
    SELECT email FROM usuarios WHERE email = 'admin@sistema.com'
) LIMIT 1;

INSERT INTO usuarios (nombrecompleto, email, password, telefono, direccion, tipousuario, activo)
SELECT * FROM (
    SELECT 
        'Juan Campesino' as nombrecompleto,
        'campesino@test.com' as email,
        '$2a$10$TU_HASH_AQUI' as password,
        '3109876543' as telefono,
        'Calarcá' as direccion,
        'CAMPESINO' as tipousuario,
        1 as activo
) AS tmp
WHERE NOT EXISTS (
    SELECT email FROM usuarios WHERE email = 'campesino@test.com'
) LIMIT 1;

INSERT INTO usuarios (nombrecompleto, email, password, telefono, direccion, tipousuario, activo)
SELECT * FROM (
    SELECT 
        'María Usuario' as nombrecompleto,
        'test@mail.com' as email,
        '$2a$10$TU_HASH_AQUI' as password,
        '3201234567' as telefono,
        'Pereira' as direccion,
        'NORMAL' as tipousuario,
        1 as activo
) AS tmp
WHERE NOT EXISTS (
    SELECT email FROM usuarios WHERE email = 'test@mail.com'
) LIMIT 1;
