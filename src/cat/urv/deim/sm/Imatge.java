package cat.urv.deim.sm;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner; // Import the Scanner class to read text files


public class Imatge {
    private boolean logo; //variable que indica si la imatge és d'un logo (true) o no (false)
    private String nom_arxiu; //nom de l'arxiu, amb extensió

    private boolean ascii=false;
    private int amplada;  //amplada de la imatge en píxels
    private int alçada;   //alçada de la imatge en píxels
    private int colors;   //número de colors (generalment 256)
    private List<String> comentaris;    //Com que no sabem quants comentaris hi haurà, els posarem en un array de mida indefinida: una llista

    private String ruta="E:\\URV\\2Q\\Serveis Multimedia\\";
    private File fitxer;
    private Scanner lector;

    private int[][] matriu;         //matriu que crearem amb [amplada,alçada] de la imatge
    private List<int>[][] matriu_comp;  //matriu de [m,n] subimatges amb el resultat de RLE
    private int[][] matriu_direccio_rle; //guardarà 1 si és horitzontal i 0 si és vertical


    public Imatge(boolean logo, String nom_arxiu){
        this.logo=logo;
        this.nom_arxiu=nom_arxiu;
    }

    public void llegeix_imatge() throws FileNotFoundException {

        this.fitxer = new File(new StringBuilder().append(ruta).append(nom_arxiu).toString()); //obrim el fitxer nom_arxiu ubicat a la ruta

        //creem un lector de fitxer
        try {
            this.lector = new Scanner(this.fitxer);
            this.llegeixCapçalera();           //llegim la info de la capçalera [ascii][amplada][alçada][colors]+[comentaris]
        } catch (Exception e) {
            this.ascii=false;
        }

        this.creaMatriu();  //passem de l'arxiu imatge a una matriu en memòria

    }

    private void comprimeix() {
        //blocs de 8 x 8, d'esquerra a dreta, de dalt a baix
        //quants blocs? es pot optimitzar amb el residu, buscant divisor

        int k,l;                                //variables auxiliars pels comptadors
        int n = 8, m = 8;                           //submatrius de la matriu M x N

        this.matriu_comp=new List<int>[m][n];   //inicialitzem la matriu_comp, matriu que guarda eñl resultat resultat de rle

        List<int> result_h = new ArrayList<int>(); //array on aniran color1|repeticions|color2|rep|color3|rep....
        List<int> result_v = new ArrayList<int>(); //array on aniran color1|repeticions|color2|rep|color3|rep....

        int x = this.amplada / m;
        int y = this.alçada / n;

        System.out.println("columnes: " + x);
        System.out.println("files: " + y);
        System.out.println("ultima  columna: " + amplada % m);
        System.out.println("ultima fila: " + alçada % n);

        //RECORREM ELS BLOCS (subimatges)

        for (l = 0; l < m; l++) {           // l: valors eix x que identifica la subimatge
            for (k = 0; k < n; k++) {       // k: valors eix y que identifica la subimatges

                //RECORREM LA SUBIMATGE
                result_h = recorre_subimatge(true, k, l, m, n, x, y);
                result_v = recorre_subimatge(false, k, l, m, n, x, y);

                if (result_h.size() > result_v.size()) {
                    //Donem el result_v com a bo
                    guarda(l, k, result_v);
                } else {
                    //Donem el result_h com a bo
                    guarda(l, k, result_h);
                }
            }
        }
    }

    private void guarda(int l, int k, List<int> resultat) {

        this.matriu_comp[l][k]=resultat;    //Guarda la llista de Colors|Repeticions d'una subimatge a la posició m n de la matriu_comp
    }

    private int recorre_subimatge(boolean horitzontal, int k, int l, int m, int n, int x, int y) {

        int i,j;

        int actual, anterior = -1, rle_compta;      //variables auxiliars de contingut

        List<int> px_iguals = new ArrayList<int>(); //array on aniran color1|repeticions|color2|rep|color3|rep....

        int ini_x = l * x;                                      //valor x de la matriu on començarà la submatriu
        int fin_x = (l == m - 1) ? this.amplada : x * (l + 1);  //valor x on acaba la submatriu
        //l'ultima submatriu tindrà amplada m + el resto

        for (j = ini_x; j < fin_x; j++) {       // j: valors eix x de la matriu

            anterior = -1;      //comencem amb un valor -1 (fora de rang) perque no hi ha pixel anterior al [0,0]
            rle_compta = 0;     //variable que acumula el nombre de píxels iguals

            int ini_y = k * y;                                      //valor y de la matriu on començarà la submatriu
            int fin_y = (k == n - 1) ? this.alçada : y * (k + 1);   //valor y on acaba la submatriu
            //l'ultima submatriu tindrà alçada n + el resto

            for (i = ini_y; i < fin_y; i++) {   // i: valors eix y de la matriu
                (horitzontal)? actual = matriu[j][i]:actual = matriu[i][j];

                //Comparem el valor del pixel actual amb l'anterior
                if (actual == anterior) {
                    rle_compta++;           //si són iguals augmentem el comptador de pixels iguals seguits en 1
                }
                else if (anterior != -1) {
                    //com que hem canviat de color, guardem el color anterior i les repeticions
                    px_iguals.add(anterior);
                    px_iguals.add(rle_compta);
                    rle_compta = 1;
                }
                else {  //és el primer de la fila o de l'anterior ja s'han comptat 256
                    rle_compta = 1;
                }
                (rle_compta < 256) ? anterior = actual : anterior = -2; //com a màxim comptem 256 pixels iguals seguits
            }
            System.out.print(anterior);
            System.out.print("," + rle_compta);
            System.out.print(" | ");

        }
        return px_iguals;
    }

    private void creaMatriu() {
        int i = 0, j = 0;
        int element;
        String data;
        this.matriu = new int[this.alçada][this.amplada];
        while (this.lector.hasNextLine()) {
            data = this.lector.nextLine();
            element = Integer.parseInt(data);
            if (i >= this.amplada) {
                i = 0;
                j++;
            }
            if (j < this.alçada) {
                this.matriu[j][i] = element;
                i++;
            }
        }
    }

    public boolean llegeixCapçalera(){

        String data;
        String capçalera[] = new String[3];
        int linia = 0;

        this.comentaris=new ArrayList<String>();

        //Posa les tres primeres línies de l'arxiu a l'array capçalera
        //Els comentaris, indicats per #, els inclou en una llista a banda
        while (linia < 3) {
            data = this.lector.nextLine();
            if (data.charAt(0) != '#') {
                capçalera[linia] = data;
                linia++;
            } else {
                //System.out.println("Comentari linia " + linia + ": " + data);
                this.comentaris.add(data);
            }
        }

        //lectura codificacio
        if (capçalera[0].equals("P2")) {
            //System.out.println("És ASCII");
            this.ascii = true;

            //lectura mides
            String[] mesures = capçalera[1].split(String.valueOf(' '));

            this.amplada = Integer.parseInt(mesures[0]);
            this.alçada = Integer.parseInt(mesures[1]);

            //lectura profunditat color
            this.colors = Integer.parseInt(capçalera[2]);
        }
        return this.ascii;

    }


    public boolean isLogo() {
        return logo;
    }

    public void setLogo(boolean logo) {
        this.logo = logo;
    }

    public String getNom_arxiu() {
        return nom_arxiu;
    }

    public void setNom_arxiu(String nom_arxiu) {
        this.nom_arxiu = nom_arxiu;
    }

    public int getAmplada() {
        return amplada;
    }

    public void setAmplada(int amplada) {
        this.amplada = amplada;
    }

    public int getAlçada() {
        return alçada;
    }

    public void setAlçada(int alçada) {
        this.alçada = alçada;
    }

    public int getColors() {
        return colors;
    }

    public void setColors(int colors) {
        this.colors = colors;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public File getFitxer() {
        return fitxer;
    }

    public void setFitxer(File fitxer) {
        this.fitxer = fitxer;
    }

    public List<String> getComentaris() {
        return comentaris;
    }

}
