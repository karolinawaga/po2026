package symulator;

public class Samochod extends Thread {
    private boolean stanWlaczenia ;
    private String NrSamochodu;
    private String model;
    private double predkoscMax;
    private Silnik silnik ;
    private SkrzyniaBiegow skrzynia;
    private Sprzeglo sprzeglo;
    private Pozycja  aktualnaPozycja;
    private Pozycja cel ;

    private static final double STALA_A = 0.01;
    public Samochod() {
        this.aktualnaPozycja = new Pozycja();
        start();
    }
    public Samochod(String NrSamochodu, String model,double predkoscMax,
                    Silnik silnik, SkrzyniaBiegow skrzynia, Sprzeglo sprzeglo, Pozycja aktualnaPozycja) {
        this.NrSamochodu = NrSamochodu;
        this.model = model;
        this.predkoscMax = predkoscMax;
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.sprzeglo = sprzeglo;
        this.aktualnaPozycja = aktualnaPozycja != null ? aktualnaPozycja : new Pozycja();
        start();
    }

    public void wlacz() {
        stanWlaczenia =true;
        if (silnik != null) {
            silnik.uruchom();
        }
    }
    public void wylacz() {
        stanWlaczenia = false;
        if (silnik != null) {
            silnik.zatrzymaj();
        }
        if (skrzynia != null) {
            skrzynia.zerujBieg();
        }
    }
    public SkrzyniaBiegow getSkrzynia() {
        return skrzynia;
    }
    public Silnik getSilnik() {
        return silnik;
    }
    public Sprzeglo getSprzeglo() {
        return sprzeglo;
    }
    public String getNrSamochodu() {
        return NrSamochodu;
    }
    public String getModel() {
        return model;
    }
    public boolean isStanWlaczenia() {
        return stanWlaczenia;
    }
    @Override
    public String toString() {
        return model + " (" + NrSamochodu + ")";
    }
    public void jedzDo(Pozycja nowaPozycja) {
        this.cel = nowaPozycja;
    }

    public double getPredkosc() {
        if (!stanWlaczenia || silnik == null || skrzynia == null) {
            return 0.0;
        }
        double v = silnik.getObroty() * skrzynia.getAktPrzelozenie() * STALA_A;
        return Math.min(Math.max(v, 0.0), predkoscMax > 0.0 ? predkoscMax : v);
    }
    public Pozycja getAktPozycja() {
        return aktualnaPozycja;
    }
    @Override
    public void run() {
        double deltat = 0.1;
        while (true) {
            if (cel != null) {
                aktualnaPozycja.przemiesc(deltat, getPredkosc(), cel);
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}