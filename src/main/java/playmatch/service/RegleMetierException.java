package playmatch.service;

/** Exception levée quand une règle métier n'est pas respectée (le message est affiché à l'utilisateur). */
public class RegleMetierException extends Exception {
    public RegleMetierException(String message) { super(message); }
}
