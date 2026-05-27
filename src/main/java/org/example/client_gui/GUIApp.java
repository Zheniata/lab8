package org.example.client_gui;

import org.example.client_gui.windows.LoginWindow;

public class GUIApp {
    public static void main(String[] args){
        LoginWindow loginWindow = new LoginWindow();
        loginWindow.setVisible(true);
    }
}
