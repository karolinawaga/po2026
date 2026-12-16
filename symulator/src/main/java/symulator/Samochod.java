package symulator;

import java.util.ArrayList;
import java.util.List;

public class Samochod extends Thread {
    private boolean stanWlaczenia;
    private String NrSamochodu;
    private String model;
    private double predkoscMax;
    private Silnik silnik;
    private SkrzyniaBiegow skrzynia;
    private Sprzeglo sprzeglo;
    private Pozycja aktualnaPozycja;
    private volatile Pozycja cel;
    private final List<SamochodListener> listeners = new ArrayList<>();

    private static final double STALA_A = 0.01;

    public Samochod() {
        this.aktualnaPozycja = new Pozycja();
        setDaemon(true);
        start();
    }

    public Samochod(String NrSamochodu, String model, double predkoscMax,
                    Silnik silnik, SkrzyniaBiegow skrzynia, Sprzeglo sprzeglo, Pozycja aktualnaPozycja) {
        this.NrSamochodu = NrSamochodu;
        this.model = model;
        this.predkoscMax = predkoscMax;
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.sprzeglo = sprzeglo;
        this.aktualnaPozycja = aktualnaPozycja != null ? aktualnaPozycja : new Pozycja();
        setDaemon(true);
        start();
    }

    public void addListener(SamochodListener l) {
        listeners.add(l);
    }

    public void removeListener(SamochodListener l) {
        listeners.remove(l);
    }

    private void notifyListeners() {
        for (SamochodListener l : listeners) {
            l.update();
        }
    }

    public void wlacz() {
        stanWlaczenia = true;
        if (silnik != null) {
            silnik.uruchom();
        }
        notifyListeners();
    }

    public void wylacz() {
        stanWlaczenia = false;
        if (silnik != null) {
            silnik.zatrzymaj();
        }
        if (skrzynia != null) {
            skrzynia.zerujBieg();
        }
        notifyListeners();
    }

    public void zwiekszBieg() throws Exception {
        if (skrzynia != null) {
            skrzynia.zwiekszBieg();
            notifyListeners();
        }
    }

    public void zmniejszBieg() throws Exception {
        if (skrzynia != null) {
            skrzynia.zmniejszBieg();
            notifyListeners();
        }
    }

    public void zwiekszObroty() {
        if (silnik != null) {
            silnik.zwiekszObroty();
            notifyListeners();
        }
    }

    public void zmniejszObroty() {
        if (silnik != null) {
            silnik.zmniejszObroty();
            notifyListeners();
        }
    }

    public void wcisnijSprzeglo() {
        if (sprzeglo != null) {
            sprzeglo.wcisnij();
            notifyListeners();
        }
    }

    public void zwolnijSprzeglo() {
        if (sprzeglo != null) {
            sprzeglo.zwolnij();
            notifyListeners();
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
            Pozycja docelowa = cel;
            double predkosc = getPredkosc();
            if (docelowa != null && predkosc > 0.0) {
                aktualnaPozycja.przemiesc(deltat, predkosc, docelowa);
                notifyListeners();
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
