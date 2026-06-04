package gui;

import javax.swing.*;
import java.awt.*;

    public class PanelAlertas extends JPanel {

        private JComboBox<String> comboEstado;
        private JSpinner spinnerPrioridad;

        private JButton btnActualizar;

        private DefaultListModel<String> modeloAlertas;
        private JList<String> listaAlertas;

        public PanelAlertas() {

            setLayout(new BorderLayout());

            JPanel panelSuperior = new JPanel();

            comboEstado = new JComboBox<>();

            comboEstado.addItem("NUEVA");
            comboEstado.addItem("EN_PROCESO");
            comboEstado.addItem("RESUELTA");

            spinnerPrioridad = new JSpinner(
                    new SpinnerNumberModel(
                            1,
                            1,
                            4,
                            1
                    )
            );

            btnActualizar = new JButton("Actualizar");

            panelSuperior.add(new JLabel("Estado:"));
            panelSuperior.add(comboEstado);

            panelSuperior.add(new JLabel("Prioridad:"));
            panelSuperior.add(spinnerPrioridad);

            panelSuperior.add(btnActualizar);

            add(panelSuperior, BorderLayout.NORTH);

            modeloAlertas = new DefaultListModel<>();

            modeloAlertas.addElement("Alerta #1 - Riesgo ALTO");
            modeloAlertas.addElement("Alerta #2 - Riesgo MEDIO");

            listaAlertas = new JList<>(modeloAlertas);

            add(new JScrollPane(listaAlertas),
                    BorderLayout.CENTER);

            btnActualizar.addActionListener(e -> {

                String estado =
                        comboEstado.getSelectedItem().toString();

                int prioridad =
                        (Integer) spinnerPrioridad.getValue();

                JOptionPane.showMessageDialog(
                        this,
                        "Estado seleccionado: " + estado +
                                "\nPrioridad: " + prioridad
                );
            });
        }
    }
