import java.io.*;
import java.net.*;

public class TimeServer {

    public static void main(String[] args) {
        int port = 5000;
        System.out.println("[TimeServer] Servidor de tiempo corriendo en puerto " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket client = serverSocket.accept();
                new Thread(new Handler(client)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static class Handler implements Runnable {
        private Socket client;

        Handler(Socket client) {
            this.client = client;
        }

        @Override
        public void run() {
            try {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(client.getInputStream()));
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);

                String msg = in.readLine();
                if ("TIME".equals(msg)) {
                    long now = System.currentTimeMillis();
                    out.println(now);
                    System.out.println("[TimeServer] Tiempo enviado: " + now);
                }

                client.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
