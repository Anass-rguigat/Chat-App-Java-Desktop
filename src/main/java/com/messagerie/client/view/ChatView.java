package com.messagerie.client.view;

import com.messagerie.client.model.MessageModel;
import com.messagerie.client.model.UserModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.Border;
import javax.swing.text.DefaultCaret;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.messagerie.client.view.ModernUI.*;

public class ChatView extends JFrame {
    
    private JPanel messageContainer;
    private JScrollPane messageScrollPane;
    private JTextField messageField;
    private JButton sendButton;
    private JList<String> userList;
    private DefaultListModel<String> userListModel;
    private JButton logoutButton;
    private JButton banButton;
    private JButton unbanButton;
    private JButton changePermissionButton;
    private JButton createUserButton;
    private JLabel currentUserLabel;
    private String currentUsername;
    private UserModel.Permission currentPermission;
    private boolean canSeeUserList;
    
    public ChatView(String username, UserModel.Permission permission) {
        this.currentUsername = username;
        this.currentPermission = permission;
        initializeComponents();
        setupLayout();
        applyModernStyle();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Instant Messaging - " + username);
        setSize(1100, 750);
        setLocationRelativeTo(null);
    }
    
    private void initializeComponents() {
        messageContainer = new JPanel();
        messageContainer.setLayout(new BoxLayout(messageContainer, BoxLayout.Y_AXIS));
        messageContainer.setBackground(BACKGROUND_DARK);
        messageContainer.setBorder(new EmptyBorder(12, 8, 12, 8));
        
        messageField = new JTextField();
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        sendButton = new JButton("Send");
        sendButton.setIcon(getSendIcon(PRIMARY_COLOR, ICON_SIZE_MEDIUM));
        
        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        
        logoutButton = new JButton("Logout");
        logoutButton.setIcon(getLogoutIcon(ERROR_COLOR, ICON_SIZE_SMALL));
        
        banButton = new JButton("Ban");
        banButton.setIcon(getBanIcon(ERROR_COLOR, ICON_SIZE_SMALL));
        unbanButton = new JButton("Unban");
        unbanButton.setIcon(getUnbanIcon(SUCCESS_COLOR, ICON_SIZE_SMALL));
        changePermissionButton = new JButton("Change Permission");
        changePermissionButton.setIcon(getEditIcon(PRIMARY_COLOR, ICON_SIZE_SMALL));
        createUserButton = new JButton("Create User");
        createUserButton.setIcon(getAddIcon(SUCCESS_COLOR, ICON_SIZE_SMALL));
        
        String roleText = "";
        if (currentPermission == UserModel.Permission.ADMIN) {
            roleText = " Admin";
        } else if (currentPermission == UserModel.Permission.MODERATOR) {
            roleText = " Moderator";
        }
        currentUserLabel = new JLabel(currentUsername + roleText);
        
        boolean isAdmin = currentPermission == UserModel.Permission.ADMIN;
        boolean isModerator = currentPermission == UserModel.Permission.MODERATOR || isAdmin;
        boolean canSeeUserList = isAdmin || isModerator;
        
        banButton.setVisible(isModerator);
        unbanButton.setVisible(isModerator);
        changePermissionButton.setVisible(isAdmin);
        createUserButton.setVisible(isAdmin);
        
        this.canSeeUserList = canSeeUserList;
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_DARK);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BACKGROUND_LIGHT);
        topPanel.setBorder(new CompoundBorder(
            new LineBorder(BORDER_COLOR, 1, false),
            new EmptyBorder(16, 20, 16, 20)
        ));
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(BACKGROUND_LIGHT);
        styleLabel(currentUserLabel, true, 16);
        currentUserLabel.setForeground(TEXT_PRIMARY);
        leftPanel.add(currentUserLabel);
        topPanel.add(leftPanel, BorderLayout.WEST);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        rightPanel.setBackground(BACKGROUND_LIGHT);
        
        logoutButton.setPreferredSize(new Dimension(140, 40));
        rightPanel.add(logoutButton);
        
        topPanel.add(rightPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        if (canSeeUserList) {
            JSplitPane centerSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
            centerSplitPane.setDividerLocation(850);
            centerSplitPane.setResizeWeight(0.85);
            centerSplitPane.setBorder(null);
            centerSplitPane.setDividerSize(2);
            centerSplitPane.setBackground(BACKGROUND_DARK);
            
            messageScrollPane = new JScrollPane(messageContainer);
            messageScrollPane.setBorder(null);
            messageScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            messageScrollPane.getVerticalScrollBar().setUnitIncrement(16);
            styleScrollPane(messageScrollPane);
            centerSplitPane.setLeftComponent(messageScrollPane);
            
            JPanel userListPanel = new JPanel(new BorderLayout());
            userListPanel.setBackground(SIDEBAR_BG);
            userListPanel.setBorder(new EmptyBorder(16, 12, 16, 12));
            
            JLabel userListTitle = new JLabel("ONLINE MEMBERS");
            styleLabel(userListTitle, true, 11);
            userListTitle.setForeground(TEXT_MUTED);
            userListTitle.setBorder(new EmptyBorder(0, 0, 12, 0));
            userListPanel.add(userListTitle, BorderLayout.NORTH);
            
            JScrollPane userScrollPane = new JScrollPane(userList);
            userScrollPane.setBorder(null);
            styleScrollPane(userScrollPane);
            userListPanel.add(userScrollPane, BorderLayout.CENTER);
            
            centerSplitPane.setRightComponent(userListPanel);
            add(centerSplitPane, BorderLayout.CENTER);
        } else {
            messageScrollPane = new JScrollPane(messageContainer);
            messageScrollPane.setBorder(null);
            messageScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            messageScrollPane.getVerticalScrollBar().setUnitIncrement(16);
            styleScrollPane(messageScrollPane);
            add(messageScrollPane, BorderLayout.CENTER);
        }
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(BACKGROUND_LIGHT);
        bottomPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel inputPanel = new JPanel(new BorderLayout(12, 0));
        inputPanel.setBackground(BACKGROUND_LIGHT);
        
        messageField.setPreferredSize(new Dimension(0, 44));
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        inputPanel.add(messageField, BorderLayout.CENTER);
        
        sendButton.setPreferredSize(new Dimension(120, 44));
        inputPanel.add(sendButton, BorderLayout.EAST);
        
        bottomPanel.add(inputPanel, BorderLayout.CENTER);
        
        if (banButton.isVisible() || changePermissionButton.isVisible()) {
            JPanel adminPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            adminPanel.setBackground(BACKGROUND_LIGHT);
            adminPanel.setBorder(new EmptyBorder(12, 0, 0, 0));
            
            if (banButton.isVisible()) {
                banButton.setPreferredSize(new Dimension(110, 38));
                adminPanel.add(banButton);
            }
            if (unbanButton.isVisible()) {
                unbanButton.setPreferredSize(new Dimension(110, 38));
                adminPanel.add(unbanButton);
            }
            if (changePermissionButton.isVisible()) {
                changePermissionButton.setPreferredSize(new Dimension(160, 38));
                adminPanel.add(changePermissionButton);
            }
            if (createUserButton.isVisible()) {
                createUserButton.setPreferredSize(new Dimension(150, 38));
                adminPanel.add(createUserButton);
            }
            
            bottomPanel.add(adminPanel, BorderLayout.SOUTH);
        }
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void applyModernStyle() {
        styleTextField(messageField);
        styleButton(sendButton, true);
        styleList(userList);
        styleButton(logoutButton, false);
        styleButton(banButton, false);
        styleButton(unbanButton, false);
        styleButton(changePermissionButton, false);
        styleButton(createUserButton, false);
    }
    
    public void addMessage(MessageModel message) {
        SwingUtilities.invokeLater(() -> {
            JPanel messageBubble = createMessageBubble(message);
            messageContainer.add(messageBubble);
            messageContainer.revalidate();
            messageContainer.repaint();
            
            SwingUtilities.invokeLater(() -> {
                JScrollBar vertical = messageScrollPane.getVerticalScrollBar();
                vertical.setValue(vertical.getMaximum());
            });
        });
    }
    
    private JPanel createMessageBubble(MessageModel message) {
        boolean isOwnMessage = message.getUsername().equals(currentUsername);
        
        JPanel bubblePanel = new JPanel(new BorderLayout());
        bubblePanel.setOpaque(false);
        bubblePanel.setBorder(new EmptyBorder(2, isOwnMessage ? 100 : 18, isOwnMessage ? 18 : 0, isOwnMessage ? 18 : 100));
        
        RoundedBubblePanel bubble = new RoundedBubblePanel(isOwnMessage);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setMaximumSize(new Dimension(420, Integer.MAX_VALUE));
        bubble.setPreferredSize(new Dimension(420, 50));
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        if (!isOwnMessage) {
            JLabel usernameLabel = new JLabel(message.getUsername());
            usernameLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
            usernameLabel.setForeground(new Color(88, 101, 242));
            usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            usernameLabel.setBorder(new EmptyBorder(0, 0, 3, 0));
            contentPanel.add(usernameLabel);
        }
        
        JPanel messageTextPanel = new JPanel(new BorderLayout(0, 0));
        messageTextPanel.setOpaque(false);
        messageTextPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea contentArea = new JTextArea(message.getContent());
        contentArea.setEditable(false);
        contentArea.setOpaque(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        if (isOwnMessage) {
            contentArea.setForeground(Color.WHITE);
        } else {
            contentArea.setForeground(new Color(220, 221, 222));
        }
        contentArea.setBorder(new EmptyBorder(0, 0, 0, 0));
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        JLabel timeLabel = new JLabel(message.getTimestamp().format(formatter));
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        if (isOwnMessage) {
            timeLabel.setForeground(new Color(255, 255, 255, 220));
        } else {
            timeLabel.setForeground(new Color(142, 146, 151));
        }
        timeLabel.setBorder(new EmptyBorder(0, 6, 0, 0));
        
        messageTextPanel.add(contentArea, BorderLayout.CENTER);
        messageTextPanel.add(timeLabel, BorderLayout.EAST);
        
        contentPanel.add(messageTextPanel);
        bubble.add(contentPanel);
        
        bubble.setPadding(4, 6, 3, 6);
        
        if (isOwnMessage) {
            bubblePanel.add(bubble, BorderLayout.EAST);
        } else {
            bubblePanel.add(bubble, BorderLayout.WEST);
        }
        
        return bubblePanel;
    }
    
    private static class RoundedBubblePanel extends JPanel {
        private final boolean isOwnMessage;
        private int paddingTop = 12;
        private int paddingLeft = 12;
        private int paddingBottom = 10;
        private int paddingRight = 12;
        private final int cornerRadius = 12;
        
        public RoundedBubblePanel(boolean isOwnMessage) {
            this.isOwnMessage = isOwnMessage;
            setOpaque(false);
            
            if (isOwnMessage) {
                setBackground(new Color(0, 132, 255));
            } else {
                setBackground(new Color(44, 44, 46));
            }
        }
        
        public void setPadding(int top, int left, int bottom, int right) {
            this.paddingTop = top;
            this.paddingLeft = left;
            this.paddingBottom = bottom;
            this.paddingRight = right;
            setBorder(new EmptyBorder(top, left, bottom, right));
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            int width = getWidth();
            int height = getHeight();
            
            RoundRectangle2D roundedRect = new RoundRectangle2D.Float(
                0, 0, width, height, cornerRadius, cornerRadius
            );
            
            g2.setColor(getBackground());
            g2.fill(roundedRect);
            
            g2.dispose();
        }
    }
    
    private List<UserModel> currentUsersList = new ArrayList<>();
    
    public void updateUserList(List<UserModel> users) {
        SwingUtilities.invokeLater(() -> {
            if (!canSeeUserList || userList == null) {
                return;
            }
            
            currentUsersList = new ArrayList<>(users);
            
            userListModel.clear();
            for (UserModel user : currentUsersList) {
                String displayText = user.getUsername();
                if (user.getPermission() == UserModel.Permission.ADMIN) {
                    displayText += " [Admin]";
                } else if (user.getPermission() == UserModel.Permission.MODERATOR) {
                    displayText += " [Mod]";
                }
                if (user.isBanned()) {
                    displayText += " [BANNED]";
                }
                
                userListModel.addElement(displayText);
            }
            
            userList.setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    
                    if (value != null && index >= 0 && index < currentUsersList.size()) {
                        UserModel user = currentUsersList.get(index);
                        Icon statusIcon = null;
                        
                        if (user.isBanned()) {
                            statusIcon = getBannedIcon(BANNED_COLOR, ICON_SIZE_SMALL);
                        } else if (user.getStatus() == UserModel.Status.ONLINE) {
                            statusIcon = getOnlineIcon(ONLINE_COLOR, ICON_SIZE_SMALL);
                        } else {
                            statusIcon = getOfflineIcon(OFFLINE_COLOR, ICON_SIZE_SMALL);
                        }
                        
                        ((JLabel) c).setIcon(statusIcon);
                    }
                    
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
            
            userList.revalidate();
            userList.repaint();
        });
    }
    
    public String getMessageText() {
        return messageField.getText();
    }
    
    public void clearMessageField() {
        messageField.setText("");
    }
    
    public void setSendButtonListener(ActionListener listener) {
        sendButton.addActionListener(listener);
        messageField.addActionListener(listener);
    }
    
    private ActionListener logoutButtonListener;
    
    public void setLogoutButtonListener(ActionListener listener) {
        if (logoutButtonListener != null) {
            logoutButton.removeActionListener(logoutButtonListener);
        }
        logoutButtonListener = listener;
        logoutButton.addActionListener(listener);
    }
    
    public void setBanButtonListener(ActionListener listener) {
        banButton.addActionListener(listener);
    }
    
    public void setChangePermissionButtonListener(ActionListener listener) {
        changePermissionButton.addActionListener(listener);
    }
    
    public void setUnbanButtonListener(ActionListener listener) {
        unbanButton.addActionListener(listener);
    }
    
    public void setCreateUserButtonListener(ActionListener listener) {
        createUserButton.addActionListener(listener);
    }
    
    public String getSelectedUser() {
        if (!canSeeUserList || userList == null) {
            return null;
        }
        String selected = userList.getSelectedValue();
        if (selected != null) {
            String username = selected.split("\\s*\\[")[0].trim();
            return username.trim();
        }
        return null;
    }
    
    
    public void showError(String message) {
        JOptionPane.showMessageDialog(
            this, 
            message, 
            "Error", 
            JOptionPane.ERROR_MESSAGE
        );
    }
    
    public void showInfo(String message) {
        JOptionPane.showMessageDialog(
            this, 
            message, 
            "Information", 
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    public String showPermissionDialog() {
        String[] permissions = {"1 - Admin", "2 - Moderator", "3 - Normal User"};
        String selected = (String) JOptionPane.showInputDialog(
            this,
            "Select the new permission:",
            "Change Permission",
            JOptionPane.QUESTION_MESSAGE,
            null,
            permissions,
            permissions[2]
        );
        
        if (selected != null) {
            return selected.split(" - ")[0];
        }
        return null;
    }
}
