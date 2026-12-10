
package model;

public abstract class Npc {
    private String id;
    private String jmeno;
    private String dialog;

    public Npc(String id, String jmeno, String dialog) {
        this.id = id;
        this.jmeno = jmeno;
        this.dialog = dialog;
    }

    public String getId() {
        return id;
    }

    public String getJmeno() {
        return jmeno;
    }

    public String getDialog() {
        return dialog;
    }

    public abstract String interaguj(Hrac hrac);
}