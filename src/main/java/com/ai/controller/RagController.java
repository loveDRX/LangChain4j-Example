package com.ai.controller;

import com.ai.assistant.Assistant;
import com.ai.assistant.CoreRagAssistant;
import com.ai.assistant.EasyRagAssistant;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("rag")
public class RagController {

    @Autowired
    private EasyRagAssistant easyRagAssistant;
    @Autowired
    private CoreRagAssistant coreRagAssistant;
    @Autowired
    private Assistant assistant;
    @Autowired
    private EmbeddingModel embeddingModel;
    @Resource
    private EmbeddingStore embeddingStore;

    /**
     * 带知识库的聊天-easy
     *
     * @param prompt
     * @return
     */
    @GetMapping("easy")
    public String easy(@RequestParam String prompt) {
        String chat = easyRagAssistant.chat(prompt);
        return chat;
    }

    /**
     * 加载本地知识库
     */
    @PostMapping("load")
    public void loadKnowledge() {
        ClassPathResource resource = new ClassPathResource("rag/pdf/糖尿病的饮食健康原则及运动疗法防治.pdf");
        try {
            // 加载文档
            DocumentParser parser = new ApacheTikaDocumentParser();
            Document document = FileSystemDocumentLoader.loadDocument(resource.getFile().getPath(), parser);

            //封装的管道 ,内置了 Splitter,简化调用
//            EmbeddingStoreIngestor embeddingStoreIngestor = EmbeddingStoreIngestor.builder()
//                    //bge-small-en-v1.5作为Easy RAG的默认嵌入向量模型,ingest源码里有体现. 通过spi查找所有的模型
//                    .embeddingModel(new BgeSmallEnV15QuantizedEmbeddingModel())
//                    //拆分
//                    .documentSplitter(new DocumentByLineSplitter(300, 30))
//                    .embeddingStore(embeddingStore).build();
//            //构造索引并储存
//            embeddingStoreIngestor.ingest(documents);

            // 使用递归分块策略 - 小中大块的核心
            List<TextSegment> segments = DocumentSplitters.recursive(300, 50
                    //,new HuggingFaceTokenCountEstimator()
            ).split(document);

            // 为每个块添加元数据
            List<TextSegment> segmentsWithMetadata = new ArrayList<>();
            for (int i = 0; i < segments.size(); i++) {
                TextSegment segment = segments.get(i);

                // 创建丰富的元数据
                Metadata metadata = new Metadata();
                metadata.put("source", resource.getFilename());
                metadata.put("chunk_id", String.valueOf(i));
                metadata.put("total_chunks", String.valueOf(segments.size()));
                metadata.put("document_type", "txt");
//                推断文档章节
//                metadata.put("section", inferSection(segment.text()));

                TextSegment segmentWithMetadata = TextSegment.from(segment.text(), metadata);
                segmentsWithMetadata.add(segmentWithMetadata);
            }


            // 生成嵌入并存储
            List<Embedding> embeddings = embeddingModel.embedAll(segmentsWithMetadata).content();
            embeddingStore.addAll(embeddings, segmentsWithMetadata);

            System.out.println("成功处理文档，生成 " + segmentsWithMetadata.size() + " 个文本块");

        } catch (Exception e) {
            throw new RuntimeException("文档处理失败", e);
        }

    }

    /**
     * 使用注解完成了复杂 rag配置的assistant 可直接使用
     * @param question
     * @return
     */
    @GetMapping("coreRagChatV2")
    public String coreRagChatV2(String question){
       return coreRagAssistant.answerQuestion(question);
    }

    /**
     * 将复杂rag coreRagChatV2 用简单代码描述出流程的方法
     * @param question
     * @return
     */
    @GetMapping("coreRagChat")
    public String coreRagChat(String question){
        List<TextSegment> contextSegments = advancedRetrieve(question, 5);
        if (contextSegments.isEmpty()) {
            return "抱歉，我没有找到相关的上下文信息来回答这个问题。";
        }

        // 构建上下文字符串
        StringBuilder contextBuilder = new StringBuilder();
        for (TextSegment segment : contextSegments) {
            contextBuilder.append(segment.text()).append("\n\n");
            System.out.println(segment.text());
        }

        return assistant.answerQuestion(question, contextBuilder.toString());
    }

    // 查询扩展：生成相关问题
    private List<String> expandQuery(String originalQuery) {
        List<String> expandedQueries = new ArrayList<>();
        expandedQueries.add(originalQuery); // 原始查询



        // 简单的查询扩展规则（实际应用中可以使用LLM进行更智能的扩展）
        if (originalQuery.toLowerCase().contains("如何")) {
            expandedQueries.add(originalQuery.replace("如何", "怎样"));
            expandedQueries.add(originalQuery + " 步骤");
        }

        if (originalQuery.toLowerCase().contains("什么")) {
            expandedQueries.add(originalQuery.replace("什么", "哪些"));
        }

        // 添加英文版本（如果是中文查询）
//        if (containsChinese(originalQuery)) {
//            // 这里可以集成翻译服务，这里简单添加关键词
//            expandedQueries.add(originalQuery + " implementation");
//            expandedQueries.add(originalQuery + " guide");
//        }

        return expandedQueries;
    }
    private boolean containsChinese(String text) {
        return text.chars().anyMatch(codepoint ->
                Character.UnicodeScript.of(codepoint) == Character.UnicodeScript.HAN);
    }


    // 高级检索：结合多种策略
    public List<TextSegment> advancedRetrieve(String query, int maxResults) {
        // 1. 查询扩展
        List<String> expandedQueries = expandQuery(query);
        System.out.println("扩展后的查询: " + expandedQueries);

        Set<TextSegment> allResults = new HashSet<>();

        // 2. 对每个扩展查询进行检索
        for (String expandedQuery : expandedQueries) {
            // 生成查询嵌入
            Embedding queryEmbedding = embeddingModel.embed(expandedQuery).content();

            EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder().queryEmbedding(queryEmbedding)
                    .build();
            // 3. 基础向量检索（获取较多结果用于重排）
            List<EmbeddingMatch<TextSegment>> initialMatches =
                    embeddingStore.search(searchRequest).matches();

            // 4. 简单的重新排序策略（基于相似度分数）
            initialMatches.sort((a, b) -> Double.compare(b.score(), a.score()));

            // 5. 元数据过滤和去重
            for (int i = 0; i < Math.min(maxResults, initialMatches.size()); i++) {
                EmbeddingMatch<TextSegment> match = initialMatches.get(i);

                // 基于元数据的过滤
                if (isRelevantByMetadata(match.embedded().metadata(), query)) {
                    allResults.add(match.embedded());
                }
            }
        }

        // 6. 最终结果排序和限制
        List<TextSegment> finalResults = new ArrayList<>(allResults);

        // 简单的多样性排序：优先选择来自不同章节的结果
//        finalResults.sort((a, b) -> {
//            String sectionA = a.metadata().getString("section");
//            String sectionB = b.metadata().getString("section");
//            return sectionA.compareTo(sectionB);
//        });

        return finalResults.subList(0, Math.min(maxResults, finalResults.size()));
    }

    // 基于元数据的相关性过滤
    private boolean isRelevantByMetadata(Metadata metadata, String query) {
        // 这里可以实现更复杂的元数据过滤逻辑
        String section = metadata.getString("section");

        // 示例：如果查询包含"介绍"，优先选择介绍章节的内容
        if (query.contains("介绍") && "introduction".equals(section)) {
            return true;
        }

        if (query.contains("方法") && "methods".equals(section)) {
            return true;
        }

        // 默认返回 true，实际应用中可以根据需求调整
        return true;
    }

    // 推断文档章节（简化实现）
    private String inferSection(String text) {
        if (text.toLowerCase().contains("介绍") || text.toLowerCase().contains("introduction")) {
            return "introduction";
        } else if (text.toLowerCase().contains("方法") || text.toLowerCase().contains("method")) {
            return "methods";
        } else if (text.toLowerCase().contains("结果") || text.toLowerCase().contains("result")) {
            return "results";
        } else if (text.toLowerCase().contains("讨论") || text.toLowerCase().contains("discussion")) {
            return "discussion";
        } else {
            return "other";
        }
    }

}
