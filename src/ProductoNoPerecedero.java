import java.time.LocalDate;

public class ProductoNoPerecedero extends Producto {
    private String categoria;
    private boolean requiereMantenimiento;

    public ProductoNoPerecedero(String codigo, String nombre, double precio, int cantidad,
                                LocalDate fechaIngreso, String categoria, boolean requiereMantenimiento) {
        super(codigo, nombre, precio, cantidad, fechaIngreso);
        this.categoria = categoria;
        this.requiereMantenimiento = requiereMantenimiento;
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public boolean isRequiereMantenimiento() { return requiereMantenimiento; }
    public void setRequiereMantenimiento(boolean requiereMantenimiento) { this.requiereMantenimiento = requiereMantenimiento; }

    @Override
    public double calcularValorTotal() {
        double valorBase = getPrecio() * getCantidad();
        if (requiereMantenimiento) {
            valorBase += valorBase * 0.05;
        }
        setValorTotal(valorBase);
        return getValorTotal();
    }

    @Override
    public String obtenerEstado() {
        String resultado;
        if (getCantidad() <= 0) {
            resultado = "SIN STOCK";
        } else if (getCantidad() <= 5) {
            resultado = "STOCK BAJO";
        } else {
            resultado = "DISPONIBLE";
        }
        setEstado(resultado);
        return getEstado();
    }

    @Override
    public String toString() {
        return super.toString() +
                " | Categoria: " + categoria +
                " | Requiere Mantenimiento: " + (requiereMantenimiento ? "Si" : "No") +
                " | Estado: " + obtenerEstado() +
                " | Valor Total: $" + String.format("%.2f", calcularValorTotal());
    }
}