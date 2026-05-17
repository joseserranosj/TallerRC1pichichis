public class Main {
    public static void main(String[] args) {
        Inventario inv = new Inventario();

        System.out.println("\n============================================================");
        System.out.println("SISTEMA DE GESTION DE INVENTARIO");
        System.out.println("============================================================");
        System.out.println("Bienvenido al sistema de inventario");
        System.out.println("============================================================\n");

        int opc1 = 0, opc2 = 0;
        do {
            opc1 = inv.menu();
            switch (opc1) {
                case 1:
                    inv.crearProducto();
                    break;
                case 2:
                    inv.gestionarProducto();
                    break;
                case 3:
                    inv.verInventario();
                    break;
                case 4:
                    inv.buscar();
                    break;
                case 5:
                    inv.mostrarEstadisticas();
                    break;
                case 6:
                    inv.eliminarProducto();
                    break;
                case 7:
                    inv.actualizarProducto();
                    break;
            }
            opc2 = inv.continuar();
        } while (opc2 == 1);

        System.out.println("\nHasta luego!");
    }
}