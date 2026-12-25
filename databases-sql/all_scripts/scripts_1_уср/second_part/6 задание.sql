SELECT 
    fio,
    [Предмет или школа]
FROM 
    Table_uch
UNPIVOT 
    (
        [Предмет или школа] FOR Значение IN (ush, predmet)
    ) AS unpvt;