use ogonek 

DECLARE @price DECIMAL(10,2) = (select цена from Блюдо where название like 'Борщ%')

IF @price > 25
    print 'Борщ дорогой (больше 25 BYN)'
ELSE
    print 'Борщ бюджетный (25 BYN или меньше)'

use ogonek 
DECLARE @i INT = 1
DECLARE @total_rows INT = (select count(*) from Блюдо)
DECLARE @curr_price DECIMAL(10,2)

WHILE @i <= @total_rows
BEGIN
    IF @i = 3 
    BEGIN
        SET @i = @i + 1
        CONTINUE
    END
    
    IF @i = 5
        BREAK
    
    SET @i = @i + 1
END
print 'Цикл завершен на шаге: ' + cast(@i as varchar(2))

use ogonek 
BEGIN TRY
    DECLARE @a INT = 10
    DECLARE @b INT = 0
    DECLARE @res INT
    
    SET @res = @a / @b
    PRINT 'Результат: ' + CAST(@res AS VARCHAR)
END TRY
BEGIN CATCH
    PRINT 'Произошла ошибка: ' + ERROR_MESSAGE()
END CATCH