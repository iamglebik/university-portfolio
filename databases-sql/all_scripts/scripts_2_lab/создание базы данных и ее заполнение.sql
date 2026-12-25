CREATE DATABASE vuz;
GO
USE vuz;
GO

CREATE TABLE Fakultet (
    ABfak VARCHAR(10) PRIMARY KEY,
    NFak VARCHAR(100)
);

CREATE TABLE Kafedra (
    ShifrKaf VARCHAR(10) PRIMARY KEY,
    NKaf VARCHAR(100),
    AbFaK_Kaf VARCHAR(10),
    FOREIGN KEY (AbFaK_Kaf) REFERENCES Fakultet(ABfak)
);

CREATE TABLE Sotrudnik (
    TabNom INT PRIMARY KEY,
    ShifrKaf_Sotr VARCHAR(10),
    FIO VARCHAR(100),
    Dolgn VARCHAR(50),
    Zarplata INT,
    TabNom_ruk INT,
    FOREIGN KEY (ShifrKaf_Sotr) REFERENCES Kafedra(ShifrKaf)
);

CREATE TABLE Spezialn (
    NSpez VARCHAR(20) PRIMARY KEY,
    NaprSpez VARCHAR(100),
    Shifr_Spez VARCHAR(10),
    FOREIGN KEY (Shifr_Spez) REFERENCES Kafedra(ShifrKaf)
);

CREATE TABLE Predmet (
    Kod INT PRIMARY KEY,
    KolChas INT,
    Predmet VARCHAR(100),
    Ispolnitel_Kaf VARCHAR(10),
    FOREIGN KEY (Ispolnitel_Kaf) REFERENCES Kafedra(ShifrKaf)
);

CREATE TABLE Zakaz (
    N_Z VARCHAR(20),
    Kod_Z INT,
    PRIMARY KEY (N_Z, Kod_Z),
    FOREIGN KEY (N_Z) REFERENCES Spezialn(NSpez),
    FOREIGN KEY (Kod_Z) REFERENCES Predmet(Kod)
);

CREATE TABLE ZavKaf (
    TabNom_K INT PRIMARY KEY,
    St_K INT,
    FOREIGN KEY (TabNom_K) REFERENCES Sotrudnik(TabNom)
);

CREATE TABLE Ingener (
    TabNom_IN INT PRIMARY KEY,
    Spez VARCHAR(50),
    FOREIGN KEY (TabNom_IN) REFERENCES Sotrudnik(TabNom)
);

CREATE TABLE Prepodavatel (
    TabNom_Pr INT PRIMARY KEY,
    Zvanie VARCHAR(50),
    Stepen VARCHAR(20),
    FOREIGN KEY (TabNom_Pr) REFERENCES Sotrudnik(TabNom)
);

CREATE TABLE Student (
    Reg_Nom INT PRIMARY KEY,
    Nom_Spez_St VARCHAR(20),
    Fio_stud VARCHAR(100),
    FOREIGN KEY (Nom_Spez_St) REFERENCES Spezialn(NSpez)
);

CREATE TABLE Ozenka (
    data DATE,
    Kod INT,
    ReGNom INT,
    Tab_Nom INT,
    Auditoria VARCHAR(20),
    Ozenk_a INT,
    FOREIGN KEY (Kod) REFERENCES Predmet(Kod),
    FOREIGN KEY (ReGNom) REFERENCES Student(Reg_Nom),
    FOREIGN KEY (Tab_Nom) REFERENCES Sotrudnik(TabNom)
);

INSERT INTO Fakultet (ABfak, NFak) VALUES 
('ГН', 'Гуманитарные Науки'),
('ЕН', 'Естественные Науки'),
('ИТ', 'Информационные Технологии'),
('ФМ', 'Физико Математический');

INSERT INTO Kafedra (ShifrKaf, NKaf, AbFaK_Kaf) VALUES 
('вм', 'Высшая Математика', 'ЕН'),
('ис', 'Информационные Системы', 'ИТ'),
('мм', 'Математическое Моделирование', 'ФМ'),
('оф', 'Общая Физика', 'ЕН'),
('пи', 'Прикладная Математика', 'ИТ'),
('эф', 'Экспериментальная Физика', 'ФМ'),
('иф', 'Ядерная Физика', 'ЕН');

INSERT INTO Sotrudnik (TabNom, ShifrKaf_Sotr, FIO, Dolgn, Zarplata, TabNom_ruk) VALUES 
(101, 'пи', 'Прохоров', 'зав.кафедрой', 3500, 101),
(102, 'пи', 'Семенов', 'преподаватель', 2500, 101),
(105, 'пи', 'Петров', 'преподаватель', 2500, 101),
(153, 'пи', 'Сидорова', 'инженер', 1500, 102),
(201, 'ис', 'Андреев', 'зав.кафедрой', 3500, 201),
(202, 'ис', 'Борисов', 'преподаватель', 2500, 201),
(241, 'ис', 'Глухов', 'инженер', 2000, 201),
(242, 'ис', 'Чернов', 'инженер', 1500, 202),
(301, 'мм', 'Васов', 'зав.кафедрой', 3500, 301),
(302, 'мм', 'Сергеева', 'преподаватель', 2500, 301),
(401, 'оф', 'Волков', 'зав.кафедрой', 3500, 401),
(402, 'оф', 'Зайцев', 'преподаватель', 2500, 401),
(403, 'оф', 'Смирнов', 'преподаватель', 1500, 401),
(435, 'оф', 'Люлин', 'инженер', 2000, 402),
(501, 'вм', 'Кузнецов', 'зав.кафедрой', 3500, 501),
(502, 'вм', 'Ромашов', 'преподаватель', 2500, 501),
(503, 'вм', 'Соловьев', 'преподаватель', 2500, 501),
(601, 'эф', 'Зареев', 'зав.кафедрой', 3500, 601),
(602, 'эф', 'Сорокин', 'преподаватель', 2500, 601),
(614, 'эф', 'Григорьев', 'инженер', 2000, 602);

INSERT INTO Spezialn (NSpez, NaprSpez, Shifr_Spez) VALUES 
('01.03.04', 'Прикладная Математика', 'мм'),
('09.03.02', 'Информационные системы и технологии', 'ис'),
('14.03.02', 'Ядерная физика и технологии', 'иф'),
('38.03.05', 'Бизнес информатика', 'ис'),
('09.09.03', 'Прикладная информатика', 'пи');

INSERT INTO Predmet (Kod, KolChas, Predmet, Ispolnitel_Kaf) VALUES 
(101, 100, 'Математический анализ', 'вм'),
(102, 120, 'Программирование', 'ис'),
(103, 80, 'Физика', 'оф'),
(202, 90, 'Базы данных', 'ис'),
(204, 110, 'Информатика', 'пи'),
(205, 70, 'Электротехника', 'оф'),
(209, 100, 'Дискретная математика', 'мм');

INSERT INTO ZavKaf (TabNom_K, St_K) VALUES 
(101, 15), (201, 18), (301, 20), (401, 10), (501, 18), (601, 8);

INSERT INTO Ingener (TabNom_IN, Spez) VALUES 
(153, 'электроник'), (241, 'электроник'), (242, 'программист'), (435, 'электроник'), (614, 'программист');

INSERT INTO Prepodavatel (TabNom_Pr, Zvanie, Stepen) VALUES 
(101, 'профессор', 'д.т.н.'), (102, 'доцент', 'к.ф.-м.н.'), (105, 'доцент', 'к.т.н.'),
(201, 'профессор', 'д.ф.-м.н.'), (202, 'доцент', 'к.ф.-м.н.'), (301, 'профессор', 'д.т.н.'),
(302, 'доцент', 'к.т.н.'), (401, 'профессор', 'д.т.н.'), (402, 'доцент', 'к.т.н.'),
(403, 'ассистент', NULL), (501, 'профессор', 'д.ф.-м.н.'), (502, 'профессор', 'д.ф.-м.н.'),
(503, 'доцент', 'к.ф.-м.н.'), (601, 'профессор', 'д.ф.-м.н.');

INSERT INTO Student (Reg_Nom, Nom_Spez_St, Fio_stud) VALUES 
(10101, '09.09.03', 'Николаева'), (10102, '09.09.03', 'Иванов'), (10103, '09.09.03', 'Крюков'),
(20101, '09.03.02', 'Андреев'), (20102, '09.03.02', 'Федоров'), (30101, '14.03.02', 'Бондаренко'),
(30102, '14.03.02', 'Цветков'), (30103, '14.03.02', 'Петров'), (50101, '01.03.04', 'Сергеев'),
(50102, '01.03.04', 'Кудрявцев'), (80101, '38.03.05', 'Макаров'), (80102, '38.03.05', 'Яковлев');

INSERT INTO Ozenka (data, Kod, ReGNom, Tab_Nom, Auditoria, Ozenk_a) VALUES 
('2022-06-03', 102, 10101, 102, 'r505', 4),
('2022-06-05', 102, 10102, 102, 'r505', 4),
('2022-06-05', 202, 20101, 202, 'r506', 4),
('2022-06-05', 202, 20102, 202, 'r506', 3),
('2022-06-07', 102, 30101, 105, 'ф419', 3),
('2022-06-07', 102, 30102, 101, 'r506', 4),
('2022-06-07', 102, 80101, 102, 'м425', 5), 
('2022-06-09', 205, 80102, 402, 'м424', 4),
('2022-06-09', 209, 20101, 302, 'ф333', 3),
('2022-06-10', 101, 10102, 501, 'r506', 4),
('2022-06-10', 204, 30102, 601, 'ф349', 5),
('2022-06-10', 209, 80101, 301, 'л105', 5),
('2022-06-10', 209, 80102, 301, 'л105', 4),
('2022-06-12', 101, 80101, 502, 'c324', 4),
('2022-06-15', 101, 30101, 503, 'ф417', 4),
('2022-06-15', 101, 50101, 501, 'ф201', 5),
('2022-06-15', 101, 50102, 501, 'ф201', 3),
('2022-06-15', 103, 10101, 403, 'ф414', 4),
('2022-06-15', 102, 10101, 102, 'r505', 5);
GO