package progetto.model;

// MODEL: un oggetto del mondo con cui il giocatore può interagire premendo E (nemico, negozio, cancello)
public interface Interactable {
    // area entro cui il giocatore deve trovarsi per interagire
    Box getInteractRange();
}
