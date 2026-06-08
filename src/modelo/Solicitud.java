package modelo;

import java.util.Date;

public class Solicitud {
    private int id;
    private int asesorId;
    private int solicitanteId;
    private Date fecha;
    private String estado;
    private double monto;
    private String observaciones;

    public static final String PENDIENTE     = "pendiente";
    public static final String EN_EVALUACION = "en evaluacion";
    public static final String APROBADA      = "aprobada";
    public static final String RECHAZADA     = "rechazada";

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
