package bankprojekt.basisdaten;

/**
 * stellt ein Konto dar, bei dem ein höchstens ein vorgekündigter Betrag abgehoben werden darf
 */
public class Festgeldkonto extends Konto {
    private Geldbetrag gekuendigterBetrag;

    @Override
    protected boolean pruefeWeiteres(Geldbetrag betrag) {
        return pruefeKuendigungsbetrag(betrag);
    }

    /**
     * prüft, ob der gekündigte Betrag überschritten wird
     * @param betrag der abzuhebende Betrag
     * @return  true, wenn der gekündigte Betrag nicht überschritten wird
     *          false, wenn der gekündigte Betrag überschritten wird
     */
    protected boolean pruefeKuendigungsbetrag(Geldbetrag betrag) {
        return betrag.compareTo(gekuendigterBetrag) <= 0;
    }

    @Override
    protected void setKontoeigenschaften(Geldbetrag betrag) {}

    /**
     * kündigt einen Betrag an, der höchstens abgehoben werden darf
     * @param betrag der gekündigte Betrag
     * @throws IllegalArgumentException wenn der gekündigte Betrag höher als der Kontostand ist
     */
    public void kuendigen(Geldbetrag betrag) throws IllegalArgumentException{
        pruefeKontostand(betrag);
        setGekuendigterBetrag(betrag);
    }

    /**
     * prüft, ob der gekündigte Betrag den Kontostand überschreitet
     * @param betrag der gekündigte Betrag
     * @throws IllegalArgumentException wenn der Kontostand überschritten wird
     */
    protected void pruefeKontostand(Geldbetrag betrag) throws IllegalArgumentException{
        if (betrag.compareTo(getKontostand()) <= 0)
            throw new IllegalArgumentException("Der gekündigte Betrag überschreitet den Kontostand");
    }

    /**
     * setzt den gekündigten Betrag
     * @param betrag der gekündigte Betrag
     */
    private void setGekuendigterBetrag(Geldbetrag betrag) {
        gekuendigterBetrag = betrag;
    }

}
