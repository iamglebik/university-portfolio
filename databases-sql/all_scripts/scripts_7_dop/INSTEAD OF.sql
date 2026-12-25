use ogonek 
go

-- 1. INSTEAD OF-триггер на INSERT (запрет добавления блюд с ценой больше 1000)
create trigger trg_InsteadOf_Insert_Dish
on Блюдо
instead of insert
as
begin
    if exists (select 1 from inserted where цена > 1000)
    begin
        print 'Ошибка: Цена блюда не может быть больше 1000 BYN.'
        rollback transaction
    end
    else
    begin
        -- Если проверка пройдена, вставляем данные вручную
        insert into Блюдо (код_блюда, название, цена, вес_порции, время_приготовления, меню_код, кухня_код, категория_код)
        select код_блюда, название, цена, вес_порции, время_приготовления, меню_код, кухня_код, категория_код
        from inserted
    end
end
go

-- 2. INSTEAD OF-триггер на UPDATE (запрет повышения цены более чем на 50% за раз)
create trigger trg_InsteadOf_Update_Dish
on Блюдо
instead of update
as
begin
    if exists (
        select 1 from inserted i 
        join deleted d on i.код_блюда = d.код_блюда 
        where i.цена > d.цена * 1.5
    )
    begin
        print 'Ошибка: Цена не может быть увеличена более чем на 50% за один раз.'
        rollback transaction
    end
    else
    begin
        update б
        set б.цена = i.цена, б.название = i.название
        from Блюдо б
        join inserted i on б.код_блюда = i.код_блюда
    end
end
go

-- 3. INSTEAD OF-триггер на DELETE (логическое удаление вместо физического)
-- Вместо реального удаления ставим флаг "в_наличии = 0"
create trigger trg_InsteadOf_Delete_Dish
on Блюдо
instead of delete
as
begin
    update Блюдо
    set в_наличии = 0
    where код_блюда in (select код_блюда from deleted)
    
    print 'Блюдо не удалено физически, а помечено как "нет в наличии".'
end
go

-- Демонстрация работы
update Блюдо set цена = 100 where код_блюда = 'BL-001' -- Ошибка (превышение на 50%)
go
update Блюдо set цена = 27.00 where код_блюда = 'BL-001' -- Успешно
go
delete from Блюдо where код_блюда = 'BL-TEST' -- Логическое удаление
go