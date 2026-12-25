use ogonek
go

-- Задание 1: Создание двух имен входа через SSMS
-- 1) SSMS_AdminUser (роль sysadmin)
-- 2) SSMS_CreatorUser (роль dbcreator)
create login SSMS_AdminUser with password = N'P@ssw0rd2026!', check_policy = off;
alter server role sysadmin add member SSMS_AdminUser;
go

create login SSMS_CreatorUser with password = N'P@ssw0rd2026!', check_policy = off;
alter server role dbcreator add member SSMS_CreatorUser;
go


-- Задание 2: Создание двух имен входа средствами T-SQL с членством в разных серверных ролях
-- 1) TSQL_SecurityUser (роль securityadmin)
create login TSQL_SecurityUser with password = N'SecPass#2026!', check_policy = off;
alter server role securityadmin add member TSQL_SecurityUser;
go

-- 2) TSQL_SetupUser (роль setupadmin)
create login TSQL_SetupUser with password = N'SetupPass#2026!', check_policy = off;
alter server role setupadmin add member TSQL_SetupUser;
go


-- Задание 3: Проверка действий под разными именами входа
-- Проверяем: создать БД, изменить БД, создать логин, включить в роль

-- Проверка под SSMS_CreatorUser (роль dbcreator)
execute as login = 'SSMS_CreatorUser';
go

-- Создание БД (успешно для dbcreator)
create database Test_DB_Creator;
go

-- Изменение БД (успешно для dbcreator)
alter database Test_DB_Creator set read_only;
go
alter database Test_DB_Creator set read_write;
go

-- Создание логина (ошибка 15247, у dbcreator нет прав)
create login ProbeUser1 with password = N'Probe#123!';
go

-- Включение в роль (ошибка 15247)
alter server role dbcreator add member TSQL_SetupUser;
go

revert;
go

-- Очистка тестовой БД
drop database Test_DB_Creator;
go

-- Проверка под TSQL_SecurityUser (роль securityadmin)
execute as login = 'TSQL_SecurityUser';
go

-- Создание БД (ошибка 262, у securityadmin нет прав)
create database Test_DB_Sec;
go

-- Создание логина (успешно для securityadmin)
create login ProbeUser2 with password = N'Probe#123!';
go

-- Включение в роль (успешно для securityadmin)
alter server role dbcreator add member ProbeUser2;
go

revert;
go

-- Очистка тестового логина
drop login ProbeUser2;
go


-- Задание 4: Создание серверной роли с правами на создание БД и изменение логинов
create server role CustomServerManager;
go
grant create any database to CustomServerManager;
grant alter any login to CustomServerManager;
go


-- Задание 5: Добавление имени входа в созданную серверную роль
alter server role CustomServerManager add member TSQL_SetupUser;
go


-- Задание 6: Исключение имени входа из других ролей (кроме public)
alter server role setupadmin drop member TSQL_SetupUser;
go


-- Задание 7: Удаление созданной серверной роли
alter server role CustomServerManager drop member TSQL_SetupUser;
drop server role CustomServerManager;
go


-- Задание 8: Удаление одного из созданных имен входа
drop login SSMS_CreatorUser;
go


-- Задание 9: Создание пользователей БД Ogonek для оставшихся имен входа
use ogonek;
go

create user User_Admin for login SSMS_AdminUser with default_schema = dbo;
create user User_Security for login TSQL_SecurityUser with default_schema = guest;
create user User_Setup for login TSQL_SetupUser with default_schema = dbo;
go


-- Задание 10: Создание роли уровня БД с тремя разрешениями
create role RestaurantStaffRole;
go
grant select on schema::dbo to RestaurantStaffRole;
grant insert on schema::dbo to RestaurantStaffRole;
grant execute on schema::dbo to RestaurantStaffRole;
go


-- Задание 11: Добавление пользователя в созданную роль
alter role RestaurantStaffRole add member User_Setup;
go


-- Задание 12: Авторизация и проверка прав доступа для пользователя роли
execute as user = 'User_Setup';
go

-- SELECT разрешен (роль имеет право SELECT)
select top 5 * from Блюдо;
go

-- DELETE запрещен (прав на удаление нет, ожидается ошибка)
delete from Блюдо where код_блюда = 'BL-999';
go

revert;
go


-- Задание 13: Удаление пользователя базы данных
alter role RestaurantStaffRole drop member User_Setup;
drop user User_Setup;
go


-- Задание 14: Создание схемы Kitchen, владельцем которой является роль
create schema Kitchen authorization RestaurantStaffRole;
go

-- 3 таблицы в схеме Kitchen
create table Kitchen.Inventory (
    id int identity(1,1) primary key,
    item_name nvarchar(100) not null,
    quantity decimal(10,2) not null,
    unit nvarchar(20) default N'кг'
);
go

create table Kitchen.Suppliers (
    id int identity(1,1) primary key,
    company_name nvarchar(150) not null,
    phone nvarchar(30)
);
go

create table Kitchen.Equipment (
    id int identity(1,1) primary key,
    title nvarchar(100) not null,
    status nvarchar(50) default N'Работает'
);
go

-- 2 представления в схеме Kitchen
create view Kitchen.v_LowStock as
    select id, item_name, quantity from Kitchen.Inventory where quantity < 10;
go

create view Kitchen.v_ActiveEquipment as
    select id, title from Kitchen.Equipment where status = N'Работает';
go

-- Назначение прав доступа на схему
grant select on schema::Kitchen to User_Security;
grant select, insert, update, delete on schema::Kitchen to User_Admin;
go


-- Задание 15: Переназначение владельца схемы Kitchen на dbo
alter authorization on schema::Kitchen to dbo;
go


-- Задание 16: Проверка работы безопасности на уровне схемы
execute as user = 'User_Security';
go

-- SELECT разрешен
select * from Kitchen.v_LowStock;
go

-- INSERT запрещен (прав нет)
insert into Kitchen.Inventory (item_name, quantity) values (N'Перец', 5);
go

revert;
go


-- Задание 17: Удаление схемы и ее объектов
drop view Kitchen.v_ActiveEquipment;
drop view Kitchen.v_LowStock;
drop table Kitchen.Equipment;
drop table Kitchen.Suppliers;
drop table Kitchen.Inventory;
drop schema Kitchen;
go


-- Задание 18: Применение GRANT, DENY, REVOKE для роли ChefRole и пользователя User_ChefX
create role ChefRole;
go

-- Выдаем права роли
grant select, insert on Блюдо to ChefRole;
grant select on Меню to ChefRole;
go

-- Создаем пользователя X
use master;
go
create login Login_ChefX with password = N'ChefPass#2026!', check_policy = off;
go

use ogonek;
go
create user User_ChefX for login Login_ChefX;
alter role ChefRole add member User_ChefX;
go

-- Явный запрет DENY (запрет удаления)
deny delete on Блюдо to User_ChefX;
go

-- Отзыв REVOKE (отзываем SELECT на Меню)
revoke select on Меню from ChefRole;
go


-- Задание 19: Членство двух пользователей в db_owner и запрет DDL для одного
use master;
go
create login Login_ManagerY with password = N'Manager#2026!', check_policy = off;
go

use ogonek;
go
create user User_ManagerY for login Login_ManagerY;
go

-- Включаем обоих пользователей в роль db_owner
alter role db_owner add member User_ChefX;
alter role db_owner add member User_ManagerY;
go

-- Запрещаем пользователю ManagerY применять инструкции DDL
deny create table to User_ManagerY;
deny alter on schema::dbo to User_ManagerY;
go

-- Проверка: User_ChefX может создать таблицу (он db_owner)
execute as user = 'User_ChefX';
go
create table TestTableChef (id int);
drop table TestTableChef;
go
revert;
go

-- Проверка: User_ManagerY получает ошибку (DENY превалирует над db_owner)
execute as user = 'User_ManagerY';
go
create table TestTableManager (id int); -- Ошибка 262 (CREATE TABLE permission denied)
go
revert;
go


-- Задание 20: Удаление всех временных объектов, созданных в ходе лабораторной
use ogonek;
go

alter role db_owner drop member User_ChefX;
alter role db_owner drop member User_ManagerY;
alter role ChefRole drop member User_ChefX;

drop role RestaurantStaffRole;
drop role ChefRole;
drop user User_ChefX;
drop user User_ManagerY;
drop user User_Admin;
drop user User_Security;
go

use master;
go
drop login SSMS_AdminUser;
drop login TSQL_SecurityUser;
drop login TSQL_SetupUser;
drop login Login_ChefX;
drop login Login_ManagerY;
go
