package bankprojekt.basisdaten;

/**
 * stellt ein Konto dar, das von Kindern verwendet werden kann
 * @author Michael
 */
public class Kinderkonto extends Konto {
    /**
     * der maximale erlaubte abzuhebende Betrag
     */
    private static final Geldbetrag MAXIMUM = new Geldbetrag(50, Waehrung.EURO);

    @Override
    protected boolean pruefeWeiteres(Geldbetrag betrag) {
        return  pruefeMaximalbetrag(betrag) &&
                pruefeKontostandausreichend(betrag);
    }

    /**
     * prüft, ob der maximale Abhebebetrag überschritten wird
     * @param betrag
     * @return true, wenn MAXIMUM nicht überschritten wird
     *         false, wenn MAXIMUM überschritten wird
     */
    public boolean pruefeMaximalbetrag(Geldbetrag betrag) {
        return betrag.compareTo(MAXIMUM) <= 0;
    }

    /**
     * prüft, ob der Kontostand ausreicht
     * @param betrag der abzuhebende Betrag
     * @return  true, wenn der Kontostand ausreicht
     *          false, wenn der Kontostand nciht ausreicht
     */
    public boolean pruefeKontostandausreichend(Geldbetrag betrag) {
        return betrag.compareTo(getKontostand()) <= 0;
    }

    @Override
    protected void setKontoeigenschaften(Geldbetrag betrag) {

    }
}
