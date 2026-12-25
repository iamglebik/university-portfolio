SELECT
    EnglishProductName + N' (' + ISNULL(Color, N'без цвета') + N')' AS ProductInfo,
    ListPrice,
    ListPrice - StandardCost AS Markup
FROM dbo.DimProduct
WHERE ListPrice > 0;
GO