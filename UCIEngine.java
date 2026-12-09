
import java.io.*;
import java.util.concurrent.*;

public class UCIEngine {

    private Process process;
    private BufferedWriter writer;
    private BlockingQueue<String> output;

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

    private void send(String command) throws IOException {
        writer.write(command);
        writer.newLine();
        writer.flush();
    }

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

    public void setSkillLevel(int level) throws IOException {
        send("setoption name Skill Level value " + level);
    }

    public void setHash(int megabytes) throws IOException {
        send("setoption name Hash value " + megabytes);
    }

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

    public void newGame() throws IOException {
        send("ucinewgame");
        send("isready");
    }

    public void close() throws Exception {
        if (process != null && process.isAlive()) {
            send("quit");
            process.waitFor(2, TimeUnit.SECONDS);
            process.destroy();
        }
    }
}
