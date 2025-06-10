// Prezentacja klas w działaniu, głównie metod toString i podstawowych operacji
package test;

import java.util.List;
import totolotek.system.*;
import totolotek.generator_liczb.TestowaMaszynaLosująca;
import totolotek.gracze.*;

public class MałaPrezentacjaKlas {
    public static void main(String[] args) {
        BudżetPaństwa budżet = new BudżetPaństwa();
        Broker broker = new Broker();
        CentralaTotolotka centrala = new CentralaTotolotka(new Kwota(1_000_000), budżet, new TestowaMaszynaLosująca(8));
        centrala.podpiszUmowęZBrokerem(broker);
        System.out.println("Środki centrali: " + centrala.podajŚrodkiCentrali());
        System.out.println("Numer kolejnego losowania: " + centrala.dajNumerKolejnegoLosowania());
       
        Losowanie losowanie = centrala.utwórzLosowanie();
        System.out.println(losowanie);
        Losowanie losowanie2 = centrala.utwórzLosowanie();
        System.out.println(losowanie2);

        Zakład zakład = new Zakład(List.of(1, 2, 3, 4, 5, 6), false);
        Blankiet blankiet = new Blankiet(List.of(zakład), 2);
        System.out.println("Zakład: " + zakład);
        System.out.println("Blankiet: " + blankiet);

        Kolektura kolektura = new Kolektura();
        System.out.println(kolektura);

        GraczStałoblankietowy gracz = new GraczStałoblankietowy("Sylwia", "Sapkowska", "123456789012", 
               List.of(kolektura), 1, blankiet, new Kwota(10_000_00));
    
        System.out.println(gracz);

        gracz.dodajŚrodki(new Kwota(5000));
        System.out.println("Środki gracza: " + gracz.dajŚrodki());
        System.out.println("Gracz kupuje kupon...");
        Kupon kupon = gracz.kupKupon();

        System.out.println();
        System.out.println(kupon);
        System.out.println();

        System.out.println(gracz);

        centrala.przeprowadźLosowanie();

        System.out.println(losowanie);
        System.out.println(losowanie2);

        kolektura.zrealizujWypłatę(gracz, kupon);

        System.out.println("Gracz po realizacji wypłaty: " + gracz);
    
        System.out.println(centrala);

        System.out.println(budżet);
    }
}