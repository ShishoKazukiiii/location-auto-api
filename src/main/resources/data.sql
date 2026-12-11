INSERT INTO customers (last_name, first_name, birth_date, driver_license_number, address) VALUES
    ('Martin', 'Alice', DATE '1990-04-12', '120456789012', '12 rue de la Paix, Lille'),
    ('Petit', 'Bruno', DATE '1985-09-30', '085123456789', '4 avenue Foch, Douai'),
    ('Bernard', 'Chloé', DATE '1998-01-22', '160987654321', '8 place du Marché, Arras'),
    ('Moreau', 'David', DATE '1979-06-05', '098765432109', '21 rue Nationale, Lens'),
    ('Leroy', 'Emma', DATE '2001-11-17', '190112233445', '3 boulevard Vauban, Lille');

INSERT INTO vehicles (registration_number, brand, model, engine, color, acquisition_date, state) VALUES
    ('AA-111-AA', 'Renault', 'Clio', 'Essence', 'Rouge', DATE '2023-03-01', 'AVAILABLE'),
    ('BB-222-BB', 'Peugeot', '208', 'Diesel', 'Gris', DATE '2022-07-15', 'RENTED'),
    ('CC-333-CC', 'Citroën', 'C3', 'Essence', 'Blanc', DATE '2021-11-20', 'RENTED'),
    ('DD-444-DD', 'Toyota', 'Yaris', 'Hybride', 'Bleu', DATE '2024-02-10', 'AVAILABLE'),
    ('EE-555-EE', 'Tesla', 'Model 3', 'Électrique', 'Noir', DATE '2024-09-05', 'AVAILABLE'),
    ('FF-666-FF', 'Volkswagen', 'Golf', 'Diesel', 'Vert', DATE '2020-05-25', 'BROKEN_DOWN');

INSERT INTO contracts (customer_id, registration_number, start_date, end_date, state) VALUES
    (1, 'AA-111-AA', DATEADD(DAY, -30, CURRENT_DATE), DATEADD(DAY, -23, CURRENT_DATE), 'COMPLETED'),
    (2, 'BB-222-BB', DATEADD(DAY, -2, CURRENT_DATE), DATEADD(DAY, 5, CURRENT_DATE), 'IN_PROGRESS'),
    (3, 'CC-333-CC', DATEADD(DAY, -6, CURRENT_DATE), DATEADD(DAY, -1, CURRENT_DATE), 'LATE'),
    (4, 'CC-333-CC', DATEADD(DAY, 1, CURRENT_DATE), DATEADD(DAY, 4, CURRENT_DATE), 'PENDING'),
    (1, 'AA-111-AA', DATEADD(DAY, 3, CURRENT_DATE), DATEADD(DAY, 10, CURRENT_DATE), 'PENDING'),
    (5, 'FF-666-FF', DATEADD(DAY, 5, CURRENT_DATE), DATEADD(DAY, 8, CURRENT_DATE), 'CANCELLED'),
    (5, 'DD-444-DD', CURRENT_DATE, DATEADD(DAY, 4, CURRENT_DATE), 'PENDING');
