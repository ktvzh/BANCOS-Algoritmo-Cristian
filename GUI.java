import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class GUI extends JFrame {

    private JTextArea areaSalida;
    private String banco;
    private String archivoCSV;
    private long offset = 0;

    public GUI(String banco, String archivoCSV) {
        this.banco = banco;
        this.archivoCSV = archivoCSV;

        setTitle("Banco " + banco + " - Sistema Bancario Distribuido");
        setSize(750, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel izquierdo (botones)
        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(6, 1, 10, 10));
        panelBotones.setBorder(new EmptyBorder(15, 15, 15, 15));

        JButton btnVer = new JButton("Ver cuentas");
        JButton btnDep = new JButton("Depositar");
        JButton btnRet = new JButton("Retirar");
        JButton btnSync = new JButton("Sincronizar reloj (Cristian)");
        JButton btnHora = new JButton("Ver hora lógica");
        JButton btnSalir = new JButton("Salir");

        panelBotones.add(btnVer);
        panelBotones.add(btnDep);
        panelBotones.add(btnRet);
        panelBotones.add(btnSync);
        panelBotones.add(btnHora);
        panelBotones.add(btnSalir);

        add(panelBotones, BorderLayout.WEST);

        // Panel derecho (área de salida)
        areaSalida = new JTextArea();
        areaSalida.setEditable(false);
        areaSalida.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(areaSalida), BorderLayout.CENTER);

        // EVENTOS
        btnVer.addActionListener(e -> mostrarCuentas());
        btnDep.addActionListener(e -> depositar());
        btnRet.addActionListener(e -> retirar());
        btnSync.addActionListener(e -> sincronizarCristian());
        btnHora.addActionListener(e -> areaSalida.setText("Hora lógica: " + getLogicalTime()));
        btnSalir.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    // ======================= CSV ==========================

    private List<String> leerArchivo() throws Exception {
        List<String> lines = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(archivoCSV));
        String linea;
        while ((linea = br.readLine()) != null) {
            lines.add(linea);
        }
        br.close();
        return lines;
    }

    private void escribirArchivo(List<String> lines) throws Exception {
        BufferedWriter bw = new BufferedWriter(new FileWriter(archivoCSV));
        for (String l : lines) {
            bw.write(l);
            bw.newLine();
        }
        bw.close();
    }

    // ======================= FUNCIONES ==========================

    private void mostrarCuentas() {
        try {
            List<String> lines = leerArchivo();
            StringBuilder sb = new StringBuilder("ID | Cliente | Saldo\n");
            for (int i = 1; i < lines.size(); i++) {
                String[] p = lines.get(i).split(",");
                sb.append(p[0]).append(" | ").append(p[1]).append(" | ").append(p[2]).append("\n");
            }
            areaSalida.setText(sb.toString());
        } catch (Exception e) {
            areaSalida.setText("Error leyendo archivo: " + e.getMessage());
        }
    }

    private void depositar() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("ID cuenta:"));
            double monto = Double.parseDouble(JOptionPane.showInputDialog("Monto:"));

            actualizarSaldo(id, monto);
            areaSalida.setText("Depósito realizado.\nHora lógica: " + getLogicalTime());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void retirar() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("ID cuenta:"));
            double monto = Double.parseDouble(JOptionPane.showInputDialog("Monto:"));

            actualizarSaldo(id, -monto);
            areaSalida.setText("Retiro realizado.\nHora lógica: " + getLogicalTime());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void actualizarSaldo(int id, double cambio) throws Exception {
        List<String> lines = leerArchivo();
        List<String> nuevas = new ArrayList<>();
        nuevas.add(lines.get(0));

        for (int i = 1; i < lines.size(); i++) {
            String[] p = lines.get(i).split(",");
            int cuentaId = Integer.parseInt(p[0]);

            if (cuentaId == id) {
                double nuevo = Double.parseDouble(p[2]) + cambio;
                nuevas.add(p[0] + "," + p[1] + "," + nuevo);
            } else {
                nuevas.add(lines.get(i));
            }
        }
        escribirArchivo(nuevas);
    }

    // ======================= CRISTIAN ==========================

    private void sincronizarCristian() {
        try {
            long t0 = System.currentTimeMillis();

            Socket socket = new Socket("localhost", 5000);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("TIME");
            long serverTime = Long.parseLong(in.readLine());
            long t1 = System.currentTimeMillis();

            long rtt = t1 - t0;
            long estimado = serverTime + (rtt / 2);

            offset = estimado - System.currentTimeMillis();

            areaSalida.setText(
                "=== Sincronización Cristian ===\n" +
                "Hora servidor: " + serverTime + "\n" +
                "RTT: " + rtt + " ms\n" +
                "Offset ajustado: " + offset + " ms\n"
            );

        } catch (Exception e) {
            areaSalida.setText("Error sincronizando: " + e.getMessage());
        }
    }

    private long getLogicalTime() {
        return System.currentTimeMillis() + offset;
    }

    // ======================= MAIN ==========================

    public static void main(String[] args) {
        if (args.length != 2) {
            JOptionPane.showMessageDialog(null,
                    "Uso: java GUI <Banco> <archivoCSV>");
            return;
        }
        new GUI(args[0], args[1]);
    }
}
