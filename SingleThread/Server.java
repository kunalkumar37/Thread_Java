import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;


public class Server {

    // run() may throw IOException when creating the ServerSocket
    public void run() throws IOException {
        int port = 8010;

        // Create the server socket once and keep it open for the accept loop
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.setSoTimeout(10000);
            System.out.println("Server is listening on port " + port);

            while (true) {
                try {
                    Socket acceptedConnection = serverSocket.accept();
                    System.out.println("Connection accepted from client " + acceptedConnection.getRemoteSocketAddress());

                    // Use PrintWriter with autoFlush=true and close the socket when done
                    try (PrintWriter toClient = new PrintWriter(acceptedConnection.getOutputStream(), true)) {
                        toClient.println("Hello from server");
                    } finally {
                        // Ensure the connection socket is closed
                        try {
                            acceptedConnection.close();
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                    }

                } catch (IOException e) {
                    // Handle per-connection I/O errors without shutting down the server
                    e.printStackTrace();
                }
            }
        }
    }
    public static void main(String[] args) {
        Server server=new Server();
        try{
            server.run();
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}
