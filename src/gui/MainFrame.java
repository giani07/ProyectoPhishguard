package gui;

import javax.swing.*;

    public class MainFrame extends JFrame {

        public MainFrame() {

            setTitle("PhishGuard - Sistema de Detección de Phishing");
            setSize(900, 600);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JTabbedPane pestañas = new JTabbedPane();

            pestañas.addTab("Correos Sospechosos", new PanelCorreos());
            pestañas.addTab("Alertas", new PanelAlertas());

            add(pestañas);

            setVisible(true);
        }

        public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> new MainFrame());
        }
    }
