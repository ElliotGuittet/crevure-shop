INSERT INTO composant (categorie_id, marque, nom, prix)
SELECT c.id, v.marque, v.nom, v.prix
FROM (VALUES
    ('cpu',                 'AMD',          'Ryzen 5 7600',               199.99),
    ('cpu',                 'AMD',          'Ryzen 7 7800X3D',            449.00),
    ('cpu',                 'Intel',        'Core i5-14400F',             189.50),
    ('motherboard',         'MSI',          'B650 Gaming Plus WiFi',      179.99),
    ('motherboard',         'ASUS',         'Prime B760M-A',              129.00),
    ('video-card',          'NVIDIA',       'GeForce RTX 4060',           299.99),
    ('video-card',          'AMD',          'Radeon RX 7800 XT',          499.00),
    ('memory',              'Corsair',      'Vengeance DDR5 32 Go 6000',  109.99),
    ('memory',              'Kingston',     'Fury Beast DDR5 16 Go 5600',  54.99),
    ('internal-hard-drive', 'Samsung',      '990 EVO 1 To',                89.99),
    ('internal-hard-drive', 'Crucial',      'P3 Plus 2 To',               119.00),
    ('power-supply',        'Corsair',      'RM750e 750 W',                99.99),
    ('case',                'Fractal',      'Pop Air',                     79.99),
    ('cpu-cooler',          'Thermalright', 'Peerless Assassin 120',       39.90),
    ('video-card',          'NVIDIA',       'GeForce RTX 4070 Super',      NULL)
) AS v(categorie, marque, nom, prix)
JOIN categorie c ON c.code = v.categorie
ON CONFLICT (categorie_id, nom) DO NOTHING;
