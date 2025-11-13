package tiquetes;

import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Random;

public abstract class Tiquete implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Random RNG = new Random();
    private static final HashSet<Integer> IDS_USADOS = new HashSet<Integer>();

    private static double costoEmisionFijo = 0.0;

    private final int idUnico;
    private final Date fecha;

    private double porcentajeServicio;
    private double precio;

    private String titularLogin;
    private boolean transferido;

    // Marca para cortesías (exentos de cargo y emisión)
    private boolean exentoCobros;

    protected Tiquete(Date fecha, String titularLogin) {
        this.idUnico = generarIdUnico();
        this.fecha = fecha != null ? new Date(fecha.getTime()) : new Date();
        this.porcentajeServicio = 0.0;
        this.precio = 0.0;
        this.titularLogin = titularLogin;
        this.transferido = false;
        this.exentoCobros = false;
    }

    private static int generarIdUnico() {
        int intentos = 0;
        int maxIntentos = 1_000_000;
        int id = -1;
        while (intentos < maxIntentos) {
            int candidato = RNG.nextInt(1_000_000); // 0..999999
            if (!IDS_USADOS.contains(candidato)) {
                IDS_USADOS.add(candidato);
                id = candidato;
                break;
            }
            intentos = intentos + 1;
        }
        if (id == -1) {
            throw new IllegalStateException("No fue posible generar un id único.");
        }
        return id;
    }

    public final void recalcularPrecioFinal() {
        if (this.exentoCobros) {
            this.precio = 0.0;
            return;
        }
        double base = calcularPrecioBaseSinRecargos();
        if (base < 0.0) {
            throw new IllegalArgumentException("El precio base no puede ser negativo.");
        }
        double recargoServicio = base * this.porcentajeServicio;
        double total = base + recargoServicio + costoEmisionFijo;
        this.precio = total;
    }

    protected abstract double calcularPrecioBaseSinRecargos();

    public boolean estaVencido(Date ahora) {
        if (ahora == null) {
            ahora = new Date();
        }
        return this.fecha.before(ahora);
    }

    public boolean esTransferible() {
        return true;
    }

    public boolean transferirA(String nuevoTitularLogin, boolean autenticado) {
        if (!esTransferible()) {
            return false;
        }
        if (!autenticado) {
            return false;
        }
        if (nuevoTitularLogin == null || nuevoTitularLogin.trim().isEmpty()) {
            return false;
        }
        // Impedir transferir tiquetes vencidos en cualquier flujo
        if (estaVencido(new Date())) {
            return false;
        }
        this.titularLogin = nuevoTitularLogin;
        this.transferido = true;
        return true;
    }

    public void fijarPrecioFinal(double precioFijo) {
        if (precioFijo < 0.0) {
            throw new IllegalArgumentException("El precio final no puede ser negativo.");
        }
        this.precio = precioFijo;
    }

    public int getIdUnico() {
        return this.idUnico;
    }

    public Date getFecha() {
        return new Date(this.fecha.getTime());
    }

    public double getPorcentajeServicio() {
        return this.porcentajeServicio;
    }

    public void setPorcentajeServicio(double porcentajeServicio) {
        if (porcentajeServicio < 0.0) {
            throw new IllegalArgumentException("El porcentaje de servicio no puede ser negativo.");
        }
        this.porcentajeServicio = porcentajeServicio;
    }

    public double getPrecio() {
        return this.precio;
    }

    public String getTitularLogin() {
        return this.titularLogin;
    }

    public boolean fueTransferido() {
        return this.transferido;
    }

    public boolean isExentoCobros() {
        return this.exentoCobros;
    }

    public void setExentoCobros(boolean exento) {
        this.exentoCobros = exento;
        if (exento) {
            this.precio = 0.0;
        }
    }

    public static double getCostoEmisionFijo() {
        return costoEmisionFijo;
    }

    public static void setCostoEmisionFijo(double nuevoCosto) {
        if (nuevoCosto < 0.0) {
            throw new IllegalArgumentException("El costo de emisión no puede ser negativo.");
        }
        costoEmisionFijo = nuevoCosto;
    }

    @Override
    public String toString() {
        return "Tiquete{id=" + idUnico + ", fecha=" + fecha + ", precio=" + precio + ", titular=" + titularLogin + "}";
    }
}
