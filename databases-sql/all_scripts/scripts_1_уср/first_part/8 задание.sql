USE Ucheb_11
GO

SELECT predmet, ush, MAX(ball) AS max_ball
FROM Table_uch
GROUP BY ROLLUP(predmet,ush)