package net.tuchnyak.util;

import net.tuchnyak.exception.UploadedFileProcessingException;
import rife.engine.UploadedFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public class FileReaderUtil {

    public String readFilePathToString(Path path) throws IOException {

        return new String(Files.readAllBytes(path));
    }

    public List<byte[]> processUploadedFiles(UploadedFile[] uploadedFiles) {
        return Arrays.stream(uploadedFiles)
                .map(UploadedFile::getFile)
                .map(File::getAbsolutePath)
                .map(Paths::get)
                .map(path -> {
                    try {
                        return Files.readAllBytes(path);
                    } catch (IOException e) {
                        throw new UploadedFileProcessingException("Failed to read file: " + path, e);
                    }
                })
                .toList();
    }

}
