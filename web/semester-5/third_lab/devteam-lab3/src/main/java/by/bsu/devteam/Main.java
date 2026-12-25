package by.bsu.devteam;

import by.bsu.devteam.dao.*;
import by.bsu.devteam.entity.*;
import by.bsu.devteam.exception.*;
import by.bsu.devteam.pool.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);
    private static final Scanner SC = new Scanner(System.in);

    private static final CustomerDao customerDao = new CustomerDao();
    private static final ProjectDao projectDao = new ProjectDao();
    private static final DeveloperDao developerDao = new DeveloperDao();
    private static final AssignmentDao assignmentDao = new AssignmentDao();
    private static final InvoiceDao invoiceDao = new InvoiceDao();

    public static void main(String[] args) {
        try {
            while (true) {
                printMenu();
                int choice = readInt("Выбор: ");

                if (choice == 0) {
                    log.info("Завершение работы приложения...");
                    break;
                }

                try {
                    switch (choice) {
                        case 1 -> projectsByCustomer();
                        case 2 -> allDevelopers();
                        case 3 -> developersByProject();
                        case 4 -> assignDeveloperToProject();
                        case 5 -> payInvoice();
                        case 6 -> listCustomers();
                        case 7 -> logHours();
                        default -> log.warn("Выбран несуществующий пункт меню: {}", choice);
                    }
                }
                catch (EntityNotFoundException e) {
                    log.warn("Внимание: {}", e.getMessage());
                }
                catch (DataAccessException e) {
                    log.error("Критическая ошибка доступа к данным: {}", e.getMessage(), e);
                }
                catch (SqlExecutionException e) {
                    log.error("Ошибка выполнения SQL: {}", e.getMessage(), e);
                }
                catch (DaoException e) {
                    log.error("Ошибка слоя DAO: {}", e.getMessage(), e);
                }
                catch (Exception e) {
                    log.error("Неизвестная ошибка: {}", e.getMessage(), e);
                }
            }
        } finally {
            DataSource.shutdown();
            SC.close();
        }
    }

    private static void printMenu() {
        System.out.println("""
                ===== Система «Команда разработчиков» =====
                1. Проекты заданного заказчика
                2. Все разработчики команды
                3. Разработчики по заданному проекту
                4. Назначить разработчика на проект
                5. Оплатить счёт
                6. Список заказчиков (справочно)
                7. Отметить часы разработчика
                0. Выход""");
    }

    private static void projectsByCustomer() {
        listCustomers();
        int customerId = readInt("Введите id заказчика: ");
        List<Project> projects = projectDao.findByCustomer(customerId);
        if (projects.isEmpty()) {
            log.warn("У заказчика id={} нет проектов.", customerId);
            return;
        }
        log.info("Проекты заказчика id={}:", customerId);
        projects.forEach(p -> log.info("  {}", p));
    }

    private static void allDevelopers() {
        log.info("Все разработчики:");
        developerDao.findAll().forEach(d -> log.info("  {}", d));
    }

    private static void developersByProject() {
        listProjects();
        int projectId = readInt("Введите id проекта: ");
        List<Developer> devs = developerDao.findByProject(projectId);
        if (devs.isEmpty()) {
            log.warn("На проект id={} никто не назначен.", projectId);
            return;
        }
        log.info("Разработчики проекта id={}:", projectId);
        devs.forEach(d -> log.info("  {}", d));
    }

    private static void assignDeveloperToProject() {
        listProjects();
        int projectId = readInt("Введите id проекта: ");
        listDevelopers();
        int devId = readInt("Введите id разработчика: ");

        Developer dev = developerDao.findById(devId)
                .orElseThrow(() -> new EntityNotFoundException("Разработчик с id=" + devId + " не найден"));

        if (dev.isBusy()) {
            log.warn("ОШИБКА: Разработчик id={} уже занят на другом проекте.", devId);
            return;
        }

        int hours = readInt("Введите часы: ");

        assignmentDao.insert(new Assignment(0, projectId, devId, hours));
        developerDao.updateBusy(devId, true);
        log.info("Разработчик id={} успешно назначен на проект id={}", devId, projectId);
    }

    private static void payInvoice() {
        List<Invoice> unpaid = invoiceDao.findUnpaid();
        if (unpaid.isEmpty()) {
            log.info("Неоплаченных счетов нет.");
            return;
        }
        log.info("Неоплаченные счета:");
        unpaid.forEach(i -> log.info("  {}", i));

        int invoiceId = readInt("Введите id счёта для оплаты: ");
        boolean ok = invoiceDao.markPaid(invoiceId);
        if (ok) {
            log.info("Счёт id={} успешно оплачен.", invoiceId);
        } else {
            log.warn("Счёт id={} не найден.", invoiceId);
        }
    }

    private static void logHours() {
        int devId = readInt("ID разработчика: ");
        int projId = readInt("ID проекта: ");
        List<Assignment> as = assignmentDao.findByDeveloper(devId);

        Assignment target = as.stream()
                .filter(a -> a.getProjectId() == projId)
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Разработчик не назначен на проект id=" + projId));

        int hours = readInt("Добавить часов: ");
        assignmentDao.updateHours(target.getId(), target.getHours() + hours);
        log.info("Часы для назначения id={} обновлены. Всего: {}", target.getId(), target.getHours() + hours);
    }

    private static void listCustomers() {
        log.info("Доступные заказчики:");
        customerDao.findAll().forEach(c -> log.info("  {}", c));
    }

    private static void listProjects() {
        log.info("Доступные проекты:");
        projectDao.findAll().forEach(p -> log.info("  {}", p));
    }

    private static void listDevelopers() {
        log.info("Доступные разработчики:");
        developerDao.findAll().forEach(d -> log.info("  {}", d));
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SC.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                log.warn("Ожидалось целое число, получено: '{}'", line);
            }
        }
    }
}