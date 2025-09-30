package com.ai.config.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByLineSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 普通知识库配置
 */
@Configuration
public class ContentRetrieverConfig {

    /**
     * 简单rag
     *
     * @return
     */
//    @Bean("selfEasyContentRetriever")
    public ContentRetriever selfEasyContentRetriever() {
        ClassPathResource resource = new ClassPathResource("rag/easy-rag-doc.txt");
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        try {
            File file = resource.getFile();
            List<Document> documents = FileSystemDocumentLoader.loadDocuments(file.getParent(), new ApacheTikaDocumentParser());
            //pom里的本地模型会被spi读取到,此处会报错,可以移除模型依赖 如langchain4j-embeddings-all-minilm-l6-v2
            EmbeddingStoreIngestor.ingest(documents, embeddingStore);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return EmbeddingStoreContentRetriever.from(embeddingStore);
    }

    @Bean
    public EmbeddingStore embeddingStore(){
        ClassPathResource resource = new ClassPathResource("rag/easy-rag-doc.txt");
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        try {
            File file = resource.getFile();
            //默认使用TextDocumentParser  ApacheTikaDocumentParser自动检测和解析几乎所有现有的文件格式
            List<Document> documents = FileSystemDocumentLoader.loadDocuments(file.getParent(), new ApacheTikaDocumentParser());
            //封装的管道 ,简化调用
            EmbeddingStoreIngestor embeddingStoreIngestor = EmbeddingStoreIngestor.builder()
                    //bge-small-en-v1.5作为Easy RAG的默认嵌入向量模型,ingest源码里有体现. 通过spi查找所有的模型
                    .embeddingModel(new BgeSmallEnV15QuantizedEmbeddingModel())
                    //拆分
                    .documentSplitter(new DocumentByLineSplitter(300, 30))
                    .embeddingStore(embeddingStore).build();
            //构造索引并储存
            embeddingStoreIngestor.ingest(documents);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return embeddingStore;
    }


    /**
     * 中等难度rag
     * 注意“模型不一致”的情况
     *
     * @return
     */
    @Bean("selfContentRetriever")
    public ContentRetriever contentRetriever(EmbeddingStore embeddingStore) {
        //构造检索
        return EmbeddingStoreContentRetriever.builder()
                .embeddingModel(new BgeSmallEnV15QuantizedEmbeddingModel())
//                .embeddingModel(new AllMiniLmL6V2EmbeddingModel())
                .embeddingStore(embeddingStore)
                .maxResults(2)
                .minScore(0.7d)
                .build();
    }
}
