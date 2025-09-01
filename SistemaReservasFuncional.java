import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Una aplicación de GUI completamente funcional para un sistema de reservas de teatro.
 */
public class SistemaReservasFuncional extends JFrame {

    // --- Constantes ---
    private static final int FILAS = 5;
    private static final int COLUMNAS = 10;
    private static final double PRECIO_ASIENTO = 12500.00; // Precio en COP
    private static final Color COLOR_DISPONIBLE = new Color(144, 238, 144);
    private static final Color COLOR_SELECCIONADO = new Color(255, 215, 0);
    private static final Color COLOR_OCUPADO = new Color(255, 99, 71);

    // --- Componentes de la GUI ---
    private JButton[][] botonesAsientos;
    private JComboBox<String> comboPeliculas;
    private JComboBox<String> comboSalas;
    private JTextField textPelicula, textSala, textAsientos, textTotal;

    // --- Modelo de Datos ---
    private int[][] estadoAsientos; // 0: Disponible, 1: Seleccionado, 2: Ocupado

    public SistemaReservasFuncional() {
        super("Sistema de Reservas de Teatro Funcional");

        // --- 1. Configuración de la Ventana Principal ---
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- 2. Panel Superior (Selección) ---
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelSuperior.setBorder(new TitledBorder("Paso 1: Elige tu función"));

        panelSuperior.add(new JLabel("Película:"));
        String[] peliculas = {"Intensa-Mente 2", "Mi Villano Favorito 4", "Deadpool & Wolverine"};
        comboPeliculas = new JComboBox<>(peliculas);
        panelSuperior.add(comboPeliculas);

        panelSuperior.add(new JLabel("Sala:"));
        String[] salas = {"Sala 1 - 2D", "Sala 2 - 3D", "Sala 3 - VIP"};
        comboSalas = new JComboBox<>(salas);
        panelSuperior.add(comboSalas);

        add(panelSuperior, BorderLayout.NORTH);

        // --- 3. Panel Central (Pantalla y Asientos) ---
        JPanel panelCentral = new JPanel(new BorderLayout(10, 10));
        panelCentral.setBorder(new TitledBorder("Paso 2: Selecciona tus asientos"));

        JLabel pantallaLabel = new JLabel("PANTALLA", SwingConstants.CENTER);
        pantallaLabel.setOpaque(true);
        pantallaLabel.setBackground(Color.BLACK);
        pantallaLabel.setForeground(Color.WHITE);
        pantallaLabel.setFont(new Font("Arial", Font.BOLD, 18));
        panelCentral.add(pantallaLabel, BorderLayout.NORTH);

        JPanel panelMatrizAsientos = new JPanel(new GridLayout(FILAS, COLUMNAS, 6, 6));
        botonesAsientos = new JButton[FILAS][COLUMNAS];
        estadoAsientos = new int[FILAS][COLUMNAS];
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                char fila = (char) ('A' + i);
                String nombreAsiento = fila + String.valueOf(j + 1);
                botonesAsientos[i][j] = new JButton(nombreAsiento);
                botonesAsientos[i][j].addActionListener(new AsientoClickListener(i, j));
                panelMatrizAsientos.add(botonesAsientos[i][j]);
            }
        }

        panelCentral.add(panelMatrizAsientos, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

        // --- 4. Panel Inferior (Resumen y Acciones) ---
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        panelInferior.setBorder(new TitledBorder("Paso 3: Confirma tu reserva"));

        JPanel panelResumen = new JPanel(new GridLayout(4, 2, 5, 5));
        panelResumen.add(new JLabel("Película:"));
        textPelicula = new JTextField();
        textPelicula.setEditable(false);
        panelResumen.add(textPelicula);

        panelResumen.add(new JLabel("Sala:"));
        textSala = new JTextField();
        textSala.setEditable(false);
        panelResumen.add(textSala);

        panelResumen.add(new JLabel("Asientos:"));
        textAsientos = new JTextField();
        textAsientos.setEditable(false);
        panelResumen.add(textAsientos);

        panelResumen.add(new JLabel("Total a Pagar:"));
        textTotal = new JTextField();
        textTotal.setEditable(false);
        panelResumen.add(textTotal);

        panelInferior.add(panelResumen, BorderLayout.CENTER);

        JPanel panelAcciones = new JPanel(new GridLayout(2, 1, 10, 10));
        JButton btnLimpiar = new JButton("Limpiar Selección");
        JButton btnConfirmar = new JButton("Confirmar Reserva");
        btnConfirmar.setBackground(new Color(60, 167, 69));
        btnConfirmar.setForeground(Color.WHITE);

        panelAcciones.add(btnLimpiar);
        panelAcciones.add(btnConfirmar);
        panelInferior.add(panelAcciones, BorderLayout.EAST);

        add(panelInferior, BorderLayout.SOUTH);

        // --- 5. Lógica y Eventos ---
        comboPeliculas.addActionListener(e -> actualizarResumen());
        comboSalas.addActionListener(e -> reiniciarSala()); // Reinicia si cambia la sala
        btnLimpiar.addActionListener(e -> limpiarSeleccion());
        btnConfirmar.addActionListener(e -> confirmarReserva());

        // Carga el estado inicial
        reiniciarSala();
        setVisible(true);
    }

    private void reiniciarSala() {
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                estadoAsientos[i][j] = 0; // Disponible
                botonesAsientos[i][j].setBackground(COLOR_DISPONIBLE);
                botonesAsientos[i][j].setEnabled(true);
            }
        }
        // Simular algunos asientos ya ocupados para la sala
        marcarAsientoOcupado(1, 5);
        marcarAsientoOcupado(1, 6);
        marcarAsientoOcupado(2, 2);
        marcarAsientoOcupado(3, 3);
        actualizarResumen();
    }

    private void marcarAsientoOcupado(int fila, int col) {
        estadoAsientos[fila][col] = 2; // Ocupado
        botonesAsientos[fila][col].setBackground(COLOR_OCUPADO);
        botonesAsientos[fila][col].setEnabled(false);
    }

    private void actualizarResumen() {
        textPelicula.setText(comboPeliculas.getSelectedItem().toString());
        textSala.setText(comboSalas.getSelectedItem().toString());

        List<String> asientosSeleccionados = new ArrayList<>();
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (estadoAsientos[i][j] == 1) { // Seleccionado
                    asientosSeleccionados.add(botonesAsientos[i][j].getText());
                }
            }
        }
        textAsientos.setText(String.join(", ", asientosSeleccionados));
        double total = asientosSeleccionados.size() * PRECIO_ASIENTO;
        textTotal.setText(String.format("$%,.2f COP", total));
    }
    
    private void limpiarSeleccion() {
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (estadoAsientos[i][j] == 1) { // Si estaba seleccionado
                    estadoAsientos[i][j] = 0; // Pasa a disponible
                    botonesAsientos[i][j].setBackground(COLOR_DISPONIBLE);
                }
            }
        }
        actualizarResumen();
    }

    private void confirmarReserva() {
        List<String> asientosConfirmados = new ArrayList<>();
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (estadoAsientos[i][j] == 1) { // Si estaba seleccionado
                    asientosConfirmados.add(botonesAsientos[i][j].getText());
                    marcarAsientoOcupado(i, j);
                }
            }
        }

        if (asientosConfirmados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No has seleccionado ningún asiento.", "Atención", JOptionPane.WARNING_MESSAGE);
        } else {
            String mensaje = "¡Reserva exitosa! \nAsientos: " + String.join(", ", asientosConfirmados);
            JOptionPane.showMessageDialog(this, mensaje, "Confirmación", JOptionPane.INFORMATION_MESSAGE);
        }
        actualizarResumen();
    }

    // Clase interna para manejar los clics en los asientos
    private class AsientoClickListener implements ActionListener {
        private final int fila;
        private final int columna;

        public AsientoClickListener(int fila, int columna) {
            this.fila = fila;
            this.columna = columna;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (estadoAsientos[fila][columna] == 0) { // Si está disponible
                estadoAsientos[fila][columna] = 1; // Cambia a seleccionado
                botonesAsientos[fila][columna].setBackground(COLOR_SELECCIONADO);
            } else if (estadoAsientos[fila][columna] == 1) { // Si está seleccionado
                estadoAsientos[fila][columna] = 0; // Cambia a disponible
                botonesAsientos[fila][columna].setBackground(COLOR_DISPONIBLE);
            }
            // Si está ocupado (2), no hace nada porque el botón está deshabilitado.
            actualizarResumen();
        }
    }
    
    public static void main(String[] args) {
        // Ejecutar la GUI en el Event Dispatch Thread (EDT) para seguridad en hilos
        SwingUtilities.invokeLater(() -> new SistemaReservasFuncional());
    }
}