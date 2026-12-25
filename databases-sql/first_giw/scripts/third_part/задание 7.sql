SELECT 
    otdel,
    ISNULL(CAST(god AS VARCHAR(30)),
        CASE 
            WHEN GROUPING(god) = 1 AND GROUPING(otdel) = 0 
                THEN 'Промежуточный итог' 
            ELSE 'Общий итог' 
        END) AS god,
    SUM(summa) AS itog,
    GROUPING(otdel) AS grouping_otdel,
    GROUPING(god) AS grouping_god
FROM 
    test_table_3
GROUP BY 
    ROLLUP(otdel, god);