package my.edu.taylors.ap.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

public class KnowledgeBase {

    public static final int CHUNK_CHARS = 350;
    public static final int OVERLAP_CHARS = 0;
    public static final int MAX_RESULTS = 2;
    public static final double MIN_SCORE = 0.6;
    private final EmbeddingModel embeddingModel;
    private final InMemoryEmbeddingStore<TextSegment> store;

    private final boolean rebuilt;

    private KnowledgeBase(EmbeddingModel embeddingModel, InMemoryEmbeddingStore<TextSegment> store, boolean rebuilt) {
        this.embeddingModel = embeddingModel;
        this.store = store;
        this.rebuilt = rebuilt;
    }

    public static KnowledgeBase openOrBuild(Path docsDir, Path storeFile) {

        EmbeddingModel model = new AllMiniLmL6V2EmbeddingModel();
        String fingerprint = fingerprint(docsDir);
        Path fingerprintFile = storeFile.resolveSibling(storeFile.getFileName() + ".sha256");
        try {
            if (Files.exists(storeFile) && Files.exists(fingerprintFile)
                    && Files.readString(fingerprintFile).trim().equals(fingerprint)) {
                return new KnowledgeBase(model, InMemoryEmbeddingStore.fromFile(storeFile), false);
            }
            InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();
            List<Document> docs = FileSystemDocumentLoader.loadDocuments(docsDir, new TextDocumentParser());
            EmbeddingStoreIngestor.builder()
                    .documentSplitter(DocumentSplitters.recursive(CHUNK_CHARS, OVERLAP_CHARS))
                    .embeddingModel(model)
                    .embeddingStore(store)
                    .build()
                    .ingest(docs);
            Files.createDirectories(storeFile.toAbsolutePath().getParent());
            store.serializeToFile(storeFile);
            Files.writeString(fingerprintFile, fingerprint);
            return new KnowledgeBase(model, store, true);
        } catch (IOException e) {
            throw new UncheckedIOException("Knowledge base I/O failed", e);
        }
    }

    public ContentRetriever retriever() {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store)
                .embeddingModel(embeddingModel)
                .maxResults(MAX_RESULTS)
                .minScore(MIN_SCORE)
                .build();
    }

    public boolean wasRebuilt() {
        return rebuilt;
    }

    static String fingerprint(Path docsDir) {
        try (Stream<Path> files = Files.list(docsDir)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (Path f : files.filter(Files::isRegularFile).sorted().toList()) {
                md.update(f.getFileName().toString().getBytes(StandardCharsets.UTF_8));
                md.update(Files.readAllBytes(f));
            }
            md.update(("chunk=" + CHUNK_CHARS + "/" + OVERLAP_CHARS).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(md.digest());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read docs folder " + docsDir, e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
