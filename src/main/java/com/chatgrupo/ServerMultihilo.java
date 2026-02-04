package com.chatgrupo;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerMultihilo {

    private final int puerto;

    private static final int MAX_CLIENTES = 10;

    private final ExecutorService pool = Executors.newFixedThreadPool(MAX_CLIENTES);
    private final AtomicInteger clientesConectados = new AtomicInteger(0);

    private final Set<PrintWriter> outs = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<String, PrintWriter> dir = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Socket> sockets = new ConcurrentHashMap<>();

    private volatile boolean running = false;
    private ServerSocket serverSocket;

    public ServerMultihilo(int puerto) {
        this.puerto = puerto;
    }

    public void start() {
        running = true;

        Thread hiloServidor = new Thread(() -> {
            System.out.println("Servidor chat iniciado en puerto " + puerto);
            System.out.println("📊 Pool de hilos: " + MAX_CLIENTES);

            try (ServerSocket ss = new ServerSocket(puerto)) {
                serverSocket = ss;

                while (running) {
                    Socket clienteSocket = ss.accept();
                    int numCliente = clientesConectados.incrementAndGet();
                    pool.execute(new ClientHandler(clienteSocket, numCliente));
                }

            } catch (IOException e) {
                if (running) System.err.println("Error servidor: " + e.getMessage());
            } finally {
                pool.shutdown();
            }
        }, "server-thread");

        hiloServidor.setDaemon(true);
        hiloServidor.start();
    }
    private void broadcast(String mensaje) {
        for (PrintWriter o : outs) {
            o.println(mensaje);
        }
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private final int numCliente;

        ClientHandler(Socket socket, int numCliente) {
            this.socket = socket;
            this.numCliente = numCliente;
        }

        @Override
        public void run() {
            PrintWriter out = null;

            try (
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
                    )
            ) {
                out = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                        true
                );
                outs.add(out);

                String nombre = in.readLine();
                if (nombre == null || nombre.isBlank()) nombre = "Anon";

                System.out.println("✅ Cliente #" + numCliente + " conectado: " + socket.getInetAddress());
                broadcast("Bienvenido "+nombre );
                dir.put(nombre,out);
                String msg;
                while ((msg = in.readLine()) != null) {
                    msg = msg.trim();

                    if (msg.equalsIgnoreCase("/salir")) {
                        out.println("👋 Hasta pronto!");
                        break;
                    }
                    if (msg.startsWith("/kick")){

                    }
                    if(msg.startsWith("/dm ")){ //dm angel hola
                        String resto = msg.substring(4).trim();
                        int p = resto.indexOf(' ');
                        String destino = resto.substring(0,p).trim();
                        String texto = resto.substring(p+1).trim();
                        PrintWriter outDestino = dir.get(destino);

                        outDestino.println("MD :"+nombre +" :"+texto);
                        continue;
                    }
                    if (msg.startsWith("/shout ")){
                        String mensaje = msg.substring(7).trim();
                        out.println("**"+mensaje+"**");
                    }
                    if (msg.equalsIgnoreCase("/listar")){
                       out.println(dir);
                    }
                    if (msg.equalsIgnoreCase("/list")){

                    }

                    if(msg.startsWith("/nick ")){
                        String nombrenuevo = msg.substring(6).trim();
                        if (dir.containsKey(nombrenuevo)){
                            out.println("Ese nombre ya esta en uso");
                        }
                        else {
                            dir.put(nombrenuevo,out);
                            broadcast("Nuevo nombre de :"+nombre +" es :"+ nombrenuevo);
                            nombre = nombrenuevo;
                        }
                    }
                    if(msg.startsWith("/roll")){
                        int random = (int) (Math.random()*6);
                        broadcast("lanzó un dado"+" :"+random);
                    }
                    if(msg.equalsIgnoreCase("/clear")){

                    }
                    if (!msg.isEmpty()) {
                        broadcast(nombre + ": " + msg);
                    }
                }
                broadcast(nombre + " ha salido.");
                dir.remove(nombre);
            } catch (IOException ignored) {
            } finally {
                if (out != null) outs.remove(out);
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("❌ Cliente #" + numCliente + " desconectado");
            }
        }
    }
}
