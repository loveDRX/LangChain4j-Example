package com.ai.controller.lowApi;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;

import java.util.List;

public class RagController {

    public static void main(String[] args) {
        RagController ragController = new RagController();
        ragController.load();
    }

    public void load(){
        //目录改为对开发友好
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("C:\\Users\\QMH\\Desktop\\idss\\doc");

        System.out.println(documents);
//        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
//        EmbeddingStoreIngestor.ingest(documents, embeddingStore);
    }
}
