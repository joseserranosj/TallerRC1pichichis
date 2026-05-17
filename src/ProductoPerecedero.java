import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ProductoPerecedero extends Producto {
    private LocalDate fechaVencimiento;
    private double porcentajeDescuento;

    public ProductoPerecedero(String codigo, String nombre, double precio, int cantidad,
                              LocalDate fechaIngreso, LocalDate fechaVencimiento) {
        super(codigo, nombre, precio, cantidad, fechaIngreso);
        this.fechaVencimiento = fechaVencimiento;
        this.porcentajeDescuento = 0;
    }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public double getPorcentajeDescuento() { return porcentajeDescuento; }
    public void setPorcentajeDescuento(double porcentajeDescuento) { this.porcentajeDescuento = porcentajeDescuento; }

    @Override
    public double calcularValorTotal() {
        double precioConDescuento = getPrecio() * (1 - porcentajeDescuento / 100);
        double valor = precioConDescuento * getCantidad();
        setValorTotal(valor);
        return getValorTotal();
    }

    @Override
    public String obtenerEstado() {
        LocalDate hoy = LocalDate.now();
        long diasParaVencer = ChronoUnit.DAYS.between(hoy, fechaVencimiento);
        String resultado;

        if (diasParaVencer < 0) {
            resultado = "VENCIDO";
        } else if (diasParaVencer <= 3) {
            porcentajeDescuento = 30;
            resultado = "A PUNTO DE VENCER (Descuento: 30%)";
        } else if (diasParaVencer <= 7) {
            porcentajeDescuento = 15;
            resultado = "PROXIMO A VENCER (Descuento: 15%)";
        } else {
            porcentajeDescuento = 0;
            resultado = "VIGENTE";
        }

        setEstado(resultado);
        return getEstado();
    }

    @Override
    public String toString() {
        return super.toString() +
                " | Vencimiento: " + fechaVencimiento +
                " | Estado: " + obtenerEstado() +
                " | Valor Total: $" + String.format("%.2f", calcularValorTotal());
    }
}