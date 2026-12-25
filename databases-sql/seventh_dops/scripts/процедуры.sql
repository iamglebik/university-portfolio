use ogonek 
go

create procedure ManageComponent
    @action nvarchar(10),
    @code nvarchar(10),
    @name nvarchar(100) = null,
    @cal int = null,
    @price decimal(10,2) = null,
    @type nvarchar(5) = null
as
begin
    if @action = 'ADD'
    begin
        insert into Компонент (код_компонента, название, калорийность, цена, в_наличии, тип_код)
        values (@code, @name, @cal, @price, 1, @type)
        print 'Процедура: Компонент ' + @code
    end
    else if @action = 'DELETE'
    begin
        begin try
            print 'Процедура: Попытка удаления компонента ' + @code
            delete from Компонент where код_компонента = @code
        end try
        begin catch
            print 'Процедура перехватила ошибку: ' + error_message()
        end catch
    end
    else
    begin
        print 'Ошибка: Неизвестное действие. Используйте ADD или DELETE.'
    end
end
go