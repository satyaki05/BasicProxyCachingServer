import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class HttpServer {

    static HashMap<String, CacheEntry> cache = new HashMap<>();

    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(8000);
            System.out.println("Proxy server running at port 8000");

            ExecutorService threadPool = Executors.newFixedThreadPool(10);

            while (true) {
                Socket client = server.accept();
                threadPool.submit(() -> handleClient(client));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void handleClient(Socket client) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
            OutputStream clientOut = client.getOutputStream();

            String requestLine = reader.readLine();
            System.out.println("[" + Thread.currentThread().getName() + "] Request: " + requestLine);

            if (requestLine == null) {
                client.close();
                return;
            }

            String line;
            while ((line = reader.readLine()) != null && !line.isEmpty()) {
                System.out.println(line);
            }

            String[] parts = requestLine.split(" ");
            String fullUrl = parts[1];

            URL url = new URL(fullUrl);
            String host = url.getHost();
            int port = url.getPort() == -1 ? 80 : url.getPort();
            String path = url.getFile().isEmpty() ? "/" : url.getFile();

           byte[] response;

            synchronized (cache) {

                if (cache.containsKey(fullUrl)&&!cache.get(fullUrl).isExpired()) {
                    ProxyLogger.log("CACHE HIT    ", fullUrl);
                    response = cache.get(fullUrl).response;
                } else {
                  if(cache.containsKey(fullUrl)){
                  ProxyLogger.log("CACHE EXPIRED", fullUrl);
                  cache.remove(fullUrl);
                  }else{
                    ProxyLogger.log("CACHE MISS   ", fullUrl);
                  }
                    Socket originSocket = new Socket(host, port);
                    PrintWriter originWriter = new PrintWriter(new OutputStreamWriter(originSocket.getOutputStream()));
                    InputStream originIn = originSocket.getInputStream();

                    originWriter.print("GET " + path + " HTTP/1.0\r\n");
                    originWriter.print("Host: " + host + "\r\n");
                    originWriter.print("\r\n");
                    originWriter.flush();

                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    byte[] chunk = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = originIn.read(chunk)) != -1) {
                        buffer.write(chunk, 0, bytesRead);
                    }
                    response = buffer.toByteArray();

                    cache.put(fullUrl, new CacheEntry(response));
ProxyLogger.log("CACHED       ", fullUrl);
                    originSocket.close();
                }
            }

            clientOut.write(response);
            clientOut.flush();
            client.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}