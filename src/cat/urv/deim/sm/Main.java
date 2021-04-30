package cat.urv.deim.sm;

/**
 * Creat per Xavier Vallverdú i Poblet
 * URV - GESST - SM
 * 17 de març de 2021
 */

import java.io.File;  // Import the File class
import java.io.FileNotFoundException;  // Import this class to handle errors
import java.util.Scanner; // Import the Scanner class to read text files
import java.io.*;
/*import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;*/


public class Main {
    public static void main(String[] args) throws IOException {

        //ESCRIPTURA EN BINARI
        DataOutputStream arxiu_sortida = null;
        try {
            arxiu_sortida = new DataOutputStream(new FileOutputStream("E:\\URV\\2Q\\Serveis Multimedia\\Sortida.dat"));
            //arxiu_sortida.writeInt(255);
            arxiu_sortida.writeByte(255);
        } catch (Exception e) {
            System.out.println("No ha funcionat");
        } finally {
            arxiu_sortida.close();
        }
/*
        //INTERACCIÓ AMB L'USUARI
        System.out.println("Compressor d'imatges v1.0");
        System.out.println("=========================");
        System.out.println("\nLa imatge que voleu comprimir és d'un logotip? (si/no)");
        BufferedReader  lectura_teclat= new BufferedReader(new InputStreamReader(System.in));
        String lectura_teclat_str = lectura_teclat.readLine().toLowerCase();

        boolean logo;
        switch (lectura_teclat_str){
            case 'si':  logo=true;
                break;
            case 'no':
            default:
                logo=false;
                break;
        }


        if(lectura_teclat_str=='si'){

        }
*/
        boolean ascii = false;
        try {
            File fitxer = new File("E:\\URV\\2Q\\Serveis Multimedia\\urv.pgm");
            Scanner myReader = new Scanner(fitxer);

            int i = 0, j = 0, linia = 0;
            int element;
            String data;

// LECTURA DE CAPÇALERA //////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            String capçalera[] = new String[3];

            while (linia < 3) {
                data = myReader.nextLine();
                if (data.charAt(0) != '#') {
                    capçalera[linia] = data;

                    linia++;
                } else {
                    System.out.println("Comentari linia " + linia + ": " + data);
                }
            }

            //lectura codificacio
            if (capçalera[0].equals("P2")) {
                System.out.println("És ASCII");
                ascii = true;
            }

            //lectura mides
            String[] mesures = capçalera[1].split(String.valueOf(' '));
            System.out.println("amplada: " + mesures[0]);
            System.out.println("alçada: " + mesures[1]);
            int amplada = Integer.parseInt(mesures[0]);
            int alçada = Integer.parseInt(mesures[1]);
            int[][] matriu = new int[alçada][amplada];

            //lectura profunditat color
            String colors = capçalera[2];
            System.out.println("colors: " + colors);


            while (myReader.hasNextLine()) {
                data = myReader.nextLine();
                element = Integer.parseInt(data);
                if (i >= amplada) {
                    i = 0;
                    j++;
                }
                if (j < alçada) {
                    //System.out.print('#');
                    // System.out.print(j+"-"+i);
                    matriu[j][i] = element;
                    i++;
                }
            }

            //blocs de 8 x 8, d'esquerra a dreta, de dalt a baix
            //quants blocs? es pot optimitzar amb el residu, buscant divisor
            int n = 8, m = 8, k, l;
            int actual, anterior = -1, rle_compta;
            int cadena[];
            String file = "E:\\URV\\2Q\\Serveis Multimedia\\comprimit.bin";
            Writer write = null;

            DataOutputStream output1 = new DataOutputStream(new FileOutputStream("E:\\URV\\2Q\\Serveis Multimedia\\comprimit.dat"));

            int x = amplada / n;
            int y = alçada / m;
            System.out.println("columnes: " + x);
            System.out.println("files: " + y);

            System.out.println("ultima  columna: " + amplada % n);
            System.out.println("ultima fila: " + alçada % m);
            System.out.println("___________________________________________");


            try {

                write = new BufferedWriter(new OutputStreamWriter(
                        new FileOutputStream(file), "UTF16"));
                for (l = 0; l < y; l++) {
                    for (k = 0; k < x; k++) {
                        //////////////////////////////////////// RECORREM LA SUBIMATGE
                        for (j = l * m; j < m * (l + 1); j++) {
                            anterior = -1;
                            rle_compta = 0;
                            //--------------------------------------
                            for (i = k * n; i < n * (k + 1); i++) {
                                actual = matriu[j][i];
                                if (actual == anterior) {
                                    rle_compta++;
                                } else if (anterior != -1) {
                                    System.out.print(anterior);
                                    System.out.print("-" + rle_compta + ",");
                                    rle_compta = 1;
                                } else {//és el primer de la fila
                                    rle_compta = 1;
                                }
                                anterior = actual;
                            }
                            System.out.print(anterior);
                            System.out.print("," + rle_compta);
                            System.out.print(" | ");

                            write.write(anterior);
                            write.write(rle_compta);
                            output1.writeByte(anterior);
                            output1.writeByte(rle_compta);
                        }
                        System.out.println("__");

                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                write.close();
                output1.close();
            }

            //DESCOMPRIMIR


/*
            for(j=0;j<amplada;j++){
                for(i=0;i<amplada;i++) {
                    System.out.print(matriu[j][i]);
                    System.out.print("|");
                }
                System.out.println('.');
            }


            for(j=0;j<amplada;j++){
                for(i=0;i<amplada;i++) {
                    System.out.print(matriu[j][i]);
                    System.out.print("|");
                }
                System.out.println('.');
            }

 */
            myReader.close();

            File fitxer_comp = new File(file);
            if (fitxer_comp.exists()) {
                System.out.println("Mida del fitxer comprimit " + fitxer_comp.length());
            } else {
                System.out.println("El fitxer no existeix.");
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(fitxer_comp), "UTF-16"));
            String line = reader.readLine();
            while (line != null) {
                for (m = 0; m < line.length(); m++) {
                    n = (int) line.trim().charAt(m);
                    System.out.println(n);
                }
                line = reader.readLine();
            }


/*
            try {
                Scanner lector = new Scanner(fitxer_comp);
                String valor = lector.nextLine();
                System.out.println(valor);
                while (lector.hasNextLine()) {
                    valor = lector.nextLine();
                    System.out.println(valor);
                    System.out.println("hola");
                }
                lector.close();
            } catch (FileNotFoundException e) {
                System.out.println("An error occurred.");
                e.printStackTrace();
            }*/

        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }


    }



}