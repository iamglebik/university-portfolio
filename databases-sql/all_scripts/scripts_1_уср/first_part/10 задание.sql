USE Ucheb_11
GO

SELECT predmet, ush, AVG(ball) AS avg_ball
FROM Table_uch
GROUP BY predmet,ush