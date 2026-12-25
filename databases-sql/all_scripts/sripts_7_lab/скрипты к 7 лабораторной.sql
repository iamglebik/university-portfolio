USE Ucheb_11_Sinyakov;
GO

-- Задание 1: триггер на добавление записи в таблицу Student, выводит «Запись добавлена»
CREATE TRIGGER trig1 ON Student
FOR INSERT
AS
BEGIN
    PRINT 'Запись добавлена'
END
GO

-- Задание 2: проверка работы триггера trig1 — добавление записи в Student
INSERT INTO Student (Fio, Data, spez, godpost)
VALUES (N'Иванов И.И.', '2000-01-01', N'ИС', 2020);
GO

-- Задание 3: триггер на удаление записи из Student, выводит «Нельзя удалить данные» (INSTEAD OF DELETE)
CREATE TRIGGER trig2
ON Student
INSTEAD OF DELETE
AS
BEGIN
    PRINT 'Нельзя удалить данные'
END
GO

-- Задание 4: проверка работы триггера trig2 — попытка удаления записи из Student
DELETE FROM Student WHERE Fio = N'Иванов И.И.';
GO

-- Задание 5: создание таблицы Студент_Архив1 для удалённых студентов и даты удаления
CREATE TABLE Студент_Архив1
(
    Fio     NVARCHAR(40) NULL,
    Data    DATE         NULL,
    spez    NVARCHAR(20) NULL,
    godpost INT          NULL,
    Удалено DATETIME     NOT NULL
)
GO

-- Задание 5 (продолжение): триггер trig31 для фиксации в Студент_Архив1 данных студента, удалённого из Student
CREATE TRIGGER trig31
ON Student
FOR DELETE
AS
BEGIN
    INSERT INTO Студент_Архив1
        (Fio, Data, spez, godpost, Удалено)
    SELECT
        Fio,
        Data,
        spez,
        godpost,
        GETDATE() AS Удалено
    FROM DELETED
END
GO

-- Задание 5 (вариант trig33): тот же триггер архивации, но с явным указанием имени таблицы Студент_Архив1
CREATE TRIGGER trig33
ON Student
FOR DELETE
AS
BEGIN
    INSERT INTO Студент_Архив1
        (Fio, Data, spez, godpost, Удалено)
    SELECT
        Fio,
        Data,
        spez,
        godpost,
        GETDATE() AS Удалено
    FROM DELETED
END
GO

-- Задание 5 (проверка): проверка работы триггера архивации — удаление студента и просмотр архива
DELETE FROM Student WHERE Fio = N'Иванов И.И.';
GO
SELECT * FROM Студент_Архив1;
GO