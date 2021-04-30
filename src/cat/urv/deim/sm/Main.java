package cat.urv.deim.sm;

import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Creat per Xavier Vallverdú i Poblet
 * URV - GESST - SM
 * 17 de març de 2021
 */

//import java.io.*;


public class Main {
    public static void main(String[] args) throws IOException {
        Imatge prova1=new Imatge(true,"urv.pgm");
        prova1.llegeix_imatge();
        prova1.comprimeix();
        prova1.genera_comprimit();

    }
}