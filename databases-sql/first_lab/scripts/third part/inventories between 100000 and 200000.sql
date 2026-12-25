USE Ucheb_11;
GO

SELECT *
FROM Products
WHERE price * productcount BETWEEN 100000 AND 200000
GO