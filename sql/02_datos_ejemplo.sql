SET NAMES utf8mb4;
USE lassocias;

INSERT INTO proveedor (id, rut, nombre, telefono) VALUES
    (1, '76123456-0', 'Distribuidora Cordillera SpA',   '987650001'),
    (2, '77234567-4', 'Viña Los Aromos Ltda.',          '987650002'),
    (3, '76345678-1', 'Cervecería del Sur SpA',         '987650003'),
    (4, '79456789-1', 'Destilería Valle Claro SpA',     '987650004'),
    (5, '96567890-5', 'Importadora Costa Norte Ltda.',  '987650005');

INSERT INTO licor (id, tipo, codigo, nombre, marca, volumen_ml, grado_alcoholico, costo_base, estado, proveedor_id,
                   estilo, formato, cepa, anio_cosecha, crianza, categoria, anios_anejamiento) VALUES
    (1,  'Cerveza',   'CER-0123', 'IPA Cumbre',            'Cerro Alto',  5000, 6.5,  2000,  'En exhibición', 1, 'IPA',   'Barril',  NULL,                 NULL, NULL,           NULL,    NULL),
    (2,  'Vino',      'VIN-0045', 'Carmenere Reserva',     'Los Aromos',   750, 13.5, 6000,  'En bodega',     1, NULL,    NULL,      'Carmenere',          2018, 'Reserva',      NULL,    NULL),
    (3,  'Destilado', 'DES-0007', 'Pisco Reservado',       'Valle Claro',  750, 40.0, 6000,  'En exhibición', 1, NULL,    NULL,      NULL,                 NULL, NULL,           'Pisco', 5),
    (4,  'Vino',      'VIN-0102', 'Sauvignon Blanc Joven', 'Los Aromos',   750, 12.5, 4500,  'En exhibición', 2, NULL,    NULL,      'Sauvignon Blanc',    2022, 'Joven',        NULL,    NULL),
    (5,  'Vino',      'VIN-0210', 'Merlot Gran Reserva',   'Los Aromos',   750, 14.0, 12000, 'En bodega',     2, NULL,    NULL,      'Merlot',             2015, 'Gran Reserva', NULL,    NULL),
    (6,  'Cerveza',   'CER-0200', 'Stout Negra',           'Lago Sur',     330, 5.8,  1100,  'Por recibir',   3, 'Stout', 'Botella', NULL,                 NULL, NULL,           NULL,    NULL),
    (7,  'Cerveza',   'CER-0310', 'Lager Clásica',         'Lago Sur',     473, 4.5,  900,   'En exhibición', 3, 'Lager', 'Lata',    NULL,                 NULL, NULL,           NULL,    NULL),
    (8,  'Cerveza',   'CER-0415', 'Ale Ámbar',             'Lago Sur',     330, 5.2,  1000,  'Vendido',       3, 'Ale',   'Botella', NULL,                 NULL, NULL,           NULL,    NULL),
    (9,  'Cerveza',   'CER-0520', 'IPA Lupulada',          'Lago Sur',     473, 7.0,  1400,  'En bodega',     3, 'IPA',   'Lata',    NULL,                 NULL, NULL,           NULL,    NULL),
    (10, 'Destilado', 'DES-0100', 'Whisky Malta 12',       'Valle Claro',  700, 43.0, 25000, 'En exhibición', 4, NULL,    NULL,      NULL,                 NULL, NULL,           'Whisky', 12),
    (11, 'Destilado', 'DES-0150', 'Gin Botánico',          'Valle Claro',  700, 42.0, 9000,  'En bodega',     4, NULL,    NULL,      NULL,                 NULL, NULL,           'Gin',   0),
    (12, 'Destilado', 'DES-0200', 'Ron Añejo',             'Piedra Azul',  750, 38.0, 8000,  'Por recibir',   5, NULL,    NULL,      NULL,                 NULL, NULL,           'Ron',   3);
