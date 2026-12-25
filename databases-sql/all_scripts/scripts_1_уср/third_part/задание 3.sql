SELECT 
    otdel,
    SUM(summa) AS itog
FROM 
    test_table_3
GROUP BY 
    ROLLUP(otdel)
ORDER BY 
    otdel;