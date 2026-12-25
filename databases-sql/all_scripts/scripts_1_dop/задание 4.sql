SELECT название, цена FROM Блюдо WHERE цена > 25;
GO
SELECT название, цена FROM Блюдо WHERE цена <= 21;
GO
SELECT название, время_приготовления 
FROM Блюдо 
WHERE время_приготовления >= 15 AND время_приготовления <= 40;
GO
SELECT название, вегетарианское, в_наличии 
FROM Блюдо 
WHERE вегетарианское = 1 AND в_наличии = 1;
GO
SELECT название, категория_код 
FROM Блюдо 
WHERE категория_код LIKE 'SL-%' OR категория_код LIKE 'SP-%';
GO
SELECT название, кухня_код 
FROM Блюдо 
WHERE кухня_код IN ('BEL', 'EUR');
GO
SELECT название, калорийность 
FROM Компонент 
WHERE калорийность BETWEEN 100 AND 250;
GO