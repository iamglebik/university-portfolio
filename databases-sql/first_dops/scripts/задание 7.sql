ALTER TABLE Блюдо
ADD скидка DECIMAL(5,2) NULL;
GO
ALTER TABLE Блюдо
ADD CONSTRAINT CK_Блюдо_Скидка 
    CHECK (скидка >= 0 AND скидка <= 50);
GO
SELECT код_блюда, название, цена, скидка FROM Блюдо;
GO