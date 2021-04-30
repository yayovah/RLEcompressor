package cat.urv.deim.sm;

import java.util.List;

public class subimatge {
    private int x;
    private int y;
    private boolean horitzontal;
    private List<Integer> matriu_comp;  //resultat de RLE
    private int mida;

    public subimatge(int x, int y, boolean horitontal, List<Integer> matriu_comp, int mida) {
        this.x = x;
        this.y = y;
        this.horitzontal = horitontal;
        this.matriu_comp = matriu_comp;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public boolean isHoritzontal() {
        return horitzontal;
    }

    public void setHoritontal(boolean horitontal) {
        this.horitzontal = horitontal;
    }

    public List<Integer> getMatriu_comp() {
        return matriu_comp;
    }

    public void setMatriu_comp(List<Integer> matriu_comp) {
        this.matriu_comp = matriu_comp;
    }

    public int getMida() {
        return mida;
    }

    public void setMida(int mida) {
        this.mida = mida;
    }
}
