package trainings.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

//@Component
@Slf4j
public class DocumentLoader implements ApplicationRunner {

    private final VectorStore vectorStore;

    private final Path inputDirectory;

    public DocumentLoader(VectorStore vectorStore,
                          @Value("${trainings.rag.input-directory:input}") Path inputDirectory) {
        this.vectorStore = vectorStore;
        this.inputDirectory = inputDirectory;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!Files.isDirectory(inputDirectory)) {
            log.warn("Input directory not found: {}", inputDirectory.toAbsolutePath());
            return;
        }

        List<Document> documents = readDocuments();
        if (documents.isEmpty()) {
            log.info("No md files found in {}", inputDirectory.toAbsolutePath());
            return;
        }

        vectorStore.add(documents);
        log.info("Loaded {} documents into the vector store from {}", documents.size(), inputDirectory.toAbsolutePath());
    }

    private List<Document> readDocuments() {
        try (Stream<Path> files = Files.list(inputDirectory)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().endsWith(".md"))
                    .sorted()
                    .map(this::toDocument)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot list directory: " + inputDirectory, e);
        }
    }

    private Document toDocument(Path file) {
        String fileName = file.getFileName().toString();
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            // Deterministic id from the file name, so restarting the application
            // overwrites (upserts) the existing rows instead of duplicating them.
            String id = UUID.nameUUIDFromBytes(fileName.getBytes(StandardCharsets.UTF_8)).toString();
            return Document.builder()
                    .id(id)
                    .text(content)
                    .metadata(Map.of("source", fileName))
                    .build();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read file: " + file, e);
        }
    }
}
