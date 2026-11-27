/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package segundo.parcial.progra.ii;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class cartelera extends importe {

    private final Scanner in = new Scanner(System.in);

    public String peliculas(HashMap<String, Object> usuario) {

        int opcion;
        int dia;
        int hora;
        int pagado;
        int sala;
        
        String titulo = "";
        String horario = "";
        String butaca;

        boolean bandera = true;

        while (bandera == true) {

            System.out.println(
                "Elija una pelicula disponible: "
                + "\n1- jarry popote (2 horas y 32 minutos)"
                + "\n2- super mariano y su brother (1 hora y 32 minutos)"
                + "\n3- la pasion del crisol (2 horas y 6 minutos)"
                + "\n4- the true show (2 horas y 6 minutos)"
                + "\n5- lo que el aire se volo (3 horas y 58 minutos)"
                + "\n6- volver"
            );

            opcion = in.nextInt();

            String[] horarios;

            switch (opcion) {

                case 1:
                    titulo = "jarry popote";
                    sala = 1;
                    horarios = new String[]{"17:30", "20:30", "23:30"};
                    break;

                case 2:
                    titulo = "super mariano y su brother";
                    horarios = new String[]{"14:00", "16:00", "19:00"};
                    sala = 2;
                    break;

                case 3:
                    titulo = "la pasion del crisol";
                    horarios = new String[]{"12:00", "15:00", "20:00"};
                    sala = 3;
                    break;

                case 4:
                    titulo = "the true show";
                    horarios = new String[]{"13:00", "16:00", "21:00"};
                    sala = 4;
                    break;

                case 5:
                    titulo = "lo que el aire se volo";
                    horarios = new String[]{"10:00", "15:00", "20:00"};
                    sala = 5;
                    break;

                case 6:
                    System.out.println("Un momento...\n\n");
                    bandera = false;
                    continue;

                default:
                    System.out.println("Opcion incorrecta.");
                    continue;
            }
            System.out.println(
                "\nElija un dia:"
                + "\n1- lunes"
                + "\n2- martes"
                + "\n3- miercoles"
                + "\n4- jueves"
                + "\n5- viernes"
                + "\n6- sabado"
                + "\n7- domingo"
            );

            dia = in.nextInt();

            if (dia < 1 || dia > 7) {
                System.out.println("Dia incorrecto.");
                continue;
            }
            System.out.println("\nElija un horario:");

            for (int i = 0; i < horarios.length; i++) {
                System.out.println((i + 1) + "- " + horarios[i]);
            }

            hora = in.nextInt();

            if (hora < 1 || hora > horarios.length) {
                System.out.println("Horario incorrecto.");
                continue;
            }

            horario = horarios[hora - 1];

            butaca = butacas(titulo);

            if (butaca == null) {
                System.out.println("No se pudo seleccionar la butaca.");
                continue;
            }
            
            System.out.println("\nProcediendo al pago...\n");

            pagado = pago(dia);

            guardarCompra(
                titulo,
                horario,
                sala,
                pagado,
                butaca,
                usuario
            );

        }
        return null;
    }

    public String butacas(String funcion) {

        String ruta = "src/segundo/parcial/progra/ii/butacas.json";

        leer_archivos_butacas cargar_sala =
                new leer_archivos_butacas();

        try {

            HashMap<String, ArrayList<ArrayList<String>>> salas =
                    cargar_sala.leerB(ruta);

            ArrayList<ArrayList<String>> matriz = salas.get(funcion);

            if (matriz == null) {
                System.out.println("No se encontro la funcion.");
                return null;
            }

            System.out.println("\nButacas disponibles:\n");

            System.out.printf("%-5s", " ");

            for (int j = 0; j < matriz.get(0).size(); j++) {
                System.out.printf("%-7s", (char) ('A' + j));
            }

            System.out.println("\n");

            for (int i = 0; i < matriz.size(); i++) {

                System.out.printf("%-5d", i + 1);

                for (int j = 0; j < matriz.get(i).size(); j++) {

                    System.out.printf(
                        "%-7s",
                        matriz.get(i).get(j)
                    );

                }

                System.out.println();
            }

            System.out.println("\n[x] Ocupada    [ ] Disponible");
            System.out.println(
                "\nIngrese la butaca que desea comprar (ejemplo A4):"
            );

            String seleccion = in.next().toUpperCase();
            if (!seleccion.matches("[A-Z][0-9]+")) {
                System.out.println("Formato de butaca incorrecto.");
                return null;
            }

            int columna = seleccion.charAt(0) - 'A';
            int fila = Integer.parseInt(seleccion.substring(1)) - 1;
            if (fila < 0 || fila >= matriz.size()
                    || columna < 0
                    || columna >= matriz.get(fila).size()) {

                System.out.println("La butaca no existe.");
                return null;
            }
            String estado = matriz.get(fila).get(columna);

            if (estado.equalsIgnoreCase("[x]")) {

                System.out.println("La butaca ya esta ocupada.");
                return null;
            }
            matriz.get(fila).set(columna, "[x]");
            cargar_sala.escribirB(salas, ruta);

            System.out.println(
                "\nButaca " + seleccion + " reservada correctamente."
            );

            return seleccion;

        } catch (IOException e) {

            System.out.println("Error al leer o guardar las butacas.");

        } catch (NumberFormatException e) {

            System.out.println("Numero de fila incorrecto.");

        }

        return null;
    }
    public void guardarCompra(
            String titulo, String horario, int sala, int importe, String butaca, HashMap<String, Object> usuario) {

        String ruta = "src/segundo/parcial/progra/ii/reservas.json";

        leer_archivos_comprobante archivo =
                new leer_archivos_comprobante();

        try {

            HashMap<String, HashMap<String, String>> comprobantes =
                    archivo.leerC(ruta);

            int ultimo_numero = 0;
            for (String clave : comprobantes.keySet()) {

                int numero = Integer.parseInt(clave);

                if (numero > ultimo_numero) {
                    ultimo_numero = numero;
                }
            }

            int nuevo_numero = ultimo_numero + 1;
            
            HashMap<String, HashMap<String, String>> ticket = new HashMap<>();

            HashMap<String, String> datos = new HashMap<>();

            datos.put("titulo", titulo);
            datos.put("duración", horario);
            datos.put("sala", String.valueOf(sala));
            datos.put("importe", String.valueOf(importe));
            datos.put("butaca", butaca);
            datos.put("num_comprobante", String.valueOf(nuevo_numero));

            ticket.put(String.valueOf(nuevo_numero), datos);
            
            archivo.escribirC(ruta, ticket);
            
            String usu = (String) usuario.get("usuario");
            
            guardar_importe(nuevo_numero, usu);

            System.out.println("\n==============================");
            System.out.println("      COMPRA EXITOSA");
            System.out.println("==============================");

            System.out.println("Numero de comprobante: " + nuevo_numero);
            System.out.println("Pelicula: " + titulo);
            System.out.println("Horario: " + horario);
            System.out.println("Sala: " + sala);
            System.out.println("Butaca: " + butaca);
            System.out.println("Importe: $" + importe);

            System.out.println("==============================");

        } catch (IOException e) {

            System.out.println("Error al guardar el comprobante.");

        }
    }
}
