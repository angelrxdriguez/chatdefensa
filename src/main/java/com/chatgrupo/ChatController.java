package com.chatgrupo;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatController {

    @FXML private Label lblUsuario;
    @FXML private TextArea txtChat;

    @FXML private TextField txtNombre;
    @FXML private Button btnConectar;

    @FXML private TextField txtMensaje;
    @FXML private Button btnEnviar;
    @FXML private Button btnLimpiar;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private String host;
    private int puerto;

    private String usuario;
    private boolean conectado = false;

    public void init(String host, int puerto) {
        this.host = host;
        this.puerto = puerto;

        txtChat.setEditable(false);
        lblUsuario.setText("-");
    }

    @FXML
    private void onConectar() {
        try {
            socket = new Socket(host, puerto);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            usuario = txtNombre.getText();
            lblUsuario.setText(usuario);
            out.println(usuario);

            Thread lector = new Thread(() -> {
                try {
                    String linea;
                    while ((linea = in.readLine()) != null) {
                        String finalLinea = linea;
                        Platform.runLater(() -> txtChat.appendText(finalLinea + "\n"));
                    }
                } catch (IOException ignored) {}
            });

            lector.setDaemon(true);
            lector.start();
            lblUsuario.setText(" ");
            txtNombre.setText("");
        } catch (IOException ignored) {
        }
    }
    @FXML
    private void onLimpiar(){
        txtChat.clear();
    }
    @FXML
    private void onEnviar() {
        String msg = txtMensaje.getText().trim();
        if (msg.isEmpty()) return;
        out.println(msg);
        txtMensaje.clear();
    }
    @FXML
    private void onEnter() {
        onEnviar();
    }

    public void close() {
        try {
            if (conectado && out != null) out.println("/salir");
        } catch (Exception ignored) {}
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }
}
