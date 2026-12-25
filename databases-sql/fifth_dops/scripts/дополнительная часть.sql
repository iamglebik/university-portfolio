use ogonek 
go

-- 1. Представление: Блюда с названиями их кухонь
if object_id('v_Блюда_и_Кухни', 'v') is not null drop view v_Блюда_и_Кухни
go
create view v_Блюда_и_Кухни as
select б.название as Блюдо, б.цена, в.название as Кухня
from Блюдо б
join Вид_кухни в on б.кухня_код = в.код_кухни
go

-- 2. Представление: Список ингредиентов с их типами
if object_id('v_Ингредиенты_и_Типы', 'v') is not null drop view v_Ингредиенты_и_Типы
go
create view v_Ингредиенты_и_Типы as
select к.название as Ингредиент, к.калорийность, т.название as Тип
from Компонент к
join Тип_компонента т on к.тип_код = т.код_типа
go

-- 3. Представление: Агрегация (Средняя цена по категориям)
if object_id('v_Средняя_цена_по_категориям', 'v') is not null drop view v_Средняя_цена_по_категориям
go
create view v_Средняя_цена_по_категориям as
select кат.название as Категория, avg(б.цена) as Средняя_цена
from Блюдо б
join Категория_блюда кат on б.категория_код = кат.код_категории
group by кат.название
go

-- 4. Представление: Только вегетарианские блюда
if object_id('v_Вегетарианские_блюда', 'v') is not null drop view v_Вегетарианские_блюда
go
create view v_Вегетарианские_блюда as
select название, цена, время_приготовления
from Блюдо
where вегетарианское = 1
go

-- 5. Представление: Общая граммовка компонентов на блюдо
if object_id('v_Общий_вес_блюда', 'v') is not null drop view v_Общий_вес_блюда
go
create view v_Общий_вес_блюда as
select б.название as Блюдо, sum(с.расход_на_порцию) as Общий_вес_гр
from Блюдо б
join Состав_блюда с on б.код_блюда = с.блюдо_код
where с.единица_измерения = 'г'
group by б.название
go

-- 1. Обновляемое представление на основе одной таблицы (БЕЗ ЛИШНИХ ОГРАНИЧЕНИЙ)
go
create view v_Типы_Обновляемые as
select код_типа, название from Тип_компонента
go

-- Демонстрация INSERT (добавляем новый тип, используя код 'TEST')
insert into v_Типы_Обновляемые (код_типа, название) 
values ('TEST', 'Тестовый тип')
go

-- Демонстрация UPDATE
update v_Типы_Обновляемые 
set название = 'Измененный тип' 
where код_типа = 'TEST'
go

-- Демонстрация DELETE
delete from v_Типы_Обновляемые 
where код_типа = 'TEST'
go

-- 2. Обновляемое представление: Блюда
go
create view v_Блюда_Обновляемые as
select код_блюда, название, цена, вес_порции, время_приготовления, меню_код, кухня_код, категория_код from Блюдо
go

-- Удаляем тестовое блюдо, если оно осталось с прошлых запусков
delete from v_Блюда_Обновляемые where код_блюда = 'BL-TEST'
go

-- Демонстрация UPDATE
update v_Блюда_Обновляемые 
set цена = цена + 1 
where код_блюда = 'BL-001'
go

-- Демонстрация INSERT
insert into v_Блюда_Обновляемые (код_блюда, название, цена, вес_порции, время_приготовления, меню_код, кухня_код, категория_код) 
values ('BL-TEST', 'Тестовое блюдо', 10.00, 100, 10, 'DN', 'EUR', 'SL-MYA')
go

-- 3. Обновляемое представление: Компоненты
go
create view v_Компоненты_Обновляемые as
select код_компонента, название, цена, в_наличии from Компонент
go

-- Демонстрация UPDATE
update v_Компоненты_Обновляемые 
set цена = цена * 1.1 
where код_компонента = 'CM-001'
go

-- 1. Табличная переменная
declare @my_table_var table (
    id nvarchar(10), 
    dish_name nvarchar(50), 
    dish_price decimal(10,2)
)

insert into @my_table_var (id, dish_name, dish_price)
select top 3 код_блюда, название, цена from Блюдо order by цена desc

select * from @my_table_var
go

-- 2. Временная локальная таблица (#)
if object_id('tempdb..#temp_local_dishes') is not null drop table #temp_local_dishes
create table #temp_local_dishes (
    dish_code nvarchar(10), 
    dish_name nvarchar(50)
)

insert into #temp_local_dishes
select код_блюда, название from Блюдо where вегетарианское = 1

select * from #temp_local_dishes
drop table #temp_local_dishes
go

-- 3. Временная глобальная таблица (##)
if object_id('tempdb..##temp_global_menu') is not null drop table ##temp_global_menu
create table ##temp_global_menu (
    menu_type nvarchar(20)
)

insert into ##temp_global_menu
select тип_меню from Меню

select * from ##temp_global_menu
drop table ##temp_global_menu
go

-- 4. Обобщенное табличное выражение (CTE)
;with cte_dish_categories as (
    select кат.название as category, count(б.код_блюда) as dish_count
    from Блюдо б
    join Категория_блюда кат on б.категория_код = кат.код_категории
    group by кат.название
)
select * from cte_dish_categories where dish_count > 1
go

use ogonek 
go

