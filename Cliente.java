import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Cliente {
    
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("               CLIENTE TCP - COMUNICAÇÃO FLUIDA");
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
        
        try {
            System.out.println("\n[CLIENTE TCP] Conectando a " + HOST + ":" + PORT + "...\n");
            
            Socket socket = new Socket(HOST, PORT);
            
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
                
                // COMUNICAÇÃO FLUIDA
                System.out.println("============================================================");
                System.out.println("                   FASE DE COMUNICAÇÃO");
                System.out.println("============================================================");
                System.out.println("[CLIENTE TCP] Digite suas mensagens (digite 'sair' para encerrar)\n");
                
                boolean continuar = true;
                
                while (continuar) {
                    System.out.print("[CLIENTE TCP] Mensagem: ");
                    String mensagemUsuario = scanner.nextLine();
                    
                    if (mensagemUsuario.equalsIgnoreCase("sair") || 
                        mensagemUsuario.equalsIgnoreCase("exit")) {
                        continuar = false;
                        
                        // ENCERRAMENTO
                        System.out.println("\n============================================================");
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
                        
                    } else {
                        // Enviar mensagem
                        System.out.println("[CLIENTE TCP] → Enviando: '" + mensagemUsuario + "'");
                        out.println(mensagemUsuario);
                        
                        // Receber resposta do servidor
                        String resposta = in.readLine();
                        System.out.println("[CLIENTE TCP] ← Resposta: '" + resposta + "'\n");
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