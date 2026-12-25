SELECT 
    god,
    SUM(summa) AS itog
FROM 
    test_table_3
GROUP BY 
    ROLLUP(god)
ORDER BY 
    god;