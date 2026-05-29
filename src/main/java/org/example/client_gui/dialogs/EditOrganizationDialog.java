package org.example.client_gui.dialogs;

import org.example.common.models.Address;
import org.example.common.models.Coordinates;
import org.example.common.models.Organization;
import org.example.common.models.OrganizationType;
import org.example.client_gui.services.ResourceManager;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;

public class EditOrganizationDialog extends JDialog {
    private Organization result = null;

    private JTextField nameField;
    private JTextField xField;
    private JTextField yField;
    private JTextField turnoverField;
    private JComboBox<OrganizationType> typeCombo;
    private JTextField streetField;
    private JTextField zipField;

    private Organization originalOrg;

    public EditOrganizationDialog(Frame owner, Organization org){
        super(owner, ResourceManager.getString("dialog.edit.title"), true);

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(ResourceManager.getString("app.icon")));
            this.setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Не удалось загрузить иконку");
        }

        this.originalOrg = org;
        initComponents();
        fillFields();
    }

    private void initComponents(){
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(500, 580));
        getContentPane().setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titleLabel = new JLabel(ResourceManager.getString("dialog.edit.title"));
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JLabel subtitleLabel = new JLabel(ResourceManager.getString("dialog.edit.subtitle"));
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        nameField = createTextField(25);
        xField = createTextField(15);
        yField = createTextField(15);
        turnoverField = createTextField(15);
        typeCombo = createComboBox();
        streetField = createTextField(25);
        zipField = createTextField(15);

        addFormRow(formPanel, gbc, ResourceManager.getString("field.name"), nameField);
        addFormRow(formPanel, gbc, ResourceManager.getString("field.x"), xField);
        addFormRow(formPanel, gbc, ResourceManager.getString("field.y"), yField);
        addFormRow(formPanel, gbc, ResourceManager.getString("field.turnover"), turnoverField);
        addFormRow(formPanel, gbc, ResourceManager.getString("field.type"), typeCombo);
        addFormRow(formPanel, gbc, ResourceManager.getString("field.street"), streetField);
        addFormRow(formPanel, gbc, ResourceManager.getString("field.zip"), zipField);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(230, 230, 230)));

        JButton okBtn = new JButton(ResourceManager.getString("dialog.edit.button"));
        okBtn.setFont(new Font("Arial", Font.BOLD, 13));
        okBtn.setBackground(new Color(52, 152, 219));
        okBtn.setForeground(Color.WHITE);
        okBtn.setFocusPainted(false);
        okBtn.setBorderPainted(false);
        okBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        okBtn.setPreferredSize(new Dimension(120, 38));
        okBtn.addActionListener(e -> onOk());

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
        cancelBtn.setPreferredSize(new Dimension(110, 38));
        cancelBtn.addActionListener(e -> dispose());

        cancelBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancelBtn.setBackground(new Color(160, 160, 160));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancelBtn.setBackground(new Color(180, 180, 180));
            }
        });

        buttonPanel.add(okBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void fillFields() {
        if (originalOrg == null) return;

        nameField.setText(originalOrg.getName());

        if (originalOrg.getCoordinates() != null) {
            xField.setText(String.valueOf(originalOrg.getCoordinates().getX()));
            yField.setText(String.valueOf(originalOrg.getCoordinates().getY()));
        }

        turnoverField.setText(String.valueOf(originalOrg.getAnnualTurnover()));

        if (originalOrg.getType() != null) {
            typeCombo.setSelectedItem(originalOrg.getType());
        }

        if (originalOrg.getOfficialAddress() != null) {
            streetField.setText(originalOrg.getOfficialAddress().getStreet());
            zipField.setText(originalOrg.getOfficialAddress().getZipCode());
        }
    }

    private void onOk(){
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("error.empty.name"),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
                return;
            }

            double x = Double.parseDouble(xField.getText());
            double y = Double.parseDouble(yField.getText());
            double turnover = Double.parseDouble(turnoverField.getText());

            if (turnover <= 0) {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("error.turnover.positive"),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
                return;
            }

            OrganizationType type = (OrganizationType) typeCombo.getSelectedItem();
            if (type == null) {
                JOptionPane.showMessageDialog(this, ResourceManager.getString("error.type.required"),
                        ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
                return;
            }

            Coordinates coords = new Coordinates(x, (long) y);

            Address address = null;
            String street = streetField.getText().trim();
            String zip = zipField.getText().trim();
            if (!street.isEmpty() || !zip.isEmpty()) {
                address = new Address(street, zip);
            }
            result = new Organization(
                    originalOrg.getId(),
                    originalOrg.getCreationDate(),
                    name,
                    coords,
                    (float) turnover,
                    type,
                    address
            );

            result.setOwnerId(originalOrg.getOwnerId());
            result.setOwnerUsername(originalOrg.getOwnerUsername());

            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.invalid.number"),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, ResourceManager.getString("error.title") + ": " + e.getMessage(),
                    ResourceManager.getString("error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        field.setPreferredSize(new Dimension(250, 40));
        return field;
    }

    private JComboBox<OrganizationType> createComboBox() {
        JComboBox<OrganizationType> combo = new JComboBox<>(OrganizationType.values());
        combo.setFont(new Font("Arial", Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setForeground(new Color(50, 50, 50));
        combo.setFocusable(false);
        combo.setPreferredSize(new Dimension(250, 40));
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return combo;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String label, JComponent field) {
        JPanel rowPanel = new JPanel(new GridBagLayout());
        rowPanel.setBackground(Color.WHITE);

        GridBagConstraints labelGbc = new GridBagConstraints();
        labelGbc.gridx = 0;
        labelGbc.gridy = 0;
        labelGbc.anchor = GridBagConstraints.WEST;
        labelGbc.insets = new Insets(0, 0, 0, 15);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        labelLbl.setForeground(new Color(80, 80, 80));
        labelLbl.setPreferredSize(new Dimension(140, 40));
        rowPanel.add(labelLbl, labelGbc);

        GridBagConstraints fieldGbc = new GridBagConstraints();
        fieldGbc.gridx = 1;
        fieldGbc.gridy = 0;
        fieldGbc.anchor = GridBagConstraints.WEST;
        fieldGbc.fill = GridBagConstraints.HORIZONTAL;
        fieldGbc.weightx = 1.0;
        rowPanel.add(field, fieldGbc);

        gbc.gridy++;
        panel.add(rowPanel, gbc);
    }

    public Organization getResult() {
        return result;
    }
}