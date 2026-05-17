import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Inventario {
    private List<Producto> productos = new ArrayList<>();
    private double presupuestoDisponible;

    // Presupuesto maximo con el que inicia el inventario.
    // Al agregar productos ese valor se va descontando del presupuesto disponible.
    // Si el costo total de un producto nuevo supera lo que queda, no se puede agregar.
    private static double PRESUPUESTO_MAXIMO = 10000.0;

    private Scanner sc;

    // DateTimeFormatter le dice al programa en que formato leer e imprimir las fechas.
    // Con "dd/MM/yyyy" significa: dia/mes/anio  (ejemplo: 25/12/2025).
    // Sin esto Java no sabria interpretar "25/12/2025" como una fecha valida.
    private DateTimeFormatter dateFormatter;

    public Inventario() {
        this.presupuestoDisponible = PRESUPUESTO_MAXIMO;
        this.sc = new Scanner(System.in);
        this.dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    }

    public int menu() {
        System.out.println("\n----------------------------------------");
        System.out.println("MENU PRINCIPAL");
        System.out.println("----------------------------------------");
        System.out.println("1. Agregar producto");
        System.out.println("2. Gestionar producto");
        System.out.println("3. Ver inventario");
        System.out.println("4. Buscar producto");
        System.out.println("5. Ver estadisticas");
        System.out.println("6. Eliminar producto");
        System.out.println("7. Actualizar producto");
        int opc;
        while (true) {
            System.out.print(">>");
            opc = leerEntero();
            if (opc >= 1 && opc <= 7) break;
            System.out.println("Seleccione una opcion entre 1 y 7.");
        }
        return opc;
    }

    public int tipoProducto() {
        int opc;
        while (true) {
            System.out.println("Seleccione una opcion");
            System.out.println("1. Producto Perecedero (Alimentos)");
            System.out.println("2. Producto No Perecedero (Otros)");
            System.out.println("0. Cancelar");
            System.out.print(">>");
            opc = leerEntero();
            if (opc == 0 || opc == 1 || opc == 2) break;
            System.out.println("Ingrese 0, 1 o 2.");
        }
        return opc;
    }

    public int continuar() {
        int opc;
        while (true) {
            System.out.println("Quiere seleccionar otra opcion 1. Si / 2. No");
            System.out.print(">>");
            opc = leerEntero();
            if (opc == 1 || opc == 2) break;
            System.out.println("Ingrese 1 para Si o 2 para No.");
        }
        return opc;
    }

    // Muestra la lista de productos numerada desde 1 y la opcion 0 para cancelar.
    // Retorna el producto elegido, o null si el usuario cancela con 0.
    private Producto seleccionarProducto() {
        if (productos.size() == 0) {
            System.out.println("No hay productos registrados en el inventario.");
            return null;
        }
        System.out.println("\nProductos disponibles:");
        System.out.println("------------------------------------------------------------");
        for (int i = 0; i < productos.size(); i++) {
            Producto p = productos.get(i);
            System.out.println((i + 1) + ". [" + p.getCodigo() + "] " + p.getNombre()
                    + " | Precio: $" + String.format("%.2f", p.getPrecio())
                    + " | Cantidad: " + p.getCantidad()
                    + " | Estado: " + p.obtenerEstado());
        }
        System.out.println("0. Cancelar");
        System.out.println("------------------------------------------------------------");
        int indice;
        while (true) {
            System.out.print(">>");
            indice = leerEntero();
            if (indice == 0) return null;
            if (indice >= 1 && indice <= productos.size()) break;
            System.out.println("Seleccione un numero entre 1 y " + productos.size() + " o 0 para cancelar.");
        }
        return productos.get(indice - 1);
    }

    public void crearProducto() {
        int opc = tipoProducto();
        if (opc == 0) {
            System.out.println("Operacion cancelada.");
            return;
        }

        String codigo;
        do {
            System.out.print("Codigo: ");
            codigo = sc.nextLine().trim();
            if (codigo.equals("")) {
                System.out.println("El codigo no puede estar vacio.");
            } else if (buscarProductoPorCodigo(codigo) != null) {
                System.out.println("Ya existe un producto con ese codigo. Ingrese otro.");
                codigo = "";
            }
        } while (codigo.equals(""));

        String nombre;
        do {
            System.out.print("Nombre: ");
            nombre = sc.nextLine().trim();
            if (nombre.equals("")) System.out.println("El nombre no puede estar vacio.");
        } while (nombre.equals(""));

        double precio;
        while (true) {
            System.out.print("Precio unitario: $");
            precio = leerDouble();
            if (precio > 0) break;
            System.out.println("El precio debe ser mayor a 0.");
        }

        int cantidad;
        while (true) {
            System.out.print("Cantidad: ");
            cantidad = leerEntero();
            if (cantidad >= 0) break;
            System.out.println("La cantidad no puede ser negativa.");
        }

        System.out.println("Formato de fecha: dd/MM/yyyy  (ejemplo: 25/12/2025)");
        System.out.print("Fecha de ingreso: ");
        LocalDate fechaIngreso = leerFecha();

        if (opc == 1) {
            System.out.println("Formato de fecha: dd/MM/yyyy  (ejemplo: 25/12/2025)");
            System.out.print("Fecha de vencimiento: ");
            LocalDate fechaVencimiento = leerFecha();

            ProductoPerecedero perecedero = new ProductoPerecedero(codigo, nombre, precio, cantidad, fechaIngreso, fechaVencimiento);
            if (agregarProducto(perecedero)) {
                System.out.println("\nProducto agregado exitosamente:");
                System.out.println(perecedero);
            }
        } else {
            String categoria;
            boolean categoriaValida;
            do {
                System.out.print("Categoria (Electronica, Ropa, etc.): ");
                categoria = sc.nextLine().trim();
                categoriaValida = true;
                if (categoria.equals("")) {
                    System.out.println("La categoria no puede estar vacia.");
                    categoriaValida = false;
                } else {
                    // Verificar que solo tenga letras (a-z, A-Z) o espacios
                    for (int i = 0; i < categoria.length(); i++) {
                        char c = categoria.charAt(i);
                        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == ' ')) {
                            System.out.println("La categoria solo puede contener letras.");
                            categoriaValida = false;
                            break;
                        }
                    }
                }
            } while (!categoriaValida);

            boolean requiereMantenimiento = false;
            while (true) {
                System.out.print("Requiere mantenimiento? (s/n): ");
                String resp = sc.nextLine().trim().toLowerCase();
                if (resp.equals("s") || resp.equals("n")) {
                    requiereMantenimiento = resp.equals("s");
                    break;
                }
                System.out.println("Ingrese s para Si o n para No.");
            }

            ProductoNoPerecedero noPerecedero = new ProductoNoPerecedero(codigo, nombre, precio, cantidad, fechaIngreso, categoria, requiereMantenimiento);
            if (agregarProducto(noPerecedero)) {
                System.out.println("\nProducto agregado exitosamente:");
                System.out.println(noPerecedero);
            }
        }
    }

    public void gestionarProducto() {
        Producto producto = seleccionarProducto();
        if (producto == null) {
            System.out.println("Operacion cancelada.");
            return;
        }

        System.out.println("\n----------------------------------------");
        System.out.println("GESTIONAR: " + producto.getNombre());
        System.out.println("----------------------------------------");
        System.out.println("1. Aumentar cantidad");
        System.out.println("2. Disminuir cantidad");
        System.out.println("3. Cambiar precio");
        System.out.println("4. Ver detalles");
        System.out.println("0. Cancelar");
        int opcion;
        while (true) {
            System.out.print(">>");
            opcion = leerEntero();
            if (opcion >= 0 && opcion <= 4) break;
            System.out.println("Seleccione una opcion entre 0 y 4.");
        }

        if (opcion == 0) {
            System.out.println("Operacion cancelada.");
            return;
        }

        switch (opcion) {
            case 1:
                int aumento;
                while (true) {
                    System.out.print("Cantidad a aumentar: ");
                    aumento = leerEntero();
                    if (aumento > 0) break;
                    System.out.println("Debe ingresar un valor mayor a 0.");
                }
                producto.aumentarCantidad(aumento);
                System.out.println("Cantidad actualizada. Nueva cantidad: " + producto.getCantidad());
                break;
            case 2:
                int disminucion;
                while (true) {
                    System.out.print("Cantidad a disminuir: ");
                    disminucion = leerEntero();
                    if (disminucion > 0) break;
                    System.out.println("Debe ingresar un valor mayor a 0.");
                }
                producto.reducirCantidad(disminucion);
                System.out.println("Cantidad actualizada. Nueva cantidad: " + producto.getCantidad());
                break;
            case 3:
                double nuevoPrecio;
                while (true) {
                    System.out.print("Nuevo precio: $");
                    nuevoPrecio = leerDouble();
                    if (nuevoPrecio > 0) break;
                    System.out.println("El precio debe ser mayor a 0.");
                }
                producto.setPrecio(nuevoPrecio);
                System.out.println("Precio actualizado.");
                break;
            case 4:
                System.out.println("\n" + producto);
                break;
        }
    }

    public void verInventario() {
        System.out.println("\n----------------------------------------");
        System.out.println("VER INVENTARIO");
        System.out.println("----------------------------------------");
        System.out.println("1. Ver todos los productos");
        System.out.println("2. Ver solo perecederos");
        System.out.println("3. Ver solo no perecederos");
        System.out.println("0. Cancelar");
        int opcion;
        while (true) {
            System.out.print(">>");
            opcion = leerEntero();
            if (opcion >= 0 && opcion <= 3) break;
            System.out.println("Seleccione una opcion entre 0 y 3.");
        }

        if (opcion == 0) {
            System.out.println("Operacion cancelada.");
            return;
        }

        switch (opcion) {
            case 1:
                listarTodosProductos();
                break;
            case 2:
                listarProductosPerecederos();
                break;
            case 3:
                listarProductosNoPerecederos();
                break;
        }
    }

    public void buscar() {
        System.out.println("\n----------------------------------------");
        System.out.println("BUSCAR PRODUCTO");
        System.out.println("----------------------------------------");

        // Mostrar lista de productos como referencia antes de buscar
        if (productos.size() > 0) {
            System.out.println("Productos registrados:");
            System.out.println("------------------------------------------------------------");
            for (int i = 0; i < productos.size(); i++) {
                Producto p = productos.get(i);
                System.out.println("  " + (i + 1) + ". [" + p.getCodigo() + "] " + p.getNombre()
                        + " | Precio: $" + String.format("%.2f", p.getPrecio())
                        + " | Cantidad: " + p.getCantidad()
                        + " | Estado: " + p.obtenerEstado());
            }
            System.out.println("------------------------------------------------------------");
        } else {
            System.out.println("No hay productos registrados en el inventario.");
        }

        System.out.println("1. Buscar por codigo");
        System.out.println("2. Buscar por nombre");
        System.out.println("0. Cancelar");
        int opcion;
        while (true) {
            System.out.print(">>");
            opcion = leerEntero();
            if (opcion == 0 || opcion == 1 || opcion == 2) break;
            System.out.println("Seleccione 0, 1 o 2.");
        }

        if (opcion == 0) {
            System.out.println("Operacion cancelada.");
            return;
        }

        switch (opcion) {
            case 1:
                System.out.print("Ingrese el codigo: ");
                String codigo = sc.nextLine().trim();
                Producto prod1 = buscarProductoPorCodigo(codigo);
                if (prod1 != null) {
                    System.out.println("\nProducto encontrado:");
                    System.out.println(prod1);
                } else {
                    System.out.println("Producto no encontrado.");
                }
                break;
            case 2:
                System.out.print("Ingrese el nombre: ");
                String nombre = sc.nextLine().trim();
                Producto prod2 = buscarProductoPorNombre(nombre);
                if (prod2 != null) {
                    System.out.println("\nProducto encontrado:");
                    System.out.println(prod2);
                } else {
                    System.out.println("Producto no encontrado.");
                }
                break;
        }
    }

    public void eliminarProducto() {
        Producto producto = seleccionarProducto();
        if (producto == null) {
            System.out.println("Operacion cancelada.");
            return;
        }

        System.out.println("\nEsta seguro que desea eliminar el producto '" + producto.getNombre() + "'?");
        System.out.println("1. Si, eliminar");
        System.out.println("0. No, cancelar");
        int confirmar;
        while (true) {
            System.out.print(">>");
            confirmar = leerEntero();
            if (confirmar == 0 || confirmar == 1) break;
            System.out.println("Ingrese 1 para confirmar o 0 para cancelar.");
        }

        if (confirmar == 0) {
            System.out.println("Eliminacion cancelada.");
            return;
        }

        productos.remove(producto);
        presupuestoDisponible += producto.calcularValorTotal();
        System.out.println("Producto '" + producto.getNombre() + "' eliminado correctamente.");
    }

    public void actualizarProducto() {
        Producto producto = seleccionarProducto();
        if (producto == null) {
            System.out.println("Operacion cancelada.");
            return;
        }

        System.out.println("\n----------------------------------------");
        System.out.println("ACTUALIZAR: " + producto.getNombre());
        System.out.println("----------------------------------------");
        System.out.println("1. Actualizar nombre");
        System.out.println("2. Actualizar precio");
        System.out.println("3. Actualizar cantidad");
        System.out.println("0. Cancelar");
        int opcion;
        while (true) {
            System.out.print(">>");
            opcion = leerEntero();
            if (opcion >= 0 && opcion <= 3) break;
            System.out.println("Seleccione una opcion entre 0 y 3.");
        }

        if (opcion == 0) {
            System.out.println("Operacion cancelada.");
            return;
        }

        switch (opcion) {
            case 1:
                String nuevoNombre;
                do {
                    System.out.print("Nuevo nombre: ");
                    nuevoNombre = sc.nextLine().trim();
                    if (nuevoNombre.equals("")) System.out.println("El nombre no puede estar vacio.");
                } while (nuevoNombre.equals(""));
                producto.setNombre(nuevoNombre);
                System.out.println("Nombre actualizado.");
                break;
            case 2:
                double nuevoPrecio;
                while (true) {
                    System.out.print("Nuevo precio: $");
                    nuevoPrecio = leerDouble();
                    if (nuevoPrecio > 0) break;
                    System.out.println("El precio debe ser mayor a 0.");
                }
                producto.setPrecio(nuevoPrecio);
                System.out.println("Precio actualizado.");
                break;
            case 3:
                int nuevaCantidad;
                while (true) {
                    System.out.print("Nueva cantidad: ");
                    nuevaCantidad = leerEntero();
                    if (nuevaCantidad >= 0) break;
                    System.out.println("La cantidad no puede ser negativa.");
                }
                producto.setCantidad(nuevaCantidad);
                System.out.println("Cantidad actualizada.");
                break;
        }
    }

    public List<Producto> getProductos() { return productos; }
    public double getPresupuestoDisponible() { return presupuestoDisponible; }
    public void setPresupuestoDisponible(double p) { this.presupuestoDisponible = p; }

    public boolean agregarProducto(Producto producto) {
        if (producto.calcularValorTotal() > presupuestoDisponible) {
            System.out.println("Error: Presupuesto insuficiente.");
            return false;
        }
        productos.add(producto);
        presupuestoDisponible -= producto.calcularValorTotal();
        return true;
    }

    public Producto buscarProductoPorCodigo(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) return p;
        }
        return null;
    }

    public Producto buscarProductoPorNombre(String nombre) {
        for (Producto p : productos) {
            if (p.getNombre().equalsIgnoreCase(nombre)) return p;
        }
        return null;
    }

    public void listarTodosProductos() {
        if (productos.size() == 0) {
            System.out.println("El inventario esta vacio.");
            return;
        }
        System.out.println("\n============================================================");
        System.out.println("INVENTARIO COMPLETO");
        System.out.println("============================================================");
        for (int i = 0; i < productos.size(); i++) {
            System.out.println((i + 1) + ". " + productos.get(i));
        }
        System.out.println("============================================================");
        System.out.println("Presupuesto disponible: $" + String.format("%.2f", presupuestoDisponible));
        System.out.println("============================================================\n");
    }

    public void listarProductosPerecederos() {
        System.out.println("\n============================================================");
        System.out.println("PRODUCTOS PERECEDEROS");
        System.out.println("============================================================");
        boolean encontrado = false;
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i) instanceof ProductoPerecedero) {
                System.out.println((i + 1) + ". " + productos.get(i));
                encontrado = true;
            }
        }
        if (!encontrado) System.out.println("No hay productos perecederos en el inventario.");
        System.out.println("============================================================\n");
    }

    public void listarProductosNoPerecederos() {
        System.out.println("\n============================================================");
        System.out.println("PRODUCTOS NO PERECEDEROS");
        System.out.println("============================================================");
        boolean encontrado = false;
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i) instanceof ProductoNoPerecedero) {
                System.out.println((i + 1) + ". " + productos.get(i));
                encontrado = true;
            }
        }
        if (!encontrado) System.out.println("No hay productos no perecederos en el inventario.");
        System.out.println("============================================================\n");
    }

    public double calcularValorTotalInventario() {
        double total = 0;
        for (Producto p : productos) total += p.calcularValorTotal();
        return total;
    }

    public int obtenerTotalProductos() { return productos.size(); }

    public int obtenerTotalUnidades() {
        int total = 0;
        for (Producto p : productos) total += p.getCantidad();
        return total;
    }

    public void mostrarEstadisticas() {
        System.out.println("\n============================================================");
        System.out.println("ESTADISTICAS DEL INVENTARIO");
        System.out.println("============================================================");
        System.out.println("Total de productos: " + obtenerTotalProductos());
        System.out.println("Total de unidades: " + obtenerTotalUnidades());
        System.out.println("Valor total inventario: $" + String.format("%.2f", calcularValorTotalInventario()));
        System.out.println("Presupuesto disponible: $" + String.format("%.2f", presupuestoDisponible));
        System.out.println("Presupuesto usado: $" + String.format("%.2f", PRESUPUESTO_MAXIMO - presupuestoDisponible));
        System.out.println("============================================================\n");
    }

    private int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Debe ingresar un numero entero: ");
            }
        }
    }

    private double leerDouble() {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Debe ingresar un numero valido: ");
            }
        }
    }

    private LocalDate leerFecha() {
        while (true) {
            try {
                return LocalDate.parse(sc.nextLine().trim(), dateFormatter);
            } catch (Exception e) {
                System.out.print("Formato invalido. Ingrese la fecha (dd/MM/yyyy): ");
            }
        }
    }
}
