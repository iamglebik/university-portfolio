USE Ucheb_11
GO

SELECT 
    CASE GROUPING_ID(ush, predmet)
        WHEN 3 THEN 'Общий итог'
        ELSE ISNULL(ush, '')
    END AS ush,
    CASE GROUPING_ID(ush, predmet)
        WHEN 3 THEN ''
        WHEN 1 THEN 'Итого по школе'
        ELSE ISNULL(predmet, '')
    END AS predmet,
    MAX(ball) AS max_ball
FROM 
    Table_uch
GROUP BY 
    ROLLUP(ush, predmet);