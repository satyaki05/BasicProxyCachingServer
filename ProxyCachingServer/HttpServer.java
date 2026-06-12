import java.net.*;
import java.io.*;
import java.util.*;
public class HttpServer{
    static HashMap<String, byte[]> cache=new HashMap<>();
    public static void main(String[] args){
        try{
        ServerSocket server=new ServerSocket(8000);
        System.out.println("Proxy Server running at port 8000");
        while(true){
        final Socket client=server.accept();//accepts a request
        BufferedReader reader=new BufferedReader(new InputStreamReader(client.getInputStream()));
        OutputStream clientOut=client.getOutputStream();
        // PrintWriter writer=new PrintWriter(new OutputStreamWriter(client.getOutputStream()));
        String requestLine = reader.readLine();
                System.out.println("Request line: " + requestLine);
                if(requestLine==null){
                    client.close();
                    continue;
                }
                StringBuilder headers=new StringBuilder();
        // Read and print the HTTP request
        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
        System.out.println(line);
              }
              String[] parts=requestLine.split(" ");
              String fullUrl=parts[1];
              URL url=new URL(fullUrl);
              String host=url.getHost();
              int port=url.getPort()==-1?80:url.getPort();
              String path=url.getFile().isEmpty()?"/":url.getFile();
              byte[] response;
              if(cache.containsKey(fullUrl)){
                System.out.println("Cache Hit- returning stored response for: "+fullUrl);
                response=cache.get(fullUrl);
              }else{
                System.out.println("Cache Miss -fetching from the server: "+ fullUrl);
              
              Socket originSocket=new Socket(host,port);
              PrintWriter originWriter=new PrintWriter(new OutputStreamWriter(originSocket.getOutputStream()));
              InputStream originIn = originSocket.getInputStream();
              originWriter.print("GET " + path + " HTTP/1.0\r\n");
                originWriter.print("Host: " + host + "\r\n");
                originWriter.print("\r\n");
                originWriter.flush();
                ByteArrayOutputStream buffer=new ByteArrayOutputStream();
                byte[] chunk = new byte[4096];
                int bytesRead;
                while((bytesRead=originIn.read(chunk))!=-1){
                    buffer.write(chunk,0,bytesRead);
                }
                response=buffer.toByteArray();
                cache.put(fullUrl, response);
                System.out.println("Stored in cache: "+ fullUrl);
                originSocket.close();
              }
                clientOut.write(response);
                clientOut.flush();
                client.close();
               
          }
        }catch(IOException e){
            e.printStackTrace();
        }
    }
}