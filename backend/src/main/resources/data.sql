-- Données FICTIVES, en attendant le vrai dataset de l'équipe.
-- ON CONFLICT : on peut redémarrer le backend sans créer de doublons.
INSERT INTO composant (id, type, marque, nom, prix) VALUES
    (1,  'cpu',         'AMD',      'Ryzen 5 7600',              199.99),
    (2,  'cpu',         'AMD',      'Ryzen 7 7800X3D',           449.00),
    (3,  'cpu',         'Intel',    'Core i5-14400F',            189.50),
    (4,  'carte-mere',  'MSI',      'B650 Gaming Plus WiFi',     179.99),
    (5,  'carte-mere',  'ASUS',     'Prime B760M-A',             129.00),
    (6,  'gpu',         'NVIDIA',   'GeForce RTX 4060',          299.99),
    (7,  'gpu',         'AMD',      'Radeon RX 7800 XT',         499.00),
    (8,  'ram',         'Corsair',  'Vengeance DDR5 32 Go 6000', 109.99),
    (9,  'ram',         'Kingston', 'Fury Beast DDR5 16 Go 5600', 54.99),
    (10, 'stockage',    'Samsung',  '990 EVO 1 To',               89.99),
    (11, 'stockage',    'Crucial',  'P3 Plus 2 To',              119.00),
    (12, 'alimentation','Corsair',  'RM750e 750 W',               99.99),
    (13, 'boitier',     'Fractal',  'Pop Air',                    79.99),
    (14, 'ventirad',    'Thermalright', 'Peerless Assassin 120',  39.90),
    (15, 'gpu',         'NVIDIA',   'GeForce RTX 4070 Super',    NULL)
ON CONFLICT (id) DO NOTHING;
