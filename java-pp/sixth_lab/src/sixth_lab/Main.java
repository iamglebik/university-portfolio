package sixth_lab;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void deleteDataFilesPublic() {
        deleteDataFiles();
    }
    
    private static void deleteDataFiles() {
        File dataFile = new File("subscribers.dat");
        File indexFile = new File("subscribers_index.dat");
        
        if (dataFile.exists()) {
            dataFile.delete();
        }
        
        if (indexFile.exists()) {
            indexFile.delete();
        }
    }
    
    public static void main(String[] args) {
        if (args.length > 0 || isConsoleMode(args)) {
            runConsoleMode(args);
        } else {
            runGuiMode();
        }
    }
    
    private static boolean isConsoleMode(String[] args) {
        for (String arg : args) {
            if (arg.equals("--console") || arg.equals("-c")) {
                return true;
            }
        }
        return false;
    }
    
    private static void runConsoleMode(String[] args) {
        try {
            SubscriberManager manager = new SubscriberManager();
            
            File dataFile = new File("subscribers.dat");
            if (!dataFile.exists() || dataFile.length() == 0) {
                System.out.println("Добавляем тестовые данные...");
                manager.addTestData();
            }
            
            Scanner scanner = new Scanner(System.in);
            
            if (args.length > 0) {
                processCommandLineArgs(args, manager);
            } else {
                showInteractiveMenu(manager, scanner);
            }
            
            manager.close();
            scanner.close();
            
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
    
    private static void runGuiMode() {
        try {
            SubscriberGUI.main(new String[]{});
        } catch (Exception e) {
            System.out.println("Ошибка запуска GUI: " + e.getMessage());
        }
    }
    
    private static void processCommandLineArgs(String[] args, SubscriberManager manager) throws IOException {
        if (args.length == 0) {
            System.out.println("Использование: java Main <команда> [параметры]");
            System.out.println("Команды: add, list, search-number, search-lastname, search-address, remove, compact");
            return;
        }
        
        String command = args[0].toLowerCase();
        
        try {
            switch (command) {
                case "add":
                    if (args.length >= 11) {
                        manager.addSubscriber(new Subscriber(
                            args[1], args[2], args[3], args[4], args[5],
                            args[6], Double.parseDouble(args[7]), Double.parseDouble(args[8]),
                            Integer.parseInt(args[9]), Integer.parseInt(args[10])
                        ));
                        System.out.println("Абонент добавлен");
                    } else {
                        System.out.println("Недостаточно параметров для команды add");
                    }
                    break;
                    
                case "list":
                    manager.displayAllSubscribers();
                    break;
                    
                case "search-number":
                    if (args.length >= 2) {
                        Subscriber sub = manager.searchByNumber(args[1]);
                        if (sub != null) {
                            System.out.println("Найден: " + sub);
                        } else {
                            System.out.println("Абонент не найден");
                        }
                    } else {
                        System.out.println("Укажите номер для поиска");
                    }
                    break;
                    
                case "search-lastname":
                    if (args.length >= 2) {
                        System.out.println("\n=== РЕЗУЛЬТАТЫ ПОИСКА ===");
                        List<Subscriber> results = manager.searchByLastName(args[1]);
                        for (int i = 0; i < results.size(); i++) {
                            System.out.println((i + 1) + ". " + results.get(i));
                        }
                        System.out.println("Найдено: " + results.size() + " записей");
                    } else {
                        System.out.println("Укажите фамилию для поиска");
                    }
                    break;
                    
                case "search-address":
                    if (args.length >= 2) {
                        System.out.println("\n=== РЕЗУЛЬТАТЫ ПОИСКА ===");
                        List<Subscriber> results = manager.searchByAddress(args[1]);
                        for (int i = 0; i < results.size(); i++) {
                            System.out.println((i + 1) + ". " + results.get(i));
                        }
                        System.out.println("Найдено: " + results.size() + " записей");
                    } else {
                        System.out.println("Укажите адрес для поиска");
                    }
                    break;
                    
                case "remove":
                    if (args.length >= 2) {
                        if (manager.removeByNumber(args[1])) {
                            System.out.println("Абонент удален");
                        }
                    } else {
                        System.out.println("Укажите номер для удаления");
                    }
                    break;
                    
                case "compact":
                    manager.compactFile();
                    break;
                    
                case "clear":
                    deleteDataFiles();
                    System.out.println("Файлы данных очищены");
                    break;
                    
                default:
                    System.out.println("Неизвестная команда: " + command);
            }
        } catch (Exception e) {
            System.out.println("Ошибка при выполнении команды: " + e.getMessage());
        }
    }
    
    private static void showInteractiveMenu(SubscriberManager manager, Scanner scanner) 
            throws IOException {
        while (true) {
            System.out.println("\n=== СИСТЕМА УПРАВЛЕНИЯ АБОНЕНТАМИ ===");
            System.out.println("1. Добавить тестовые данные");
            System.out.println("2. Вывести всех абонентов");
            System.out.println("3. Вывести по номеру (возрастание)");
            System.out.println("4. Вывести по номеру (убывание)");
            System.out.println("5. Вывести по фамилии (возрастание)");
            System.out.println("6. Вывести по фамилии (убывание)");
            System.out.println("7. Вывести по адресу (возрастание)");
            System.out.println("8. Вывести по адресу (убывание)");
            System.out.println("9. Поиск по номеру");
            System.out.println("10. Поиск по фамилии");
            System.out.println("11. Поиск по адресу");
            System.out.println("12. Поиск по номеру больше указанного");
            System.out.println("13. Поиск по номеру меньше указанного");
            System.out.println("14. Удалить по номеру");
            System.out.println("15. Уплотнить файл");
            System.out.println("16. Очистить все данные");
            System.out.println("17. Запустить графический интерфейс");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");
            
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();
                
                switch (choice) {
                    case 1:
                        manager.addTestData();
                        break;
                        
                    case 2:
                        manager.displayAllSubscribers();
                        break;
                        
                    case 3:
                        manager.displayByNumberIndex(true);
                        break;
                        
                    case 4:
                        manager.displayByNumberIndex(false);
                        break;
                        
                    case 5:
                        manager.displayByLastNameIndex(true);
                        break;
                        
                    case 6:
                        manager.displayByLastNameIndex(false);
                        break;
                        
                    case 7:
                        manager.displayByAddressIndex(true);
                        break;
                        
                    case 8:
                        manager.displayByAddressIndex(false);
                        break;
                        
                    case 9:
                        System.out.print("Введите номер: ");
                        Subscriber sub = manager.searchByNumber(scanner.nextLine());
                        if (sub != null) {
                            System.out.println("Найден: " + sub);
                        } else {
                            System.out.println("Абонент не найден");
                        }
                        break;
                        
                    case 10:
                        System.out.print("Введите фамилию: ");
                        List<Subscriber> results = manager.searchByLastName(scanner.nextLine());
                        System.out.println("\n=== РЕЗУЛЬТАТЫ ПОИСКА ===");
                        for (int i = 0; i < results.size(); i++) {
                            System.out.println((i + 1) + ". " + results.get(i));
                        }
                        System.out.println("Найдено: " + results.size() + " записей");
                        break;
                        
                    case 11:
                        System.out.print("Введите адрес: ");
                        results = manager.searchByAddress(scanner.nextLine());
                        System.out.println("\n=== РЕЗУЛЬТАТЫ ПОИСКА ===");
                        for (int i = 0; i < results.size(); i++) {
                            System.out.println((i + 1) + ". " + results.get(i));
                        }
                        System.out.println("Найдено: " + results.size() + " записей");
                        break;
                        
                    case 12:
                        System.out.print("Введите номер (поиск больше): ");
                        results = manager.searchNumbersGreaterThan(scanner.nextLine(), false);
                        System.out.println("\n=== РЕЗУЛЬТАТЫ ПОИСКА ===");
                        for (int i = 0; i < results.size(); i++) {
                            System.out.println((i + 1) + ". " + results.get(i));
                        }
                        System.out.println("Найдено: " + results.size() + " записей");
                        break;
                        
                    case 13:
                        System.out.print("Введите номер (поиск меньше): ");
                        results = manager.searchNumbersLessThan(scanner.nextLine(), false);
                        System.out.println("\n=== РЕЗУЛЬТАТЫ ПОИСКА ===");
                        for (int i = 0; i < results.size(); i++) {
                            System.out.println((i + 1) + ". " + results.get(i));
                        }
                        System.out.println("Найдено: " + results.size() + " записей");
                        break;
                        
                    case 14:
                        System.out.print("Введите номер для удаления: ");
                        if (manager.removeByNumber(scanner.nextLine())) {
                            System.out.println("Абонент удален");
                        }
                        break;
                        
                    case 15:
                        manager.compactFile();
                        break;
                        
                    case 16:
                        deleteDataFiles();
                        System.out.println("Файлы данных очищены. Перезапустите программу.");
                        return;
                        
                    case 17:
                        System.out.println("Запуск графического интерфейса...");
                        runGuiMode();
                        return;
                        
                    case 0:
                        System.out.println("Выход из программы...");
                        return;
                        
                    default:
                        System.out.println("Неверный выбор. Попробуйте снова.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка ввода: " + e.getMessage());
                scanner.nextLine();
            }
        }
    }
}