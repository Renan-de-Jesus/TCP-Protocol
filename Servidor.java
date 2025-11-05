import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Servidor {
    private static final int PORT = 65432;
    private static AtomicInteger clienteCount = new AtomicInteger(0);
    private static AtomicInteger clientesAtivos = new AtomicInteger(0);
    
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("          SERVIDOR TCP MULTITHREAD - COMUNICAÇÃO FLUIDA");
        System.out.println("============================================================");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("\n[SERVIDOR TCP] Aguardando conexões na porta " + PORT + "...");
            System.out.println("[SERVIDOR TCP] Modo: MÚLTIPLOS CLIENTES SIMULTÂNEOS\n");
            
            // Loop infinito para aceitar múltiplos clientes
            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    int clientId = clienteCount.incrementAndGet();
                    clientesAtivos.incrementAndGet();
                    
                    System.out.println("\n[SERVIDOR TCP] ═══════════════════════════════════════");
                    System.out.println("[SERVIDOR TCP] Novo cliente conectado!");
                    System.out.println("[SERVIDOR TCP] Cliente ID: " + clientId);
                    System.out.println("[SERVIDOR TCP] Endereço: " + clientSocket.getInetAddress());
                    System.out.println("[SERVIDOR TCP] Clientes ativos: " + clientesAtivos.get());
                    System.out.println("[SERVIDOR TCP] ═══════════════════════════════════════\n");
                    
                    // Criar nova thread para cada cliente
                    ClienteHandler handler = new ClienteHandler(clientSocket, clientId);
                    Thread thread = new Thread(handler);
                    thread.start();
                    
                } catch (IOException e) {
                    System.err.println("[SERVIDOR TCP] Erro ao aceitar cliente: " + e.getMessage());
                }
            }
            
        } catch (IOException e) {
            System.err.println("[SERVIDOR TCP] Erro fatal no servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Classe interna para gerenciar cada cliente em uma thread separada
    static class ClienteHandler implements Runnable {
        private Socket clientSocket;
        private int clientId;
        
        public ClienteHandler(Socket socket, int id) {
            this.clientSocket = socket;
            this.clientId = id;
        }
        
        @Override
        public void run() {
            String clientTag = "[CLIENTE-" + clientId + "]";
            
            try (
                BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
                );
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            ) {
                
                // THREE-WAY HANDSHAKE
                System.out.println(clientTag + " ============================================================");
                System.out.println(clientTag + " THREE-WAY HANDSHAKE");
                System.out.println(clientTag + " ============================================================");
                
                String mensagem = in.readLine();
                if ("SYN".equals(mensagem)) {
                    System.out.println(clientTag + " ← SYN");
                    out.println("SYN-ACK");
                    System.out.println(clientTag + " → SYN-ACK");
                    
                    mensagem = in.readLine();
                    if ("ACK".equals(mensagem)) {
                        System.out.println(clientTag + " ← ACK");
                        System.out.println(clientTag + " ✓ Conexão estabelecida\n");
                        
                        // COMUNICAÇÃO FLUIDA
                        System.out.println(clientTag + " ============================================================");
                        System.out.println(clientTag + " FASE DE COMUNICAÇÃO");
                        System.out.println(clientTag + " ============================================================");
                        System.out.println(clientTag + " Aguardando mensagens...\n");
                        
                        boolean continuar = true;
                        while (continuar) {
                            String msg = in.readLine();
                            
                            if (msg == null || "FIN".equals(msg)) {
                                continuar = false;
                                
                                // ENCERRAMENTO
                                System.out.println("\n" + clientTag + " ============================================================");
                                System.out.println(clientTag + " FOUR-WAY HANDSHAKE");
                                System.out.println(clientTag + " ============================================================");
                                System.out.println(clientTag + " ← FIN");
                                out.println("ACK");
                                System.out.println(clientTag + " → ACK");
                                out.println("FIN");
                                System.out.println(clientTag + " → FIN");
                                
                                mensagem = in.readLine();
                                if ("ACK".equals(mensagem)) {
                                    System.out.println(clientTag + " ← ACK");
                                    System.out.println(clientTag + " ✓ Conexão encerrada\n");
                                }
                                
                            } else {
                                // Processar mensagem normal
                                System.out.println(clientTag + " ← Mensagem: '" + msg + "'");
                                
                                // Responder ao cliente
                                String resposta = "Mensagem recebida: " + msg;
                                System.out.println(clientTag + " → Resposta: '" + resposta + "'\n");
                                out.println(resposta);
                            }
                        }
                    }
                }
                
                clientSocket.close();
                int ativos = clientesAtivos.decrementAndGet();
                
                System.out.println(clientTag + " ═══════════════════════════════════════");
                System.out.println(clientTag + " Cliente desconectado");
                System.out.println(clientTag + " Clientes ainda ativos: " + ativos);
                System.out.println(clientTag + " ═══════════════════════════════════════\n");
                
            } catch (IOException e) {
                System.err.println(clientTag + " Erro: " + e.getMessage());
                clientesAtivos.decrementAndGet();
            }
        }
    }
}