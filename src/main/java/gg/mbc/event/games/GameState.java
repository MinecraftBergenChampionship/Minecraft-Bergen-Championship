package gg.mbc.event.games;

public abstract class GameState {
    public void onStart() { }
    public void update() { }
    public abstract void handleTransition();
}
