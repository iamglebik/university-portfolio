package by.bsu.devteam;

import by.bsu.devteam.dao.*;
import by.bsu.devteam.entity.*;
import by.bsu.devteam.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);
    private static final Scanner SC = new Scanner(System.in);

    // Часть 1: JPQL
    private static final ProjectJpqlDao projectJpqlDao = new ProjectJpqlDao();
    private static final DeveloperJpqlDao developerJpqlDao = new DeveloperJpqlDao();

    // Часть 2: Criteria API
    private static final ProjectDao projectDao = new ProjectDao();
    private static final DeveloperDao developerDao = new DeveloperDao();

    public static void main(String[] args) {
        try {
            while (true) {
                System.out.println("\nВыберите реализацию:");
                System.out.println("1. Часть 1 (JPQL / @NamedQuery)");
                System.out.println("2. Часть 2 (Criteria API)");
                System.out.println("0. Выход");
                int part = readInt("Ваш выбор: ");

                if (part == 0) break;
                if (part != 1 && part != 2) {
                    log.warn("Нет такого варианта");
                    continue;
                }

                showMenu(part);
            }
        } finally {
            JpaUtil.shutdown();
            SC.close();
        }
    }

    private static void showMenu(int part) {
        while (true) {
            System.out.println("\n--- Действия ---");
            System.out.println("1. Проекты заказчика");
            System.out.println("2. Все разработчики");
            System.out.println("3. Разработчики проекта");
            System.out.println("0. Назад");
            int choice = readInt("Выбор: ");
            if (choice == 0) return;

            try {
                switch (choice) {
                    case 1 -> {
                        int id = readInt("ID заказчика: ");
                        List<Project> projects = (part == 1)
                                ? projectJpqlDao.findByCustomer(id)
                                : projectDao.findByCustomer(id);

                        if (projects.isEmpty()) log.warn("Проектов не найдено");
                        else projects.forEach(p -> log.info("{}", p));
                    }
                    case 2 -> {
                        List<Developer> devs = (part == 1)
                                ? developerJpqlDao.findAll()
                                : developerDao.findAll();
                        devs.forEach(d -> log.info("{}", d));
                    }
                    case 3 -> {
                        int id = readInt("ID проекта: ");
                        List<Developer> devs = (part == 1)
                                ? developerJpqlDao.findByProject(id)
                                : developerDao.findByProject(id);

                        if (devs.isEmpty()) log.warn("Разработчиков не найдено");
                        else devs.forEach(d -> log.info("{}", d));
                    }
                    default -> log.warn("Нет такого пункта");
                }
            } catch (EntityNotFoundException e) {
                log.warn("Не найдено: {}", e.getMessage());
            } catch (DaoException e) {
                log.error("Ошибка DAO: {}", e.getMessage());
            } catch (Exception e) {
                log.error("Критическая ошибка: {}", e.getMessage(), e);
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SC.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                log.warn("Ожидалось число");
            }
        }
    }
}