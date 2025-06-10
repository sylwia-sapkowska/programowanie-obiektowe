package totolotek.gracze;
import totolotek.system.Blankiet;
import totolotek.system.Kolektura;
import totolotek.system.Zakład;
import totolotek.system.Kwota;
import static totolotek.system.CentralaTotolotka.instancjaCentrali;
import java.util.List;

// Gracz minimalista ma swoją jedną ulubioną kolekturę, wiec po prostu ta lista będzie jednoelementowa    
public class GraczMinimalista extends GraczRegularny {
    public GraczMinimalista(String imię, String nazwisko, String pesel, Kolektura ulubionaKolektura, Kwota początkowaKwota) {
        super(imię, nazwisko, pesel, List.of(ulubionaKolektura), początkowaKwota);
    }

    @Override
    public Blankiet wypiszBlankiet() {
        // Gracz minimalista wypełnia tylko jeden losowo wybrany zakład
        Zakład zakład = instancjaCentrali.generatorLiczb.losowyDobryZakład();
        return new Blankiet(List.of(zakład), 1);
    }

}