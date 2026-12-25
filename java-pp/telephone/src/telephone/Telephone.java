package telephone;
import java.io.*;
import java.util.*;

class Subscriber implements Serializable {
    private static final long serialVersionUID = 1L;
    private String number;
    private String lastName;
    private String firstName;
    private String middleName;
    private String address;
    private String creditCardNumber;
    private double debit;
    private double credit;
    private int localCallTime;
    private int longDistanceCallTime;

    public Subscriber(String number, String lastName, String firstName, String middleName, 
                     String address, String creditCardNumber, double debit, double credit, 
                     int localCallTime, int longDistanceCallTime) {
        this.number = number;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
        this.address = address;
        this.creditCardNumber = creditCardNumber;
        this.debit = debit;
        this.credit = credit;
        this.localCallTime = localCallTime;
        this.longDistanceCallTime = longDistanceCallTime;
    }

    public String getNumber() { return number; }
    public String getLastName() { return lastName; }
    public String getAddress() { return address; }

    @Override
    public String toString() {
        return String.format("Номер: %s, ФИО: %s %s %s, Адрес: %s, Карта: %s, Дебет: %.2f, Кредит: %.2f, Время городских: %d, Время междугородных: %d",
                number, lastName, firstName, middleName, address, creditCardNumber, debit, credit, localCallTime, longDistanceCallTime);
    }
}

class SubscriberManager {
    private RandomAccessFile file;
    private Map<String, Long> numberIndex = new TreeMap<>();
    private Map<String, Long> lastNameIndex = new TreeMap<>();
    private Map<String, Long> addressIndex = new TreeMap<>();

    public SubscriberManager(String filename) throws IOException {
        file = new RandomAccessFile(filename, "rw");
        loadIndexes();
    }

    public void addSubscriber(Subscriber subscriber) throws IOException {
        long position = file.length();
        file.seek(position);
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(subscriber);
        oos.close();
        
        byte[] data = baos.toByteArray();
        file.writeInt(data.length);
        file.write(data);
        
        numberIndex.put(subscriber.getNumber(), position);
        lastNameIndex.put(subscriber.getLastName(), position);
        addressIndex.put(subscriber.getAddress(), position);
    }

    public Subscriber getSubscriber(long position) throws IOException, ClassNotFoundException {
        if (position >= file.length()) return null;
        
        file.seek(position);
        int length = file.readInt();
        byte[] data = new byte[length];
        file.read(data);
        
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        ObjectInputStream ois = new ObjectInputStream(bais);
        return (Subscriber) ois.readObject();
    }

    public void displayAllSubscribers() throws IOException, ClassNotFoundException {
        file.seek(0);
        while (file.getFilePointer() < file.length()) {
            int length = file.readInt();
            if (length == 0) {
                continue; 
            }
            
            byte[] data = new byte[length];
            file.read(data);
            
            ByteArrayInputStream bais = new ByteArrayInputStream(data);
            ObjectInputStream ois = new ObjectInputStream(bais);
            Subscriber subscriber = (Subscriber) ois.readObject();
            System.out.println(subscriber);
        }
    }

    public void displayByNumberIndex(boolean ascending) {
        List<String> numbers = new ArrayList<>(numberIndex.keySet());
        if (!ascending) Collections.reverse(numbers);
        
        for (String number : numbers) {
            try {
                Subscriber subscriber = getSubscriber(numberIndex.get(number));
                System.out.println(subscriber);
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ошибка при чтении: " + e.getMessage());
            }
        }
    }

    public void displayByLastNameIndex(boolean ascending) {
        List<String> lastNames = new ArrayList<>(lastNameIndex.keySet());
        if (!ascending) Collections.reverse(lastNames);
        
        for (String lastName : lastNames) {
            try {
                Subscriber subscriber = getSubscriber(lastNameIndex.get(lastName));
                System.out.println(subscriber);
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ошибка при чтении: " + e.getMessage());
            }
        }
    }

    public void displayByAddressIndex(boolean ascending) {
        List<String> addresses = new ArrayList<>(addressIndex.keySet());
        if (!ascending) Collections.reverse(addresses);
        
        for (String address : addresses) {
            try {
                Subscriber subscriber = getSubscriber(addressIndex.get(address));
                System.out.println(subscriber);
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ошибка при чтении: " + e.getMessage());
            }
        }
    }

    public void searchByNumber(String number) {
        Long position = numberIndex.get(number);
        if (position != null) {
            try {
                Subscriber subscriber = getSubscriber(position);
                System.out.println(subscriber);
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ошибка при поиске: " + e.getMessage());
            }
        } else {
            System.out.println("Абонент с номером " + number + " не найден");
        }
    }

    public void searchNumbersGreaterThan(String number, boolean inclusive) {
        for (Map.Entry<String, Long> entry : numberIndex.entrySet()) {
            if (entry.getKey().compareTo(number) > 0 || (inclusive && entry.getKey().equals(number))) {
                try {
                    Subscriber subscriber = getSubscriber(entry.getValue());
                    System.out.println(subscriber);
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("Ошибка при поиске: " + e.getMessage());
                }
            }
        }
    }

    public void searchNumbersLessThan(String number, boolean inclusive) {
        for (Map.Entry<String, Long> entry : numberIndex.entrySet()) {
            if (entry.getKey().compareTo(number) < 0 || (inclusive && entry.getKey().equals(number))) {
                try {
                    Subscriber subscriber = getSubscriber(entry.getValue());
                    System.out.println(subscriber);
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("Ошибка при поиске: " + e.getMessage());
                }
            }
        }
    }

    public void removeByNumber(String number) throws IOException {
        Long position = numberIndex.remove(number);
        if (position != null) {
            Subscriber subscriber = null;
            try {
                subscriber = getSubscriber(position);
            } catch (ClassNotFoundException e) {
                System.out.println("Ошибка при удалении: " + e.getMessage());
                return;
            }
            
            if (subscriber != null) {
                lastNameIndex.remove(subscriber.getLastName());
                addressIndex.remove(subscriber.getAddress());
                
                file.seek(position);
                file.writeInt(0);
                System.out.println("Абонент с номером " + number + " удален");
            }
        } else {
            System.out.println("Абонент с номером " + number + " не найден");
        }
    }

    private void loadIndexes() throws IOException {
        file.seek(0);
        while (file.getFilePointer() < file.length()) {
            long position = file.getFilePointer();
            int length = file.readInt();
            if (length == 0) {
                continue;
            }
            
            byte[] data = new byte[length];
            file.read(data);
            
            try {
                ByteArrayInputStream bais = new ByteArrayInputStream(data);
                ObjectInputStream ois = new ObjectInputStream(bais);
                Subscriber subscriber = (Subscriber) ois.readObject();
                
                numberIndex.put(subscriber.getNumber(), position);
                lastNameIndex.put(subscriber.getLastName(), position);
                addressIndex.put(subscriber.getAddress(), position);
            } catch (ClassNotFoundException e) {
                System.out.println("Ошибка при загрузке индексов: " + e.getMessage());
            }
        }
    }

    public void close() throws IOException {
        file.close();
    }
}

public class Telephone {
    public static void main(String[] args) {
        try {
            SubscriberManager manager = new SubscriberManager("subscribers.dat");
            Scanner scanner = new Scanner(System.in);
            
            while (true) {
                System.out.println("\nМеню:");
                System.out.println("1. Добавить тестовые данные");
                System.out.println("2. Вывести всех абонентов");
                System.out.println("3. Вывести по номеру (возрастание)");
                System.out.println("4. Вывести по номеру (убывание)");
                System.out.println("5. Вывести по фамилии (возрастание)");
                System.out.println("6. Вывести по фамилии (убывание)");
                System.out.println("7. Вывести по адресу (возрастание)");
                System.out.println("8. Вывести по адресу (убывание)");
                System.out.println("9. Поиск по номеру");
                System.out.println("10. Поиск по номеру больше указанного");
                System.out.println("11. Поиск по номеру меньше указанного");
                System.out.println("12. Удалить по номеру");
                System.out.println("0. Выход");
                System.out.print("Выберите действие: ");
                
                int choice = scanner.nextInt();
                scanner.nextLine();
                
                switch (choice) {
                    case 1:
                        addTestData(manager);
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
                        String searchNumber = scanner.nextLine();
                        manager.searchByNumber(searchNumber);
                        break;
                    case 10:
                        System.out.print("Введите номер: ");
                        String greaterNumber = scanner.nextLine();
                        manager.searchNumbersGreaterThan(greaterNumber, false);
                        break;
                    case 11:
                        System.out.print("Введите номер: ");
                        String lessNumber = scanner.nextLine();
                        manager.searchNumbersLessThan(lessNumber, false);
                        break;
                    case 12:
                        System.out.print("Введите номер для удаления: ");
                        String deleteNumber = scanner.nextLine();
                        manager.removeByNumber(deleteNumber);
                        break;
                    case 0:
                        manager.close();
                        return;
                    default:
                        System.out.println("Неверный выбор");
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка ввода/вывода: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Ошибка сериализации (ClassNotFound): " + e.getMessage());
        }
    }
    
    private static void addTestData(SubscriberManager manager) throws IOException {
        manager.addSubscriber(new Subscriber("123", "Иванов", "Иван", "Иванович", 
                "ул. Ленина 1", "1111222233334444", 1000.0, 500.0, 120, 60));
        manager.addSubscriber(new Subscriber("456", "Петров", "Петр", "Петрович", 
                "ул. Пушкина 2", "5555666677778888", 2000.0, 300.0, 180, 30));
        manager.addSubscriber(new Subscriber("789", "Сидоров", "Сергей", "Сергеевич", 
                "ул. Гагарина 3", "9999000011112222", 1500.0, 400.0, 90, 45));
        System.out.println("Тестовые данные добавлены");
    }
}
