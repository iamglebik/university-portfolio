package sixth_lab;

import java.io.*;
import java.util.*;

public class SubscriberManager {
    private static final String DATA_FILE = "subscribers.dat";
    private static final String INDEX_FILE = "subscribers_index.dat";
    
    private Map<String, Long> numberIndex = new TreeMap<>();
    private Map<String, List<Long>> lastNameIndex = new TreeMap<>();
    private Map<String, List<Long>> addressIndex = new TreeMap<>();
    
    private RandomAccessFile dataFile;

    public SubscriberManager() throws IOException, ClassNotFoundException {
        dataFile = new RandomAccessFile(DATA_FILE, "rw");
        loadIndexes();
    }

    @SuppressWarnings("unchecked")
    private void loadIndexes() throws IOException, ClassNotFoundException {
        File indexFile = new File(INDEX_FILE);
        if (!indexFile.exists() || indexFile.length() == 0) {
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(INDEX_FILE))) {
            numberIndex = (Map<String, Long>) ois.readObject();
            lastNameIndex = (Map<String, List<Long>>) ois.readObject();
            addressIndex = (Map<String, List<Long>>) ois.readObject();
        }
    }

    private void saveIndexes() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(INDEX_FILE))) {
            oos.writeObject(numberIndex);
            oos.writeObject(lastNameIndex);
            oos.writeObject(addressIndex);
        }
    }

    public void addSubscriber(Subscriber subscriber) throws IOException {
        if (numberIndex.containsKey(subscriber.getNumber())) {
            throw new IllegalArgumentException("Абонент с номером " + subscriber.getNumber() + " уже существует");
        }

        long position = dataFile.length();
        dataFile.seek(position);
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(subscriber);
        }
        byte[] data = baos.toByteArray();
        
        dataFile.writeInt(data.length);
        dataFile.write(data);
        dataFile.getFD().sync();
        
        numberIndex.put(subscriber.getNumber(), position);
        
        lastNameIndex.computeIfAbsent(subscriber.getLastName(), k -> new ArrayList<>()).add(position);
        addressIndex.computeIfAbsent(subscriber.getAddress(), k -> new ArrayList<>()).add(position);
        
        saveIndexes();
    }

    private Subscriber readSubscriber(long position) throws IOException, ClassNotFoundException {
        if (position >= dataFile.length()) {
            return null;
        }
        
        dataFile.seek(position);
        int length = dataFile.readInt();
        
        if (length <= 0 || length > 100000) {
            return null;
        }
        
        byte[] data = new byte[length];
        dataFile.readFully(data);
        
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
            return (Subscriber) ois.readObject();
        }
    }

    public void addTestData() throws IOException {
        try {
            System.out.println("Добавление тестовых данных...");
            
            addSubscriber(new Subscriber("123", "Иванов", "Иван", "Иванович", 
                "ул. Ленина 1", "1111222233334444", 1000.0, 500.0, 120, 60));
            
            addSubscriber(new Subscriber("456", "Петров", "Петр", "Петрович", 
                "ул. Пушкина 2", "5555666677778888", 2000.0, 300.0, 180, 30));
            
            addSubscriber(new Subscriber("789", "Сидоров", "Сергей", "Сергеевич", 
                "ул. Гагарина 3", "9999000011112222", 1500.0, 400.0, 90, 45));
            
            addSubscriber(new Subscriber("100", "Иванов", "Алексей", "Алексеевич", 
                "ул. Ленина 10", "1234567812345678", 800.0, 200.0, 60, 20));
            
            System.out.println("Тестовые данные добавлены");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    public List<Subscriber> getAllSubscribers() throws IOException, ClassNotFoundException {
        List<Subscriber> subscribers = new ArrayList<>();
        
        dataFile.seek(0);
        while (dataFile.getFilePointer() < dataFile.length()) {
            long position = dataFile.getFilePointer();
            
            try {
                int length = dataFile.readInt();
                
                if (length <= 0) {
                    break;
                }
                
                byte[] data = new byte[length];
                dataFile.readFully(data);
                
                try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
                    Subscriber subscriber = (Subscriber) ois.readObject();
                    subscribers.add(subscriber);
                }
                
            } catch (EOFException e) {
                break;
            } catch (StreamCorruptedException | InvalidClassException e) {
                continue;
            }
        }
        
        return subscribers;
    }

    public void displayAllSubscribers() throws IOException, ClassNotFoundException {
        System.out.println("\n=== ВСЕ АБОНЕНТЫ ===");
        
        List<Subscriber> subscribers = getAllSubscribers();
        if (subscribers.isEmpty()) {
            System.out.println("Абоненты не найдены");
        } else {
            for (int i = 0; i < subscribers.size(); i++) {
                System.out.println((i + 1) + ". " + subscribers.get(i));
            }
            System.out.println("Всего абонентов: " + subscribers.size());
        }
    }

    public void displayByNumberIndex(boolean ascending) throws IOException, ClassNotFoundException {
        System.out.println("\n=== АБОНЕНТЫ ПО НОМЕРУ (" + (ascending ? "ВОЗРАСТАНИЕ" : "УБЫВАНИЕ") + ") ===");
        
        List<Subscriber> allSubscribers = getAllSubscribers();
        allSubscribers.sort((s1, s2) -> {
            int compare = s1.getNumber().compareTo(s2.getNumber());
            return ascending ? compare : -compare;
        });
        
        displaySubscribersList(allSubscribers);
    }

    public void displayByLastNameIndex(boolean ascending) throws IOException, ClassNotFoundException {
        System.out.println("\n=== АБОНЕНТЫ ПО ФАМИЛИИ (" + (ascending ? "ВОЗРАСТАНИЕ" : "УБЫВАНИЕ") + ") ===");
        
        List<Subscriber> allSubscribers = getAllSubscribers();
        allSubscribers.sort((s1, s2) -> {
            int compare = s1.getLastName().compareTo(s2.getLastName());
            return ascending ? compare : -compare;
        });
        
        displaySubscribersList(allSubscribers);
    }

    public void displayByAddressIndex(boolean ascending) throws IOException, ClassNotFoundException {
        System.out.println("\n=== АБОНЕНТЫ ПО АДРЕСУ (" + (ascending ? "ВОЗРАСТАНИЕ" : "УБЫВАНИЕ") + ") ===");
        
        List<Subscriber> allSubscribers = getAllSubscribers();
        allSubscribers.sort((s1, s2) -> {
            int compare = s1.getAddress().compareTo(s2.getAddress());
            return ascending ? compare : -compare;
        });
        
        displaySubscribersList(allSubscribers);
    }

    private void displaySubscribersList(List<Subscriber> subscribers) {
        if (subscribers.isEmpty()) {
            System.out.println("Абоненты не найдены");
        } else {
            for (int i = 0; i < subscribers.size(); i++) {
                System.out.println((i + 1) + ". " + subscribers.get(i));
            }
            System.out.println("Всего абонентов: " + subscribers.size());
        }
    }

    public Subscriber searchByNumber(String number) throws IOException, ClassNotFoundException {
        Long position = numberIndex.get(number);
        if (position == null) {
            return null;
        }
        
        return readSubscriber(position);
    }

    public List<Subscriber> searchNumbersGreaterThan(String number, boolean inclusive) throws IOException, ClassNotFoundException {
        List<Subscriber> result = new ArrayList<>();
        List<Subscriber> allSubscribers = getAllSubscribers();
        
        for (Subscriber subscriber : allSubscribers) {
            String currentNumber = subscriber.getNumber();
            if (currentNumber.compareTo(number) > 0 || (inclusive && currentNumber.equals(number))) {
                result.add(subscriber);
            }
        }
        
        return result;
    }

    public List<Subscriber> searchNumbersLessThan(String number, boolean inclusive) throws IOException, ClassNotFoundException {
        List<Subscriber> result = new ArrayList<>();
        List<Subscriber> allSubscribers = getAllSubscribers();
        
        for (Subscriber subscriber : allSubscribers) {
            String currentNumber = subscriber.getNumber();
            if (currentNumber.compareTo(number) < 0 || (inclusive && currentNumber.equals(number))) {
                result.add(subscriber);
            }
        }
        
        return result;
    }

    public List<Subscriber> searchByLastName(String lastName) throws IOException, ClassNotFoundException {
        List<Subscriber> result = new ArrayList<>();
        List<Subscriber> allSubscribers = getAllSubscribers();
        
        for (Subscriber subscriber : allSubscribers) {
            if (subscriber.getLastName().equalsIgnoreCase(lastName)) {
                result.add(subscriber);
            }
        }
        
        return result;
    }

    public List<Subscriber> searchByAddress(String address) throws IOException, ClassNotFoundException {
        List<Subscriber> result = new ArrayList<>();
        List<Subscriber> allSubscribers = getAllSubscribers();
        
        for (Subscriber subscriber : allSubscribers) {
            if (subscriber.getAddress().toLowerCase().contains(address.toLowerCase())) {
                result.add(subscriber);
            }
        }
        
        return result;
    }

    public boolean removeByNumber(String number) throws IOException, ClassNotFoundException {
        System.out.println("\n=== УДАЛЕНИЕ АБОНЕНТА С НОМЕРОМ: " + number + " ===");
        
        Long position = numberIndex.get(number);
        if (position == null) {
            System.out.println("Абонент с номером " + number + " не найден");
            return false;
        }
        
        try {
            Subscriber subscriber = readSubscriber(position);
            if (subscriber == null) {
                System.out.println("Не удалось прочитать данные абонента");
                return false;
            }
            
            compactFileWithRemoval(number);
            
            System.out.println("Абонент с номером " + number + " успешно удален");
            return true;
            
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка: " + e.getMessage());
            return false;
        }
    }

    private void compactFileWithRemoval(String numberToRemove) throws IOException, ClassNotFoundException {
        RandomAccessFile newDataFile = new RandomAccessFile(DATA_FILE + ".tmp", "rw");
        Map<String, Long> newNumberIndex = new TreeMap<>();
        Map<String, List<Long>> newLastNameIndex = new TreeMap<>();
        Map<String, List<Long>> newAddressIndex = new TreeMap<>();
        
        dataFile.seek(0);
        int moved = 0;
        
        while (dataFile.getFilePointer() < dataFile.length()) {
            dataFile.getFilePointer(); // сохранение для логики
            int length = dataFile.readInt();
            byte[] data = new byte[length];
            dataFile.readFully(data);
            
            try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
                Subscriber subscriber = (Subscriber) ois.readObject();
                
                if (subscriber.getNumber().equals(numberToRemove)) {
                    continue;
                }
                
                long newPosition = newDataFile.length();
                newDataFile.writeInt(data.length);
                newDataFile.write(data);
                
                newNumberIndex.put(subscriber.getNumber(), newPosition);
                
                newLastNameIndex.computeIfAbsent(subscriber.getLastName(), 
                    k -> new ArrayList<>()).add(newPosition);
                
                newAddressIndex.computeIfAbsent(subscriber.getAddress(), 
                    k -> new ArrayList<>()).add(newPosition);
                
                moved++;
            }
        }
        
        dataFile.close();
        newDataFile.close();
        
        File oldFile = new File(DATA_FILE);
        File newFile = new File(DATA_FILE + ".tmp");
        
        if (oldFile.delete()) {
            if (newFile.renameTo(oldFile)) {
                numberIndex = newNumberIndex;
                lastNameIndex = newLastNameIndex;
                addressIndex = newAddressIndex;
                
                saveIndexes();
                
                dataFile = new RandomAccessFile(DATA_FILE, "rw");
                
                System.out.println("Удаление завершено успешно");
                System.out.println("Перенесено записей: " + moved);
            } else {
                throw new IOException("Ошибка при переименовании файла");
            }
        } else {
            throw new IOException("Ошибка при удалении старого файла");
        }
    }

    public void compactFile() throws IOException, ClassNotFoundException {
        System.out.println("\n=== УПЛОТНЕНИЕ ФАЙЛА ===");
        
        RandomAccessFile newDataFile = new RandomAccessFile(DATA_FILE + ".tmp", "rw");
        Map<String, Long> newNumberIndex = new TreeMap<>();
        Map<String, List<Long>> newLastNameIndex = new TreeMap<>();
        Map<String, List<Long>> newAddressIndex = new TreeMap<>();
        
        dataFile.seek(0);
        int moved = 0;
        
        while (dataFile.getFilePointer() < dataFile.length()) {
            dataFile.getFilePointer(); // сохранение для логики
            int length = dataFile.readInt();
            byte[] data = new byte[length];
            dataFile.readFully(data);
            
            try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
                Subscriber subscriber = (Subscriber) ois.readObject();
                
                long newPosition = newDataFile.length();
                newDataFile.writeInt(data.length);
                newDataFile.write(data);
                
                newNumberIndex.put(subscriber.getNumber(), newPosition);
                
                newLastNameIndex.computeIfAbsent(subscriber.getLastName(), 
                    k -> new ArrayList<>()).add(newPosition);
                
                newAddressIndex.computeIfAbsent(subscriber.getAddress(), 
                    k -> new ArrayList<>()).add(newPosition);
                
                moved++;
            }
        }
        
        dataFile.close();
        newDataFile.close();
        
        File oldFile = new File(DATA_FILE);
        File newFile = new File(DATA_FILE + ".tmp");
        
        if (oldFile.delete()) {
            if (newFile.renameTo(oldFile)) {
                numberIndex = newNumberIndex;
                lastNameIndex = newLastNameIndex;
                addressIndex = newAddressIndex;
                
                saveIndexes();
                
                dataFile = new RandomAccessFile(DATA_FILE, "rw");
                
                System.out.println("Уплотнение завершено успешно");
                System.out.println("Перенесено записей: " + moved);
            } else {
                System.out.println("Ошибка при переименовании файла");
            }
        } else {
            System.out.println("Ошибка при удалении старого файла");
        }
    }

    public void close() throws IOException {
        if (dataFile != null) {
            dataFile.close();
        }
    }
}