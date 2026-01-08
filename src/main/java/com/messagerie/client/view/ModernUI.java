package com.messagerie.client.view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ModernUI {
    
    public static final Color PRIMARY_COLOR = new Color(88, 101, 242);
    public static final Color PRIMARY_DARK = new Color(71, 82, 196);
    public static final Color PRIMARY_LIGHT = new Color(105, 116, 248);
    public static final Color PRIMARY_HOVER = new Color(78, 93, 240);
    public static final Color SUCCESS_COLOR = new Color(67, 181, 129);
    public static final Color ERROR_COLOR = new Color(237, 66, 69);
    public static final Color WARNING_COLOR = new Color(250, 166, 26);
    
    public static final Color BACKGROUND_DARK = new Color(30, 33, 36);
    public static final Color BACKGROUND_LIGHT = new Color(35, 39, 42);
    public static final Color CARD_BACKGROUND = new Color(40, 43, 48);
    public static final Color CARD_HOVER = new Color(45, 48, 53);
    public static final Color SIDEBAR_BG = new Color(32, 34, 37);
    
    public static final Color TEXT_PRIMARY = new Color(219, 222, 225);
    public static final Color TEXT_SECONDARY = new Color(181, 186, 193);
    public static final Color TEXT_MUTED = new Color(142, 146, 151);
    public static final Color TEXT_ON_PRIMARY = Color.WHITE;
    
    public static final Color BORDER_COLOR = new Color(46, 51, 56);
    public static final Color BORDER_LIGHT = new Color(40, 43, 48);
    public static final Color DIVIDER_COLOR = new Color(46, 51, 56);
    
    public static final Color ONLINE_COLOR = new Color(67, 181, 129);
    public static final Color AWAY_COLOR = new Color(250, 166, 26);
    public static final Color OFFLINE_COLOR = new Color(142, 146, 151);
    public static final Color BANNED_COLOR = new Color(237, 66, 69);
    
    public static final Color HOVER_COLOR = new Color(43, 45, 49);
    public static final Color ACTIVE_COLOR = new Color(88, 101, 242);
    public static final Color FOCUS_COLOR = new Color(88, 101, 242);
    public static final Color SELECTION_COLOR = new Color(57, 60, 67);
    public static final Color MESSAGE_HOVER = new Color(43, 45, 49);
    
    public static void styleButton(JButton button, boolean primary) {
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        
        if (primary) {
            button.setBackground(PRIMARY_COLOR);
            button.setForeground(TEXT_ON_PRIMARY);
            button.setFont(new Font("Segoe UI", Font.BOLD, 14));
            button.setBorder(new EmptyBorder(10, 20, 10, 20));
        } else {
            button.setBackground(CARD_BACKGROUND);
            button.setForeground(TEXT_PRIMARY);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            button.setBorder(new EmptyBorder(8, 14, 8, 14));
        }
        
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width, primary ? 42 : 36));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (primary) {
                    button.setBackground(PRIMARY_HOVER);
                } else {
                    button.setBackground(HOVER_COLOR);
                }
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (primary) {
                    button.setBackground(PRIMARY_COLOR);
                } else {
                    button.setBackground(CARD_BACKGROUND);
                }
            }
            
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                if (primary) {
                    button.setBackground(PRIMARY_DARK);
                } else {
                    button.setBackground(BACKGROUND_LIGHT);
                }
            }
        });
    }
    
    public static void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(new EmptyBorder(12, 18, 12, 18));
        field.setBackground(CARD_BACKGROUND);
        field.setForeground(TEXT_PRIMARY);
        field.setOpaque(true);
        field.setSelectionColor(PRIMARY_COLOR);
        field.setSelectedTextColor(TEXT_ON_PRIMARY);
        field.setCaretColor(PRIMARY_COLOR);
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBackground(new Color(CARD_BACKGROUND.getRed() + 5, 
                                             CARD_BACKGROUND.getGreen() + 5, 
                                             CARD_BACKGROUND.getBlue() + 5));
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBackground(CARD_BACKGROUND);
            }
        });
    }
    
    public static void stylePasswordField(JPasswordField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(new EmptyBorder(10, 16, 10, 16));
        field.setBackground(BACKGROUND_LIGHT);
        field.setForeground(TEXT_PRIMARY);
        field.setOpaque(true);
        field.setSelectionColor(PRIMARY_COLOR);
        field.setSelectedTextColor(TEXT_ON_PRIMARY);
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBackground(CARD_BACKGROUND);
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBackground(BACKGROUND_LIGHT);
            }
        });
    }
    
    public static void styleLabel(JLabel label, boolean bold, int size) {
        if (bold) {
            label.setFont(new Font("Segoe UI", Font.BOLD, size));
            label.setForeground(TEXT_PRIMARY);
        } else {
            label.setFont(new Font("Segoe UI", Font.PLAIN, size));
            label.setForeground(TEXT_SECONDARY);
        }
    }
    
    /**
     * Style a modern panel with enhanced spacing
     */
    public static void stylePanel(JPanel panel, Color backgroundColor) {
        panel.setBackground(backgroundColor);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        panel.setOpaque(true);
    }
    
    public static void styleTextArea(JTextArea area) {
        area.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        area.setBackground(BACKGROUND_DARK);
        area.setForeground(TEXT_PRIMARY);
        area.setBorder(new EmptyBorder(16, 16, 16, 16));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(true);
        area.setSelectionColor(PRIMARY_COLOR);
        area.setSelectedTextColor(TEXT_ON_PRIMARY);
        area.setEditable(false);
    }
    
    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BACKGROUND_DARK);
        scrollPane.setBackground(BACKGROUND_DARK);
        scrollPane.setOpaque(true);
        
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setBackground(BACKGROUND_DARK);
        verticalScrollBar.setBorder(null);
        verticalScrollBar.setPreferredSize(new Dimension(16, 0));
        verticalScrollBar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(32, 34, 37);
                this.trackColor = BACKGROUND_DARK;
            }
            
            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }
            
            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }
            
            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(thumbBounds.x + 4, thumbBounds.y + 2, 
                                thumbBounds.width - 8, thumbBounds.height - 4, 6, 6);
                g2.dispose();
            }
            
            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
        
        JScrollBar horizontalScrollBar = scrollPane.getHorizontalScrollBar();
        horizontalScrollBar.setBackground(BACKGROUND_DARK);
        horizontalScrollBar.setBorder(null);
        horizontalScrollBar.setPreferredSize(new Dimension(0, 16));
    }
    
    public static void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setBackground(CARD_BACKGROUND);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBorder(new EmptyBorder(8, 14, 8, 14));
        comboBox.setOpaque(true);
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) {
                    c.setBackground(PRIMARY_COLOR);
                    c.setForeground(TEXT_ON_PRIMARY);
                } else {
                    c.setBackground(CARD_BACKGROUND);
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        });
    }
    
    public static void styleList(JList<String> list) {
        list.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        list.setBackground(SIDEBAR_BG);
        list.setForeground(TEXT_PRIMARY);
        list.setSelectionBackground(SELECTION_COLOR);
        list.setSelectionForeground(TEXT_PRIMARY);
        list.setBorder(new EmptyBorder(4, 8, 4, 8));
        list.setFixedCellHeight(40);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) {
                    c.setBackground(SELECTION_COLOR);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(SIDEBAR_BG);
                    c.setForeground(TEXT_PRIMARY);
                }
                ((JLabel) c).setBorder(new EmptyBorder(6, 12, 6, 12));
                return c;
            }
        });
    }
    
    public static Border createRoundedBorder(int radius, Color color) {
        return new CompoundBorder(
            new LineBorder(color, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        );
    }
    
    public static void addSubtleElevation(JPanel panel) {
        panel.setBorder(new CompoundBorder(
            new LineBorder(BORDER_LIGHT, 1, true),
            new EmptyBorder(16, 20, 16, 20)
        ));
    }
    
    public static Font getFont(boolean bold, int size) {
        return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size);
    }
    
    public static final int ICON_SIZE_SMALL = 16;
    public static final int ICON_SIZE_MEDIUM = 20;
    public static final int ICON_SIZE_LARGE = 24;
    
    public static Icon getUserIcon(Color color, int size) {
        return IconManager.getUserIcon(color, size);
    }
    
    public static Icon getSendIcon(Color color, int size) {
        return IconManager.getSendIcon(color, size);
    }
    
    public static Icon getOnlineIcon(Color color, int size) {
        return IconManager.getOnlineIcon(color, size);
    }
    
    public static Icon getAwayIcon(Color color, int size) {
        return IconManager.getAwayIcon(color, size);
    }
    
    public static Icon getOfflineIcon(Color color, int size) {
        return IconManager.getOfflineIcon(color, size);
    }
    
    public static Icon getBannedIcon(Color color, int size) {
        return IconManager.getBannedIcon(color, size);
    }
    
    public static Icon getAdminIcon(Color color, int size) {
        return IconManager.getAdminIcon(color, size);
    }
    
    public static Icon getModIcon(Color color, int size) {
        return IconManager.getModIcon(color, size);
    }
    
    public static Icon getUsersIcon(Color color, int size) {
        return IconManager.getUsersIcon(color, size);
    }
    
    public static Icon getSettingsIcon(Color color, int size) {
        return IconManager.getSettingsIcon(color, size);
    }
    
    public static Icon getBanIcon(Color color, int size) {
        return IconManager.getBanIcon(color, size);
    }
    
    public static Icon getUnbanIcon(Color color, int size) {
        return IconManager.getUnbanIcon(color, size);
    }
    
    public static Icon getAddIcon(Color color, int size) {
        return IconManager.getAddIcon(color, size);
    }
    
    public static Icon getEditIcon(Color color, int size) {
        return IconManager.getEditIcon(color, size);
    }
    
    public static Icon getMessageIcon(Color color, int size) {
        return IconManager.getMessageIcon(color, size);
    }
    
    public static Icon getLogoutIcon(Color color, int size) {
        return IconManager.getLogoutIcon(color, size);
    }
}
