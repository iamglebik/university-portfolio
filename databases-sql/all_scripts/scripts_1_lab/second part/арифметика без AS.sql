SELECT
    EnglishProductName,
    ListPrice,
    StandardCost,
    ListPrice - StandardCost
FROM dbo.DimProduct
WHERE ListPrice > 0;
GO