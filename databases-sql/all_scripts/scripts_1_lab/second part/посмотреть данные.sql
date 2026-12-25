USE AdventureWorks2022;
GO

SELECT TOP 10
    ProductKey,
    EnglishProductName,
    Color,
    Size,
    ListPrice,
    StandardCost
FROM dbo.DimProduct;
GO