package org.example.lidyvariedadesdesktop;

import javafx.application.Application;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.util.prefs.Preferences;

import org.example.lidyvariedadesdesktop.service.ApiConfig;

/**
 * Launcher refatorado - usa Java Preferences API (seguro, multiplataforma)
 * e diálogo JavaFX nativo (sem Swing).
 */
public class Launcher {

    private static Process backendProcess;

    public static void main(String[] args) {
        if (ApiConfig.isLocal() && !isBackendRodando()) {
            iniciarBackend();
        }

        Application.launch(HelloApplication.class, args);
    }

    private static boolean isBackendRodando() {
        URI apiUri = ApiConfig.uri();
        int port = apiUri.getPort();
        if (port == -1) {
            port = "https".equalsIgnoreCase(apiUri.getScheme()) ? 443 : 80;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(apiUri.getHost(), port), 1500);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static void iniciarBackend() {
        try {
            File currentDir = new File(Launcher.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile();
            File backendJar = new File(currentDir, "backend.jar");

            if (!backendJar.exists()) {
                File parentDir = currentDir.getParentFile();
                if (parentDir != null && new File(parentDir, "backend.jar").exists()) {
                    backendJar = new File(parentDir, "backend.jar");
                } else if (new File(currentDir, "app/backend.jar").exists()) {
                    backendJar = new File(currentDir, "app/backend.jar");
                }
            }

            if (backendJar.exists()) {
                // Carrega credenciais do Preferences API (seguro, não texto plano)
                String dbUrl = getDbPreference("url", "");
                String dbUsername = getDbPreference("username", "");
                String dbPassword = getDbPreference("password", "");

                // Se não configurado, mostra diálogo
                if (dbUrl.isEmpty() || dbUsername.isEmpty()) {
                    String[] resultado = mostrarDialogoConfiguracao(dbUrl, dbUsername, dbPassword);
                    if (resultado != null) {
                        dbUrl = resultado[0];
                        dbUsername = resultado[1];
                        dbPassword = resultado[2];
                        // Salva no Preferences API
                        setDbPreference("url", dbUrl);
                        setDbPreference("username", dbUsername);
                        setDbPreference("password", dbPassword);
                    }
                }

                // Descobre o executável java correto (bundled runtime ou sistema)
                String javaExec = "java";
                File appDir = backendJar.getParentFile();
                File appParent = appDir.getParentFile();
                if (appParent != null && new File(appParent, "runtime/bin/java.exe").exists()) {
                    javaExec = new File(appParent, "runtime/bin/java.exe").getAbsolutePath();
                } else if (new File(appDir, "runtime/bin/java.exe").exists()) {
                    javaExec = new File(appDir, "runtime/bin/java.exe").getAbsolutePath();
                }

                System.out.println("Iniciando backend: " + backendJar.getAbsolutePath());
                ProcessBuilder pb = new ProcessBuilder(
                    javaExec,
                    "-DDB_URL=" + dbUrl,
                    "-DDB_USERNAME=" + dbUsername,
                    "-DDB_PASSWORD=" + dbPassword,
                    "-jar", backendJar.getAbsolutePath()
                );
                pb.directory(appDir);
                pb.redirectErrorStream(true);
                backendProcess = pb.start();

                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    if (backendProcess != null && backendProcess.isAlive()) {
                        backendProcess.destroy();
                    }
                }));

                // Aguarda o backend estar pronto (até 30 segundos)
                System.out.println("Aguardando backend iniciar...");
                for (int i = 0; i < 60; i++) {
                    if (isBackendRodando()) {
                        System.out.println("Backend iniciado com sucesso!");
                        break;
                    }
                    Thread.sleep(500);
                }
            } else {
                System.out.println("Aviso: backend.jar nao encontrado em " + currentDir.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Erro ao iniciar backend: " + e.getMessage());
        }
    }

    // ==== Preferences API ====

    private static Preferences getPrefs() {
        return Preferences.userNodeForPackage(Launcher.class);
    }

    private static String getDbPreference(String key, String defaultValue) {
        return getPrefs().get("db." + key, defaultValue);
    }

    private static void setDbPreference(String key, String value) {
        getPrefs().put("db." + key, value);
    }

    // ==== Diálogo JavaFX ====

    /**
     * Exibe um diálogo JavaFX nativo para configurar conexão com banco.
     * Retorna {url, username, password} ou null se cancelado.
     */
    private static String[] mostrarDialogoConfiguracao(String url, String user, String pass) {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Lidy Variedades — Configuração do Banco de Dados");
        dialog.setHeaderText("Primeira execução — configure a conexão com o banco de dados.\nEsta configuração será salva e não será pedida novamente.");

        ButtonType okButtonType = new ButtonType("Conectar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField txtUrl = new TextField(url.isEmpty() ? "jdbc:postgresql://HOST:5432/NOME_DO_BANCO" : url);
        txtUrl.setPromptText("jdbc:postgresql://HOST:5432/NOME_DO_BANCO");
        txtUrl.setPrefWidth(350);

        TextField txtUser = new TextField(user);
        txtUser.setPromptText("Usuário do banco");
        txtUser.setPrefWidth(250);

        PasswordField txtPass = new PasswordField();
        txtPass.setText(pass);
        txtPass.setPromptText("Senha do banco");
        txtPass.setPrefWidth(250);

        grid.add(new Label("URL de Conexão:"), 0, 0);
        grid.add(txtUrl, 1, 0);
        grid.add(new Label("Usuário:"), 0, 1);
        grid.add(txtUser, 1, 1);
        grid.add(new Label("Senha:"), 0, 2);
        grid.add(txtPass, 1, 2);

        dialog.getDialogPane().setContent(grid);

        // Validação: habilita OK apenas se campos obrigatórios preenchidos
        txtUrl.textProperty().addListener((obs, old, val) -> validarCampos(dialog, okButtonType, txtUrl, txtUser));
        txtUser.textProperty().addListener((obs, old, val) -> validarCampos(dialog, okButtonType, txtUrl, txtUser));
        validarCampos(dialog, okButtonType, txtUrl, txtUser);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return new String[]{
                    txtUrl.getText().trim(),
                    txtUser.getText().trim(),
                    txtPass.getText().trim()
                };
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private static void validarCampos(Dialog<?> dialog, ButtonType okButtonType, TextField txtUrl, TextField txtUser) {
        Button okButton = (Button) dialog.getDialogPane().lookupButton(okButtonType);
        if (okButton != null) {
            okButton.setDisable(txtUrl.getText().trim().isEmpty() || txtUser.getText().trim().isEmpty());
        }
    }
}