package data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.stream.Stream;

public class FolderScanner {

    public static ArrayList<String> scanFiles(String route) {
        Path routePath = Paths.get(route);
        ArrayList<String> filePaths = new ArrayList<>();
        if (!Files.exists(routePath) || !Files.isDirectory(routePath)) {
            return filePaths;
        }
        try (Stream<Path> stream = Files.walk(routePath)) {
            stream
                    .filter(path -> !path.equals(routePath))
                    .filter(path -> !Files.isDirectory(path))
                    .map(routePath::relativize)
                    .map(Path::toString)
                    .forEach(filePaths::add);
        } catch (IOException e) {
            System.out.println("Error al recorrer la carpeta: " + e.getMessage());
        }
        return filePaths;
    }

    public static ArrayList<Path> scanFolder(Path route) {
        ArrayList<Path> filePaths = new ArrayList<>();
        if (!Files.exists(route) || !Files.isDirectory(route)) {
            return filePaths;
        }

        filePaths.add(route.getFileName());
        try (Stream<Path> stream = Files.walk(route)) {
            stream
                    .filter(path -> !path.equals(route))
                    .map(route::relativize)
                    .forEach(filePaths::add);
        } catch (IOException e) {
            System.out.println("Error al recorrer la carpeta: " + e.getMessage());
        }
        return filePaths;
    }

}
