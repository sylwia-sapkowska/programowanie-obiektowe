public class Kandydat {
    private String name;
    private int liczbaGlosow;

    Kandydat(String name, int liczbaGlosow) {
        this.name = name;
        this.liczbaGlosow = liczbaGlosow;
    }

    public String dajNazwisko() {
        return name;
    }

    public int dajGlosy(){
        return liczbaGlosow;
    }
}