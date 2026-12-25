USE Ucheb_11;
GO

SELECT *, productcount * price AS totalcoast
FROM Products
WHERE price * productcount > 200000

GO