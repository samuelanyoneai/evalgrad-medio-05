import java.util.ArrayList;
import java.util.List;

public class ProductoRepository {
    private static final String ARCHIVO = "productos.txt";
    private List<Producto> productos = new ArrayList<>();
    private int siguienteId = 1;

    public ProductoRepository() {
    }

    public List<Producto> listar() {
        return productos;
    }

    public Producto obtenerPorId(int id) {
        for (Producto p : productos) {
            if (p.getId() == id) return p;
        }
        throw new RuntimeException("No existe un producto con id " + id);
    }

    public Producto crear(String nombre, double precio, int cantidad) {
        if (nombre == null || nombre.isBlank() || precio < 0 || cantidad < 0) {
            throw new RuntimeException("Nombre, precio y cantidad deben ser validos");
        }
        boolean duplicado = productos.stream().anyMatch(p -> p.getNombre().equalsIgnoreCase(nombre));
        if (duplicado) {
            throw new RuntimeException("Ya existe un producto con ese nombre");
        }
        Producto nuevo = new Producto(siguienteId++, nombre, precio, cantidad);
        productos.add(nuevo);
        return nuevo;
    }

    public Producto actualizar(int id, String nombre, double precio, int cantidad) {
        Producto p = obtenerPorId(id);
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setCantidad(cantidad);
        return p;
    }

    public void eliminar(int id) {
        Producto p = obtenerPorId(id);
        productos.remove(p);
    }
}
