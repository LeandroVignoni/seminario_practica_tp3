package modelo;

public class Solicitante extends Persona {
    private String numeroIdentificacion;
    private int edad;
    private String genero;
    private String situacionLaboral;
    private String situacionFamiliar;

    public Solicitante(int id, String nombre, String numeroIdentificacion,
                       int edad, String genero, String situacionLaboral, String situacionFamiliar) {
        super(id, nombre);
        this.numeroIdentificacion = numeroIdentificacion;
        this.edad = edad;
        this.genero = genero;
        this.situacionLaboral = situacionLaboral;
        this.situacionFamiliar = situacionFamiliar;
    }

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
