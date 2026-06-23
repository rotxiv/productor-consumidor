package business;

import java.util.List;

public interface FileListListener {

    void onFilesMatched(List<String> files);

    void onFilesProduced(List<String> files);
    
}
