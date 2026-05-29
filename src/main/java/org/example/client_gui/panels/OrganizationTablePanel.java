package org.example.client_gui.panels;

import org.example.common.models.Organization;
import org.example.client_gui.services.ResourceManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class OrganizationTablePanel extends JPanel implements ResourceManager.LocaleChangeListener {

    private JTable table;
    private DefaultTableModel tableModel;
    private List<Organization> allOrganizations;

    private JComboBox<String> sortColumnCombo;
    private JComboBox<String> sortOrderCombo;
    private JTextField filterTurnoverMin;
    private JTextField filterTurnoverMax;
    private JButton applyFilterBtn;
    private JButton resetFilterBtn;

    // Поля для обновления текстов при смене локали
    private JLabel headerLabel;
    private JLabel sortLabel;
    private JLabel filterLabel;

    public OrganizationTablePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        this.allOrganizations = new ArrayList<>();
        initComponents();
        ResourceManager.addLocaleChangeListener(this);
    }

    private void initComponents() {
        headerLabel = new JLabel(ResourceManager.getString("table.title"));
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel controlPanel = createControlPanel();

        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        topPanel.add(headerLabel, BorderLayout.NORTH);
        topPanel.add(controlPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                ResourceManager.getString("table.header.id"),
                ResourceManager.getString("table.header.name"),
                ResourceManager.getString("table.header.x"),
                ResourceManager.getString("table.header.y"),
                ResourceManager.getString("table.header.turnover"),
                ResourceManager.getString("table.header.type"),
                ResourceManager.getString("table.header.street"),
                ResourceManager.getString("table.header.zip")
        };

        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);

        table.setRowSelectionAllowed(false);
        table.setColumnSelectionAllowed(false);
        table.setCellSelectionEnabled(false);
        table.setFocusable(false);

        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(240, 240, 235));

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void setOrganizations(List<Organization> organizations) {
        this.allOrganizations = new ArrayList<>(organizations);
        applySortingAndFiltering();
    }

    private void resetFilter() {
        filterTurnoverMin.setText("");
        filterTurnoverMax.setText("");
        applySortingAndFiltering();
    }

    private void applySortingAndFiltering() {
        if (allOrganizations == null || allOrganizations.isEmpty()) {
            tableModel.setRowCount(0);
            return;
        }
        String minText = filterTurnoverMin.getText().trim();
        String maxText = filterTurnoverMax.getText().trim();

        Float minTurnover = null;
        Float maxTurnover = null;

        if (!minText.isEmpty()) {
            try {
                minTurnover = Float.parseFloat(minText);
            } catch (NumberFormatException e) {
            }
        }

        if (!maxText.isEmpty()) {
            try {
                maxTurnover = Float.parseFloat(maxText);
            } catch (NumberFormatException e) {
            }
        }

        String selectedColumn = (String) sortColumnCombo.getSelectedItem();
        String selectedOrder = (String) sortOrderCombo.getSelectedItem();
        boolean ascending = selectedOrder != null && selectedOrder.contains(ResourceManager.getString("control.sort.asc").substring(0, 2));

        final Float finalMinTurnover = minTurnover;
        final Float finalMaxTurnover = maxTurnover;

        List<Organization> result = allOrganizations.stream()
                .filter(org -> finalMinTurnover == null || org.getAnnualTurnover() >= finalMinTurnover)
                .filter(org -> finalMaxTurnover == null || org.getAnnualTurnover() <= finalMaxTurnover)
                .sorted(getComparator(selectedColumn, ascending))
                .collect(Collectors.toList());

        updateTable(result);
    }

    private Comparator<Organization> getComparator(String column, boolean ascending) {
        Comparator<Organization> comparator;

        // Сравниваем по переведённому значению из бандла — тогда работает на любом языке
        if (column == null || column.equals(ResourceManager.getString("table.header.id"))) {
            comparator = Comparator.comparingLong(Organization::getId);
        } else if (column.equals(ResourceManager.getString("table.header.name"))) {
            comparator = Comparator.comparing(Organization::getName,
                    Comparator.nullsFirst(Comparator.naturalOrder()));
        } else if (column.equals(ResourceManager.getString("table.header.x"))) {
            comparator = Comparator.comparingDouble(
                    org -> org.getCoordinates() != null ? org.getCoordinates().getX() : 0);
        } else if (column.equals(ResourceManager.getString("table.header.y"))) {
            comparator = Comparator.comparingDouble(
                    org -> org.getCoordinates() != null ? org.getCoordinates().getY() : 0);
        } else if (column.equals(ResourceManager.getString("table.header.turnover"))) {
            comparator = Comparator.comparingDouble(Organization::getAnnualTurnover);
        } else if (column.equals(ResourceManager.getString("table.header.type"))) {
            comparator = Comparator.comparing(Organization::getType,
                    Comparator.nullsFirst(Comparator.naturalOrder()));
        } else if (column.equals(ResourceManager.getString("table.header.street"))) {
            comparator = Comparator.comparing(
                    org -> org.getOfficialAddress() != null ? org.getOfficialAddress().getStreet() : "",
                    Comparator.nullsFirst(Comparator.naturalOrder()));
        } else if (column.equals(ResourceManager.getString("table.header.zip"))) {
            comparator = Comparator.comparing(
                    org -> org.getOfficialAddress() != null ? org.getOfficialAddress().getZipCode() : "",
                    Comparator.nullsFirst(Comparator.naturalOrder()));
        } else {
            comparator = Comparator.comparingLong(Organization::getId);
        }

        return ascending ? comparator : comparator.reversed();
    }

    private void updateTable(List<Organization> organizations) {
        tableModel.setRowCount(0);

        for (Organization org : organizations) {
            Object[] row = {
                    org.getId(),
                    org.getName(),
                    org.getCoordinates() != null ? org.getCoordinates().getX() : "",
                    org.getCoordinates() != null ? org.getCoordinates().getY() : "",
                    org.getAnnualTurnover(),
                    org.getType(),
                    org.getOfficialAddress() != null ? org.getOfficialAddress().getStreet() : "",
                    org.getOfficialAddress() != null ? org.getOfficialAddress().getZipCode() : ""
            };
            tableModel.addRow(row);
        }
    }

    private JPanel createControlPanel() {

        JPanel mainPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        mainPanel.setBackground(new Color(255, 255, 255));
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(235, 235, 235)),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        sortLabel = new JLabel(ResourceManager.getString("control.sort"));
        sortLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        sortLabel.setForeground(new Color(100, 100, 100));
        mainPanel.add(sortLabel);

        sortColumnCombo = new JComboBox<>(new String[]{
                ResourceManager.getString("table.header.id"),
                ResourceManager.getString("table.header.name"),
                ResourceManager.getString("table.header.x"),
                ResourceManager.getString("table.header.y"),
                ResourceManager.getString("table.header.turnover"),
                ResourceManager.getString("table.header.type"),
                ResourceManager.getString("table.header.street"),
                ResourceManager.getString("table.header.zip")
        });
        sortColumnCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        sortColumnCombo.setBackground(Color.WHITE);
        sortColumnCombo.setForeground(new Color(50, 50, 50));
        sortColumnCombo.setFocusable(true);
        sortColumnCombo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        sortColumnCombo.setPreferredSize(new Dimension(150, 32));
        sortColumnCombo.addActionListener(e -> applySortingAndFiltering());
        mainPanel.add(sortColumnCombo);

        sortOrderCombo = new JComboBox<>(new String[]{
                ResourceManager.getString("control.sort.asc"),
                ResourceManager.getString("control.sort.desc")
        });
        sortOrderCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        sortOrderCombo.setBackground(Color.WHITE);
        sortOrderCombo.setForeground(new Color(50, 50, 50));
        sortOrderCombo.setFocusable(true);
        sortOrderCombo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        sortOrderCombo.setPreferredSize(new Dimension(140, 32));
        sortOrderCombo.addActionListener(e -> applySortingAndFiltering());
        mainPanel.add(sortOrderCombo);

        JLabel separator1 = new JLabel("  │  ");
        separator1.setForeground(new Color(220, 220, 220));
        mainPanel.add(separator1);

        filterLabel = new JLabel(ResourceManager.getString("control.filter"));
        filterLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        filterLabel.setForeground(new Color(100, 100, 100));
        mainPanel.add(filterLabel);

        filterTurnoverMin = new JTextField(6);
        filterTurnoverMin.setFont(new Font("Arial", Font.PLAIN, 13));
        filterTurnoverMin.setEditable(true);
        filterTurnoverMin.setEnabled(true);
        filterTurnoverMin.setFocusable(true);
        filterTurnoverMin.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        filterTurnoverMin.setPreferredSize(new Dimension(70, 32));
        filterTurnoverMin.setToolTipText(ResourceManager.getString("control.filter.min"));
        mainPanel.add(filterTurnoverMin);

        JLabel dashLabel = new JLabel("—");
        dashLabel.setForeground(new Color(150, 150, 150));
        mainPanel.add(dashLabel);

        filterTurnoverMax = new JTextField(6);
        filterTurnoverMax.setFont(new Font("Arial", Font.PLAIN, 13));
        filterTurnoverMax.setEditable(true);
        filterTurnoverMax.setEnabled(true);
        filterTurnoverMax.setFocusable(true);
        filterTurnoverMax.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        filterTurnoverMax.setPreferredSize(new Dimension(70, 32));
        filterTurnoverMax.setToolTipText(ResourceManager.getString("control.filter.max"));
        mainPanel.add(filterTurnoverMax);

        applyFilterBtn = new JButton(ResourceManager.getString("control.apply"));
        applyFilterBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        applyFilterBtn.setBackground(new Color(60, 120, 200));
        applyFilterBtn.setForeground(Color.WHITE);
        applyFilterBtn.setFocusPainted(false);
        applyFilterBtn.setBorderPainted(false);
        applyFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        applyFilterBtn.setPreferredSize(new Dimension(110, 32));
        applyFilterBtn.addActionListener(e -> applySortingAndFiltering());
        mainPanel.add(applyFilterBtn);

        resetFilterBtn = new JButton(ResourceManager.getString("control.reset"));
        resetFilterBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        resetFilterBtn.setBackground(new Color(230, 230, 230));
        resetFilterBtn.setForeground(new Color(70, 70, 70));
        resetFilterBtn.setFocusPainted(false);
        resetFilterBtn.setBorderPainted(false);
        resetFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetFilterBtn.setPreferredSize(new Dimension(90, 32));
        resetFilterBtn.addActionListener(e -> resetFilter());
        mainPanel.add(resetFilterBtn);

        return mainPanel;
    }

    // ─── Локализация ────────────────────────────────────────────────────
    @Override
    public void onLocaleChanged() {
        SwingUtilities.invokeLater(() -> {
            // Лейблы
            if (headerLabel != null) headerLabel.setText(ResourceManager.getString("table.title"));
            if (sortLabel   != null) sortLabel.setText(ResourceManager.getString("control.sort"));
            if (filterLabel != null) filterLabel.setText(ResourceManager.getString("control.filter"));

            // Тултипы полей фильтра
            if (filterTurnoverMin != null)
                filterTurnoverMin.setToolTipText(ResourceManager.getString("control.filter.min"));
            if (filterTurnoverMax != null)
                filterTurnoverMax.setToolTipText(ResourceManager.getString("control.filter.max"));

            // Кнопки
            if (applyFilterBtn != null) applyFilterBtn.setText(ResourceManager.getString("control.apply"));
            if (resetFilterBtn != null) resetFilterBtn.setText(ResourceManager.getString("control.reset"));

            // Комбобокс сортировки по колонке — пересоздаём элементы, сохраняя выбранный индекс
            if (sortColumnCombo != null) {
                int selectedIdx = sortColumnCombo.getSelectedIndex();
                sortColumnCombo.removeAllItems();
                sortColumnCombo.addItem(ResourceManager.getString("table.header.id"));
                sortColumnCombo.addItem(ResourceManager.getString("table.header.name"));
                sortColumnCombo.addItem(ResourceManager.getString("table.header.x"));
                sortColumnCombo.addItem(ResourceManager.getString("table.header.y"));
                sortColumnCombo.addItem(ResourceManager.getString("table.header.turnover"));
                sortColumnCombo.addItem(ResourceManager.getString("table.header.type"));
                sortColumnCombo.addItem(ResourceManager.getString("table.header.street"));
                sortColumnCombo.addItem(ResourceManager.getString("table.header.zip"));
                if (selectedIdx >= 0 && selectedIdx < sortColumnCombo.getItemCount())
                    sortColumnCombo.setSelectedIndex(selectedIdx);
            }

            // Комбобокс порядка сортировки
            if (sortOrderCombo != null) {
                int selectedIdx = sortOrderCombo.getSelectedIndex();
                sortOrderCombo.removeAllItems();
                sortOrderCombo.addItem(ResourceManager.getString("control.sort.asc"));
                sortOrderCombo.addItem(ResourceManager.getString("control.sort.desc"));
                if (selectedIdx >= 0 && selectedIdx < sortOrderCombo.getItemCount())
                    sortOrderCombo.setSelectedIndex(selectedIdx);
            }

            // Заголовки колонок таблицы
            if (tableModel != null) {
                tableModel.setColumnIdentifiers(new String[]{
                        ResourceManager.getString("table.header.id"),
                        ResourceManager.getString("table.header.name"),
                        ResourceManager.getString("table.header.x"),
                        ResourceManager.getString("table.header.y"),
                        ResourceManager.getString("table.header.turnover"),
                        ResourceManager.getString("table.header.type"),
                        ResourceManager.getString("table.header.street"),
                        ResourceManager.getString("table.header.zip")
                });
            }

            revalidate();
            repaint();
        });
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        ResourceManager.removeLocaleChangeListener(this);
    }
}