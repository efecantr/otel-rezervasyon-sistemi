package com.ekip11.otel.arayuz;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;

/**
 * Kaydet / Vazgeç butonlu form pencerelerinin ortak iskeleti.
 * Alt sınıflar yalnızca form içeriğini ve kaydet() işlemini yazar.
 */
public abstract class FormDialog extends JDialog {

    private boolean kaydedildi;

    protected FormDialog(Window sahip, String baslik) {
        super(sahip, baslik, ModalityType.APPLICATION_MODAL);
    }

    /** Form içeriği oluşturulduktan sonra alt sınıfın constructor'ında çağrılır. */
    protected void olustur(JComponent icerik, String kaydetMetni) {
        JButton kaydet = Arayuz.anaButon(kaydetMetni);
        kaydet.addActionListener(e -> Arayuz.guvenli(this, () -> {
            kaydet();
            kaydedildi = true;
            dispose();
        }));
        JButton vazgec = Arayuz.buton("Vazgeç");
        vazgec.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(kaydet);

        JPanel kok = new JPanel(new BorderLayout(0, 10));
        kok.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        kok.add(icerik, BorderLayout.CENTER);
        kok.add(Arayuz.satir(FlowLayout.RIGHT, vazgec, kaydet), BorderLayout.SOUTH);
        setContentPane(kok);
        pack();
        setLocationRelativeTo(getOwner());
    }

    /** İş kuralı ihlalinde IsKuraliIstisnasi fırlatır; pencere açık kalır ve uyarı gösterilir. */
    protected abstract void kaydet();

    /** Pencereyi açar; kullanıcı kaydettiyse true döner. */
    public boolean goster() {
        setVisible(true);
        return kaydedildi;
    }
}
