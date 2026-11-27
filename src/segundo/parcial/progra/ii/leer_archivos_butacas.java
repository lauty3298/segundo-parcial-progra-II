/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package segundo.parcial.progra.ii;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class leer_archivos_butacas {

    private static final String LIBRE = "[ ]";
    private static final String OCUPADA = "[x]";

    // Leer archivo JSON (crea {} si no existe)
    public HashMap<String, ArrayList<ArrayList<String>>> leerB(String ruta)
            throws IOException {

        Path archivo = Paths.get(ruta);

        if (Files.notExists(archivo)) {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
            Files.writeString(archivo, "{}", StandardCharsets.UTF_8);
            return new HashMap<>();
        }

        String contenido = Files.readString(archivo, StandardCharsets.UTF_8).trim();
        if (contenido.isEmpty()) {
            return new HashMap<>();
        }

        return new LectorJSON(contenido).leer();
    }

    // Guarda el mapa recibido fusionando con lo ya guardado en disco
    public void escribirB(
            HashMap<String, ArrayList<ArrayList<String>>> salas,
            String ruta
    ) throws IOException {

        HashMap<String, ArrayList<ArrayList<String>>> existentes = leerB(ruta);
        existentes.putAll(salas);
        sobrescribirB(existentes, ruta);
    }

    // Escribe exactamente el mapa recibido (ideal tras modificar o liberar butacas)
    public void sobrescribirB(
            HashMap<String, ArrayList<ArrayList<String>>> salas,
            String ruta
    ) throws IOException {

        StringBuilder json = new StringBuilder("{\n");
        int contadorSalas = 0;

        for (Map.Entry<String, ArrayList<ArrayList<String>>> entrada : salas.entrySet()) {
            json.append("  \"").append(escapar(entrada.getKey())).append("\": [\n");

            ArrayList<ArrayList<String>> matriz = entrada.getValue();
            for (int i = 0; i < matriz.size(); i++) {
                json.append("    [");
                ArrayList<String> fila = matriz.get(i);

                for (int j = 0; j < fila.size(); j++) {
                    json.append("\"").append(escapar(fila.get(j))).append("\"");
                    if (j < fila.size() - 1) {
                        json.append(", ");
                    }
                }

                json.append("]");
                if (i < matriz.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }

            json.append("  ]");
            contadorSalas++;
            if (contadorSalas < salas.size()) {
                json.append(",");
            }
            json.append("\n");
        }

        json.append("}");

        Path archivo = Paths.get(ruta);
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        Files.writeString(archivo, json.toString(), StandardCharsets.UTF_8);
    }

    // Cambia el estado de una butaca (true = "[x]", false = "[ ]") y guarda
    public boolean establecerEstadoButaca(
            String ruta,
            String claveSalaOPelicula,
            int fila,
            int columna,
            boolean ocupada
    ) throws IOException {

        HashMap<String, ArrayList<ArrayList<String>>> salas = leerB(ruta);
        ArrayList<ArrayList<String>> matriz = obtenerMatriz(salas, claveSalaOPelicula);

        if (matriz == null || fila < 0 || fila >= matriz.size()) {
            return false;
        }

        ArrayList<String> filaButacas = matriz.get(fila);
        if (columna < 0 || columna >= filaButacas.size()) {
            return false;
        }

        filaButacas.set(columna, ocupada ? OCUPADA : LIBRE);
        sobrescribirB(salas, ruta);
        return true;
    }

    // Libera una butaca por índices (base 0: fila 0 = 'A', columna 0 = 1)
    public boolean liberarButaca(String ruta, String claveSalaOPelicula, int fila, int columna)
            throws IOException {
        return establecerEstadoButaca(ruta, claveSalaOPelicula, fila, columna, false);
    }

    // Libera una butaca a partir de un código como "A5", "A4" o "F1"
    public boolean liberarButacaPorCodigo(String ruta, String claveSalaOPelicula, String codigoButaca)
            throws IOException {
        if (claveSalaOPelicula == null || claveSalaOPelicula.isBlank() || codigoButaca == null) {
            return false;
        }

        String cod = codigoButaca.trim().toUpperCase();
        if (cod.length() < 2 || !Character.isLetter(cod.charAt(0))) {
            return false;
        }

        int fila = cod.charAt(0) - 'A';
        int columna;
        try {
            columna = Integer.parseInt(cod.substring(1).trim()) - 1;
        } catch (NumberFormatException e) {
            return false;
        }

        return liberarButaca(ruta, claveSalaOPelicula, fila, columna);
    }

    private ArrayList<ArrayList<String>> obtenerMatriz(
            HashMap<String, ArrayList<ArrayList<String>>> salas,
            String clave
    ) {
        if (clave == null) {
            return null;
        }
        ArrayList<ArrayList<String>> directa = salas.get(clave);
        if (directa != null) {
            return directa;
        }
        String objetivo = clave.trim();
        for (Map.Entry<String, ArrayList<ArrayList<String>>> entry : salas.entrySet()) {
            if (entry.getKey().trim().equalsIgnoreCase(objetivo)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private String escapar(String texto) {
        return texto.replace("\\", "\\\\")
                    .replace("\"", "\\\"");
    }

    // Lector JSON liviano para el formato {"clave": [ [ ... ] ]}
    private static class LectorJSON {

        private final String texto;
        private int posicion = 0;

        public LectorJSON(String texto) {
            this.texto = texto;
        }

        public HashMap<String, ArrayList<ArrayList<String>>> leer() {
            HashMap<String, ArrayList<ArrayList<String>>> salas = new HashMap<>();

            esperar('{');
            if (actualEs('}')) {
                posicion++;
                return salas;
            }

            while (true) {
                String id = cadena();
                esperar(':');
                salas.put(id, matriz());

                if (actualEs(',')) {
                    posicion++;
                } else {
                    break;
                }
            }

            esperar('}');
            espacio();

            if (posicion != texto.length()) {
                throw new IllegalArgumentException("JSON inválido: caracteres sobrantes al final");
            }

            return salas;
        }

        private ArrayList<ArrayList<String>> matriz() {
            return leerArreglo(() -> {
                ArrayList<String> fila = new ArrayList<>();
                esperar('[');
                if (actualEs(']')) {
                    posicion++;
                    return fila;
                }
                while (true) {
                    fila.add(cadena());
                    if (actualEs(',')) {
                        posicion++;
                    } else {
                        break;
                    }
                }
                esperar(']');
                return fila;
            });
        }

        private <T> ArrayList<T> leerArreglo(ProveedorElemento<T> proveedor) {
            ArrayList<T> lista = new ArrayList<>();
            esperar('[');
            if (actualEs(']')) {
                posicion++;
                return lista;
            }
            while (true) {
                lista.add(proveedor.obtener());
                if (actualEs(',')) {
                    posicion++;
                } else {
                    break;
                }
            }
            esperar(']');
            return lista;
        }

        @FunctionalInterface
        private interface ProveedorElemento<T> {
            T obtener();
        }

        private String cadena() {
            esperar('"');
            StringBuilder resultado = new StringBuilder();

            while (posicion < texto.length()) {
                char c = texto.charAt(posicion++);

                if (c == '"') {
                    return resultado.toString();
                }

                if (c == '\\') {
                    if (posicion >= texto.length()) {
                        throw new IllegalArgumentException("Secuencia de escape incompleta");
                    }
                    char escape = texto.charAt(posicion++);
                    switch (escape) {
                        case '"':
                        case '\\':
                        case '/':
                            resultado.append(escape);
                            break;
                        case 'n':
                            resultado.append('\n');
                            break;
                        case 'r':
                            resultado.append('\r');
                            break;
                        case 't':
                            resultado.append('\t');
                            break;
                        case 'b':
                            resultado.append('\b');
                            break;
                        case 'f':
                            resultado.append('\f');
                            break;
                        case 'u':
                            if (posicion + 4 > texto.length()) {
                                throw new IllegalArgumentException("Escape Unicode incompleto");
                            }
                            resultado.append((char) Integer.parseInt(
                                    texto.substring(posicion, posicion + 4), 16
                            ));
                            posicion += 4;
                            break;
                        default:
                            throw new IllegalArgumentException("Escape inválido: \\" + escape);
                    }
                } else {
                    resultado.append(c);
                }
            }

            throw new IllegalArgumentException("Cadena sin cerrar");
        }

        private void espacio() {
            while (posicion < texto.length()
                    && Character.isWhitespace(texto.charAt(posicion))) {
                posicion++;
            }
        }

        private boolean actualEs(char esperado) {
            espacio();
            return posicion < texto.length() && texto.charAt(posicion) == esperado;
        }

        private char actual() {
            espacio();
            if (posicion >= texto.length()) {
                throw new IllegalArgumentException("JSON incompleto");
            }
            return texto.charAt(posicion);
        }

        private void esperar(char esperado) {
            char c = actual();
            if (c != esperado) {
                throw new IllegalArgumentException(
                        "Se esperaba '" + esperado + "' pero se encontró '" + c + "'"
                );
            }
            posicion++;
        }
    }
}