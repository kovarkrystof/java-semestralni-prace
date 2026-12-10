package model;

public class PratelskeNpc extends Npc {
    private boolean ukolSplnen;

    public PratelskeNpc(String id, String jmeno, String dialog) {
        super(id, jmeno, dialog);
        this.ukolSplnen = false;
    }

    public boolean isUkolSplnen() {
        return ukolSplnen;
    }

    public void setUkolSplnen(boolean ukolSplnen) {
        this.ukolSplnen = ukolSplnen;
    }

    @Override
    public String interaguj(Hrac hrac) {
        if (getId().equals("vratny") && hrac.maZapalenouPochoden()) {
            return getJmeno() + ": \"Mas zapalenou pochoden. Hodne stesti v zalari!\"";
        }

        if (getId().equals("ucenec")) {
            Predmet mec = null;
            for (Predmet p : hrac.getInventar()) {
                if (p.getId().equals("mec")) {
                    mec = p;
                }
            }

            if (mec == null) {
                return getJmeno() + ": \"" + getDialog() + "\"";
            }
            if (mec.getUtok() == 35) {
                return getJmeno() + ": \"Tvuj mec je pripraven k boji.\"";
            }
            mec.naostri();
            ukolSplnen = true;
            return getJmeno() + ": \"Naostril jsem ti mec!\"";
        }

        return getJmeno() + ": \"" + getDialog() + "\"";
    }
}