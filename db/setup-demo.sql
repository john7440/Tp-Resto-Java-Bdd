-- Choose an empty, isolated demo database before sourcing this file.
-- No database/user creation, DROP, TRUNCATE, or catalog-price replacement.

CREATE TABLE IF NOT EXISTS menu_items (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    category ENUM('ENTREE', 'PLAT', 'ACCOMPAGNEMENT', 'BOISSON', 'DESSERT') NOT NULL,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    UNIQUE KEY uk_menu_category_name (category, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS orders (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_number INT NOT NULL CHECK (order_number > 0),
    order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_price DECIMAL(10,2) NOT NULL CHECK (total_price >= 0),
    UNIQUE KEY uk_orders_order_number (order_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS order_details (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    menu_number INT NOT NULL CHECK (menu_number > 0),
    appetizer_id INT NULL,
    main_course_id INT NULL,
    side_id INT NULL,
    drink_id INT NULL,
    dessert_id INT NULL,
    menu_total DECIMAL(10,2) NOT NULL CHECK (menu_total >= 0),
    UNIQUE KEY uk_order_menu_number (order_id, menu_number),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (appetizer_id) REFERENCES menu_items(id),
    FOREIGN KEY (main_course_id) REFERENCES menu_items(id),
    FOREIGN KEY (side_id) REFERENCES menu_items(id),
    FOREIGN KEY (drink_id) REFERENCES menu_items(id),
    FOREIGN KEY (dessert_id) REFERENCES menu_items(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO menu_items (name, category, price) VALUES
    ('Salade verte', 'ENTREE', 3.50),
    ('Aucune entrée', 'ENTREE', 0.00),
    ('Poulet rôti', 'PLAT', 11.00),
    ('Aucun plat', 'PLAT', 0.00),
    ('Pommes de terre', 'ACCOMPAGNEMENT', 2.50),
    ('Aucun accompagnement', 'ACCOMPAGNEMENT', 0.00),
    ('Jus de pomme', 'BOISSON', 2.00),
    ('Aucune boisson', 'BOISSON', 0.00),
    ('Tarte aux pommes', 'DESSERT', 4.00),
    ('Aucun dessert', 'DESSERT', 0.00)
ON DUPLICATE KEY UPDATE id = id;
