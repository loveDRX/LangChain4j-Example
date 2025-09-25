//package com.ai.controller.highApi;
//
//import dev.langchain4j.data.embedding.Embedding;
//import dev.langchain4j.model.embedding.EmbeddingModel;
//import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
//import dev.langchain4j.model.output.Response;
//import org.springframework.web.bind.annotation.RequestMapping;
//
////@RestController
//@RequestMapping("embedding")
//public class EmbeddingController {
//
//    public static void main(String[] args) {
//        EmbeddingController embeddingController = new EmbeddingController();
//        embeddingController.embedding();
//    }
//
//    @RequestMapping("save")
//    public void embedding() {
//
////        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
//        EmbeddingModel embeddingModel = new AllMiniLmL6V2EmbeddingModel();
//        Response<Embedding> embeddingResponse = embeddingModel.embed("hello");
//        Embedding content = embeddingResponse.content();
//        System.out.println(content);
//    }
//}
