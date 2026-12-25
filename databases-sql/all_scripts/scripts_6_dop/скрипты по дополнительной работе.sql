use ogonek 
go

-- Процедура 1: Добавление нового блюда с проверкой на минимальную цену
create procedure AddNewDish
    @dish_code nvarchar(10),
    @dish_name nvarchar(100),
    @dish_price decimal(10,2),
    @dish_weight int,
    @dish_time int,
    @dish_menu nvarchar(5),
    @dish_kitchen nvarchar(5),
    @dish_cat nvarchar(10)
as
begin
    -- Проверяем, что цена больше 0
    if @dish_price <= 0
        print 'Ошибка: Цена блюда должна быть больше нуля.'
    else
    begin
        insert into Блюдо (код_блюда, название, цена, вес_порции, время_приготовления, меню_код, кухня_код, категория_код)
        values (@dish_code, @dish_name, @dish_price, @dish_weight, @dish_time, @dish_menu, @dish_kitchen, @dish_cat)
        print 'Блюдо успешно добавлено в меню!'
    end
end
go

-- Вызов процедуры
exec AddNewDish 'BL-999', 'Тестовый деликатес', 50.00, 200, 20, 'VN', 'FRA', 'GR-MYA'


-- Процедура 2: Изменение цены блюда на заданный процент
create procedure IncreaseDishPrice
    @dish_code nvarchar(10),
    @percent int
as
begin
    -- Проверяем, существует ли такое блюдо
    if exists (select 1 from Блюдо where код_блюда = @dish_code)
    begin
        update Блюдо 
        set цена = цена + (цена * @percent / 100)
        where код_блюда = @dish_code
        print 'Цена успешно изменена.'
    end
    else
        print 'Ошибка: Блюдо с таким кодом не найдено.'
end
go

-- Вызов процедуры (поднимаем цену на 10%)
exec IncreaseDishPrice 'BL-001', 10
go

use ogonek 
go

-- Процедура 1: Получение средней цены блюд для конкретной кухни
create procedure GetAvgPriceByKitchen
    @kitchen_code nvarchar(5),
    @avg_price decimal(10,2) output,
    @count_dishes int output
as
begin
    select @avg_price = isnull(avg(цена), 0), 
           @count_dishes = count(*)
    from Блюдо
    where кухня_код = @kitchen_code
end
go

-- Применение процедуры с выходными параметрами
declare @out_avg decimal(10,2), @out_count int
exec GetAvgPriceByKitchen 'EUR', @out_avg output, @out_count output
print 'Кухня: Европейская. Блюд: ' + cast(@out_count as varchar(5)) + ', Средняя цена: ' + cast(@out_avg as varchar(10))


-- Процедура 2: Получение суммарного граммового веса блюда
create procedure GetTotalDishWeight
    @dish_code nvarchar(10),
    @total_weight decimal(10,2) output
as
begin
    select @total_weight = isnull(sum(расход_на_порцию), 0)
    from Состав_блюда
    where блюдо_код = @dish_code and единица_измерения = 'г'
end
go

-- Применение
declare @out_weight decimal(10,2)
exec GetTotalDishWeight 'BL-001', @out_weight output
print 'Общий вес компонентов для BL-001: ' + cast(@out_weight as varchar(10)) + ' г'
go

use ogonek 
go

-- Функция 1: Расчет цены с учетом НДС (20%)
create function GetPriceWithVAT (@price decimal(10,2))
returns decimal(10,2)
as
begin
    declare @result decimal(10,2)
    set @result = @price * 1.20
    return @result
end
go

-- Применение внутри SELECT
select название, цена, dbo.GetPriceWithVAT(цена) as Цена_с_НДС
from Блюдо
where код_блюда in ('BL-001', 'BL-002')


-- Функция 2: Получение категории блюда по его коду (или 'Не найдено')
create function GetDishCategory (@dish_code nvarchar(10))
returns nvarchar(50)
as
begin
    declare @cat_name nvarchar(50)
    select @cat_name = название 
    from Категория_блюда 
    where код_категории = (select категория_код from Блюдо where код_блюда = @dish_code)
    
    if @cat_name is null
        set @cat_name = 'Не найдено'
        
    return @cat_name
end
go

-- Применение
select код_блюда, dbo.GetDishCategory(код_блюда) as Категория
from Блюдо
go

use ogonek 
go

-- Функция 1: Встроенная (Inline) табличная функция — возвращает блюда по коду кухни
create function GetDishesByKitchen (@kitchen_code nvarchar(5))
returns table
as
return (
    select код_блюда, название, цена, вес_порции
    from Блюдо
    where кухня_код = @kitchen_code
)
go

-- Применение
select * from dbo.GetDishesByKitchen('EUR')


-- Функция 2: Многооператорная (Multi-statement) табличная функция — 
-- возвращает ингредиенты для блюда с расшифровкой типа
create function GetDishIngredients (@dish_code nvarchar(10))
returns @result table (
    ingredient nvarchar(100),
    type_name nvarchar(50),
    amount decimal(10,2)
)
as
begin
    insert into @result
    select к.название, т.название, с.расход_на_порцию
    from Состав_блюда с
    join Компонент к on с.компонент_код = к.код_компонента
    join Тип_компонента т on к.тип_код = т.код_типа
    where с.блюдо_код = @dish_code
    return
end
go

-- Применение
select * from dbo.GetDishIngredients('BL-001')
go