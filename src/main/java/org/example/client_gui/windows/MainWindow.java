package org.example.client_gui.windows;

import org.example.client.network.ClientNetworkManager;
import org.example.common.Request;
import org.example.common.Response;
import org.example.common.User;
import org.example.common.models.Organization;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.stream.Collectors;
import java.util.List;


public class MainWindow extends JFrame {

    User currentUser;
    ClientNetworkManager networkManager;
    PriorityQueue<Organization> organizations;

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> userFilterCombo;
    private JComboBox<String> sortCombo;

    private JButton listButton;
    private JButton vizButton;

    private JButton addButton;
    private JButton editButton;
    private JButton removeButton;
    private JButton logoutButton;

    public MainWindow(User user, ClientNetworkManager networkManager){
        this.currentUser = user;

        this.organizations = new PriorityQueue<>(Comparator.comparing(Organization::getId));

        this.setSize(1200, 700);
        this.setTitle("OrgManager - " + user.getUsername());
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.networkManager = networkManager;

        initComponents();
        loadOrganizationsFromServer();
        fillTable();

    }

    private void initComponents(){
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setDividerLocation(200);
        mainSplit.setBorder(null);

        JPanel sidebarPanel = createSidebarPanel();
        mainSplit.setLeftComponent(sidebarPanel);

        JPanel contentPanel = createContentPanel();
        mainSplit.setRightComponent(contentPanel);

        this.add(mainSplit, BorderLayout.CENTER);
    }


    private JPanel createSidebarPanel(){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(245, 245, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel navTitle = new JLabel("НАВИГАЦИЯ");
        navTitle.setFont(new Font("Arial", Font.BOLD, 12));
        navTitle.setForeground(Color.GRAY);
        navTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(navTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        listButton = createNavButton("Список");
        listButton.setBackground(new Color(220, 235, 250));
        panel.add(listButton);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        vizButton = createNavButton("Визуализация");
        panel.add(vizButton);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel actionsTitle = new JLabel("ДЕЙСТВИЯ");
        actionsTitle.setFont(new Font("Arial", Font.BOLD, 12));
        actionsTitle.setForeground(Color.GRAY);
        actionsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(actionsTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        addButton = createActionButton("Добавить");
        panel.add(addButton);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        editButton = createActionButton("Изменить");
        panel.add(editButton);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        removeButton = createActionButton("Удалить");
        panel.add(removeButton);

        return panel;
    }


    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(170, 40));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(170, 40));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setForeground(Color.BLACK);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel createContentPanel(){
        JPanel panel = new JPanel(new BorderLayout());
        JPanel tablePanel = createTablePanel();
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }


    private JPanel createTablePanel(){
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel headerLabel = new JLabel("Список организаций");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);
        panel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = {
                "id",
                "Name",
                "X",
                "Y",
                "Annual Turnover",
                "Type",
                "Street",
                "Zip Code"
        };

        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(240, 240, 235));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void addRowToTable(Organization org) {
        Object[] row = {
                org.getId(),
                org.getName(),
                org.getCoordinates().getX(),
                org.getCoordinates().getY(),
                org.getAnnualTurnover(),
                org.getType(),
                org.getOfficialAddress() != null ? org.getOfficialAddress().getStreet() : "",
                org.getOfficialAddress() != null ? org.getOfficialAddress().getZipCode() : ""
        };
        tableModel.addRow(row);
    }

    private void fillTable() {
        tableModel.setRowCount(0);

        List<Organization> sortedList = organizations.stream()
                .sorted(Comparator.comparing(Organization::getId))
                .collect(Collectors.toList());

        for (Organization org : sortedList) {
            addRowToTable(org);
        }
    }

    private void loadOrganizationsFromServer() {
        try {
            Request request = new Request("show", null, null);
            Response response = networkManager.sendRequest(request);


            if (response != null && response.isSuccess()) {

                @SuppressWarnings("unchecked")
                List<Organization> orgList = (List<Organization>) response.getData();


                if (orgList != null && !orgList.isEmpty()) {
                    for (Organization org : orgList) {
                        organizations.add(org);
                    }
                    System.out.println("Загружено организаций: " + organizations.size());
                    fillTable();
                } else {
                    System.out.println("Коллекция пуста");
                }
            } else {
                System.out.println("Ошибка: " + response.getMessage());
            }

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке данных: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
