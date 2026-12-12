
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Communicates with a UCI-compatible chess engine through its process input and output streams.
 */
public class UCIEngine {

    private Process process;
    private BufferedWriter writer;
    private BlockingQueue<String> output;

    /**
     * Starts the engine to allow it to perform its calculation
     * @param enginePath the file path to the engine to be able to access it
     * @throws Exception an exception thrown if an engine cannot be accessed/started
     */
    public void start(String enginePath) throws Exception {

        ProcessBuilder builder = new ProcessBuilder(enginePath);
        builder.redirectErrorStream(true);

        process = builder.start();

        writer = new BufferedWriter(
                new OutputStreamWriter(process.getOutputStream()));

        output = new LinkedBlockingQueue<>();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()));

        Thread readerThread = new Thread(() -> {
            try {
                String line;

                while ((line = reader.readLine()) != null) {
                    output.offer(line);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        readerThread.setDaemon(true);
        readerThread.start();

        send("uci");
        waitFor("uciok", 5000);

        send("isready");
        waitFor("readyok", 5000);
    }

    /**
     * Sends a command to the engine. Using .write() .flush() so a queue.
     * @param command the string command
     * @throws IOException
     */
    /**
     * Sends a command to the UCI engine process.
     *
     * @param command the UCI command to send
     * @throws IOException if the command cannot be written
     */
    private void send(String command) throws IOException {
        writer.write(command);
        writer.newLine();
        writer.flush();
    }

    /**
     * Awaits a response for an engine until a timeout runs out
     * @param expected the expected response of the engine to check if it hasnt glitched
     * @param timeout
     * @throws Exception The engine could crash, or you could run out of time.
     */
    private void waitFor(String expected, long timeout)
            throws Exception {

        long deadline = System.currentTimeMillis() + timeout;

        while (System.currentTimeMillis() < deadline) {

            String line = output.poll(100, TimeUnit.MILLISECONDS);

            if (line == null)
                continue;

            if (line.equals(expected)) {
                return;
            }
        }

        throw new TimeoutException(
                "Engine did not respond with: " + expected);
    }

    /**
     * Sets the skill level for the chess engine
     * @param level
     * @throws IOException if the engine is not able to be set to this difficulty level
     */
    public void setSkillLevel(int level) throws IOException {
        send("setoption name Skill Level value " + level);
    }

    /**
     * Sets the amount of ram allocated to store positins in mb.
     * @param megabytes
     * @throws IOException unable to be set to this amount
     */
    public void setHash(int megabytes) throws IOException {
        send("setoption name Hash value " + megabytes);
    }

    /**
     * Requests and recieves the best move of the current fen position at a certain depth
     * @param fen the current positon of the board
     * @param depth the amount of moves forward the engine looks forward (although more advanced ones have pruning as they cant just look at all moves)
     * @return the best move the engine returns
     * @throws Exception if the engine takes too long vs timeout
     */
    public String getBestMove(String fen, int depth)
            throws Exception {

        output.clear();

        send("position fen " + fen);
        send("go depth " + depth);

        long deadline = System.currentTimeMillis() + 30000;

        while (System.currentTimeMillis() < deadline) {

            String line = output.poll(100, TimeUnit.MILLISECONDS);

            if (line == null)
                continue;

            if (line.startsWith("bestmove")) {

                String[] parts = line.split("\\s+");

                if (parts.length < 2 ||
                        parts[1].equals("(none)") ||
                        parts[1].equals("0000")) {
                    return null;
                }

                return parts[1];
            }
        }

        throw new TimeoutException("Engine took too long.");
    }

    /**
     * tells the engine you are starting a new game
     * @throws IOException
     */
    public void newGame() throws IOException {
        send("ucinewgame");
        send("isready");
    }

    /**
     * Closes the engine, rip.
     * @throws Exception
     */
    public void close() throws Exception {
        if (process != null && process.isAlive()) {
            send("quit");
            process.waitFor(2, TimeUnit.SECONDS);
            process.destroy();
        }
    }
}
