package util;

import modelo.Solicitud;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Utilitario de manejo de archivos (I/O) para persistencia en CSV.
 *
 * Razonamiento de diseno:
 * - Se separa la logica de archivos del resto siguiendo el MISMO criterio que los
 *   DAO: asi como un DAO concentra el acceso a la base de datos, esta clase
 *   concentra el acceso a archivos. La vista y el control no manipulan archivos
 *   directamente; piden exportar o importar y aqui vive el "como". Eso mantiene
 *   la separacion de responsabilidades y deja un unico lugar para cambiar el
 *   formato del CSV si hiciera falta.
 * - Es una persistencia COMPLEMENTARIA a MySQL, no un reemplazo: permite sacar
 *   los datos a un archivo portable y volver a leerlos sin tocar la base.
 * - Para ESCRIBIR se usan FileWriter + BufferedWriter: FileWriter abre el archivo
 *   de caracteres y BufferedWriter agrega un buffer que evita ir al disco en cada
 *   linea (mas eficiente) y aporta newLine().
 * - Para LEER se usan FileReader + BufferedReader: BufferedReader permite leer
 *   comodamente linea por linea con readLine(), ideal para recorrer un CSV.
 * - Todos los metodos declaran IOException (la propagan hacia arriba) para que sea
 *   la vista quien decida como informar el problema al usuario, igual que se hace
 *   con SQLException en los DAO. Esto evidencia el manejo de archivos como
 *   caracteristica del lenguaje (paquete java.io).
 */
public class GestorArchivos {

    // Cabecera del CSV: documenta el orden de los campos en el archivo.
    private static final String CABECERA =
        "id,asesor_id,solicitante_id,fecha,estado,monto,observaciones";

    // Formato de fecha estable e independiente del locale para escribir y leer.
    private static final String FORMATO_FECHA = "yyyy-MM-dd";

    /**
     * Exporta (guarda) una lista de solicitudes a un archivo CSV.
     *
     * @param lista solicitudes a volcar al archivo.
     * @param ruta  ruta del archivo destino.
     * @throws IOException si ocurre un error de escritura.
     */
    public void exportarSolicitudes(List<Solicitud> lista, String ruta) throws IOException {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);

        // try-with-resources: garantiza el cierre del writer aun si hay error.
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
            // 1) Primera linea: cabecera con los nombres de columna.
            bw.write(CABECERA);
            bw.newLine();

            // 2) Una linea por solicitud, campos separados por coma.
            for (Solicitud s : lista) {
                String fecha = s.getFecha() != null ? sdf.format(s.getFecha()) : "";

                StringBuilder linea = new StringBuilder();
                linea.append(s.getId()).append(",");
                linea.append(s.getAsesorId()).append(",");
                linea.append(s.getSolicitanteId()).append(",");
                linea.append(fecha).append(",");
                linea.append(s.getEstado()).append(",");
                linea.append(s.getMonto()).append(",");
                // 3) observaciones va entre comillas por si contiene comas, para
                //    que no se confundan con los separadores de campo.
                linea.append("\"").append(s.getObservaciones() == null ? "" : s.getObservaciones()).append("\"");

                bw.write(linea.toString());
                bw.newLine();
            }
        }
    }

    /**
     * Lee (recupera) una lista de solicitudes desde un archivo CSV.
     *
     * @param ruta ruta del archivo a leer.
     * @return lista de solicitudes reconstruidas desde el archivo.
     * @throws IOException si ocurre un error de lectura.
     */
    public List<Solicitud> leerSolicitudes(String ruta) throws IOException {
        List<Solicitud> lista = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);

        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            boolean esCabecera = true;

            // Recorrido linea por linea hasta el final del archivo (readLine
            // devuelve null cuando no hay mas).
            while ((linea = br.readLine()) != null) {
                // 1) Saltar la primera linea (cabecera).
                if (esCabecera) {
                    esCabecera = false;
                    continue;
                }

                if (linea.trim().isEmpty()) continue;

                // 2) Separar los campos por coma. limit=7 evita partir de mas si
                //    el campo observaciones (ultimo) llegara a contener comas.
                String[] campos = linea.split(",", 7);
                if (campos.length < 7) continue;

                // 3) Parseo de tipos desde texto a los tipos del modelo.
                int id            = Integer.parseInt(campos[0].trim());
                int asesorId      = Integer.parseInt(campos[1].trim());
                int solicitanteId = Integer.parseInt(campos[2].trim());
                Date fecha        = parsearFecha(sdf, campos[3].trim());
                String estado     = campos[4].trim();
                double monto      = Double.parseDouble(campos[5].trim());
                String observaciones = quitarComillas(campos[6].trim());

                // 4) Reconstruir el objeto con el constructor completo.
                lista.add(new Solicitud(id, asesorId, solicitanteId, fecha,
                                        estado, monto, observaciones));
            }
        }
        return lista;
    }

    // Convierte el texto de fecha a Date; si el formato no es valido o esta vacio
    // usa la fecha actual para no cortar la importacion por un dato malformado.
    private Date parsearFecha(SimpleDateFormat sdf, String texto) {
        if (texto == null || texto.isEmpty()) return new Date();
        try {
            return sdf.parse(texto);
        } catch (ParseException e) {
            return new Date();
        }
    }

    // Quita las comillas envolventes del campo observaciones al leerlo.
    private String quitarComillas(String texto) {
        if (texto.length() >= 2 && texto.startsWith("\"") && texto.endsWith("\"")) {
            return texto.substring(1, texto.length() - 1);
        }
        return texto;
    }
}
