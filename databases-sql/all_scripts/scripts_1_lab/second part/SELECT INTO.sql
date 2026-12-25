SELECT
    EnglishProductName + N' (' + ISNULL(Color, N'без цвета') + N')' AS ProductInfo,
    ListPrice
INTO dbo.ProductPriceSummary
FROM dbo.DimProduct
WHERE ListPrice > 0;
GO


SELECT * FROM dbo.ProductPriceSummary;
GO