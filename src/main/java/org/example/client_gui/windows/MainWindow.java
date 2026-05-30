package org.example.client_gui.windows;

import org.example.client.network.ClientNetworkManager;
import org.example.client_gui.dialogs.AddOrganizationDialog;
import org.example.client_gui.dialogs.EditOrganizationDialog;
import org.example.client_gui.panels.OrganizationTablePanel;
import org.example.client_gui.panels.VisualizationPanel;
import org.example.client_gui.services.OrganizationService;
import org.example.client_gui.services.ResourceManager;
import org.example.common.User;
import org.example.common.models.Organization;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.util.*;
import java.util.Locale;
import java.util.List;

public class MainWindow extends JFrame implements ResourceManager.LocaleChangeListener {

    User currentUser;
    PriorityQueue<Organization> organizations;
    private OrganizationService organizationService;
    private Timer refreshTimer;

    private OrganizationTablePanel tablePanel;
    private VisualizationPanel vizPanel;
    private boolean isTableView = true;

    private JButton listButton;
    private JButton vizButton;

    private JButton addButton;
    private JButton editButton;
    private JButton removeButton;
    private JButton logoutButton;


    private JComboBox<String> languageCombo;
    private JLabel langLabel;
    private boolean isUpdating = false;

    public MainWindow(User user, ClientNetworkManager networkManager){
        this.currentUser = user;

        this.organizationService = new OrganizationService(networkManager);
        this.organizations = new PriorityQueue<>();

        this.setSize(1200, 700);
        this.setTitle(ResourceManager.getString("app.title") + " - " + user.getUsername());
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(ResourceManager.getString("app.icon")));
            this.setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Не удалось загрузить иконку");
        }

        initComponents();
        loadOrganizationsFromServer();
        startAutoRefresh();

        ResourceManager.addLocaleChangeListener(this);
    }

    /**
     * Формирует основную разметку окна
     */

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

    private void startAutoRefresh() {
        refreshTimer = new Timer(3000, e -> {
            try {
                List<Organization> fresh = organizationService.loadAll();
                organizations.clear();
                organizations.addAll(fresh);
                SwingUtilities.invokeLater(this::refreshDisplay);
            } catch (Exception ex) {
            }
        });
        refreshTimer.start();
    }

    /**
     * Создаёт и настраивает левую боковую панель с навигацией, действиями и переключателем языка.
     * @return настроенная панель
     */

    private JPanel createSidebarPanel(){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 250, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(25, 20, 25, 20)
        ));
        panel.setPreferredSize(new Dimension(220, 0));

        JLabel titleLabel = new JLabel(ResourceManager.getString("app.title"));
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(40, 40, 40));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel navTitle = new JLabel(ResourceManager.getString("nav.title"));
        navTitle.setFont(new Font("Arial", Font.PLAIN, 11));
        navTitle.setForeground(new Color(150, 150, 150));
        navTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(navTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        listButton = createNavButton(ResourceManager.getString("nav.list"));
        listButton.setBackground(new Color(230, 240, 255));
        listButton.setForeground(new Color(30, 100, 220));
        listButton.addActionListener(e -> switchToListView());
        panel.add(listButton);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));

        vizButton = createNavButton(ResourceManager.getString("nav.visualization"));
        vizButton.addActionListener(e -> switchToVisualizationView());
        panel.add(vizButton);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel actionsTitle = new JLabel(ResourceManager.getString("actions.title"));
        actionsTitle.setFont(new Font("Arial", Font.PLAIN, 11));
        actionsTitle.setForeground(new Color(150, 150, 150));
        actionsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(actionsTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        addButton = createActionButton(ResourceManager.getString("actions.add"));
        addButton.addActionListener(e -> onAddClicked());
        panel.add(addButton);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));

        editButton = createActionButton(ResourceManager.getString("actions.edit"));
        editButton.addActionListener(e -> onEditClicked());
        panel.add(editButton);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));

        removeButton = createActionButton(ResourceManager.getString("actions.remove"));
        removeButton.addActionListener(e -> onRemoveClicked());
        panel.add(removeButton);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        logoutButton = createActionButton(ResourceManager.getString("actions.logout"));
        logoutButton.addActionListener(e -> onLogoutClicked());
        panel.add(logoutButton);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(createLanguageSelector());

        return panel;
    }

    /**
     * Синхронизирует выбранный элемент в комбобоксе языков с текущей локалью.
     * @param combo комбобокс выбора языка
     */

    private void syncComboSelection(JComboBox<String> combo) {
        isUpdating = true;
        Locale cur = ResourceManager.getCurrentLocale();
        if (cur.equals(ResourceManager.RUSSIAN)){
            combo.setSelectedIndex(0);
        }
        else if (cur.equals(ResourceManager.DUTCH)){
            combo.setSelectedIndex(1);
        }
        else if (cur.equals(ResourceManager.POLISH)){
            combo.setSelectedIndex(2);
        }
        else if (cur.equals(ResourceManager.ENGLISH_IRELAND)) {
            combo.setSelectedIndex(3);
        }
        isUpdating = false;
    }

    /**
     * Обновляет элементы комбобокса языков и восстанавливает корректное выделение после смены локали.
     */

    private void updateCombo() {
        if (languageCombo == null) return;
        isUpdating = true;
        languageCombo.removeAllItems();
        languageCombo.addItem(ResourceManager.getString("language.ru"));
        languageCombo.addItem(ResourceManager.getString("language.nl"));
        languageCombo.addItem(ResourceManager.getString("language.pl"));
        languageCombo.addItem(ResourceManager.getString("language.en_IE"));
        syncComboSelection(languageCombo);
        isUpdating = false;
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(180, 38));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBackground(Color.WHITE);
        button.setForeground(new Color(60, 60, 60));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.getBackground().equals(Color.WHITE)) {
                    button.setBackground(new Color(245, 245, 245));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!button.getBackground().equals(new Color(230, 240, 255))) {
                    button.setBackground(Color.WHITE);
                }
            }
        });

        return button;
    }

    /**
     * Создаёт правую контентную панель и размещает в ней таблицу организаций.
     * @return настроенная контентная панель
     */

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 13));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(180, 36));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setForeground(new Color(60, 60, 60));
        button.setBackground(new Color(240, 240, 240));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(220, 220, 220));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(240, 240, 240));
            }
        });
        return button;
    }

    private JPanel createContentPanel(){
        JPanel panel = new JPanel(new BorderLayout());
        this.tablePanel = new OrganizationTablePanel();
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Загружает список организаций с сервера, обновляет локальную коллекцию и перерисовывает таблицу.
     */

    private void loadOrganizationsFromServer() {
        try {
            List<Organization> orgList = organizationService.loadAll();

            organizations.clear();
            organizations.addAll(orgList);

            System.out.println("Загружено: " + organizations.size());

            if (tablePanel != null) {
                tablePanel.setOrganizations(
                        organizationService.sortById(organizations.stream().toList())
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.server") + ": " + e.getMessage(),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void onLogoutClicked(){
        JOptionPane.showMessageDialog(this, ResourceManager.getString("actions.logout") + "...",
                ResourceManager.getString("app.title"), JOptionPane.INFORMATION_MESSAGE);
        this.dispose();
        new LoginWindow().setVisible(true);
    }

    private void onAddClicked(){
        AddOrganizationDialog dialog = new AddOrganizationDialog(this);
        dialog.setVisible(true);

        Organization newOrg = dialog.getResult();

        if (newOrg != null) {
            try {
                if (currentUser != null) {
                    newOrg.setOwnerId(currentUser.getId());
                    newOrg.setOwnerUsername(currentUser.getUsername());
                }

                boolean success = organizationService.add(newOrg);

                if (success) {
                    loadOrganizationsFromServer();
                    JOptionPane.showMessageDialog(this, ResourceManager.getString("success.added"),
                            ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + ResourceManager.getString("success.added"),
                            ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + e.getMessage(),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void onEditClicked(){
        Long id = showIdInputDialog();

        if (id == null) {
            return;
        }

        try {
            Organization orgToEdit = null;
            for (Organization org : organizations) {
                if (org.getId() == id) {
                    orgToEdit = org;
                    break;
                }
            }

            if (orgToEdit == null) {
                JOptionPane.showMessageDialog(this,
                        ResourceManager.getString("error.not.found", id),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (currentUser != null && orgToEdit.getOwnerId() != null) {
                if (!orgToEdit.getOwnerId().equals(currentUser.getId())) {
                    JOptionPane.showMessageDialog(this,
                            ResourceManager.getString("error.no.permissions"),
                            ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            EditOrganizationDialog editDialog = new EditOrganizationDialog(this, orgToEdit);
            editDialog.setVisible(true);

            Organization updatedOrg = editDialog.getResult();

            if (updatedOrg != null) {
                try {
                    boolean success = organizationService.update(updatedOrg);

                    if (success) {
                        loadOrganizationsFromServer();
                        JOptionPane.showMessageDialog(this, ResourceManager.getString("success.updated"),
                                ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + ResourceManager.getString("success.updated"),
                                ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
                    }

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + e.getMessage(),
                            ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + e.getMessage(),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRemoveClicked(){
        int choice = showRemoveOptionsDialog();

        if (choice == 0) {
            onRemoveById();
        } else if (choice == 1) {
            onRemoveGreater();
        } else if (choice == 2) {
            onRemoveByAddress();
        } else if (choice == 3) {
            onRemoveHead();
        }
    }

    private void onRemoveById(){
        String input = showInputDialog(ResourceManager.getString("remove.by.id"),
                ResourceManager.getString("remove.prompt.id"), "5");

        if (input == null || input.isEmpty()) {
            return;
        }

        try {
            long id = Long.parseLong(input);
            boolean success = organizationService.removeById(id);

            if (success) {
                Organization toRemove = null;
                for (Organization org : organizations) {
                    if (org.getId() == id) {
                        toRemove = org;
                        break;
                    }
                }
                if (toRemove != null) {
                    organizations.remove(toRemove);
                }

                refreshDisplay();
                JOptionPane.showMessageDialog(this, ResourceManager.getString("success.deleted"),
                        ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + ResourceManager.getString("success.deleted"),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.invalid.id"),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + e.getMessage(),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRemoveGreater(){
        String input = showInputDialog(ResourceManager.getString("remove.greater"),
                ResourceManager.getString("remove.prompt.threshold"), "10");

        if (input == null || input.isEmpty()) {
            return;
        }

        try {
            long threshold = Long.parseLong(input);

            int toRemoveCount = 0;
            for (Organization org : organizations) {
                if (org.getId() > threshold) {
                    toRemoveCount++;
                }
            }

            if (toRemoveCount == 0) {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("remove.no.match.id", threshold),
                        ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            boolean success = organizationService.removeGreater(threshold);

            if (success) {
                Iterator<Organization> iterator = organizations.iterator();
                while (iterator.hasNext()) {
                    if (iterator.next().getId() > threshold) {
                        iterator.remove();
                    }
                }

                refreshDisplay();
                JOptionPane.showMessageDialog(this, ResourceManager.getString("success.deleted.count", toRemoveCount),
                        ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + ResourceManager.getString("success.deleted"),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.invalid.number"),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + e.getMessage(),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRemoveByAddress(){
        String street = showInputDialog(ResourceManager.getString("remove.by.address"),
                ResourceManager.getString("remove.prompt.address"), ResourceManager.getString("field.street"));

        if (street == null || street.isEmpty()) {
            return;
        }

        try {
            int toRemoveCount = 0;
            for (Organization org : organizations) {
                if (org.getOfficialAddress() != null &&
                        org.getOfficialAddress().getStreet().equalsIgnoreCase(street)) {
                    toRemoveCount++;
                }
            }

            if (toRemoveCount == 0) {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("remove.no.match.address", street),
                        ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    ResourceManager.getString("remove.confirm.message", toRemoveCount),
                    ResourceManager.getString("remove.confirm.title"),
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            boolean success = organizationService.removeByAddress(street);

            if (success) {
                List<Organization> toRemoveList = new ArrayList<>();
                for (Organization org : organizations) {
                    if (org.getOfficialAddress() != null &&
                            org.getOfficialAddress().getStreet().equalsIgnoreCase(street)) {
                        toRemoveList.add(org);
                    }
                }
                organizations.removeAll(toRemoveList);

                refreshDisplay();
                JOptionPane.showMessageDialog(this, ResourceManager.getString("success.deleted.count", toRemoveCount),
                        ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + ResourceManager.getString("success.deleted"),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + e.getMessage(),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRemoveHead(){
        if (organizations.isEmpty()) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("remove.empty"),
                    ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Organization head = null;
        for (Organization org : organizations) {
            if (head == null || org.getId() < head.getId()) {
                head = org;
            }
        }

        if (head == null) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + ResourceManager.getString("success.deleted"),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = showConfirmDialog(ResourceManager.getString("remove.confirm.head"),
                ResourceManager.getString("info.id") + ": " + head.getId() + "\n" +
                        ResourceManager.getString("field.name") + ": " + head.getName());

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = organizationService.removeHead();

            if (success) {
                organizations.remove(head);
                refreshDisplay();
                JOptionPane.showMessageDialog(this, ResourceManager.getString("success.deleted"),
                        ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + ResourceManager.getString("success.deleted"),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + e.getMessage(),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Переключает правую панель в режим табличного отображения и обновляет подсветку кнопок.
     */

    private void switchToListView() {
        isTableView = true;

        Component[] components = getContentPane().getComponents();
        for (Component comp : components) {
            if (comp instanceof JSplitPane) {
                JSplitPane split = (JSplitPane) comp;

                tablePanel = new OrganizationTablePanel();
                tablePanel.setOrganizations(
                        organizationService.sortById(organizations.stream().toList())
                );

                split.setRightComponent(tablePanel);
                split.revalidate();
                split.repaint();
                break;
            }
        }

        listButton.setBackground(new Color(220, 235, 250));
        vizButton.setBackground(null);
    }

    /**
     * Переключает правую панель в режим визуализации и обновляет подсветку кнопок.
     */

    private void switchToVisualizationView() {
        isTableView = false;

        Component[] components = getContentPane().getComponents();
        for (Component comp : components) {
            if (comp instanceof JSplitPane) {
                JSplitPane split = (JSplitPane) comp;

                vizPanel = new VisualizationPanel();
                vizPanel.setOrganizations(organizations.stream().toList());

                split.setRightComponent(new JScrollPane(vizPanel));
                split.revalidate();
                split.repaint();
                break;
            }
        }

        vizButton.setBackground(new Color(220, 235, 250));
        listButton.setBackground(null);
    }

    /**
     * Обновляет данные (таблица или визуализация).
     */

    private void refreshDisplay() {
        if (isTableView && tablePanel != null) {
            tablePanel.setOrganizations(
                    organizationService.sortById(organizations.stream().toList())
            );
        } else if (!isTableView && vizPanel != null) {
            vizPanel.setOrganizations(organizations.stream().toList());
        }
    }

    private String showInputDialog(String title, String message, String placeholder) {
        JTextField textField = new JTextField(20);
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        textField.setPreferredSize(new Dimension(250, 35));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JPanel panel = new JPanel(new BorderLayout(15, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel label = new JLabel(message);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setForeground(new Color(60, 60, 60));
        panel.add(label, BorderLayout.WEST);
        panel.add(textField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));

        JButton okBtn = new JButton(ResourceManager.getString("dialog.ok"));
        okBtn.setFont(new Font("Arial", Font.BOLD, 13));
        okBtn.setBackground(new Color(52, 152, 219));
        okBtn.setForeground(Color.WHITE);
        okBtn.setFocusPainted(false);
        okBtn.setBorderPainted(false);
        okBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        okBtn.setPreferredSize(new Dimension(90, 35));

        okBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                okBtn.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                okBtn.setBackground(new Color(52, 152, 219));
            }
        });

        JButton cancelBtn = new JButton(ResourceManager.getString("dialog.cancel"));
        cancelBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        cancelBtn.setBackground(new Color(180, 180, 180));
        cancelBtn.setForeground(new Color(60, 60, 60));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(90, 35));

        cancelBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancelBtn.setBackground(new Color(160, 160, 160));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancelBtn.setBackground(new Color(180, 180, 180));
            }
        });

        final String[] result = {null};

        JDialog dialog = new JDialog(this, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        okBtn.addActionListener(e -> {
            String input = textField.getText().trim();
            if (input.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, ResourceManager.getString("error.empty.name"),
                        ResourceManager.getString("error.title"), JOptionPane.WARNING_MESSAGE);
                return;
            }
            result[0] = input;
            dialog.dispose();
        });

        cancelBtn.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });

        buttonPanel.add(okBtn);
        buttonPanel.add(cancelBtn);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }

    private Long showIdInputDialog() {
        JTextField idField = new JTextField(15);
        idField.setFont(new Font("Arial", Font.PLAIN, 14));
        idField.setPreferredSize(new Dimension(200, 35));
        idField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JPanel panel = new JPanel(new BorderLayout(15, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel label = new JLabel(ResourceManager.getString("remove.prompt.id"));
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setForeground(new Color(60, 60, 60));
        panel.add(label, BorderLayout.WEST);
        panel.add(idField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));

        JButton okBtn = new JButton(ResourceManager.getString("dialog.ok"));
        okBtn.setFont(new Font("Arial", Font.BOLD, 13));
        okBtn.setBackground(new Color(52, 152, 219));
        okBtn.setForeground(Color.WHITE);
        okBtn.setFocusPainted(false);
        okBtn.setBorderPainted(false);
        okBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        okBtn.setPreferredSize(new Dimension(90, 35));

        okBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                okBtn.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                okBtn.setBackground(new Color(52, 152, 219));
            }
        });

        JButton cancelBtn = new JButton(ResourceManager.getString("dialog.cancel"));
        cancelBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        cancelBtn.setBackground(new Color(180, 180, 180));
        cancelBtn.setForeground(new Color(60, 60, 60));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(90, 35));

        cancelBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancelBtn.setBackground(new Color(160, 160, 160));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancelBtn.setBackground(new Color(180, 180, 180));
            }
        });

        final Long[] result = {null};

        JDialog dialog = new JDialog(this, ResourceManager.getString("dialog.edit.title"), true);
        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        okBtn.addActionListener(e -> {
            try {
                result[0] = Long.parseLong(idField.getText().trim());
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, ResourceManager.getString("error.invalid.id"),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });

        buttonPanel.add(okBtn);
        buttonPanel.add(cancelBtn);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }

    private int showRemoveOptionsDialog() {
        JDialog dialog = new JDialog(this, ResourceManager.getString("remove.title"), true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        buttonPanel.setBackground(Color.WHITE);

        String[] options = {
                ResourceManager.getString("remove.by.id"),
                ResourceManager.getString("remove.greater"),
                ResourceManager.getString("remove.by.address"),
                ResourceManager.getString("remove.first")
        };

        final int[] result = {-1};

        for (int i = 0; i < options.length; i++) {
            final int index = i;
            JButton btn = new JButton(options[i]);
            btn.setFont(new Font("Arial", Font.PLAIN, 13));
            btn.setBackground(new Color(240, 240, 240));
            btn.setForeground(new Color(60, 60, 60));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(180, 50));
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220)),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));

            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    btn.setBackground(new Color(220, 220, 220));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    btn.setBackground(new Color(240, 240, 240));
                }
            });

            btn.addActionListener(e -> {
                result[0] = index;
                dialog.dispose();
            });

            buttonPanel.add(btn);
        }

        JPanel cancelPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        cancelPanel.setBackground(Color.WHITE);

        JButton cancelBtn = new JButton(ResourceManager.getString("dialog.cancel"));
        cancelBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        cancelBtn.setBackground(new Color(180, 180, 180));
        cancelBtn.setForeground(new Color(60, 60, 60));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(110, 35));
        cancelBtn.addActionListener(e -> {
            result[0] = -1;
            dialog.dispose();
        });

        cancelPanel.add(cancelBtn);

        dialog.add(buttonPanel, BorderLayout.CENTER);
        dialog.add(cancelPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }

    private int showConfirmDialog(String title, String message) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel label = new JLabel(message);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setForeground(new Color(60, 60, 60));
        panel.add(label, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));

        JButton yesBtn = new JButton(ResourceManager.getString("dialog.ok"));
        yesBtn.setFont(new Font("Arial", Font.BOLD, 13));
        yesBtn.setBackground(new Color(231, 76, 60));
        yesBtn.setForeground(Color.WHITE);
        yesBtn.setFocusPainted(false);
        yesBtn.setBorderPainted(false);
        yesBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        yesBtn.setPreferredSize(new Dimension(90, 35));

        yesBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                yesBtn.setBackground(new Color(192, 57, 43));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                yesBtn.setBackground(new Color(231, 76, 60));
            }
        });

        JButton noBtn = new JButton(ResourceManager.getString("dialog.cancel"));
        noBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        noBtn.setBackground(new Color(180, 180, 180));
        noBtn.setForeground(new Color(60, 60, 60));
        noBtn.setFocusPainted(false);
        noBtn.setBorderPainted(false);
        noBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        noBtn.setPreferredSize(new Dimension(90, 35));

        noBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                noBtn.setBackground(new Color(160, 160, 160));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                noBtn.setBackground(new Color(180, 180, 180));
            }
        });

        final int[] result = {JOptionPane.NO_OPTION};

        yesBtn.addActionListener(e -> {
            result[0] = JOptionPane.YES_OPTION;
            SwingUtilities.getWindowAncestor(yesBtn).dispose();
        });

        noBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(noBtn).dispose());

        buttonPanel.add(yesBtn);
        buttonPanel.add(noBtn);

        JDialog dialog = new JDialog(this, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }

    @Override
    public void onLocaleChanged() {
        SwingUtilities.invokeLater(() -> {
            this.setTitle(ResourceManager.getString("app.title") + " - " + currentUser.getUsername());

            listButton.setText(ResourceManager.getString("nav.list"));
            vizButton.setText(ResourceManager.getString("nav.visualization"));
            addButton.setText(ResourceManager.getString("actions.add"));
            editButton.setText(ResourceManager.getString("actions.edit"));
            removeButton.setText(ResourceManager.getString("actions.remove"));
            logoutButton.setText(ResourceManager.getString("actions.logout"));
            if (langLabel != null)
                langLabel.setText(ResourceManager.getString("language.title") + ":");
            updateCombo();

            revalidate();
            repaint();
        });
    }

    /**
     * Вспомогательный метод для обхода и обновления текстов в сайдбаре (резервный механизм).
     */

    private void updateSidebarTexts() {
        Component[] components = getContentPane().getComponents();
        for (Component comp : components) {
            if (comp instanceof JSplitPane) {
                JSplitPane split = (JSplitPane) comp;
                Component left = split.getLeftComponent();
                if (left instanceof JPanel) {
                    updateComponentTexts((JPanel) left);
                }
            }
        }
    }

    /**
     * Рекурсивно проходит по контейнеру и обновляет локализованные тексты у JLabel, JButton и JComboBox.
     * @param container родительский контейнер для обхода
     */

    private void updateComponentTexts(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                String text = label.getText();

                if (text.equals(ResourceManager.getString("app.title")) ||
                        text.equals(ResourceManager.getString("nav.title")) ||
                        text.equals(ResourceManager.getString("actions.title")) ||
                        text.startsWith(ResourceManager.getString("language.title"))) {

                    if (text.equals(ResourceManager.getString("app.title"))) {
                        label.setText(ResourceManager.getString("app.title"));
                    } else if (text.equals(ResourceManager.getString("nav.title"))) {
                        label.setText(ResourceManager.getString("nav.title"));
                    } else if (text.equals(ResourceManager.getString("actions.title"))) {
                        label.setText(ResourceManager.getString("actions.title"));
                    } else {
                        label.setText(ResourceManager.getString("language.title") + ":");
                    }
                }
            } else if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                String[] buttonKeys = {
                        "nav.list", "nav.visualization", "actions.add",
                        "actions.edit", "actions.remove", "actions.logout"
                };

                for (String key : buttonKeys) {
                    if (btn.getText().equals(ResourceManager.getString(key))) {
                        btn.setText(ResourceManager.getString(key));
                        break;
                    }
                }
            } else if (comp instanceof JComboBox) {
                JComboBox<String> combo = (JComboBox<String>) comp;
                if (combo.getItemCount() == 4) {
                    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>(new String[]{
                            ResourceManager.getString("language.ru"),
                            ResourceManager.getString("language.nl"),
                            ResourceManager.getString("language.pl"),
                            ResourceManager.getString("language.en_IE")
                    });
                    combo.setModel(model);
                }
            } else if (comp instanceof Container) {
                updateComponentTexts((Container) comp);
            }
        }
    }

    /**
     * Создаёт панель выбора языка с комбобоксом и привязкой к ResourceManager.
     * @return настроенная панель выбора языка
     */

    private JPanel createLanguageSelector() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        panel.setBackground(new Color(250, 250, 250));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel langLabel = new JLabel(ResourceManager.getString("language.title") + ": ");
        langLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        langLabel.setForeground(new Color(150, 150, 150));

        JComboBox<String> languageCombo = new JComboBox<>(new String[]{
                ResourceManager.getString("language.ru"),
                ResourceManager.getString("language.nl"),
                ResourceManager.getString("language.pl"),
                ResourceManager.getString("language.en_IE")
        });


        languageCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        languageCombo.setBackground(Color.WHITE);
        languageCombo.setForeground(new Color(60, 60, 60));
        languageCombo.setFocusable(false);
        languageCombo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        languageCombo.setPreferredSize(new Dimension(180, 30));
        languageCombo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));


        Locale current = ResourceManager.getCurrentLocale();
        if (current.equals(ResourceManager.RUSSIAN)) languageCombo.setSelectedIndex(0);
        else if (current.equals(ResourceManager.DUTCH)) languageCombo.setSelectedIndex(1);
        else if (current.equals(ResourceManager.POLISH)) languageCombo.setSelectedIndex(2);
        else languageCombo.setSelectedIndex(3);

        languageCombo.addActionListener(e -> {
            Locale[] locales = {ResourceManager.RUSSIAN, ResourceManager.DUTCH,
                    ResourceManager.POLISH, ResourceManager.ENGLISH_IRELAND};
            ResourceManager.setLocale(locales[languageCombo.getSelectedIndex()]);
        });

        panel.add(langLabel);
        panel.add(languageCombo);
        return panel;
    }

    @Override
    public void dispose() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        ResourceManager.removeLocaleChangeListener(this);
        super.dispose();
    }
}