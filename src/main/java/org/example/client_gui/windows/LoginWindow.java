package org.example.client_gui.windows;

import org.example.client.network.ClientNetworkManager;
import org.example.common.Request;
import org.example.common.Response;
import org.example.common.User;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class LoginWindow extends JFrame {
    private JTextField loginField;
    private JPasswordField passwordField;
    private JButton loginButton;

    private JTextField regLoginField;
    private JPasswordField regPasswordField;
    private JButton registerButton;

    private JButton btnLoginSwitch1;
    private JButton btnRegisterSwitch1;
    private JButton btnLoginSwitch2;
    private JButton btnRegisterSwitch2;

    private CardLayout cardLayout;
    private JPanel cardsPanel;
    private JPanel loginPanel;
    private JPanel registerPanel;

    ClientNetworkManager clientNetworkManager;

    public LoginWindow(){
        this.setSize(400, 380);
        this.setTitle("OrgManager");
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);

        this.clientNetworkManager = new ClientNetworkManager("localhost", 12345);
        this.clientNetworkManager.connect();

        this.cardLayout = new CardLayout();
        this.cardsPanel = new JPanel(cardLayout);

        initComponents();
        setUpListener();

        this.add(cardsPanel);
    }

    private void initComponents(){
        loginPanel = createLoginPanel();
        registerPanel = createRegisterPanel();

        cardsPanel.add(loginPanel, "login");
        cardsPanel.add(registerPanel, "register");

        cardLayout.show(cardsPanel, "login");
    }

    private JPanel createLoginPanel(){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("OrgManager", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        panel.add(createLoginSwitchPanel());
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel loginLabel = new JLabel("Логин:");
        loginLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(loginLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        loginField = new JTextField(20);
        loginField.setMaximumSize(new Dimension(250, 40));
        loginField.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(loginField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel passwordLabel = new JLabel("Пароль:");
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(passwordLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        passwordField = new JPasswordField(20);
        passwordField.setMaximumSize(new Dimension(250, 40));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(passwordField);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        loginButton = new JButton("Вход");
        loginButton.setMaximumSize(new Dimension(250, 40));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(loginButton);

        return panel;
    }

    private JPanel createRegisterPanel(){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("OrgManager", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        panel.add(createRegisterSwitchPanel());
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel loginLabel = new JLabel("Логин:");
        loginLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(loginLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        regLoginField = new JTextField(20);
        regLoginField.setMaximumSize(new Dimension(250, 40));
        regLoginField.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(regLoginField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel passwordLabel = new JLabel("Пароль:");
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(passwordLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        regPasswordField = new JPasswordField(20);
        regPasswordField.setMaximumSize(new Dimension(250, 40));
        regPasswordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(regPasswordField);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        registerButton = new JButton("Зарегистрироваться");
        registerButton.setMaximumSize(new Dimension(250, 40));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(registerButton);

        return panel;
    }

    private JPanel createLoginSwitchPanel(){
        JPanel panel = new JPanel(new GridLayout(1, 2));
        panel.setMaximumSize(new Dimension(250, 40));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnLoginSwitch1 = new JButton("Войти");
        btnRegisterSwitch1 = new JButton("Регистрация");

        panel.add(btnLoginSwitch1);
        panel.add(btnRegisterSwitch1);

        return panel;
    }

    private JPanel createRegisterSwitchPanel(){
        JPanel panel = new JPanel(new GridLayout(1, 2));
        panel.setMaximumSize(new Dimension(250, 40));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnLoginSwitch2 = new JButton("Войти");
        btnRegisterSwitch2 = new JButton("Регистрация");

        panel.add(btnLoginSwitch2);
        panel.add(btnRegisterSwitch2);

        return panel;
    }

    private void setUpListener(){
        loginButton.addActionListener(e -> onLoginClicked());

        registerButton.addActionListener(e -> onRegisterClicked());

        btnLoginSwitch1.addActionListener(e -> cardLayout.show(cardsPanel, "login"));
        btnRegisterSwitch1.addActionListener(e -> cardLayout.show(cardsPanel, "register"));

        btnLoginSwitch2.addActionListener(e -> cardLayout.show(cardsPanel, "login"));
        btnRegisterSwitch2.addActionListener(e -> cardLayout.show(cardsPanel, "register"));
    }


    private void onLoginClicked(){
        String login = loginField.getText();
        String password = new String(passwordField.getPassword());

        if (login.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this, "Введите логин и пароль");
            return;
        }

        Request request = new Request("login", login + " " + password, null);
        try {
            Response response = clientNetworkManager.sendRequest(request);

            if (response == null){
                JOptionPane.showMessageDialog(this, "Нет ответа от сервера");
                return;
            }

            if (response.isSuccess()){
                User user = response.getUser();
                MainWindow mainWindow = new MainWindow(user, clientNetworkManager);
                mainWindow.setVisible(true);
                this.dispose();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Ошибка: " + response.getMessage());
                passwordField.setText("");
            }


        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Ошибка подключения к серверу");
        } catch (ClassNotFoundException e){
            JOptionPane.showMessageDialog(this, "Ошибка передачи данных");
        }
    }


    private void onRegisterClicked(){
        String login = regLoginField.getText();
        String password = new String(regPasswordField.getPassword());

        if (login.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this, "Логин и пароль не могут быть пустыми");
            return;
        }

        Request request = new Request("register", login + " " + password, null);
        try {
            Response response = clientNetworkManager.sendRequest(request);

            if (response == null){
                JOptionPane.showMessageDialog(this,"Нет ответа от сервера");
                return;
            }

            if (response.isSuccess()) {
                JOptionPane.showMessageDialog(this, "Регистрация успешна! Теперь войдите");

                regLoginField.setText("");
                regPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка: " + response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e){
            JOptionPane.showMessageDialog(this, "Ошибка подключения к серверу");
        }
    }

}
