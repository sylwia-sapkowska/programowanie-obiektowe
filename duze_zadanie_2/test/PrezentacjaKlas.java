// Prezentacja klas w działaniu, zgodnie z treścią zadania.
package test;

import totolotek.system.*;
import totolotek.gracze.*;
import java.util.ArrayList;
import java.util.List;
import static totolotek.system.CentralaTotolotka.instancjaCentrali;
import totolotek.generator_liczb.TestowaMaszynaLosująca;

public class PrezentacjaKlas {
    public static void main(String[] args) {
        // Utworzenie centrali i kolektur
        Broker broker = new Broker();
        BudżetPaństwa budżet = new BudżetPaństwa();
        // tworzymy instancję CentraliTotolotka
        // można manipulować liczbą typowanych liczb, aby sprawdzić różne scenariusze
        new CentralaTotolotka(new Kwota(1_000_000_0_00L), budżet, new TestowaMaszynaLosująca(30));
        instancjaCentrali.podpiszUmowęZBrokerem(broker);

        // tworzymy 10 kolektur
        Kolektura[] kolektury = new Kolektura[10];
        for (int i = 0; i < 10; i++) {
            kolektury[i] = new Kolektura();
        }

        // Utworzenie graczy: po 5000 każdego rodzaju
        int liczbaGraczy = 5000;
        Gracz[] minimalistyczni = new GraczMinimalista[liczbaGraczy];
        Gracz[] losowi = new GraczLosowy[liczbaGraczy];
        Gracz[] stałoliczbowi = new GraczRegularny[liczbaGraczy];
        Gracz[] stałoblankietowi = new GraczStałoblankietowy[liczbaGraczy];

        for (int i = 0; i < liczbaGraczy; i++) {
            int idx = instancjaCentrali.generatorLiczb.losujLiczbę(1, 10);
            minimalistyczni[i] = new GraczMinimalista("Jan", "Minimalistyczny", "9001010000" + i, kolektury[idx-1], new Kwota(10_000_00));
            losowi[i] = new GraczLosowy("Adrian", "Losowy", "1234521242" + i);
            List<Integer> ulubioneLiczby = new ArrayList<>();
            for (int j = 0; j < Zakład.LICZBA_TYPOWANYCH_LICZB; j++) {
                ulubioneLiczby.add((j*i)%Zakład.MAX_TYPOWANA_LICZBA+1);
            }
            stałoliczbowi[i] = new GraczStałoliczbowy("Mikołaj", "Stałoliczbowy", "8001010000" + i, 
                            List.of(kolektury[idx-1], kolektury[(idx+5)%10], kolektury[(idx+7)%10]), ulubioneLiczby, new Kwota(10_000_00));

            List<Zakład> zakłady = new ArrayList<>();
            for (int j = 0; j < 8; j++) {
                zakłady.add(instancjaCentrali.generatorLiczb.losowyDobryZakład());
            }
            Blankiet blankiet = new Blankiet(zakłady, instancjaCentrali.generatorLiczb.losujLiczbę(1, 10));
            stałoblankietowi[i] = new GraczStałoblankietowy("Sylwia", "Stałoblankietowa", "7001010000" + i,
                    List.of(kolektury[idx-1], kolektury[(idx+3)%10], kolektury[(idx+8)%10]),
                    instancjaCentrali.generatorLiczb.losujLiczbę(1, 5), blankiet, new Kwota(10_000_00));

            broker.dodajGracza(minimalistyczni[i]);
            broker.dodajGracza(losowi[i]);
            broker.dodajGracza(stałoliczbowi[i]);
            broker.dodajGracza(stałoblankietowi[i]);
        }

        // tworzymy 20 losowań
        for (int i = 1; i <= 20; i++){
            instancjaCentrali.utwórzLosowanie();
        }
        for (int numerLosowania = 1; numerLosowania <= 20; numerLosowania++) {
            // Gracze kupują kupony
            for (Gracz g : minimalistyczni) g.kupKupon();
            for (Gracz g : losowi) g.kupKupon();
            for (Gracz g : stałoliczbowi) g.kupKupon();
            for (Gracz g : stałoblankietowi) g.kupKupon();

            // Przeprowadzamy faktyczne losowanie
            instancjaCentrali.przeprowadźLosowanie();
            // w międzyczasie gracze są powiadamiani o wynikach losowania
            // i jeśli to ich dotyczy, to odbierają wygrane środki
        }

        // Wyświetlenie wyników
        System.out.println("Podsumowanie:");

        System.out.println(instancjaCentrali);

        System.out.println(budżet);
    }
}
