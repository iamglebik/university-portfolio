USE Ucheb_11
GO

SELECT 
    CASE 
        WHEN GROUPING(ush) = 1 THEN 'Общий итог'
        ELSE ush 
    END AS ush,
    CASE 
        WHEN GROUPING(ush) = 1 THEN ''
        WHEN GROUPING(predmet) = 1 THEN 'Итого по школе'
        ELSE predmet 
    END AS predmet,
    SUM(ball) AS total_ball
FROM 
    Table_uch
GROUP BY 
    ROLLUP(ush, predmet);