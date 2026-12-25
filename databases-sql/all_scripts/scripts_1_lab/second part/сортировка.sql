SELECT
    EnglishProductName,
    StandardCost,
    ListPrice,
    ListPrice - StandardCost AS Markup
FROM dbo.DimProduct
WHERE ListPrice > 0
ORDER BY Markup DESC;
GO

SELECT
    EnglishProductName,
    StandardCost,
    ListPrice
FROM dbo.DimProduct
WHERE ListPrice > 0
ORDER BY ListPrice - StandardCost DESC;
GO