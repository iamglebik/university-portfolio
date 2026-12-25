USE Ucheb_11
GO

SELECT predmet, ush, MIN(ball) AS min_ball
FROM Table_uch
GROUP BY ROLLUP(ush, predmet)