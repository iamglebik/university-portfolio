package fourth_lab;

import java.util.*;

public class AccountTest {
    public static void main(String[] args) {
        try {
            System.out.println("=== Тестирование конструкторов ===");
            Account acc1 = new Account("Иванов Иван Иванович", "40817810099910004312", "RUB", 5.5, 150000.0);
            Account acc2 = new Account("Петров Петр Петрович", "40817810099910004313", "USD", 3.2, 5000.0);
            Account acc3 = new Account("Сидоров Алексей Владимирович", "40817810099910004314", "EUR", 2.1, 3000.0);
            
            String accData = "Козлова Анна Сергеевна|40817810099910004315|RUB|4.5|75000.0";
            Account acc4 = new Account(accData);
            
            System.out.println("acc1: " + acc1);
            System.out.println("acc4 из строки: " + acc4);
            System.out.println();

            System.out.println("=== Тестирование Iterable ===");
            System.out.println("Поля acc1:");
            for (Object field : acc1) {
                System.out.println("  " + field);
            }
            System.out.println();

            System.out.println("=== Тестирование Comparable ===");
            List<Account> accounts = new ArrayList<>(Arrays.asList(acc1, acc2, acc3, acc4));
            
            System.out.println("Сортировка по ФИО:");
            accounts.forEach(acc -> acc.setCompareField("ownerName"));
            Collections.sort(accounts);
            accounts.forEach(acc -> System.out.println("  " + acc.getOwnerName()));
            
            System.out.println("\nСортировка по сумме:");
            accounts.forEach(acc -> acc.setCompareField("amount"));
            Collections.sort(accounts);
            accounts.forEach(acc -> System.out.println("  " + acc.getOwnerName() + ": " + acc.getAmount()));
            System.out.println();

            System.out.println("=== Тестирование Comparator ===");
            System.out.println("Сортировка по годовой процентной ставке:");
            accounts.sort(Account.getComparator("annualPercentage"));
            accounts.forEach(acc -> System.out.println("  " + acc.getOwnerName() + ": " + acc.getAnnualPercentage() + "%"));
            
            System.out.println("\nСортировка по валюте:");
            accounts.sort(Account.getComparator("currency"));
            accounts.forEach(acc -> System.out.println("  " + acc.getOwnerName() + ": " + acc.getCurrency()));
            System.out.println();

            System.out.println("=== Тестирование дополнительных методов ===");
            System.out.println("Годовой процент по счету " + acc1.getOwnerName() + ": " + acc1.calculateAnnualInterest());
            System.out.println("Годовой процент по счету " + acc2.getOwnerName() + ": " + acc2.calculateAnnualInterest());
            System.out.println();

            System.out.println("=== Тестирование обработки ошибок ===");
            try {
                Account invalidAcc = new Account("", "40817810099910004316", "RUB", 5.0, 1000.0);
            } catch (IllegalArgumentException e) {
                System.out.println("Поймана ожидаемая ошибка: " + e.getMessage());
            }
            
            try {
                Account invalidAcc = new Account("Тестовый Владелец", "40817810099910004317", "RUB", -5.0, 1000.0);
            } catch (IllegalArgumentException e) {
                System.out.println("Поймана ожидаемая ошибка: " + e.getMessage());
            }
            
            try {
                Account invalidAcc = new Account("Некорректные|данные|только|три|поля");
            } catch (IllegalArgumentException e) {
                System.out.println("Поймана ожидаемая ошибка: " + e.getMessage());
            }

            System.out.println("\n=== Тестирование совместимости toString() и конструктора ===");
            String originalString = acc1.toString();
            Account recreatedAcc = new Account(originalString);
            System.out.println("Исходный: " + acc1);
            System.out.println("Воссозданный: " + recreatedAcc);
            System.out.println("Объекты равны: " + acc1.equals(recreatedAcc));
            System.out.println("Строки равны: " + originalString.equals(recreatedAcc.toString()));

            System.out.println("=== Тестирование операций со счетом ===");

            System.out.println("Баланс до операций: " + acc1.getAmount());
            acc1.deposit(5000.0);
            System.out.println("После пополнения на 5000: " + acc1.getAmount());
            acc1.withdraw(2000.0);
            System.out.println("После снятия 2000: " + acc1.getAmount());
            acc1.accrueInterest(6);
            System.out.println("После начисления процентов за 6 месяцев: " + acc1.getAmount());

            System.out.println("\n=== Тестирование ошибок операций ===");
            try {
                acc1.withdraw(200000.0);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка снятия: " + e.getMessage());
            }

            try {
                acc1.deposit(-100.0);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка пополнения: " + e.getMessage());
            }

            try {
                acc1.accrueInterest(-2);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка начисления процентов: " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("Непредвиденная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
