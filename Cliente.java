import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Cliente {
    
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("           CLIENTE TCP - BENCHMARK DE PERFORMANCE");
        System.out.println("============================================================");
        
        Scanner scanner = new Scanner(System.in);
        
        System.out.print("\n[CLIENTE TCP] Digite o IP do servidor: ");
        String HOST = scanner.nextLine().trim();
        
        System.out.print("[CLIENTE TCP] Digite a porta do servidor: ");
        int PORT = 0;
        
        try {
            PORT = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[CLIENTE TCP] ❌ Porta inválida!");
            scanner.close();
            return;
        }
        
        System.out.print("[CLIENTE TCP] Quantas mensagens enviar? (100, 200, 500, 1000): ");
        int numMensagens = 0;
        
        try {
            numMensagens = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[CLIENTE TCP] ❌ Número inválido!");
            scanner.close();
            return;
        }
        
        try {
            System.out.println("\n[CLIENTE TCP] Conectando a " + HOST + ":" + PORT + "...\n");
            
            Socket socket = new Socket(HOST, PORT);
            socket.setSoTimeout(5000);
            
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            
            // THREE-WAY HANDSHAKE
            System.out.println("============================================================");
            System.out.println("                   THREE-WAY HANDSHAKE");
            System.out.println("============================================================");
            
            out.println("SYN");
            System.out.println("[CLIENTE TCP] → SYN");
            
            String mensagem = in.readLine();
            if ("SYN-ACK".equals(mensagem)) {
                System.out.println("[CLIENTE TCP] ← SYN-ACK");
                out.println("ACK");
                System.out.println("[CLIENTE TCP] → ACK");
                System.out.println("[CLIENTE TCP] ✓ Conexão estabelecida\n");
                
                // BENCHMARK
                System.out.println("============================================================");
                System.out.println("         INICIANDO BENCHMARK - " + numMensagens + " MENSAGENS");
                System.out.println("============================================================\n");
                
                long tempoInicio = System.currentTimeMillis();
                int mensagensEnviadas = 0;
                int respostasRecebidas = 0;
                
                // Enviar mensagens
                for (int i = 1; i <= numMensagens; i++) {
                    String msg = "MSG" + i;
                    out.println(msg);
                    mensagensEnviadas++;
                    
                    // Receber ACK
                    String resposta = in.readLine();
                    if (resposta != null && resposta.startsWith("ACK-")) {
                        respostasRecebidas++;
                    }
                    
                    if (i % 100 == 0) {
                        System.out.println("[CLIENTE TCP] Progresso: " + i + "/" + numMensagens);
                    }
                }
                
                long tempoFim = System.currentTimeMillis();
                long tempoTotal = tempoFim - tempoInicio;
                
                // ESTATÍSTICAS PADRONIZADAS
                System.out.println("\n╔════════════════════════════════════════════════════════════╗");
                System.out.println("║          📊 RESULTADOS DO BENCHMARK - TCP                  ║");
                System.out.println("╠════════════════════════════════════════════════════════════╣");
                System.out.println("║ PROTOCOLO: TCP (Transmission Control Protocol)            ║");
                System.out.println("╠════════════════════════════════════════════════════════════╣");
                System.out.println("║ ENVIO DE MENSAGENS:                                        ║");
                System.out.println("║   • Total enviadas:       " + String.format("%-6d", mensagensEnviadas) + " mensagens              ║");
                System.out.println("║   • Total recebidas (ACK):" + String.format("%-6d", respostasRecebidas) + " mensagens              ║");
                System.out.println("║   • Mensagens perdidas:   " + String.format("%-6d", (mensagensEnviadas - respostasRecebidas)) + " mensagens              ║");
                System.out.println("║   • Taxa de perda:        " + String.format("%6.2f", (mensagensEnviadas - respostasRecebidas) * 100.0 / mensagensEnviadas) + " %                      ║");
                System.out.println("╠════════════════════════════════════════════════════════════╣");
                System.out.println("║ PERFORMANCE:                                               ║");
                System.out.println("║   • Tempo total:          " + String.format("%-6d", tempoTotal) + " ms                       ║");
                System.out.println("║   • Tempo médio/msg:      " + String.format("%6.2f", (double)tempoTotal / mensagensEnviadas) + " ms                       ║");
                System.out.println("║   • Throughput:           " + String.format("%6.2f", mensagensEnviadas * 1000.0 / tempoTotal) + " msgs/s                   ║");
                System.out.println("╠════════════════════════════════════════════════════════════╣");
                System.out.println("║ CARACTERÍSTICAS DO TCP:                                    ║");
                System.out.println("║   ✓ Conexão orientada (handshake)                         ║");
                System.out.println("║   ✓ Entrega garantida (100% confiável)                    ║");
                System.out.println("║   ✓ Ordem mantida                                          ║");
                System.out.println("║   ✓ Controle de fluxo e congestionamento                  ║");
                System.out.println("║   • Overhead adicional por confirmações                   ║");
                System.out.println("╚════════════════════════════════════════════════════════════╝\n");
                
                // ENCERRAMENTO
                System.out.println("============================================================");
                System.out.println("                   FOUR-WAY HANDSHAKE");
                System.out.println("============================================================");
                
                out.println("FIN");
                System.out.println("[CLIENTE TCP] → FIN");
                
                mensagem = in.readLine();
                if ("ACK".equals(mensagem)) {
                    System.out.println("[CLIENTE TCP] ← ACK");
                    
                    mensagem = in.readLine();
                    if ("FIN".equals(mensagem)) {
                        System.out.println("[CLIENTE TCP] ← FIN");
                        out.println("ACK");
                        System.out.println("[CLIENTE TCP] → ACK");
                        System.out.println("[CLIENTE TCP] ✓ Conexão encerrada\n");
                    }
                }
            }
            
            scanner.close();
            socket.close();
            
        } catch (IOException e) {
            System.err.println("[CLIENTE TCP] Erro: " + e.getMessage());
            e.printStackTrace();
        }
    }
}