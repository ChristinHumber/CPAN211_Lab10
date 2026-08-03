
USE Store;


-- Create a table named 'Sales'
CREATE TABLE IF NOT EXISTS n01751994_Orders(
    Customer VARCHAR(50),
    Product VARCHAR(50),
    Price INT
);

-- Insert data into the 'Sales' table
INSERT INTO n01751994_Orders (Customer, Product, Price) VALUES
('Washington', 'Dress', 119),
('Adams', 'Shirt', 55),
('Adams', 'Tie', 22),
('Washington', 'Blouse', 75),
('Franklin', 'Hat', 33),
('Livingston', 'Gloves', 19),
('Livingston', 'Pants', 89),
('Read', 'Dress', 99);

