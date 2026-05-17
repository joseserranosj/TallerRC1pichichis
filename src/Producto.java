import java.time.LocalDate;

public class Producto {
    private String codigo;
    private String nombre;
    private double precio;
    private int cantidad;
    private LocalDate fechaIngreso;
    private double valorTotal = 0;
    private String estado = "";

    public Producto(String codigo, String nombre, double precio, int cantidad, LocalDate fechaIngreso) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.fechaIngreso = fechaIngreso;
    }

    public double calcularValorTotal() {
        return valorTotal;
    }

    public String obtenerEstado() {
        return estado;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public void reducirCantidad(int cantidad) {
        if (this.cantidad >= cantidad) {
            this.cantidad -= cantidad;
        } else {
            System.out.println("No hay suficiente cantidad de " + nombre);
        }
    }

    public void aumentarCantidad(int cantidad) {
        this.cantidad += cantidad;
    }

    @Override
    public String toString() {
        return "Codigo: " + codigo +
                " | Nombre: " + nombre +
                " | Precio: $" + String.format("%.2f", precio) +
                " | Cantidad: " + cantidad +
                " | Fecha Ingreso: " + fechaIngreso;
    }
}