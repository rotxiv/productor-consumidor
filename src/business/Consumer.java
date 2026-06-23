package business;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Consumer extends Thread {

    private final Monitor monitor;
    private final String folderRoute;
    private final FileListListener listener;

    private final ArrayList<String> matchedFiles = new ArrayList<>();
    private final String searchWord;

    public Consumer(Monitor monitor, String searchWord, Path folderRoute, FileListListener listener) {
        this.monitor = monitor;
        this.searchWord = searchWord;
        this.folderRoute = folderRoute.toString();
        this.listener = listener;
    }

    @Override
    public void run() {
        while (!monitor.isDone()) {
            try {
                List<String> batch = monitor.consume(this::containsWord);
                matchedFiles.addAll(batch);
                if (!batch.isEmpty() && listener != null) {
                    listener.onFilesMatched(batch);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[Consumidor] Interrumpido.");
                break;
            }
        }
    }

    private boolean containsWord(String relative) {
        Path folderPath = Paths.get(folderRoute);
        Path absolute = folderPath.resolve(relative);
        try {
            List<String> lines = Files.readAllLines(absolute);
            return lines.stream().anyMatch(line -> line.contains(searchWord));
        } catch (IOException e) {
            System.out.println("[Consumidor] Error leyendo archivo: " + absolute + " — " + e.getMessage());
            return false;
        }
    }

}
