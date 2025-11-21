import java.io.*;
import java.net.*;
import java.util.*;

public class BancoClient {

    private static long offset = 0;
    private static String bancoArchivo;

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.out.println("Uso: java BancoClient <nombreBanco> <archivoCSV>");
            return;
        }

        String nombreBanco = args[0];
        bancoArchivo = args[1];

        System.out.println("========== " + nombreBanco + " ==========");
        System.out.println("Archivo de cuentas: " + bancoArchivo);

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n1) Ver cuentas");
            System.out.println("2) Depositar");
            System.out.println("3) Retirar");
            System.out.println("4) Sincronizar reloj (Cristian)");
            System.out.println("5) Ver hora lógica");
            System.out.println("6) Salir");
            System.out.print("Opción: ");

            String input = sc.nextLine().trim();

            if (!input.matches("[0-9]+")) {
                System.out.println("Error: solo números.");
                continue;
            }

            int op = Integer.parseInt(input);

            switch (op) {
                case 1 -> mostrarCuentas();
                case 2 -> depositar(sc);
                case 3 -> retirar(sc);
                case 4 -> sincronizarCristian();
                case 5 -> verHoraLogica();
                case 6 -> {
                    System.out.println("Cerrando " + nombreBanco + "...");
                    return;
                }
                default -> System.out.println(" Opción inválida");
            }
        }
    }


    //   Funciones CSV integradas


    private static List<String> leerArchivo() throws Exception {
        List<String> lines = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(bancoArchivo));
        String linea;
        while ((linea = br.readLine()) != null) {
            lines.add(linea);
        }
        br.close();
        return lines;
    }

    private static void escribirArchivo(List<String> lines) throws Exception {
        BufferedWriter bw = new BufferedWriter(new FileWriter(bancoArchivo));
        for (String l : lines) {
            bw.write(l);
            bw.newLine();
        }
        bw.close();
    }

    private static void mostrarCuentas() throws Exception {
        List<String> lines = leerArchivo();
        System.out.println("\nID | Cliente | Saldo");
        for (int i = 1; i < lines.size(); i++) {
            String[] p = lines.get(i).split(",");
            System.out.println(p[0] + " | " + p[1] + " | " + p[2]);
        }
    }


    //   Operaciones bancarias


    private static void depositar(Scanner sc) throws Exception {
        System.out.print("ID cuenta: ");
        int id = leerEntero(sc);

        System.out.print("Monto: ");
        double monto = leerDouble(sc);

        actualizarSaldo(id, monto);
        System.out.println("Depósito realizado. Hora lógica: " + getLogicalTime());
    }

    private static void retirar(Scanner sc) throws Exception {
        System.out.print("ID cuenta: ");
        int id = leerEntero(sc);

        System.out.print("Monto: ");
        double monto = leerDouble(sc);

        actualizarSaldo(id, -monto);
        System.out.println("Retiro realizado. Hora lógica: " + getLogicalTime());
    }

    private static int leerEntero(Scanner sc) {
        while (true) {
            String entrada = sc.nextLine().trim();
            if (entrada.matches("[0-9]+")) {
                return Integer.parseInt(entrada);
            }
            System.out.print("Ingrese solo números: ");
        }
    }

    private static double leerDouble(Scanner sc) {
        while (true) {
            String entrada = sc.nextLine().trim();
            try {
                return Double.parseDouble(entrada);
            } catch (Exception e) {
                System.out.print("Ingrese un monto válido: ");
            }
        }
    }

    private static void actualizarSaldo(int id, double cambio) throws Exception {
        List<String> lines = leerArchivo();
        List<String> nuevas = new ArrayList<>();
        nuevas.add(lines.get(0));

        for (int i = 1; i < lines.size(); i++) {
            String[] p = lines.get(i).split(",");
            int cuentaId = Integer.parseInt(p[0]);

            if (cuentaId == id) {
                double nuevoSaldo = Double.parseDouble(p[2]) + cambio;
                p[2] = "" + nuevoSaldo;
                nuevas.add(p[0] + "," + p[1] + "," + p[2]);
            } else {
                nuevas.add(lines.get(i));
            }
        }

        escribirArchivo(nuevas);
    }

    //   Algoritmo de Cristian


    private static void sincronizarCristian() {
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

            System.out.println("\n=== Sincronización Cristian ===");
            System.out.println("Hora servidor: " + serverTime);
            System.out.println("RTT: " + rtt + " ms");
            System.out.println("Offset ajustado: " + offset + " ms");
            System.out.println("===============================");
        } catch (Exception e) {
            System.out.println("Error sincronizando: " + e.getMessage());
        }
    }

    private static long getLogicalTime() {
        return System.currentTimeMillis() + offset;
    }

    private static void verHoraLogica() {
        System.out.println("Hora lógica: " + getLogicalTime());
    }
}