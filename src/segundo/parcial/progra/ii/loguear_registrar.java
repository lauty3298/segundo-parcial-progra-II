
package segundo.parcial.progra.ii;

import java.io.IOException;
import java.util.*;

public class loguear_registrar {
    Scanner in = new Scanner(System.in);

    leer_archivos_usuario archivo = new leer_archivos_usuario();

    String ruta = "src/segundo/parcial/progra/ii/usuarios.json";

    public loguear_registrar(String logear, String registrar) {
    }

    // INICIAR SESION
   public HashMap<String, HashMap<String, String>> setLogear(String logear) {

        HashMap<String, HashMap<String, String>> perfil_logeado;

        System.out.println("\n--- INICIO DE SESION ---");

        System.out.println("Ingrese su usuario:");
        String usuario = in.nextLine();

        System.out.println("Ingrese su contraseña:");
        String contraseña = in.nextLine();

        
        
        try {
            perfil_logeado = archivo.leer(ruta);
            
            if (perfil_logeado == null || perfil_logeado.isEmpty()) {
                System.out.println("No hay usuarios registrados.");
                return null;
            }
            

            // Comprobar que ambos datos pertenezcan al mismo perfil
            if (usuario.equals(perfil_logeado.get("usuario"))) {
                if (contraseña.equals(perfil_logeado.get("contraseña"))) {
                    System.out.println("Inicio de sesion exitoso.\nBienvenido " + usuario);

                    return perfil_logeado;
                } else {
                    System.out.println("contraseña incorrecta.");
                    return null;
                }
                
            } else {
                System.out.println("Usuario incorrecto.");
                return null;
            }

        } catch (IOException e) {
            System.out.println("Error al iniciar sesion: " + e);
        }

        return null;
}


    // REGISTRAR USUARIO
    public void setRegistrar(String registrar) {
        System.out.println("\n--- REGISTRO DE USUARIO ---");

        String usu = usur_name();

        String contraseña = usur_pass();

        // TERCER REQUISITO: CONDICION ESPECIAL
        String condicion = usur_condicion();

        // Guardar información del usuario
        // Crear diccionario del usuario
        Map<String, String> guardar = new LinkedHashMap<>();

        guardar.put("usuario", usu);
        guardar.put("contraseña", contraseña);
        guardar.put("condicion", condicion);

        // Escribir diccionario
        archivo.escribir(ruta, guardar);

        System.out.println("Usuario registrado con éxito.");
    }

    // VALIDAR NOMBRE
    
    public String usur_name() {
        String temp;

        while (true) {
            System.out.println("Ingrese un nombre de usuario:");
            temp = in.nextLine();

            if (temp.isEmpty() || temp.contains("\"")) {
                System.out.println("Nombre invalido.");
                continue;
            }

            try {
                HashMap<String, HashMap<String, String>> contenido = archivo.leer(ruta);

                if (contenido.containsKey(temp)) {
                    System.out.println("El usuario ya existe.");
                    continue;
                }

            } catch (IOException e) {
                System.out.println("Error al leer el archivo.");
                continue;
            }

            return temp;
        }
    }


    // VALIDAR CONTRASEÑA
    public String usur_pass() {
        String temp;

        while (true) {
            System.out.println(
                    "Ingrese una contraseña con los siguientes parametros:\n" +
                    "- Minimo 8 caracteres\n" +
                    "- Un caracter especial\n" +
                    "- Un numero"
            );

            temp = in.nextLine();

            boolean longitud = temp.length() >= 8;
            boolean especial = temp.matches(".*[^a-zA-Z0-9].*");
            boolean numero = temp.matches(".*[0-9].*");

            if (longitud && especial && numero) {
                return temp;
            } else {
                System.out.println("La contraseña no cumple los requisitos.");
            }
        }
    }

    // VALIDAR CONDICION ESPECIAL
    public String usur_condicion() {

        int opcion;

        while (true) {

            System.out.println("\n--- CONDICION DEL USUARIO ---\n"
                    + "Seleccione una opcion:\n"
                    + "1. Discapacidad\n"
                    + "2. Jubilado\n"
                    + "3. Veterano\n"
                    + "4. Ninguno de los anteriores\n"
                    + "Opcion: ");

            try {
                opcion = Integer.parseInt(in.nextLine());

                switch (opcion) {
                    case 1 -> {return "Discapacidad";
                    }
                    case 2 -> {return "Jubilado";
                    }
                    case 3 -> {return "Veterano";
                    }
                    case 4 -> {return "Ninguno";
                    }
                    default -> System.out.println("Opcion invalida.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un numero.");
            }
        }
    }
}
