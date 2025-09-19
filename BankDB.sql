CREATE DATABASE bankdb;

USE bankdb;

CREATE TABLE accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance DOUBLE NOT NULL
);
show databases;
select * from accounts;