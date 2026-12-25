USE devteam;

DROP TABLE IF EXISTS invoice;
DROP TABLE IF EXISTS assignment;
DROP TABLE IF EXISTS project;
DROP TABLE IF EXISTS developer;
DROP TABLE IF EXISTS work;
DROP TABLE IF EXISTS tech_task;
DROP TABLE IF EXISTS customer;

CREATE TABLE customer (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(150) NOT NULL,
    contact_info  VARCHAR(255)
);

CREATE TABLE tech_task (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    customer_id  INT NOT NULL,
    description  TEXT NOT NULL,
    created_at   DATE NOT NULL,
    CONSTRAINT fk_tt_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id)
        ON DELETE CASCADE
);

CREATE TABLE work (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    tech_task_id  INT NOT NULL,
    title         VARCHAR(200) NOT NULL,
    qualification VARCHAR(100) NOT NULL,
    specialists   INT NOT NULL,
    CONSTRAINT fk_work_tt
        FOREIGN KEY (tech_task_id) REFERENCES tech_task(id)
        ON DELETE CASCADE
);

CREATE TABLE developer (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(150) NOT NULL,
    qualification VARCHAR(100) NOT NULL,
    busy          BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE project (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    tech_task_id INT NOT NULL,
    cost         DECIMAL(12,2) NOT NULL DEFAULT 0,
    created_at   DATE NOT NULL,
    CONSTRAINT fk_project_tt
        FOREIGN KEY (tech_task_id) REFERENCES tech_task(id)
);

CREATE TABLE assignment (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    project_id     INT NOT NULL,
    developer_id   INT NOT NULL,
    hours          INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_as_project
        FOREIGN KEY (project_id) REFERENCES project(id) ON DELETE CASCADE,
    CONSTRAINT fk_as_dev
        FOREIGN KEY (developer_id) REFERENCES developer(id) ON DELETE CASCADE,
    CONSTRAINT uq_assignment UNIQUE (project_id, developer_id)
);

CREATE TABLE invoice (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT NOT NULL,
    amount     DECIMAL(12,2) NOT NULL,
    paid       BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_inv_project
        FOREIGN KEY (project_id) REFERENCES project(id) ON DELETE CASCADE
);

INSERT INTO customer (name, contact_info) VALUES
('ООО Ромашка', 'romashka@mail.ru'),
('ИП Иванов',   '+7-900-123-45-67');

INSERT INTO tech_task (customer_id, description, created_at) VALUES
(1, 'Разработать CRM-систему', '2026-09-01'),
(2, 'Сделать интернет-магазин', '2026-09-15');

INSERT INTO work (tech_task_id, title, qualification, specialists) VALUES
(1, 'Backend API', 'Java Middle', 2),
(1, 'Frontend SPA', 'JS Middle', 1),
(2, 'Дизайн UI',   'Designer',   1);

INSERT INTO developer (full_name, qualification, busy) VALUES
('Петров П.П.',    'Java Middle', FALSE),
('Сидоров С.С.',   'Java Middle', FALSE),
('Кузнецова А.А.', 'JS Middle',   FALSE),
('Орлов О.О.',     'Designer',    FALSE);

INSERT INTO project (tech_task_id, cost, created_at) VALUES
(1, 500000.00, '2026-09-05');

INSERT INTO assignment (project_id, developer_id, hours) VALUES
(1, 1, 80),
(1, 3, 60);

INSERT INTO invoice (project_id, amount, paid) VALUES
(1, 500000.00, FALSE);