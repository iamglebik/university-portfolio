use ogonek 

-- Запрос 1: Вывести текущую дату, день, месяц и год
select getdate() as Текущая_дата_время,
       day(getdate()) as День,
       month(getdate()) as Месяц,
       year(getdate()) as Год

-- Запрос 2: Вывести дату, которая была 30 дней назад, и сколько дней прошло с 1 января
select dateadd(day, -30, getdate()) as Дата_30_дней_назад,
       datediff(day, '2026-01-01', getdate()) as Дней_с_начала_года