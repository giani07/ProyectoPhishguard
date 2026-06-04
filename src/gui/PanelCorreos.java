package gui;

import javax.swing.*;
import java.awt.*;

    public class PanelCorreos extends JPanel {

        private JTextField txtRemitente;
        private JTextField txtAsunto;
        private JTextArea txtContenido;

        private JButton btnRegistrar;
        private JButton btnEliminar;

        private DefaultListModel<String> modeloLista;
        private JList<String> listaCorreos;

        public PanelCorreos() {

            setLayout(new BorderLayout());

            JPanel formulario = new JPanel(new GridLayout(4, 2, 5, 5));

            formulario.add(new JLabel("Remitente:"));
            txtRemitente = new JTextField();
            formulario.add(txtRemitente);

            formulario.add(new JLabel("Asunto:"));
            txtAsunto = new JTextField();
            formulario.add(txtAsunto);

            formulario.add(new JLabel("Contenido:"));
            txtContenido = new JTextArea(3, 20);
            formulario.add(new JScrollPane(txtContenido));

            btnRegistrar = new JButton("Registrar");
            formulario.add(btnRegistrar);

            btnEliminar = new JButton("Eliminar");
            formulario.add(btnEliminar);

            add(formulario, BorderLayout.NORTH);

            modeloLista = new DefaultListModel<>();
            listaCorreos = new JList<>(modeloLista);

            add(new JScrollPane(listaCorreos), BorderLayout.CENTER);

            btnRegistrar.addActionListener(e -> {

                String remitente = txtRemitente.getText();
                String asunto = txtAsunto.getText();

                if (remitente.isEmpty() || asunto.isEmpty()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Complete los campos obligatorios"
                    );
                    return;
                }

                modeloLista.addElement(
                        remitente + " - " + asunto
                );

                txtRemitente.setText("");
                txtAsunto.setText("");
                txtContenido.setText("");

                JOptionPane.showMessageDialog(
                        this,
                        "Correo registrado correctamente"
                );
            });

            btnEliminar.addActionListener(e -> {

                int indice = listaCorreos.getSelectedIndex();

                if (indice >= 0) {
                    modeloLista.remove(indice);
                }
            });
        }
    }
