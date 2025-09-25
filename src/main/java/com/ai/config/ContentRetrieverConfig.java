package com.ai.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Configuration
public class ContentRetrieverConfig {

    /**
     * 注意“模型不一致”的情况
     * @return
     */
    @Bean("selfContentRetriever")
    public ContentRetriever contentRetriever(){
        ClassPathResource resource = new ClassPathResource("rag/easy-rag-doc.txt");
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        try {
            File file = resource.getFile();
            List<Document> documents = FileSystemDocumentLoader.loadDocuments(file.getParent());
            //bge-small-en-v1.5作为Easy RAG的默认嵌入向量模型,ingest源码里有体现. 通过spi查找所有的模型
            EmbeddingStoreIngestor embeddingStoreIngestor = EmbeddingStoreIngestor.builder()
                    .embeddingModel(new BgeSmallEnV15QuantizedEmbeddingModel()).embeddingStore(embeddingStore).build();
            //构造索引并储存
            embeddingStoreIngestor.ingest(documents);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //构造检索
        return EmbeddingStoreContentRetriever.builder()
                .embeddingModel(new BgeSmallEnV15QuantizedEmbeddingModel())
//                .embeddingModel(new AllMiniLmL6V2EmbeddingModel())
                .embeddingStore(embeddingStore)
                .build();
    }
}
