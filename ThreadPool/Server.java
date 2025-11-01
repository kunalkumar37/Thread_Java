package ThreadPool;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Server {

    public final ExecutorService threadPool;
    public Server(int poolSize){
        this.threadPool=Executors.newFixedThreadPool(poolSize);

    }

    public void handleClient(Socket clientSocket){
        try(PrintWriter toSocket = new PrintWriter(clientSocket.getOutputStream(), true)){
            toSocket.println("Hello from server " + clientSocket.getInetAddress());

        }catch(IOException e){
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {    
        int port = 8010;
        int poolSize = 10;
        Server server = new Server(poolSize);
        
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.setSoTimeout(70000);
            System.out.println("Server is listening on port " + port);
            
            while (!Thread.interrupted()) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    server.threadPool.execute(() -> server.handleClient(clientSocket));
                } catch (IOException e) {
                    if (!Thread.interrupted()) {
                        e.printStackTrace();
                    }
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            server.threadPool.shutdown();
            try {
                if (!server.threadPool.awaitTermination(60, TimeUnit.SECONDS)) {
                    server.threadPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                server.threadPool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}