CREATE TABLE books (
    id     BIGINT         NOT NULL AUTO_INCREMENT,
    title  VARCHAR(120)   NOT NULL,
    author VARCHAR(100)   NOT NULL,
    price  DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id)
);

INSERT INTO books (title, author, price) VALUES
('Clean Code', 'Robert Martin', 450.00),
('Effective Java', 'Joshua Bloch', 550.00),
('Spring in Action', 'Craig Walls', 620.00);
