package model;

public class Nepritel extends Npc {
    private int zivoty;
    private int utok;

    public Nepritel(String id, String jmeno, String dialog, int zivoty, int utok) {
        super(id, jmeno, dialog);
        this.zivoty = zivoty;
        this.utok = utok;
    }

    public int getZivoty() {
        return zivoty;
    }

    public void setZivoty(int zivoty) {
        if (zivoty < 0) {
            zivoty = 0;
        }
        this.zivoty = zivoty;
    }

    public int getUtocnaSila() {
        return utok;
    }

    public boolean isNazivu() {
        return zivoty > 0;
    }

    public void utrpPoskozeni(int poskozeni) {
        setZivoty(zivoty - poskozeni);
    }

    @Override
    public String interaguj(Hrac hrac) {
        if (!isNazivu()) {
            return getJmeno() + " je porazen.";
        }
        return getJmeno() + ": \"" + getDialog() + "\"";
    }
}