package solitare;

// THE TWO WAYS A GAME CAN BE PLAYED.
public enum GameMode {
    MANUAL("Manual"),
    AUTOMATED("Automated");

    private final String displayName;

    GameMode(String displayName) {
        this.displayName = displayName;
    }

    // CREATE A NEW GAME OF THIS MODE.
    // THE GUI CALLS THIS, SO IT NEVER NEEDS TO KNOW
    // THE NAMES OF THE GAME SUBCLASSES.
    public SolitareGame createGame() {
        if (this == AUTOMATED) {
            return new AutomatedGame();
        }
        return new ManualGame();
    }

    // THE COMBO BOX SHOWS THIS NAME.
    @Override
    public String toString() {
        return displayName;
    }
}