import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ProductoHandler implements HttpHandler {
    private ProductoRepository repo = new ProductoRepository();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String metodo = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        try {
            switch (metodo) {
                case "GET":
                    manejarGet(exchange, path);
                    break;
                case "POST":
                    manejarPost(exchange);
                    break;
                case "PUT":
                    manejarPut(exchange, path);
                    break;
                case "DELETE":
                    manejarDelete(exchange, path);
                    break;
                default:
                    responder(exchange, 405, "Metodo no soportado");
            }
        } catch (Exception e) {
            responder(exchange, 500, "Error interno: " + e.getMessage());
        }
    }

    private void manejarGet(HttpExchange exchange, String path) throws IOException {
        String[] partes = path.split("/");
        if (partes.length <= 2) {
            StringBuilder sb = new StringBuilder();
            for (Producto p : repo.listar()) sb.append(p.toString()).append("\n");
            responder(exchange, 200, sb.toString());
        } else {
            int id = Integer.parseInt(partes[2]);
            Producto p = repo.obtenerPorId(id);
            responder(exchange, 200, p.toString());
        }
    }

    private void manejarPost(HttpExchange exchange) throws IOException {
        Map<String, String> datos = leerCuerpo(exchange);
        Producto p = repo.crear(
            datos.get("nombre"),
            Double.parseDouble(datos.getOrDefault("precio", "-1")),
            Integer.parseInt(datos.getOrDefault("cantidad", "-1"))
        );
        responder(exchange, 201, p.toString());
    }

    private void manejarPut(HttpExchange exchange, String path) throws java.io.IOException {
        int id = Integer.parseInt(path.split("/")[2]);
        java.util.Map<String, String> datos = leerCuerpo(exchange);
        Producto p = repo.actualizar(
            id,
            datos.get("nombre"),
            Double.parseDouble(datos.getOrDefault("precio", "-1")),
            Integer.parseInt(datos.getOrDefault("cantidad", "-1"))
        );
        responder(exchange, 200, p.toString());
    }

    private void manejarDelete(HttpExchange exchange, String path) throws java.io.IOException {
        int id = Integer.parseInt(path.split("/")[2]);
        repo.eliminar(id);
        responder(exchange, 200, "Producto eliminado");
    }

    private Map<String, String> leerCuerpo(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String cuerpo = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> datos = new HashMap<>();
        for (String par : cuerpo.split("&")) {
            String[] kv = par.split("=");
            if (kv.length == 2) {
                datos.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8), URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return datos;
    }

    private void responder(HttpExchange exchange, int codigo, String mensaje) throws IOException {
        byte[] bytes = mensaje.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(codigo, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}
