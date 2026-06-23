package business;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Clase que hace de contenedor de la seccion critica (lista de rutas a los
 * archivos)
 * La seccion critica puede ser accedida por el productor y el consumidor.
 * La cantidad maxima que puede almacenar es de 10 rutas.
 * 
 */
public class Monitor {

    // Sección Critica
    private ArrayList<String> fileList = new ArrayList<>();

    private final int BATCH_SIZE = 10;
    private final long MAX_ACCESS_TIME_MS = 30;

    private boolean producerTurn = true;
    private boolean producerFinished = false;

    public synchronized List<String> produce(ArrayList<String> allFiles, int[] currentIndex) throws InterruptedException {
        while (!producerTurn) {
            wait();
        }

        long deadline = System.currentTimeMillis() + MAX_ACCESS_TIME_MS;
        List<String> fileProduced = new ArrayList<>();
        int quantity = BATCH_SIZE - fileList.size();
        int produced = 0;

        while (quantity > 0 && currentIndex[0] < allFiles.size()) {
            long remaining = deadline - System.currentTimeMillis();
            if (remaining <= 0) {
                break;
            }
            fileList.add(allFiles.get(currentIndex[0]));
            fileProduced.add(allFiles.get(currentIndex[0]));
            currentIndex[0]++;
            quantity--;
            produced++;
        }

        if (produced > 0) {
            producerTurn = false;
            notifyAll();
        }

        return fileProduced;
    }

    public synchronized List<String> consume(Predicate<String> matchCriteria) throws InterruptedException {
        while (producerTurn && !producerFinished) {
            wait();
        }

        if (fileList.isEmpty()) {
            notifyAll();
            return new ArrayList<>();
        }

        long deadline = System.currentTimeMillis() + MAX_ACCESS_TIME_MS;
        List<String> matched = new ArrayList<>();

        while (!fileList.isEmpty()) {
            long remaining = deadline - System.currentTimeMillis();
            if (remaining <= 0) {
                break;
            }

            String path = fileList.remove(0);

            if (matchCriteria.test(path)) {
                matched.add(path);
            }
        }

        if (!producerFinished) {
            producerTurn = true;
        }

        notifyAll();
        return matched;
    }

    public synchronized boolean isDone() {
        return producerFinished && fileList.isEmpty();
    }

    public synchronized void signalProducerFinished() {
        producerFinished = true;
        producerTurn = false;
        notifyAll();
    }

    public synchronized boolean isEmpty() {
        return fileList.isEmpty();
    }
}
