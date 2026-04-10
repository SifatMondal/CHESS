package ControlFlow;

public interface GameControlListener {
    void onGameExit(MultiplayerGame game);
    void onGameSettings(MultiplayerGame game);
    void onGameSave(MultiplayerGame game);

    void onGameExit(ComputerGame game);
    void onGameSettings(ComputerGame game);

    void onGameExit(OnlineGame game);
    void onGameSettings(OnlineGame game);
}

//package ControlFlow;
//
//public interface GameControlListener {
//    void onGameExit(MultiplayerGame game);
//    void onGameSettings(MultiplayerGame game);
//    void onGameSave(MultiplayerGame game);
//
//    void onGameExit(ComputerGame game);
//    void onGameSettings(ComputerGame game);
//}
