package com.messagerie.client.view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

public class IconManager {
    
    public static Icon createIcon(Shape shape, Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.translate(x, y);
                g2.fill(shape);
                g2.dispose();
            }
            
            @Override
            public int getIconWidth() {
                return size;
            }
            
            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
    
    public static Icon getUserIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setColor(color);
        
        Ellipse2D head = new Ellipse2D.Double(size * 0.25, size * 0.15, size * 0.5, size * 0.35);
        g2.fill(head);
        
        RoundRectangle2D body = new RoundRectangle2D.Double(
            size * 0.15, size * 0.5, size * 0.7, size * 0.35, size * 0.15, size * 0.15
        );
        g2.fill(body);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getSendIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(Math.max(2, size * 0.12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        g2.drawLine((int)(size * 0.15), (int)(size * 0.5), (int)(size * 0.65), (int)(size * 0.5));
        
        Path2D arrowHead = new Path2D.Double();
        arrowHead.moveTo(size * 0.65, size * 0.5);
        arrowHead.lineTo(size * 0.5, size * 0.3);
        arrowHead.lineTo(size * 0.5, size * 0.7);
        arrowHead.closePath();
        g2.fill(arrowHead);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getOnlineIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        Color glowColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), 100);
        g2.setColor(glowColor);
        Ellipse2D glow = new Ellipse2D.Double(-size * 0.1, -size * 0.1, size * 1.2, size * 1.2);
        g2.fill(glow);
        
        g2.setColor(color);
        Ellipse2D circle = new Ellipse2D.Double(size * 0.1, size * 0.1, size * 0.8, size * 0.8);
        g2.fill(circle);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getAwayIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        
        Arc2D arc = new Arc2D.Double(0, 0, size, size, 90, 180, Arc2D.PIE);
        g2.fill(arc);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getOfflineIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(size * 0.2f));
        
        Ellipse2D circle = new Ellipse2D.Double(size * 0.1, size * 0.1, size * 0.8, size * 0.8);
        g2.draw(circle);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getBannedIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(size * 0.15f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        Ellipse2D circle = new Ellipse2D.Double(size * 0.1, size * 0.1, size * 0.8, size * 0.8);
        g2.draw(circle);
        
        g2.drawLine((int)(size * 0.25), (int)(size * 0.25), (int)(size * 0.75), (int)(size * 0.75));
        g2.drawLine((int)(size * 0.75), (int)(size * 0.25), (int)(size * 0.25), (int)(size * 0.75));
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getAdminIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setColor(color);
        
        Path2D crown = new Path2D.Double();
        crown.moveTo(size * 0.1, size * 0.75);
        crown.lineTo(size * 0.9, size * 0.75);
        crown.lineTo(size * 0.85, size * 0.6);
        crown.lineTo(size * 0.7, size * 0.45);
        crown.lineTo(size * 0.5, size * 0.2);
        crown.lineTo(size * 0.3, size * 0.45);
        crown.lineTo(size * 0.15, size * 0.6);
        crown.closePath();
        
        g2.fill(crown);
        
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 200));
        Ellipse2D jewel1 = new Ellipse2D.Double(size * 0.25, size * 0.5, size * 0.15, size * 0.15);
        Ellipse2D jewel2 = new Ellipse2D.Double(size * 0.6, size * 0.5, size * 0.15, size * 0.15);
        g2.fill(jewel1);
        g2.fill(jewel2);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getModIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setColor(color);
        
        Path2D shield = new Path2D.Double();
        shield.moveTo(size * 0.5, size * 0.1);
        shield.lineTo(size * 0.15, size * 0.35);
        shield.lineTo(size * 0.15, size * 0.65);
        shield.curveTo(size * 0.15, size * 0.8, size * 0.3, size * 0.9, size * 0.5, size * 0.95);
        shield.curveTo(size * 0.7, size * 0.9, size * 0.85, size * 0.8, size * 0.85, size * 0.65);
        shield.lineTo(size * 0.85, size * 0.35);
        shield.closePath();
        
        g2.fill(shield);
        
        g2.setColor(new Color(255, 255, 255, 200));
        g2.setStroke(new BasicStroke(Math.max(2, size * 0.1f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D check = new Path2D.Double();
        check.moveTo(size * 0.35, size * 0.5);
        check.lineTo(size * 0.45, size * 0.6);
        check.lineTo(size * 0.65, size * 0.4);
        g2.draw(check);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getUsersIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        
        Ellipse2D head1 = new Ellipse2D.Double(size * 0.1, size * 0.2, size * 0.25, size * 0.25);
        g2.fill(head1);
        RoundRectangle2D body1 = new RoundRectangle2D.Double(
            size * 0.15, size * 0.45, size * 0.15, size * 0.35, size * 0.05, size * 0.05
        );
        g2.fill(body1);
        
        Ellipse2D head2 = new Ellipse2D.Double(size * 0.65, size * 0.2, size * 0.25, size * 0.25);
        g2.fill(head2);
        RoundRectangle2D body2 = new RoundRectangle2D.Double(
            size * 0.7, size * 0.45, size * 0.15, size * 0.35, size * 0.05, size * 0.05
        );
        g2.fill(body2);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getSettingsIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(size * 0.08f));
        
        double centerX = size * 0.5;
        double centerY = size * 0.5;
        double radius = size * 0.35;
        
        Path2D gear = new Path2D.Double();
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2 * i / 8;
            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);
            if (i == 0) {
                gear.moveTo(x, y);
            } else {
                gear.lineTo(x, y);
            }
        }
        gear.closePath();
        g2.draw(gear);
        
        Ellipse2D inner = new Ellipse2D.Double(size * 0.3, size * 0.3, size * 0.4, size * 0.4);
        g2.draw(inner);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getBanIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(size * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        Ellipse2D circle = new Ellipse2D.Double(size * 0.1, size * 0.1, size * 0.8, size * 0.8);
        g2.draw(circle);
        
        g2.drawLine((int)(size * 0.2), (int)(size * 0.2), (int)(size * 0.8), (int)(size * 0.8));
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getUnbanIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(size * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        Ellipse2D circle = new Ellipse2D.Double(size * 0.1, size * 0.1, size * 0.8, size * 0.8);
        g2.draw(circle);
        
        Path2D check = new Path2D.Double();
        check.moveTo(size * 0.3, size * 0.5);
        check.lineTo(size * 0.45, size * 0.65);
        check.lineTo(size * 0.7, size * 0.35);
        g2.draw(check);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getAddIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(size * 0.15f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        double center = size * 0.5;
        g2.drawLine((int)(size * 0.2), (int)center, (int)(size * 0.8), (int)center);
        g2.drawLine((int)center, (int)(size * 0.2), (int)center, (int)(size * 0.8));
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getEditIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(size * 0.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        Path2D pencil = new Path2D.Double();
        pencil.moveTo(size * 0.2, size * 0.8);
        pencil.lineTo(size * 0.5, size * 0.5);
        pencil.lineTo(size * 0.7, size * 0.3);
        pencil.lineTo(size * 0.6, size * 0.2);
        pencil.lineTo(size * 0.4, size * 0.4);
        pencil.closePath();
        g2.fill(pencil);
        
        g2.setStroke(new BasicStroke(size * 0.08f));
        g2.drawLine((int)(size * 0.7), (int)(size * 0.3), (int)(size * 0.8), (int)(size * 0.2));
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getLogoutIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setColor(color);
        
        double frameX = size * 0.2;
        double frameY = size * 0.1;
        double frameW = size * 0.6;
        double frameH = size * 0.8;
        g2.setStroke(new BasicStroke(size * 0.08f));
        g2.draw(new Rectangle2D.Double(frameX, frameY, frameW, frameH));
        
        double handleX = size * 0.65;
        double handleY = size * 0.5;
        double handleR = size * 0.05;
        g2.fill(new Ellipse2D.Double(handleX - handleR, handleY - handleR, handleR * 2, handleR * 2));
        
        double arrowX = size * 0.85;
        double arrowY = size * 0.5;
        double arrowSize = size * 0.15;
        Path2D arrow = new Path2D.Double();
        arrow.moveTo(arrowX - arrowSize, arrowY - arrowSize * 0.5);
        arrow.lineTo(arrowX, arrowY);
        arrow.lineTo(arrowX - arrowSize, arrowY + arrowSize * 0.5);
        arrow.lineTo(arrowX - arrowSize * 0.7, arrowY);
        arrow.closePath();
        g2.fill(arrow);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    
    public static Icon getMessageIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        
        RoundRectangle2D bubble = new RoundRectangle2D.Double(
            size * 0.1, size * 0.1, size * 0.7, size * 0.6, size * 0.15, size * 0.15
        );
        g2.fill(bubble);
        
        Path2D tail = new Path2D.Double();
        tail.moveTo(size * 0.3, size * 0.7);
        tail.lineTo(size * 0.2, size * 0.85);
        tail.lineTo(size * 0.35, size * 0.75);
        tail.closePath();
        g2.fill(tail);
        
        g2.dispose();
        return new ImageIcon(img);
    }
}

