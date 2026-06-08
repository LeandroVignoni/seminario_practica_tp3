package modelo;

public class Asesor extends Persona {
    private String legajo;
    private int sucursalId;

    public Asesor(int id, String nombre, String legajo, int sucursalId) {
        super(id, nombre);
        this.legajo = legajo;
        this.sucursalId = sucursalId;
    }

    public String getLegajo() { return legajo; }
    public int getSucursalId() { return sucursalId; }

    @Override
    public String mostrarInfo() {
        return "[Asesor] ID: " + getId() + " | Nombre: " + getNombre() + " | Legajo: " + legajo;
    }
}
