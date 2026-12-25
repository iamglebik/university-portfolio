use ogonek 
go

-- 1. Транзакция с обработкой ошибки: попытка вставить компонент с несуществующим типом
begin transaction
begin try
    -- Пытаемся вставить компонент с типом 'UNKNOWN', которого нет в таблице
    insert into Компонент (код_компонента, название, калорийность, цена, в_наличии, тип_код)
    values ('CM-ERR', 'Ошибочный компонент', 100, 0.50, 1, 'UNKNOWN')
    
    commit transaction
    print 'Транзакция 3: успешно завершена.'
end try
begin catch
    rollback transaction
    print 'Ошибка в транзакции 3: ' + error_message()
    print 'Код ошибки: ' + cast(error_number() as varchar(10))
end catch
go

-- 2. Транзакция с обработкой ошибки: попытка удалить категорию, на которую ссылаются блюда
begin transaction
begin try
    -- Пытаемся удалить категорию 'SL-OVO', которая используется в блюдах
    delete from Категория_блюда where код_категории = 'SL-OVO'
    
    commit transaction
    print 'Транзакция 4: успешно завершена.'
end try
begin catch
    rollback transaction
    print 'Ошибка в транзакции 4: ' + error_message()
    print 'Причина: на эту категорию ссылаются записи в таблице Блюдо.'
end catch
go