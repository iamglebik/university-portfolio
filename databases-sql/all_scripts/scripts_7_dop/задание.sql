--написать 2 триггера один афтер другой инстед оф
--написать код с элементами программирования, который использует написанные процедуры и использовать 2 триггера

use ogonek 
go

create trigger trg_After_Insert_Component
on Компонент
after insert
as
begin
    insert into Audit_Component_Changes (comp_code, action_type)
    select код_компонента, 'INSERT' from inserted
end
go

create trigger trg_InsteadOf_Delete_Component
on Компонент
instead of delete
as
begin
    if exists (select 1 from deleted d join Состав_блюда s on d.код_компонента = s.компонент_код)
    begin
        print 'Ошибка: Нельзя удалить компонент, который используется в блюдах. Удаление отменено.'
        rollback transaction
    end
    else
    begin
        insert into Audit_Component_Changes (comp_code, action_type)
        select код_компонента, 'DELETE' from deleted
        
        delete from Компонент where код_компонента in (select код_компонента from deleted)
        print 'Компонент успешно удален.'
    end
end
go

exec ManageComponent 'ADD', 'CM-NEW', 'Имбирь', 80, 0.20, 'OV'
go

exec ManageComponent 'DELETE', 'CM-NEW'
go

exec ManageComponent 'DELETE', 'CM-001'
go