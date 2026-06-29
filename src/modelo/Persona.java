// Vignoni Leandro DNI 39651446
package modelo;

/**
 * Clase base del modelo de dominio.
 *
 * Razonamiento de diseño:
 * - Es ABSTRACTA a proposito: una "Persona" generica no existe en el negocio,
 *   siempre es un Asesor o un Solicitante. Marcarla abstracta impide instanciarla
 *   directamente y obliga a trabajar con sus subtipos concretos.
 * - Concentra los atributos comunes (id y nombre) para no repetirlos en cada
 *   subclase. Esto evidencia el pilar de HERENCIA: Asesor y Solicitante reusan
 *   este estado y comportamiento en vez de duplicarlo.
 * - Declara mostrarInfo() como metodo abstracto: cada subtipo decide COMO se
 *   describe a si mismo. Eso habilita el POLIMORFISMO, porque podemos tratar a
 *   cualquier Persona de forma uniforme y obtener la representacion correcta en
 *   tiempo de ejecucion segun su tipo real.
 */
public abstract class Persona {
    // Atributos 'private': ENCAPSULAMIENTO. El estado solo se toca por getters/
    // setters, lo que permite validar o cambiar la representacion sin afectar a
    // quien usa la clase.
    private int id;
    private String nombre;

    public Persona(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    // Sin implementacion aqui: cada subclase esta OBLIGADA a definirla.
    public abstract String mostrarInfo();

    // toString() delega en mostrarInfo() para que imprimir una Persona en
    // cualquier contexto reutilice su descripcion polimorfica.
    @Override
    public String toString() { return mostrarInfo(); }
}
