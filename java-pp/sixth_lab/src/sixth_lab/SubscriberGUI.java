package sixth_lab;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.io.File;

public class SubscriberGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    
    private SubscriberManager manager;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;
    private JLabel statusLabel;
    
    private JTextField numberField, lastNameField, firstNameField, middleNameField;
    private JTextField addressField, cardField, debitField, creditField;
    private JTextField localTimeField, longDistanceField;
    
    public SubscriberGUI() {
        try {
            manager = new SubscriberManager();
            
            File dataFile = new File("subscribers.dat");
            if (!dataFile.exists() || dataFile.length() == 0) {
                manager.addTestData();
            }
            
            initComponents();
            setTitle("Система управления абонентами");
            setSize(1200, 700);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            updateTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка инициализации: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void initComponents() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        
        JMenu dataMenu = new JMenu("Данные");
        JMenuItem addTestDataItem = new JMenuItem("Добавить тестовые данные");
        addTestDataItem.addActionListener(e -> addTestData());
        dataMenu.add(addTestDataItem);
        
        JMenuItem compactItem = new JMenuItem("Уплотнить файл");
        compactItem.addActionListener(e -> compactFile());
        dataMenu.add(compactItem);
        
        JMenuItem clearItem = new JMenuItem("Очистить все данные");
        clearItem.addActionListener(e -> clearData());
        dataMenu.add(clearItem);
        
        JMenu viewMenu = new JMenu("Вид");
        JMenuItem viewAllItem = new JMenuItem("Показать всех абонентов");
        viewAllItem.addActionListener(e -> updateTable());
        viewMenu.add(viewAllItem);
        
        JMenu sortMenu = new JMenu("Сортировка");
        JMenuItem sortNumberAscItem = new JMenuItem("По номеру (возрастание)");
        sortNumberAscItem.addActionListener(e -> sortByNumber(true));
        sortMenu.add(sortNumberAscItem);
        
        JMenuItem sortNumberDescItem = new JMenuItem("По номеру (убывание)");
        sortNumberDescItem.addActionListener(e -> sortByNumber(false));
        sortMenu.add(sortNumberDescItem);
        
        JMenuItem sortLastNameAscItem = new JMenuItem("По фамилии (возрастание)");
        sortLastNameAscItem.addActionListener(e -> sortByLastName(true));
        sortMenu.add(sortLastNameAscItem);
        
        JMenuItem sortLastNameDescItem = new JMenuItem("По фамилии (убывание)");
        sortLastNameDescItem.addActionListener(e -> sortByLastName(false));
        sortMenu.add(sortLastNameDescItem);
        
        viewMenu.add(sortMenu);
        
        menuBar.add(fileMenu);
        menuBar.add(dataMenu);
        menuBar.add(viewMenu);
        setJMenuBar(menuBar);
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        
        JPanel formPanel = new JPanel(new BorderLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Данные абонента"));
        
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        addFormField(inputPanel, gbc, 0, "Номер:", numberField = new JTextField(20));
        addFormField(inputPanel, gbc, 1, "Фамилия:", lastNameField = new JTextField(20));
        addFormField(inputPanel, gbc, 2, "Имя:", firstNameField = new JTextField(20));
        addFormField(inputPanel, gbc, 3, "Отчество:", middleNameField = new JTextField(20));
        addFormField(inputPanel, gbc, 4, "Адрес:", addressField = new JTextField(20));
        addFormField(inputPanel, gbc, 5, "Номер карты:", cardField = new JTextField(20));
        addFormField(inputPanel, gbc, 6, "Дебет:", debitField = new JTextField(20));
        addFormField(inputPanel, gbc, 7, "Кредит:", creditField = new JTextField(20));
        addFormField(inputPanel, gbc, 8, "Время городских (мин):", localTimeField = new JTextField(20));
        addFormField(inputPanel, gbc, 9, "Время междугородних (мин):", longDistanceField = new JTextField(20));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton addButton = new JButton("Добавить");
        addButton.addActionListener(e -> addSubscriber());
        
        JButton updateButton = new JButton("Обновить");
        updateButton.addActionListener(e -> updateSubscriber());
        
        JButton deleteButton = new JButton("Удалить");
        deleteButton.addActionListener(e -> deleteSubscriber());
        
        JButton clearButton = new JButton("Очистить");
        clearButton.addActionListener(e -> clearForm());
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        formPanel.add(inputPanel, BorderLayout.CENTER);
        formPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        JPanel rightPanel = new JPanel(new BorderLayout());
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Поиск:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        
        searchTypeCombo = new JComboBox<>(new String[]{
            "По номеру", "По фамилии", "По адресу", 
            "Номер >", "Номер <"
        });
        searchPanel.add(searchTypeCombo);
        
        JButton searchButton = new JButton("Найти");
        searchButton.addActionListener(e -> searchSubscribers());
        searchPanel.add(searchButton);
        
        JButton showAllButton = new JButton("Показать всех");
        showAllButton.addActionListener(e -> updateTable());
        searchPanel.add(showAllButton);
        
        rightPanel.add(searchPanel, BorderLayout.NORTH);
        
        String[] columns = {"Номер", "Фамилия", "Имя", "Отчество", "Адрес", 
                           "Карта", "Дебет", "Кредит", "Городские", "Междугородние"};
        tableModel = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedSubscriber();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        rightPanel.add(scrollPane, BorderLayout.CENTER);
        
        statusLabel = new JLabel("Готово");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        
        splitPane.setLeftComponent(formPanel);
        splitPane.setRightComponent(rightPanel);
        
        add(splitPane, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }
    
    private void addTestData() {
        try {
            manager.addTestData();
            updateTable();
            statusLabel.setText("Тестовые данные добавлены");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void compactFile() {
        try {
            manager.compactFile();
            updateTable();
            statusLabel.setText("Файл уплотнен");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearData() {
        int result = JOptionPane.showConfirmDialog(this, 
            "Вы уверены, что хотите очистить все данные?", 
            "Подтверждение", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                Main.deleteDataFilesPublic();
                manager.close();
                manager = new SubscriberManager();
                updateTable();
                statusLabel.setText("Данные очищены");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(), 
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void addSubscriber() {
        try {
            Subscriber subscriber = createSubscriberFromForm();
            manager.addSubscriber(subscriber);
            updateTable();
            clearForm();
            statusLabel.setText("Абонент добавлен: " + subscriber.getNumber());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateSubscriber() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите абонента для обновления", 
                "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            String oldNumber = (String) tableModel.getValueAt(selectedRow, 0);
            manager.removeByNumber(oldNumber);
            
            Subscriber subscriber = createSubscriberFromForm();
            manager.addSubscriber(subscriber);
            
            updateTable();
            statusLabel.setText("Абонент обновлен: " + subscriber.getNumber());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSubscriber() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите абонента для удаления", 
                "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String number = (String) tableModel.getValueAt(selectedRow, 0);
        int result = JOptionPane.showConfirmDialog(this, 
            "Удалить абонента с номером " + number + "?", 
            "Подтверждение", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                if (manager.removeByNumber(number)) {
                    updateTable();
                    clearForm();
                    statusLabel.setText("Абонент удален: " + number);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(), 
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void clearForm() {
        numberField.setText("");
        lastNameField.setText("");
        firstNameField.setText("");
        middleNameField.setText("");
        addressField.setText("");
        cardField.setText("");
        debitField.setText("");
        creditField.setText("");
        localTimeField.setText("");
        longDistanceField.setText("");
    }
    
    private Subscriber createSubscriberFromForm() {
        String number = numberField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String middleName = middleNameField.getText().trim();
        String address = addressField.getText().trim();
        String card = cardField.getText().trim();
        
        double debit = 0;
        double credit = 0;
        int localTime = 0;
        int longDistance = 0;
        
        try {
            debit = Double.parseDouble(debitField.getText().trim());
            credit = Double.parseDouble(creditField.getText().trim());
            localTime = Integer.parseInt(localTimeField.getText().trim());
            longDistance = Integer.parseInt(longDistanceField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректные числовые значения");
        }
        
        return new Subscriber(number, lastName, firstName, middleName, 
            address, card, debit, credit, localTime, longDistance);
    }
    
    private void searchSubscribers() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            updateTable();
            return;
        }
        
        String searchType = (String) searchTypeCombo.getSelectedItem();
        
        try {
            List<Subscriber> results = null;
            
            switch (searchType) {
                case "По номеру":
                    Subscriber sub = manager.searchByNumber(searchText);
                    if (sub != null) {
                        results = List.of(sub);
                    }
                    break;
                    
                case "По фамилии":
                    results = manager.searchByLastName(searchText);
                    break;
                    
                case "По адресу":
                    results = manager.searchByAddress(searchText);
                    break;
                    
                case "Номер >":
                    results = manager.searchNumbersGreaterThan(searchText, false);
                    break;
                    
                case "Номер <":
                    results = manager.searchNumbersLessThan(searchText, false);
                    break;
            }
            
            displaySubscribers(results);
            statusLabel.setText("Найдено: " + (results != null ? results.size() : 0) + " записей");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка поиска: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void sortByNumber(boolean ascending) {
        try {
            List<Subscriber> subscribers = manager.getAllSubscribers();
            subscribers.sort((s1, s2) -> {
                int compare = s1.getNumber().compareTo(s2.getNumber());
                return ascending ? compare : -compare;
            });
            displaySubscribers(subscribers);
            statusLabel.setText("Сортировка по номеру (" + (ascending ? "возрастание" : "убывание") + ")");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка сортировки: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void sortByLastName(boolean ascending) {
        try {
            List<Subscriber> subscribers = manager.getAllSubscribers();
            subscribers.sort((s1, s2) -> {
                int compare = s1.getLastName().compareTo(s2.getLastName());
                return ascending ? compare : -compare;
            });
            displaySubscribers(subscribers);
            statusLabel.setText("Сортировка по фамилии (" + (ascending ? "возрастание" : "убывание") + ")");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка сортировки: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTable() {
        try {
            List<Subscriber> subscribers = manager.getAllSubscribers();
            displaySubscribers(subscribers);
            statusLabel.setText("Всего абонентов: " + subscribers.size());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка загрузки данных: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void displaySubscribers(List<Subscriber> subscribers) {
        tableModel.setRowCount(0);
        
        if (subscribers != null) {
            for (Subscriber subscriber : subscribers) {
                tableModel.addRow(new Object[]{
                    subscriber.getNumber(),
                    subscriber.getLastName(),
                    subscriber.getFirstName(),
                    subscriber.getMiddleName(),
                    subscriber.getAddress(),
                    subscriber.getCreditCardNumber(),
                    subscriber.getDebit(),
                    subscriber.getCredit(),
                    subscriber.getLocalCallTime(),
                    subscriber.getLongDistanceCallTime()
                });
            }
        }
    }
    
    private void loadSelectedSubscriber() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            numberField.setText((String) tableModel.getValueAt(selectedRow, 0));
            lastNameField.setText((String) tableModel.getValueAt(selectedRow, 1));
            firstNameField.setText((String) tableModel.getValueAt(selectedRow, 2));
            middleNameField.setText((String) tableModel.getValueAt(selectedRow, 3));
            addressField.setText((String) tableModel.getValueAt(selectedRow, 4));
            cardField.setText((String) tableModel.getValueAt(selectedRow, 5));
            debitField.setText(tableModel.getValueAt(selectedRow, 6).toString());
            creditField.setText(tableModel.getValueAt(selectedRow, 7).toString());
            localTimeField.setText(tableModel.getValueAt(selectedRow, 8).toString());
            longDistanceField.setText(tableModel.getValueAt(selectedRow, 9).toString());
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SubscriberGUI().setVisible(true);
        });
    }
}