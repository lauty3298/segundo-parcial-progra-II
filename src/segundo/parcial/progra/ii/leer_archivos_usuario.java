package segundo.parcial.progra.ii;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class leer_archivos_usuario {

    public HashMap<String, HashMap<String, Object>> leerU(String ruta) throws IOException {
        Path archivo = Paths.get(ruta);
        HashMap<String, HashMap<String, Object>> usuarios = new HashMap<>();

        if (!Files.exists(archivo)) {
            return usuarios;
        }

        String contenido = Files.readString(archivo, StandardCharsets.UTF_8).trim();
        if (contenido.isEmpty() || contenido.equals("{}")) {
            return usuarios;
        }

        Pattern bloqueUsuario = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\{([^}]*)\\}");
        Matcher matcherBloque = bloqueUsuario.matcher(contenido);

        while (matcherBloque.find()) {
            String clave = matcherBloque.group(1);
            String cuerpo = matcherBloque.group(2);

            HashMap<String, Object> datos = new HashMap<>();
            datos.put("reservas", extraerReservas(cuerpo));
            datos.put("usuario", extraerTexto(cuerpo, "usuario"));
            datos.put("contraseña", extraerTexto(cuerpo, "contraseña"));

            usuarios.put(clave, datos);
        }

        return usuarios;
    }

    public void escribirU(String ruta, HashMap<String, Object> guardar) throws IOException {
        HashMap<String, HashMap<String, Object>> usuarios = leerU(ruta);

        Object nombreUsuario = guardar.get("usuario");
        String clave = (nombreUsuario != null && !String.valueOf(nombreUsuario).isEmpty())
                ? String.valueOf(nombreUsuario)
                : "usuario";

        usuarios.put(clave, guardar);
        escribirMapa(ruta, usuarios);
    }

    public boolean eliminarReserva(String ruta, String nombreUsuario, int idReserva) throws IOException {
        HashMap<String, HashMap<String, Object>> usuarios = leerU(ruta);

        HashMap<String, Object> datos = usuarios.get(nombreUsuario);
        if (datos == null) {
            return false;
        }

        Object rawReservas = datos.get("reservas");
        if (!(rawReservas instanceof List<?> listaRaw)) {
            return false;
        }

        List<Integer> reservas = new ArrayList<>();
        for (Object item : listaRaw) {
            if (item instanceof Integer num) {
                reservas.add(num);
            } else if (item != null) {
                reservas.add(Integer.parseInt(String.valueOf(item).trim()));
            }
        }

        boolean eliminada = reservas.remove(Integer.valueOf(idReserva));
        if (!eliminada) {
            return false;
        }

        datos.put("reservas", reservas);
        escribirMapa(ruta, usuarios);
        return true;
    }

    public void escribirMapa(String ruta, HashMap<String, HashMap<String, Object>> usuarios) throws IOException {
        Path archivo = Paths.get(ruta);
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");

        List<String> claves = new ArrayList<>(usuarios.keySet());
        for (int i = 0; i < claves.size(); i++) {
            String clave = claves.get(i);
            HashMap<String, Object> datos = usuarios.get(clave);

            json.append("    \"").append(escapar(clave)).append("\": {\n");
            json.append("        \"reservas\": ").append(formatearReservas(datos.get("reservas"))).append(",\n");
            json.append("        \"usuario\": \"").append(escapar(String.valueOf(datos.getOrDefault("usuario", "")))).append("\",\n");
            json.append("        \"contraseña\": \"").append(escapar(String.valueOf(datos.getOrDefault("contraseña", "")))).append("\"\n");
            json.append("    }");

            if (i < claves.size() - 1) {
                json.append(",");
            }
            json.append("\n");
        }

        json.append("}\n");
        Files.writeString(archivo, json.toString(), StandardCharsets.UTF_8);
    }

    private List<Integer> extraerReservas(String cuerpo) {
        List<Integer> reservas = new ArrayList<>();
        Matcher m = Pattern.compile("\"reservas\"\\s*:\\s*\\[([^\\]]*)\\]").matcher(cuerpo);
        if (m.find()) {
            String interna = m.group(1).trim();
            if (!interna.isEmpty()) {
                for (String parte : interna.split(",")) {
                    reservas.add(Integer.parseInt(parte.trim()));
                }
            }
        }
        return reservas;
    }

    private String extraerTexto(String cuerpo, String campo) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(campo) + "\"\\s*:\\s*\"([^\"]*)\"").matcher(cuerpo);
        return m.find() ? desescapar(m.group(1)) : "";
    }

    private String formatearReservas(Object valor) {
        if (!(valor instanceof List<?> lista) || lista.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            sb.append(lista.get(i));
            if (i < lista.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String desescapar(String texto) {
        return texto.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}