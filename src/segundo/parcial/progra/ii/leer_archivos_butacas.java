/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package segundo.parcial.progra.ii;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.HashMap;

public class leer_archivos_butacas {

    // Leer archivo JSON
    public HashMap<String, ArrayList<ArrayList<String>>> leer(String ruta)
            throws IOException {

        File archivo = new File(ruta);

        if (!archivo.exists()) {
            Files.writeString(
                archivo.toPath(),
                "{}",
                StandardCharsets.UTF_8
            );
        }

        String contenido = Files.readString(
            archivo.toPath(),
            StandardCharsets.UTF_8
        );

        return new LectorJSON(contenido).leer();
    }

    // Guardar archivo JSON
    public void guardar(
            HashMap<String, ArrayList<ArrayList<String>>> salas,
            String ruta
    ) throws IOException {

        StringBuilder json = new StringBuilder("{\n");

        int contador = 0;

        for (String id : salas.keySet()) {

            json.append("  \"").append(escapar(id)).append("\": [\n");

            ArrayList<ArrayList<String>> matriz = salas.get(id);

            for (int i = 0; i < matriz.size(); i++) {

                json.append("    [");

                for (int j = 0; j < matriz.get(i).size(); j++) {

                    json.append("\"")
                        .append(escapar(matriz.get(i).get(j)))
                        .append("\"");

                    if (j < matriz.get(i).size() - 1) {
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

            contador++;

            if (contador < salas.size()) {
                json.append(",");
            }

            json.append("\n");
        }

        json.append("}");

        Files.writeString(
            Paths.get(ruta),
            json.toString(),
            StandardCharsets.UTF_8
        );
    }

    private String escapar(String texto) {
        return texto.replace("\\", "\\\\")
                    .replace("\"", "\\\"");
    }

    // Lector JSON
    private static class LectorJSON {

        private final String texto;
        private int posicion = 0;

        public LectorJSON(String texto) {
            this.texto = texto;
        }

        public HashMap<String, ArrayList<ArrayList<String>>> leer() {

            HashMap<String, ArrayList<ArrayList<String>>> salas =
                    new HashMap<>();

            espacio();
            esperar('{');
            espacio();

            if (actual() == '}') {
                posicion++;
                return salas;
            }

            while (true) {

                String id = cadena();

                espacio();
                esperar(':');

                ArrayList<ArrayList<String>> matriz = matriz();

                salas.put(id, matriz);

                espacio();

                if (actual() == ',') {
                    posicion++;
                } else {
                    break;
                }
            }

            esperar('}');
            espacio();

            if (posicion != texto.length()) {
                throw new IllegalArgumentException("JSON inválido");
            }

            return salas;
        }

        private ArrayList<ArrayList<String>> matriz() {

            ArrayList<ArrayList<String>> matriz = new ArrayList<>();

            esperar('[');
            espacio();

            if (actual() == ']') {
                posicion++;
                return matriz;
            }

            while (true) {

                ArrayList<String> fila = new ArrayList<>();

                esperar('[');
                espacio();

                if (actual() != ']') {

                    while (true) {

                        fila.add(cadena());

                        espacio();

                        if (actual() == ',') {
                            posicion++;
                        } else {
                            break;
                        }
                    }
                }

                esperar(']');

                matriz.add(fila);

                espacio();

                if (actual() == ',') {
                    posicion++;
                } else {
                    break;
                }
            }

            esperar(']');

            return matriz;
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
                            resultado.append((char) Integer.parseInt(
                                texto.substring(posicion, posicion + 4), 16
                            ));
                            posicion += 4;
                            break;

                        default:
                            throw new IllegalArgumentException("Escape inválido");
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

        private char actual() {

            if (posicion >= texto.length()) {
                throw new IllegalArgumentException("JSON incompleto");
            }

            return texto.charAt(posicion);
        }

        private void esperar(char esperado) {

            espacio();

            if (actual() != esperado) {
                throw new IllegalArgumentException("JSON inválido");
            }

            posicion++;
        }
    }
}
