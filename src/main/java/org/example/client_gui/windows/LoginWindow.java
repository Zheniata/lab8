package org.example.client_gui.windows;

import org.example.client.network.ClientNetworkManager;
import org.example.common.Request;
import org.example.common.Response;
import org.example.common.User;
import org.example.client_gui.services.ResourceManager;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.Locale;

public class LoginWindow extends JFrame implements ResourceManager.LocaleChangeListener {

    // --- Поля ввода ---
    private JTextField loginField;
    private JPasswordField passwordField;
    private JTextField regLoginField;
    private JPasswordField regPasswordField;

    // --- Кнопки ---
    private JButton loginButton;
    private JButton registerButton;
    private JButton switchToLoginBtn;
    private JButton switchToRegisterBtn;
    private JButton regSwitchToLoginBtn;
    private JButton regSwitchToRegisterBtn;

    // --- Лейблы (нужны для обновления текста без пересоздания) ---
    private JLabel loginTitleLabel;
    private JLabel loginSubtitleLabel;
    private JLabel registerTitleLabel;
    private JLabel registerSubtitleLabel;
    private JLabel loginFieldLabel;
    private JLabel loginPassLabel;
    private JLabel regFieldLabel;
    private JLabel regPassLabel;
    private JLabel langLabelLogin;   // лейбл "Язык:" на панели входа
    private JLabel langLabelReg;     // лейбл "Язык:" на панели регистрации

    // --- Два отдельных комбо, по одному на каждую карточку ---
    private JComboBox<String> languageComboLogin;
    private JComboBox<String> languageComboReg;

    // --- Layout ---
    private CardLayout cardLayout;
    private JPanel cardsPanel;
    private JPanel loginSwitchPanel;
    private JPanel registerSwitchPanel;

    // --- Сеть ---
    private ClientNetworkManager clientNetworkManager;

    // --- Флаг: мы сами меняем комбо, не пользователь ---
    private boolean isUpdating = false;

    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color PRIMARY_DARK  = new Color(41, 128, 185);
    private static final Color TEXT_COLOR    = new Color(60, 60, 60);

    public LoginWindow() {
        this.setSize(420, 560);
        this.setTitle(ResourceManager.getString("app.title"));
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);

        // Подключение к серверу — в фоне, чтобы не блокировать UI
        this.clientNetworkManager = new ClientNetworkManager("localhost", 12345);
        new Thread(() -> {
            clientNetworkManager.connect();
            System.out.println("Готово к работе");
        }).start();

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(ResourceManager.getString("app.icon")));
            this.setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Не удалось загрузить иконку");
        }

        this.cardLayout = new CardLayout();
        this.cardsPanel = new JPanel(cardLayout);

        initComponents();
        ResourceManager.addLocaleChangeListener(this);

        this.add(cardsPanel);
    }

    // ─────────────────────────────────────────────────────────────────
    //  Инициализация
    // ─────────────────────────────────────────────────────────────────

    private void initComponents() {
        createSwitchButtons();
        cardsPanel.add(createLoginPanel(), "login");
        cardsPanel.add(createRegisterPanel(), "register");
        cardLayout.show(cardsPanel, "login");
    }

    private void createSwitchButtons() {
        // Кнопки на карточке ВХОДА
        switchToLoginBtn = createSwitchButton(ResourceManager.getString("login.button"), true);
        switchToLoginBtn.addActionListener(e -> cardLayout.show(cardsPanel, "login"));

        switchToRegisterBtn = createSwitchButton(ResourceManager.getString("register.button"), false);
        switchToRegisterBtn.addActionListener(e -> cardLayout.show(cardsPanel, "register"));

        loginSwitchPanel = new JPanel(new GridLayout(1, 2, 4, 4));
        loginSwitchPanel.setMaximumSize(new Dimension(250, 40));
        loginSwitchPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginSwitchPanel.setBackground(Color.WHITE);
        loginSwitchPanel.add(switchToLoginBtn);
        loginSwitchPanel.add(switchToRegisterBtn);

        // Кнопки на карточке РЕГИСТРАЦИИ
        regSwitchToLoginBtn = createSwitchButton(ResourceManager.getString("login.button"), false);
        regSwitchToLoginBtn.addActionListener(e -> cardLayout.show(cardsPanel, "login"));

        regSwitchToRegisterBtn = createSwitchButton(ResourceManager.getString("register.button"), true);
        regSwitchToRegisterBtn.addActionListener(e -> cardLayout.show(cardsPanel, "register"));

        registerSwitchPanel = new JPanel(new GridLayout(1, 2, 4, 4));
        registerSwitchPanel.setMaximumSize(new Dimension(250, 40));
        registerSwitchPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerSwitchPanel.setBackground(Color.WHITE);
        registerSwitchPanel.add(regSwitchToLoginBtn);
        registerSwitchPanel.add(regSwitchToRegisterBtn);
    }

    // ─────────────────────────────────────────────────────────────────
    //  Панель входа
    // ─────────────────────────────────────────────────────────────────

    private JPanel createLoginPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // Заголовок
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        loginTitleLabel = new JLabel(ResourceManager.getString("login.button"));
        loginTitleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        loginTitleLabel.setForeground(Color.WHITE);
        headerPanel.add(loginTitleLabel, BorderLayout.NORTH);

        loginSubtitleLabel = new JLabel(ResourceManager.getString("dialog.add.subtitle"));
        loginSubtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        loginSubtitleLabel.setForeground(new Color(255, 255, 255, 200));
        headerPanel.add(loginSubtitleLabel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Форма
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        formPanel.add(loginSwitchPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        loginFieldLabel = new JLabel(ResourceManager.getString("field.login"));
        loginFieldLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        loginFieldLabel.setForeground(TEXT_COLOR);
        loginField = createTextField();
        formPanel.add(createLabeledField(loginFieldLabel, loginField));
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        loginPassLabel = new JLabel(ResourceManager.getString("field.password"));
        loginPassLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        loginPassLabel.setForeground(TEXT_COLOR);
        passwordField = createPasswordField();
        formPanel.add(createLabeledField(loginPassLabel, passwordField));
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        loginButton = createPrimaryButton(ResourceManager.getString("login.button"));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> onLoginClicked());
        formPanel.add(loginButton);

        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Селектор языка для этой карточки
        formPanel.add(createLanguageSelectorFor(true));

        mainPanel.add(formPanel, BorderLayout.CENTER);
        return mainPanel;
    }

    // ─────────────────────────────────────────────────────────────────
    //  Панель регистрации
    // ─────────────────────────────────────────────────────────────────

    private JPanel createRegisterPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        registerTitleLabel = new JLabel(ResourceManager.getString("register.button"));
        registerTitleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        registerTitleLabel.setForeground(Color.WHITE);
        headerPanel.add(registerTitleLabel, BorderLayout.NORTH);

        registerSubtitleLabel = new JLabel(ResourceManager.getString("dialog.edit.subtitle"));
        registerSubtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        registerSubtitleLabel.setForeground(new Color(255, 255, 255, 200));
        headerPanel.add(registerSubtitleLabel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        formPanel.add(registerSwitchPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        regFieldLabel = new JLabel(ResourceManager.getString("field.login"));
        regFieldLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        regFieldLabel.setForeground(TEXT_COLOR);
        regLoginField = createTextField();
        formPanel.add(createLabeledField(regFieldLabel, regLoginField));
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        regPassLabel = new JLabel(ResourceManager.getString("field.password"));
        regPassLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        regPassLabel.setForeground(TEXT_COLOR);
        regPasswordField = createPasswordField();
        formPanel.add(createLabeledField(regPassLabel, regPasswordField));
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        registerButton = createPrimaryButton(ResourceManager.getString("register.button"));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.addActionListener(e -> onRegisterClicked());
        formPanel.add(registerButton);

        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Селектор языка для этой карточки
        formPanel.add(createLanguageSelectorFor(false));

        mainPanel.add(formPanel, BorderLayout.CENTER);
        return mainPanel;
    }

    // ─────────────────────────────────────────────────────────────────
    //  Селектор языка
    //  forLogin=true  → сохраняем в languageComboLogin
    //  forLogin=false → сохраняем в languageComboReg
    // ─────────────────────────────────────────────────────────────────

    private JPanel createLanguageSelectorFor(boolean forLogin) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(ResourceManager.getString("language.title") + ":");
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(TEXT_COLOR);

        if (forLogin) langLabelLogin = label;
        else          langLabelReg   = label;

        JComboBox<String> combo = new JComboBox<>(new String[]{
                ResourceManager.getString("language.ru"),
                ResourceManager.getString("language.nl"),
                ResourceManager.getString("language.pl"),
                ResourceManager.getString("language.en_IE")
        });
        combo.setFont(new Font("Arial", Font.PLAIN, 12));
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_COLOR);
        combo.setFocusable(false);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        combo.setPreferredSize(new Dimension(180, 30));
        combo.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        // Сохраняем ссылку
        if (forLogin) languageComboLogin = combo;
        else          languageComboReg   = combo;

        // Выставляем текущий язык
        syncComboSelection(combo);

        // Listener — меняет язык только если инициирован пользователем
        combo.addActionListener(e -> {
            if (isUpdating) return;
            int idx = combo.getSelectedIndex();
            Locale[] locales = {
                    ResourceManager.RUSSIAN,
                    ResourceManager.DUTCH,
                    ResourceManager.POLISH,
                    ResourceManager.ENGLISH_IRELAND
            };
            if (idx >= 0 && idx < locales.length) {
                ResourceManager.setLocale(locales[idx]);
            }
        });

        panel.add(label);
        panel.add(combo);
        return panel;
    }

    /** Синхронизирует выбранный элемент комбо с текущей локалью */
    private void syncComboSelection(JComboBox<String> combo) {
        Locale cur = ResourceManager.getCurrentLocale();
        int idx = 0;
        if      (cur.equals(ResourceManager.RUSSIAN))         idx = 0;
        else if (cur.equals(ResourceManager.DUTCH))           idx = 1;
        else if (cur.equals(ResourceManager.POLISH))          idx = 2;
        else if (cur.equals(ResourceManager.ENGLISH_IRELAND)) idx = 3;
        combo.setSelectedIndex(idx);
    }

    // ─────────────────────────────────────────────────────────────────
    //  Смена языка: обновляем тексты на месте, ничего не пересоздаём
    // ─────────────────────────────────────────────────────────────────

    @Override
    public void onLocaleChanged() {
        SwingUtilities.invokeLater(() -> {
            isUpdating = true; // блокируем listener'ы комбо

            setTitle(ResourceManager.getString("app.title"));


            // Заголовки карточек
            if (loginTitleLabel    != null) loginTitleLabel.setText(ResourceManager.getString("login.button"));
            if (loginSubtitleLabel != null) loginSubtitleLabel.setText(ResourceManager.getString("dialog.add.subtitle"));
            if (registerTitleLabel    != null) registerTitleLabel.setText(ResourceManager.getString("register.button"));
            if (registerSubtitleLabel != null) registerSubtitleLabel.setText(ResourceManager.getString("dialog.edit.subtitle"));

            // Лейблы полей
            if (loginFieldLabel != null) loginFieldLabel.setText(ResourceManager.getString("field.login"));
            if (loginPassLabel  != null) loginPassLabel.setText(ResourceManager.getString("field.password"));
            if (regFieldLabel   != null) regFieldLabel.setText(ResourceManager.getString("field.login"));
            if (regPassLabel    != null) regPassLabel.setText(ResourceManager.getString("field.password"));

            // Лейблы "Язык:"
            if (langLabelLogin != null) langLabelLogin.setText(ResourceManager.getString("language.title") + ":");
            if (langLabelReg   != null) langLabelReg.setText(ResourceManager.getString("language.title") + ":");

            // Кнопки переключения карточек
            if (switchToLoginBtn     != null) switchToLoginBtn.setText(ResourceManager.getString("login.button"));
            if (switchToRegisterBtn  != null) switchToRegisterBtn.setText(ResourceManager.getString("register.button"));
            if (regSwitchToLoginBtn  != null) regSwitchToLoginBtn.setText(ResourceManager.getString("login.button"));
            if (regSwitchToRegisterBtn != null) regSwitchToRegisterBtn.setText(ResourceManager.getString("register.button"));

            // Главные кнопки
            if (loginButton    != null) loginButton.setText(ResourceManager.getString("login.button"));
            if (registerButton != null) registerButton.setText(ResourceManager.getString("register.button"));

            // Обновляем элементы обоих комбо и синхронизируем выбор
            updateCombo(languageComboLogin);
            updateCombo(languageComboReg);

            isUpdating = false; // снимаем блокировку

            revalidate();
            repaint();
        });
    }

    /** Обновляет текст элементов комбобокса без срабатывания ActionListener */
    private void updateCombo(JComboBox<String> combo) {
        if (combo == null) return;
        combo.removeAllItems();
        combo.addItem(ResourceManager.getString("language.ru"));
        combo.addItem(ResourceManager.getString("language.nl"));
        combo.addItem(ResourceManager.getString("language.pl"));
        combo.addItem(ResourceManager.getString("language.en_IE"));
        syncComboSelection(combo); // isUpdating=true, поэтому ActionListener не сработает
    }

    // ─────────────────────────────────────────────────────────────────
    //  Вспомогательные методы создания компонентов
    // ─────────────────────────────────────────────────────────────────

    private JButton createSwitchButton(String text, boolean active) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(active ? PRIMARY_COLOR : new Color(240, 240, 240));
        button.setForeground(active ? Color.WHITE : TEXT_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        return button;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setMaximumSize(new Dimension(250, 42));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setMaximumSize(new Dimension(250, 42));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        return field;
    }

    private JPanel createLabeledField(JLabel label, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.setMaximumSize(new Dimension(250, 80));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(field);
        return panel;
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(250, 45));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(PRIMARY_DARK); }
            public void mouseExited(MouseEvent e)  { button.setBackground(PRIMARY_COLOR); }
        });
        return button;
    }

    // ─────────────────────────────────────────────────────────────────
    //  Логика входа / регистрации
    // ─────────────────────────────────────────────────────────────────

    private void onLoginClicked() {
        String login    = loginField.getText();
        String password = new String(passwordField.getPassword());

        if (login.isEmpty() || password.isEmpty()) {
            showError(ResourceManager.getString("error.empty.login"));
            return;
        }

        Request request = new Request("login", login + " " + password, null);
        try {
            Response response = clientNetworkManager.sendRequest(request);
            if (response == null) { showError(ResourceManager.getString("error.server")); return; }

            if (response.isSuccess()) {
                User user = response.getUser();
                MainWindow mainWindow = new MainWindow(user, clientNetworkManager);
                mainWindow.setVisible(true);
                this.dispose();
            } else {
                showError(ResourceManager.getString("error.title") + ": " + response.getMessage());
                passwordField.setText("");
            }
        } catch (IOException e) {
            showError(ResourceManager.getString("error.server"));
        } catch (ClassNotFoundException e) {
            showError(ResourceManager.getString("error.data"));
        }
    }

    private void onRegisterClicked() {
        String login    = regLoginField.getText();
        String password = new String(regPasswordField.getPassword());

        if (login.isEmpty() || password.isEmpty()) {
            showError(ResourceManager.getString("error.empty.password"));
            return;
        }

        Request request = new Request("register", login + " " + password, null);
        try {
            Response response = clientNetworkManager.sendRequest(request);
            if (response == null) { showError(ResourceManager.getString("error.server")); return; }

            if (response.isSuccess()) {
                showSuccess(ResourceManager.getString("success.registered"));
                regLoginField.setText("");
                regPasswordField.setText("");
            } else {
                showError(ResourceManager.getString("error.title") + ": " + response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            showError(ResourceManager.getString("error.server"));
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message,
                ResourceManager.getString("success.title"), JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void dispose() {
        ResourceManager.removeLocaleChangeListener(this);
        super.dispose();
    }
}