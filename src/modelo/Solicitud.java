// Vignoni Leandro DNI 39651446

package modelo;

import java.util.Date;

/**
 * Entidad de dominio que representa la operacion crediticia en si.
 *
 * Razonamiento de diseño:
 * - No hereda de Persona porque no ES una persona: relaciona a un solicitante y
 *   a un asesor mediante sus ids. Modelar el dominio con honestidad evita una
 *   herencia forzada.
 * - Los estados validos se definen como constantes 'public static final' en vez
 *   de strings sueltos por el codigo. Centralizarlos evita errores de tipeo,
 *   documenta los unicos valores aceptados y permite validarlos en un solo lugar
 *   (esEstadoValido).
 * - Tiene dos constructores (sobrecarga) por el mismo motivo que Solicitante:
 *   uno reconstruye desde la BD (con id, fecha y estado existentes) y otro crea
 *   una solicitud nueva aplicando los valores por defecto del negocio (fecha de
 *   hoy y estado PENDIENTE).
 */
public class Solicitud {
    private int id;
    private int asesorId;
    private int solicitanteId;
    private Date fecha;
    private String estado;
    private double monto;
    private String observaciones;

    // Catalogo unico de estados posibles del ciclo de vida de una solicitud.
    public static final String PENDIENTE     = "pendiente";
    public static final String EN_EVALUACION = "en evaluacion";
    public static final String APROBADA      = "aprobada";
    public static final String RECHAZADA     = "rechazada";

    // Constructor 1: reconstruye una solicitud existente leida desde la BD.
    public Solicitud(int id, int asesorId, int solicitanteId, Date fecha,
                     String estado, double monto, String observaciones) {
        this.id = id;
        this.asesorId = asesorId;
        this.solicitanteId = solicitanteId;
        this.fecha = fecha;
        this.estado = estado;
        this.monto = monto;
        this.observaciones = observaciones;
    }

    // Constructor 2: solicitud nueva. Aplica las reglas iniciales del negocio:
    // se crea con la fecha actual y siempre arranca en estado PENDIENTE.
    public Solicitud(int asesorId, int solicitanteId, double monto, String observaciones) {
        this.asesorId = asesorId;
        this.solicitanteId = solicitanteId;
        this.fecha = new Date();
        this.estado = PENDIENTE;
        this.monto = monto;
        this.observaciones = observaciones;
    }

    public int getId() { return id; }
    public int getAsesorId() { return asesorId; }
    public int getSolicitanteId() { return solicitanteId; }
    public Date getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public double getMonto() { return monto; }
    public String getObservaciones() { return observaciones; }

    public void setEstado(String estado) {
        if (!esEstadoValido(estado))
            throw new IllegalArgumentException("Estado invalido: " + estado);
        this.estado = estado;
    }

    public static boolean esEstadoValido(String estado) {
        return PENDIENTE.equals(estado) || EN_EVALUACION.equals(estado) ||
               APROBADA.equals(estado)  || RECHAZADA.equals(estado);
    }

    @Override
    public String toString() {
        return "Solicitud #" + id +
               " | Solicitante ID: " + solicitanteId +
               " | Monto: $" + String.format("%.2f", monto) +
               " | Estado: " + estado.toUpperCase() +
               " | Fecha: " + fecha;
    }
}
