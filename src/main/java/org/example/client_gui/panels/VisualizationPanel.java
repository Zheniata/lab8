package org.example.client_gui.panels;

import org.example.common.models.Organization;
import org.example.client_gui.services.ResourceManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

public class VisualizationPanel extends JPanel implements ResourceManager.LocaleChangeListener {
    private List<Organization> organizations;
    private Map<String, Color> userColors;
    private static final int OBJECT_SIZE = 80;
    private static final int PADDING = 50;

    public VisualizationPanel(){
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 600));
        setBorder(BorderFactory.createLineBorder(Color.GRAY));

        userColors = new HashMap<>();

        ResourceManager.addLocaleChangeListener(this);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e);
            }
        });
    }

    public void setOrganizations(List<Organization> organizations){
        this.organizations = organizations;

        if (organizations != null && !organizations.isEmpty()) {
            double maxX = Double.MIN_VALUE;
            double maxY = Double.MIN_VALUE;
            double minX = Double.MAX_VALUE;
            double minY = Double.MAX_VALUE;

            for (Organization org : organizations) {
                if (org.getCoordinates() != null) {
                    minX = Math.min(minX, org.getCoordinates().getX());
                    minY = Math.min(minY, org.getCoordinates().getY());
                    maxX = Math.max(maxX, org.getCoordinates().getX());
                    maxY = Math.max(maxY, org.getCoordinates().getY());
                }
            }

            int width = (int)((maxX - minX) + 3 * PADDING);
            int height = (int)((maxY - minY) + 3 * PADDING);

            width = Math.max(width, 800);
            height = Math.max(height, 600);

            setPreferredSize(new Dimension(width, height));

        }

        assignColorsToUsers();
        repaint();
        revalidate();
    }

    private void assignColorsToUsers() {
        userColors.clear();

        if (organizations == null) {
            return;
        }

        Color[] palette = {
                Color.PINK,
                Color.ORANGE,
                Color.RED,
                Color.CYAN,
                Color.BLUE
        };

        for (Organization org : organizations) {
            String username = org.getOwnerUsername() != null ?
                    org.getOwnerUsername() : "User_" + org.getOwnerId();

            if (!userColors.containsKey(username)) {
                int hash = username.hashCode();
                int colorIndex = Math.abs(hash) % palette.length;

                userColors.put(username, palette[colorIndex]);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (organizations == null || organizations.isEmpty()) {
            g2d.setColor(Color.GRAY);
            g2d.setFont(new Font("Arial", Font.PLAIN, 16));
            String msg = ResourceManager.getString("remove.empty");
            int x = (getWidth() - g2d.getFontMetrics().stringWidth(msg)) / 2;
            g2d.drawString(msg, x, getHeight() / 2);
            return;
        }

        for (Organization org : organizations) {
            drawOrganization(g2d, org);
        }
    }

    private void drawOrganization(Graphics2D g2d, Organization org){
        if (org.getCoordinates() == null){
            return;
        }

        double x = org.getCoordinates().getX();
        double y = org.getCoordinates().getY();

        int screenX = scaleCoordinate(x, getWidth());
        int screenY = scaleCoordinate(y, getHeight());

        String username = org.getOwnerUsername() != null ? org.getOwnerUsername() : "User_" + org.getOwnerId();
        Color color = userColors.getOrDefault(username, Color.GRAY);

        int rectX = screenX - OBJECT_SIZE / 2;
        int rectY = screenY - OBJECT_SIZE / 2;

        g2d.setColor(color);
        g2d.fillRoundRect(rectX, rectY, OBJECT_SIZE, OBJECT_SIZE, 15, 15);

        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(rectX, rectY, OBJECT_SIZE, OBJECT_SIZE, 15, 15);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 11));

        String name = org.getName();
        if (name.length() > 10) {
            name = name.substring(0, 9) + "..";
        }

        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(name);
        int textX = rectX + (OBJECT_SIZE - textWidth) / 2;
        int textY = rectY + OBJECT_SIZE / 2 + 4;

        g2d.drawString(name, textX, textY);

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));
        String idText = ResourceManager.getString("info.id") + ": " + org.getId();
        int idWidth = fm.stringWidth(idText);
        int idX = rectX + (OBJECT_SIZE - idWidth) / 2;
        int idY = rectY + OBJECT_SIZE + 15;

        g2d.drawString(idText, idX, idY);
    }

    private int scaleCoordinate(double value, int maxSize) {
        double scaled = (value % 1000) / 1000.0 * (maxSize - 2 * PADDING);
        return (int) scaled + PADDING;
    }

    private void handleMouseClick(MouseEvent e){
        if (organizations == null){
            return;
        }

        int clickX = e.getX();
        int clickY = e.getY();

        for (Organization org : organizations) {
            if (isClickOnOrganization(clickX, clickY, org)) {
                showOrganizationInfo(org);
                return;
            }
        }
    }

    private boolean isClickOnOrganization(int clickX, int clickY, Organization org) {

        double x = org.getCoordinates().getX();
        double y = org.getCoordinates().getY();

        int screenX = scaleCoordinate(x, getWidth());
        int screenY = scaleCoordinate(y, getHeight());

        int rectX = screenX - OBJECT_SIZE / 2;
        int rectY = screenY - OBJECT_SIZE / 2;

        return clickX >= rectX && clickX <= rectX + OBJECT_SIZE &&
                clickY >= rectY && clickY <= rectY + OBJECT_SIZE;
    }

    private void showOrganizationInfo(Organization org) {

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                ResourceManager.getString("info.title"), true);
        dialog.setLayout(new BorderLayout());
        dialog.setPreferredSize(new Dimension(450, 500));
        dialog.getContentPane().setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(getColorByType(org.getType()));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(org.getName());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JLabel idLabel = new JLabel(ResourceManager.getString("info.id") + ": " + org.getId());
        idLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        idLabel.setForeground(new Color(255, 255, 255, 200));
        headerPanel.add(idLabel, BorderLayout.SOUTH);

        dialog.add(headerPanel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addInfoRow(infoPanel, gbc, ResourceManager.getString("info.id") + ":", String.valueOf(org.getId()));

        addInfoRow(infoPanel, gbc, ResourceManager.getString("info.coords") + ":",
                "X: " + org.getCoordinates().getX() + ", Y: " + org.getCoordinates().getY());

        addInfoRow(infoPanel, gbc, ResourceManager.getString("info.turnover") + ":",
                String.valueOf(org.getAnnualTurnover()));

        addInfoRow(infoPanel, gbc, ResourceManager.getString("info.type") + ":",
                org.getType() != null ? org.getType().toString() : ResourceManager.getString("field.type").replace("*", ""));

        if (org.getOfficialAddress() != null) {
            String address = String.format("%s, %s",
                    org.getOfficialAddress().getStreet(),
                    org.getOfficialAddress().getZipCode());
            addInfoRow(infoPanel, gbc, ResourceManager.getString("info.address") + ":", address);
        }

        String owner = org.getOwnerUsername() != null ? org.getOwnerUsername() :
                (org.getOwnerId() != null ? ResourceManager.getString("info.id") + ": " + org.getOwnerId() :
                        ResourceManager.getString("field.type").replace("*", ""));
        addInfoRow(infoPanel, gbc, ResourceManager.getString("info.owner") + ":", owner);

        dialog.add(infoPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JButton closeBtn = new JButton(ResourceManager.getString("info.close"));
        closeBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        closeBtn.setBackground(new Color(60, 120, 200));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.setPreferredSize(new Dimension(120, 35));
        closeBtn.addActionListener(e -> dialog.dispose());

        closeBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                closeBtn.setBackground(new Color(50, 100, 170));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                closeBtn.setBackground(new Color(60, 120, 200));
            }
        });

        buttonPanel.add(closeBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, String label, String value) {
        JPanel rowPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        rowPanel.setBackground(new Color(248, 248, 248));
        rowPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Arial", Font.BOLD, 13));
        labelLbl.setForeground(new Color(80, 80, 80));
        rowPanel.add(labelLbl);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        valueLbl.setForeground(new Color(50, 50, 50));
        rowPanel.add(valueLbl);

        gbc.gridy++;
        panel.add(rowPanel, gbc);
    }

    // ─── Локализация ────────────────────────────────────────────────────
    @Override
    public void onLocaleChanged() {
        // Все строки берутся из ResourceManager прямо в paintComponent и
        // showOrganizationInfo, поэтому достаточно перерисовать панель.
        SwingUtilities.invokeLater(() -> {
            repaint();
            revalidate();
        });
    }

    /** Отписываемся от ResourceManager когда панель убирается из иерархии. */
    @Override
    public void removeNotify() {
        super.removeNotify();
        ResourceManager.removeLocaleChangeListener(this);
    }

    private Color getColorByType(Object type) {
        if (type == null) return new Color(100, 100, 100);

        String typeName = type.toString();
        return switch (typeName) {
            case "TRUST" -> new Color(52, 152, 219);
            case "OPEN_JOINT_STOCK_COMPANY" -> new Color(231, 76, 60);
            case "PRIVATE_LIMITED_COMPANY" -> new Color(46, 204, 113);
            case "PUBLIC_JOINT_STOCK_COMPANY" -> new Color(155, 89, 182);
            default -> new Color(149, 165, 166);
        };
    }
}