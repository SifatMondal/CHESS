package EngineClient;

import java.io.*;
import java.util.concurrent.*;

/**
 * A simple Java client for the Stockfish chess engine using the UCI protocol.
 */
public class StockfishClient {
    private Process engineProcess;
    private BufferedReader processReader;
    private BufferedWriter processWriter;

    /**
     * Starts the Stockfish engine.
     * @param pathToEngine The file system path to the Stockfish executable.
     * @throws IOException If the engine cannot be started.
     */
    public void startEngine(String pathToEngine) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(pathToEngine);
        engineProcess = pb.start();

        processReader = new BufferedReader(new InputStreamReader(engineProcess.getInputStream()));
        processWriter = new BufferedWriter(new OutputStreamWriter(engineProcess.getOutputStream()));

        // Initialize UCI protocol. We wait for the engine to send 'uciok'.
        sendCommand("uci");
        String line;
        while ((line = processReader.readLine()) != null) {
            if (line.equals("uciok")) {
                break;
            }
        }
        System.out.println("Stockfish engine started and ready.");
    }

    /**
     * Sends a command to the Stockfish process.
     * @param cmd The command string.
     * @throws IOException If the command cannot be sent.
     */
    public void sendCommand(String cmd) throws IOException {
        processWriter.write(cmd + "\n");
        processWriter.flush();
    }

    /**
     * Sets the engine's skill level (0 = weakest, 20 = strongest).
     * @param level The skill level (0-20).
     * @throws IOException If the command fails.
     */
    public void setSkillLevel(int level) throws IOException {
        sendCommand("setoption name Skill Level value " + level);
    }
    public void setElo(int elo) throws IOException {
        // Elo range 1350-2850 (Stockfish's valid range)
        if (elo < 1350) elo = 1350;
        if (elo > 2850) elo = 2850;

        sendCommand("setoption name UCI_LimitStrength value true");
        sendCommand("setoption name UCI_Elo value " + elo);
    }

    /**
     * Sets a position and asks the engine to calculate the best move.
     * @param fen The FEN string of the position to analyze.
     * @param moveTimeMs How long the engine should think, in milliseconds.
     * @return The best move in UCI format (e.g., "e2e4").
     * @throws IOException If communication fails.
     * @throws TimeoutException If the engine takes too long to respond.
     */
    public String getBestMove(String fen, int moveTimeMs) throws IOException, TimeoutException {
        sendCommand("position fen " + fen);
        sendCommand("go movetime " + moveTimeMs);

        String line;
        long startTime = System.currentTimeMillis();
        long timeout = moveTimeMs + 5000; // Add a safety buffer

        while ((line = processReader.readLine()) != null) {
            // Check for timeout
            if (System.currentTimeMillis() - startTime > timeout) {
                throw new TimeoutException("Engine took too long to respond.");
            }

            // Look for the "bestmove" line in the output[citation:1][citation:6]
            if (line.startsWith("bestmove")) {
                String[] parts = line.split(" ");
                // parts[0] = "bestmove", parts[1] = the move (e.g., "e2e4")
                return parts[1];
            }
        }
        return null;
    }

    /**
     * Stops the engine and closes the process.
     */
    public void stopEngine() {
        try {
            sendCommand("quit");
            engineProcess.destroy();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
