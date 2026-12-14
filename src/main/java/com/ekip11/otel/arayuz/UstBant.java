package com.ekip11.otel.arayuz;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Panellerin üstündeki renkli başlık bandı (başlık, alt bilgi ve sağda butonlar). */
public class UstBant extends JPanel {

    private final JLabel altBaslikEtiketi;

    public UstBant(String baslik, String altBaslik, JComponent... sagBilesenler) {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 18));

        JPanel metinler = new JPanel();
        metinler.setOpaque(false);
        metinler.setLayout(new BoxLayout(metinler, BoxLayout.Y_AXIS));
        JLabel b = new JLabel(baslik);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 19f));
        b.setForeground(Color.WHITE);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        altBaslikEtiketi = new JLabel(altBaslik);
        altBaslikEtiketi.setForeground(new Color(0xCFFAFE));
        altBaslikEtiketi.setAlignmentX(Component.LEFT_ALIGNMENT);
        metinler.add(b);
        metinler.add(Box.createVerticalStrut(3));
        metinler.add(altBaslikEtiketi);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sag.setOpaque(false);
        for (JComponent c : sagBilesenler) {
            sag.add(c);
        }
        add(metinler, BorderLayout.WEST);
        add(sag, BorderLayout.EAST);
    }

    public void setAltBaslik(String metin) {
        altBaslikEtiketi.setText(metin);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setPaint(new GradientPaint(0, 0, Arayuz.ANA_KOYU, getWidth(), 0, Arayuz.ANA_RENK));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}
