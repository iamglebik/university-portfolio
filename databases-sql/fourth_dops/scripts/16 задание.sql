use ogonek 

-- Запрос 1: Найти разницу между самой высокой и самой низкой ценой блюда
DECLARE @max_price DECIMAL(10,2), @min_price DECIMAL(10,2), @diff DECIMAL(10,2)

-- Присваиваем значения с помощью SELECT
select @max_price = max(цена), @min_price = min(цена) 
from Блюдо

set @diff = @max_price - @min_price
print 'Разница между макс и мин ценой: ' + cast(@diff as varchar(10))

-- Запрос 2: Вывести блюдо, которое готовится быстрее всего
DECLARE @fast_time INT, @fast_dish varchar(100)

select @fast_time = min(время_приготовления) from Блюдо
select @fast_dish = название from Блюдо where время_приготовления = @fast_time

print 'Самое быстрое блюдо: ' + @fast_dish + ' (готовится ' + cast(@fast_time as varchar(5)) + ' мин.)'