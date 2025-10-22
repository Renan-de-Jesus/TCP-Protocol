import java.io.*;
import java.net.*;

public class Servidor {
    private static final int PORT = 65432;
    
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("SERVIDOR TCP - BENCHMARK DE PERFORMANCE");
        System.out.println("============================================================");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("\n[SERVIDOR TCP] Aguardando conexões na porta " + PORT + "...\n");
            
            Socket clientSocket = serverSocket.accept();
            System.out.println("[SERVIDOR TCP] Cliente conectado: " + clientSocket.getInetAddress());
            
            BufferedReader in = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream())
            );
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            
            // THREE-WAY HANDSHAKE
            System.out.println("\n============================================================");
            System.out.println("THREE-WAY HANDSHAKE");
            System.out.println("============================================================");
            
            String mensagem = in.readLine();
            if ("SYN".equals(mensagem)) {
                System.out.println("[SERVIDOR TCP] ← SYN");
                out.println("SYN-ACK");
                System.out.println("[SERVIDOR TCP] → SYN-ACK");
                
                mensagem = in.readLine();
                if ("ACK".equals(mensagem)) {
                    System.out.println("[SERVIDOR TCP] ← ACK");
                    System.out.println("[SERVIDOR TCP] ✓ Conexão estabelecida\n");
                    
                    // BENCHMARK
                    System.out.println("============================================================");
                    System.out.println("INICIANDO BENCHMARK");
                    System.out.println("============================================================\n");
                    
                    int mensagensRecebidas = 0;
                    long tempoInicio = System.currentTimeMillis();
                    
                    boolean continuar = true;
                    while (continuar) {
                        String msg = in.readLine();
                        
                        if (msg == null || "FIN".equals(msg)) {
                            continuar = false;
                            
                            long tempoFim = System.currentTimeMillis();
                            long tempoTotal = tempoFim - tempoInicio;
                            
                            System.out.println("\n[SERVIDOR TCP] ═══════════════════════════════════════");
                            System.out.println("[SERVIDOR TCP] 📊 ESTATÍSTICAS DO BENCHMARK");
                            System.out.println("[SERVIDOR TCP] ═══════════════════════════════════════");
                            System.out.println("[SERVIDOR TCP] Total de mensagens: " + mensagensRecebidas);
                            System.out.println("[SERVIDOR TCP] Tempo total: " + tempoTotal + " ms");
                            System.out.println("[SERVIDOR TCP] Tempo médio: " + 
                                             (mensagensRecebidas > 0 ? (double)tempoTotal/mensagensRecebidas : 0) + " ms/msg");
                            System.out.println("[SERVIDOR TCP] Perdas: 0 (TCP garante entrega)");
                            System.out.println("[SERVIDOR TCP] Taxa de perda: 0.00%");
                            System.out.println("[SERVIDOR TCP] ═══════════════════════════════════════\n");
                            
                            // ENCERRAMENTO
                            System.out.println("============================================================");
                            System.out.println("FOUR-WAY HANDSHAKE");
                            System.out.println("============================================================");
                            System.out.println("[SERVIDOR TCP] ← FIN");
                            out.println("ACK");
                            System.out.println("[SERVIDOR TCP] → ACK");
                            out.println("FIN");
                            System.out.println("[SERVIDOR TCP] → FIN");
                            
                            mensagem = in.readLine();
                            if ("ACK".equals(mensagem)) {
                                System.out.println("[SERVIDOR TCP] ← ACK");
                                System.out.println("[SERVIDOR TCP] ✓ Conexão encerrada\n");
                            }
                        } else if (msg.startsWith("MSG")) {
                            mensagensRecebidas++;
                            
                            if (mensagensRecebidas % 100 == 0) {
                                System.out.println("[SERVIDOR TCP] Recebidas: " + mensagensRecebidas + " mensagens");
                            }
                            
                            // Responder com ACK
                            out.println("ACK-" + msg);
                        }
                    }
                }
            }
            
            clientSocket.close();
            
        } catch (IOException e) {
            System.err.println("[SERVIDOR TCP] Erro: " + e.getMessage());
            e.printStackTrace();
        }
    }
}