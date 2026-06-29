// Vignoni Leandro DNI 39651446

package modelo;

/**
 * Subtipo concreto de Persona que representa al empleado que gestiona creditos.
 *
 * Razonamiento de diseño:
 * - Hereda id y nombre de Persona y agrega lo que es propio del rol (legajo y
 *   sucursal). Asi cada clase modela solo lo que le corresponde.
 * - Implementa mostrarInfo() con su formato particular: misma operacion, distinta
 *   salida que Solicitante, que es justamente el polimorfismo en accion.
 */
public class Asesor extends Persona {
    private String legajo;
    private int sucursalId;

    public Asesor(int id, String nombre, String legajo, int sucursalId) {
        // super(...) inicializa la parte heredada antes de los campos propios.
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
