package com.springAI.eazyBytes.util;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class DocumentLoader {

    private final VectorStore vectorStore;

    @Value("classpath:documents/Eazybytes_HR_Policies.pdf")
    private Resource hrPoliciesDocumentFile;

    public DocumentLoader(VectorStore vectorStore){
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void loadDocuments() {
        // Load the HR policies document using TikaDocumentReader
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(hrPoliciesDocumentFile);
        // Read the document and get a list of Document objects
        List<Document> hrPoliciesDocument = tikaDocumentReader.get();

        // Split the document into chunks of 100 tokens with a maximum of 300 chunks
        TextSplitter textSplitter = TokenTextSplitter.builder()
//                .withMinChunkSizeChars(100)
                .withChunkSize(100)
                .withMaxNumChunks(300).build();

        // Create a new list of Document objects with unique IDs for each chunk

        List<Document> documentWithIds = chunkWithDocumentId(hrPoliciesDocument, textSplitter);
        // Load the HR policies document into the vector store
//        vectorStore.add(textSplitter.split(hrPoliciesDocument));  // Change this line to add the document with IDs instead of the original document
        vectorStore.add(documentWithIds);
    }

    private List<Document> chunkWithDocumentId(List<Document> hrPoliciesDocument, TextSplitter textSplitter) {
        List<Document> splittedDocuments = textSplitter.split(hrPoliciesDocument);
        List<Document> documentsWithIds = new ArrayList<>();
        for (int i = 0; i < splittedDocuments.size(); i++) {
            Document document = splittedDocuments.get(i);
            // Set the document ID as "HR_Policies_Chunk_" followed by the chunk index
            String documentId = UUID.nameUUIDFromBytes(
                    ("HR_Policies_Chunk_" + i).getBytes(StandardCharsets.UTF_8)).toString();
            Document documentWithId = Document.builder()
                    .id(documentId)
                    .text(document.getText())
                    .metadata(document.getMetadata())
                    .build();
            documentsWithIds.add(documentWithId);
        }
        return documentsWithIds;
    }
}
