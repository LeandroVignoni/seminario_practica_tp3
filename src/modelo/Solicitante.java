// Vignoni Leandro DNI 39651446

package modelo;

/**
 * Subtipo concreto de Persona que representa a quien pide el credito.
 *
 * Razonamiento de diseño:
 * - Extiende Persona (herencia) y suma los datos socioeconomicos que el negocio
 *   necesita para evaluar una solicitud.
 * - Tiene DOS constructores (sobrecarga) por una razon practica del ciclo de
 *   vida del objeto frente a la base de datos:
 *     1) Con 'id': se usa al RECONSTRUIR un solicitante leido desde MySQL, donde
 *        el id ya existe (lo asigna la BD).
 *     2) Sin 'id': se usa al CREAR uno nuevo desde la vista, cuando todavia no
 *        tiene id; se pasa 0 como marcador y la BD asignara el definitivo al
 *        insertar (AUTO_INCREMENT).
 *   Tener ambos evita exponer un id "inventado" antes de tiempo.
 */
public class Solicitante extends Persona {
    private String numeroIdentificacion;
    private int edad;
    private String genero;
    private String situacionLaboral;
    private String situacionFamiliar;

    // Constructor 1: objeto que YA existe en la BD (trae su id real).
    public Solicitante(int id, String nombre, String numeroIdentificacion,
                       int edad, String genero, String situacionLaboral, String situacionFamiliar) {
        super(id, nombre);
        this.numeroIdentificacion = numeroIdentificacion;
        this.edad = edad;
        this.genero = genero;
        this.situacionLaboral = situacionLaboral;
        this.situacionFamiliar = situacionFamiliar;
    }

    // Constructor 2: solicitante NUEVO aun sin persistir; id=0 hasta que la BD
    // le asigne uno al insertarlo.
    public Solicitante(String nombre, String numeroIdentificacion,
                       int edad, String genero, String situacionLaboral, String situacionFamiliar) {
        super(0, nombre);
        this.numeroIdentificacion = numeroIdentificacion;
        this.edad = edad;
        this.genero = genero;
        this.situacionLaboral = situacionLaboral;
        this.situacionFamiliar = situacionFamiliar;
    }

    public String getNumeroIdentificacion() { return numeroIdentificacion; }
    public int getEdad() { return edad; }
    public String getGenero() { return genero; }
    public String getSituacionLaboral() { return situacionLaboral; }
    public String getSituacionFamiliar() { return situacionFamiliar; }

    @Override
    public String mostrarInfo() {
        return "[Solicitante] ID: " + getId() + " | " + getNombre() +
               " | DNI: " + numeroIdentificacion + " | Edad: " + edad +
               " | " + situacionLaboral;
    }
}
