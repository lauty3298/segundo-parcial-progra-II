/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package segundo.parcial.progra.ii;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

/**
 *
 * @author jackspock
 */
public class cartelera {
    
    public String peliculas() {
        
        int opcion;
        boolean bandera = true; 
        Scanner in = new Scanner(System.in);
        HashMap<String, HashMap<String, String>> funcion;
        
        while (bandera == true) { 
            
            //aca los nombres son una referencia para evitar infracciones por derecho de autor
            
            System.out.println(
                    "elija una pelicula disponible: "
                    + "\n1-jarrys popote (2 horas y 32 minutos)"
                    + "\n2- super mariano y su brother (1 hora y 32 minutos)"
                    + "\n3- la pasion del crisol (2 horas y 6 minutos)"
                    + "\n4- the true show (2 horas y 6 minutos)"
                    + "\n5- lo que el aire se volo (3 horas y 58 minutos)"
                    + "\n6- volver");
            opcion = in.nextInt();
            
            switch (opcion) {
                
            case 1:
                butacas("jarrys popote");
                break;
            case 2:
                butacas("super mariano y su brother");
                break;
            case 3:
                butacas("la pasion del crisol");
                break;
            case 4:
                butacas("the true show");
                break;
            case 5:
                butacas("lo que el aire se volo");
                break;
            case 6:
                System.out.println("un momento...");
                bandera = false;
                break;    
            default:
                throw new AssertionError();
        }
            
        }
    
        return null;
    }
    
    public String butacas(String funcion) {

        leer_archivos_butacas cargar_sala = new leer_archivos_butacas();

        try {

            HashMap<String, ArrayList<ArrayList<String>>> salas =
                    cargar_sala.leer("butacas.json");

            ArrayList<ArrayList<String>> butacas = salas.get("funcion_1");

            for (int i = 0; i < butacas.size(); i++) {

                for (int j = 0; j < butacas.get(i).size(); j++) {

                    System.out.print(butacas.get(i).get(j) + " ");

                }

                System.out.println();
            }

        } catch (IOException e) {

            System.out.println("Error al leer las butacas.");

        }

        return null;
    }   
    
}
