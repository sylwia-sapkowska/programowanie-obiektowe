public class Main {
    public static void main(String[] args) {
        Kandydat jan = new Kandydat("Jan Kowalski", 100);
        Kandydat anna = new Kandydat("Anna Nowak", 200);
        Kandydat[] kandydaci1 = {jan, anna};

        KomitetWyborczy komitet1 = new KomitetWyborczy("Komitet A", kandydaci1);

        Kandydat piotr = new Kandydat("Piotr Wiśniewski", 200);
        Kandydat zofia = new Kandydat("Zofia Kowalczyk", 100);
        Kandydat[] kandydaci2 = {piotr, zofia};
        KomitetWyborczy komitet2 = new KomitetWyborczy("Komitet B", kandydaci2);
        
        KomitetWyborczy[] komitety = {komitet1, komitet2};
        KomisjaWyborcza komisja = new KomisjaWyborcza(1, 5, komitety);
        komisja.rozdajMandaty();
    }
}