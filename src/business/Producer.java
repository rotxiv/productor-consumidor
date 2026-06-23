package business;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import data.FolderScanner;

public class Producer extends Thread {

    private final FileListListener listener;
    private Monitor monitor;

    private ArrayList<String> allFiles = new ArrayList<>();

    private int[] currentIndex = {0};
    private String folderRoute;

    public Producer(Path folderRoute, Monitor monitor, FileListListener listener) {
        this.folderRoute = folderRoute.toString();
        this.listener = listener;
        this.monitor = monitor;
    }

    @Override
    public void run() {
        allFiles = FolderScanner.scanFiles(folderRoute);
        
        if (allFiles.isEmpty()) {
            System.out.println("[Productor] No se encontraron archivos.");
            monitor.signalProducerFinished();
            return;
        }

        while (hasMoreFiles()) {
            try {
                List<String> listProduced = monitor.produce(allFiles, currentIndex);
                if (!listProduced.isEmpty() && listener != null) {
                    listener.onFilesProduced(listProduced);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[Productor] Interrumpido.");
                break;
            }
        }
        
        monitor.signalProducerFinished();
    }

    private boolean hasMoreFiles() {
        return currentIndex[0] < allFiles.size();
    }
}
