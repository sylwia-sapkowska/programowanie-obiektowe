package totolotek.system;

import java.util.ArrayList;
import java.util.List;
import totolotek.gracze.Gracz;

public class Broker {
    private List<Gracz> gracze;

    public Broker() {
        this.gracze = new ArrayList<>();
    }

    public void dodajGracza(Gracz gracz) {
        if (!gracze.contains(gracz)) {
            gracze.add(gracz);
        }
    }

    void powiadomOWynikachLosowania(int nrLosowania) {
        for (Gracz gracz : gracze) {
            gracz.powiadomGracza(nrLosowania);
        }
    }
}