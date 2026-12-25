use ogonek 
go

-- Создаем таблицу для аудита изменений цен
create table Audit_Price_Changes (
    audit_id int identity primary key,
    dish_code nvarchar(10),
    old_price decimal(10,2),
    new_price decimal(10,2),
    action_type nvarchar(20),
    change_date datetime default getdate(),
    changed_by nvarchar(100) default suser_sname()
)
go

-- 1. AFTER-триггер на INSERT (логирование добавления нового блюда)
create trigger trg_After_Insert_Dish
on Блюдо
after insert
as
begin
    insert into Audit_Price_Changes (dish_code, old_price, new_price, action_type)
    select код_блюда, null, цена, 'INSERT'
    from inserted
end
go

-- 2. AFTER-триггер на UPDATE (логирование изменения цены)
create trigger trg_After_Update_Dish
on Блюдо
after update
as
begin
    -- Проверяем, изменилась ли именно цена
    if update(цена)
    begin
        insert into Audit_Price_Changes (dish_code, old_price, new_price, action_type)
        select i.код_блюда, d.цена, i.цена, 'UPDATE'
        from inserted i
        join deleted d on i.код_блюда = d.код_блюда
        where i.цена <> d.цена
    end
end
go

-- 3. AFTER-триггер на DELETE (логирование удаления блюда)
create trigger trg_After_Delete_Dish
on Блюдо
after delete
as
begin
    insert into Audit_Price_Changes (dish_code, old_price, new_price, action_type)
    select код_блюда, цена, null, 'DELETE'
    from deleted
end
go

-- Демонстрация работы: обновляем цену и смотрим аудит
update Блюдо set цена = 26.50 where код_блюда = 'BL-001'
go
select * from Audit_Price_Changes
go