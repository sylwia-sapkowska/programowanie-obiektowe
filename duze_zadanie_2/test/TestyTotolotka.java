package test;

import static org.junit.jupiter.api.Assertions.*;
import static totolotek.system.CentralaTotolotka.instancjaCentrali;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import totolotek.system.*;
import totolotek.wyjątki.LiczbaPozaZakresemException;
import totolotek.wyjątki.LosowanieJeszczeSięNieOdbyłoException;
import totolotek.gracze.*;
import totolotek.generator_liczb.TestowaMaszynaLosująca;

public class TestyTotolotka {

    @Nested
    class TestyZakładu {
        @Test
        void poprawnaListaLiczb() {
            Zakład z = new Zakład(List.of(1, 2, 3, 4, 5, 6), false);
            assertEquals(6, z.dajTypowaneLiczby().size());
        }

        @Test
        void zaMałoLiczb() {
            assertDoesNotThrow(() -> new Zakład(List.of(1, 2, 3), false));
        }

        @Test
        void liczbyPozaZakresem() {
            assertThrows(LiczbaPozaZakresemException.class, () ->
                new Zakład(List.of(0, 2, 3, 4, 5, 6), false)
            );
            assertThrows(LiczbaPozaZakresemException.class, () ->
                new Zakład(List.of(1, 2, 3, 4, 5, 100), false)
            );
        }

        @Test
        void nullArgument() {
            assertThrows(NullPointerException.class, () ->
                new Zakład(null, true)
            );
        }
    }

    @Nested
    class TestyBlankietu {
        Zakład z;

        @BeforeEach
        void przygotuj() {
            z = new Zakład(List.of(1,2,3,4,5,6), false);
        }

        @Test
        void poprawnyBlankiet() {
            Blankiet b = new Blankiet(List.of(z, z), 5);
            assertEquals(2, b.dajZakłady().size());
        }

        @Test
        void pustaListaZakladow() {
            assertDoesNotThrow(() -> new Blankiet(List.of(), 1));
        }

        @Test
        void nieprawidłowyZakresLosowań() {
            assertThrows(LiczbaPozaZakresemException.class, () ->
                new Blankiet(List.of(z), 0)
            );
            assertThrows(LiczbaPozaZakresemException.class, () ->
                new Blankiet(List.of(z), 11)
            );
        }

        @Test
        void nullArgs() {
            assertThrows(NullPointerException.class, () ->
                new Blankiet(null, 1)
            );
        }
    }

    @Nested
    class TestySprzedażyKuponu {
        CentralaTotolotka centrala;
        BudżetPaństwa budzet;
        Kolektura kolektura;

        @BeforeEach
        void przygotuj() {
            budzet = new BudżetPaństwa();
            centrala = new CentralaTotolotka(new Kwota(1_000_000_00L), budzet, new TestowaMaszynaLosująca(10));
            kolektura = new Kolektura();
            centrala.podpiszUmowęZBrokerem(new totolotek.system.Broker());
        }

        @Test
        void sprzedażZmieniaStanyISpodatek() {
            GraczStałoblankietowy gracz = new GraczStałoblankietowy(
                "Test", "User", "000000000000", List.of(kolektura), 1,
                new Blankiet(List.of(new Zakład(List.of(1,2,3,4,5,6), false)), 1), 
                new Kwota(1000_00)
            );
            gracz.dodajŚrodki(new Kwota(5000));
            Kwota przedCentrala = centrala.podajŚrodkiCentrali();
            Kwota przedGracz = gracz.dajŚrodki();
            Kwota podatek = budzet.dajZebranyPodatek();
            assertEquals(podatek, new Kwota(0));

            Kupon kupon = gracz.kupKupon();
            assertNotNull(kupon);

            assertEquals(przedCentrala.suma(kupon.cenaKuponu()).różnica(kupon.podatekKuponu()), centrala.podajŚrodkiCentrali());
            assertEquals(przedGracz.różnica(kupon.cenaKuponu()), gracz.dajŚrodki());
            assertEquals(kupon.podatekKuponu(), new Kwota(60));
            
            assertEquals(podatek.suma(kupon.podatekKuponu()), budzet.dajZebranyPodatek());
        }

        @Test
        void sprzedażPrzyNiewystarczającychŚrodkach() {
            GraczStałoblankietowy poor = new GraczStałoblankietowy(
                "Poor", "User", "111111111111", List.of(kolektura), 1,
                new Blankiet(List.of(new Zakład(List.of(1,2,3,4,5,6), false)), 1),
                new Kwota(0)
            );
            assertEquals(null, poor.kupKupon());
        }

        @Test
        void testInstancjiCentrali() {
            CentralaTotolotka c1 = new CentralaTotolotka(new Kwota(1000), budzet);
            assertSame(c1, CentralaTotolotka.instancjaCentrali);
            CentralaTotolotka c2 = new CentralaTotolotka(new Kwota(2000), budzet);
            assertSame(c2, CentralaTotolotka.instancjaCentrali);
        }

        @Test
        void testLosowanieDajWynikiBeforeThrows() {
            Losowanie l = instancjaCentrali.utwórzLosowanie();
            assertThrows(LosowanieJeszczeSięNieOdbyłoException.class, () -> l.dajWynikiLosowania());
        }
    }
}
