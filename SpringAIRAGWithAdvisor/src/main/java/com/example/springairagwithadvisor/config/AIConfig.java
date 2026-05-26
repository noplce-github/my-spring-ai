package com.example.springairagwithadvisor.config;

import io.milvus.client.MilvusServiceClient;
import io.milvus.grpc.GetCollectionStatisticsResponse;
import io.milvus.param.R;
import io.milvus.param.collection.FlushParam;
import io.milvus.param.collection.GetCollectionStatisticsParam;
import io.milvus.response.GetCollStatResponseWrapper;
import jakarta.annotation.PostConstruct;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.milvus.MilvusVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 1) 构建chatClient
 * 2) 构建 QuestionAnswerAdvisor
 * 3) 构建 RetrievalAugmentationAdvisor
 * 4) 向向量数据库中写入数据，项目启动写入一次即可
 */
@Configuration
public class AIConfig {
    @Autowired
    private MilvusVectorStore vectorStore;

    @Value("${spring.ai.vectorstore.milvus.collection-name}")
    private String collectionName;

    @Bean
    public ChatClient chatClient(DeepSeekChatModel chatModel){
        ChatClient client = ChatClient.builder(chatModel)
                .defaultSystem("你是一个助手，回答用户问题时不要提及是从向量数据库中获取，如果你对用户问题不知道，请直接回复：不知道这个问题答案。")
                .build();

        return client;
    }


    //配置 RetrievalAugmentationAdvisor
    @Bean
    public RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(){

        VectorStoreDocumentRetriever retriver = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .topK(6)
                .build();

        ContextualQueryAugmenter cqa = ContextualQueryAugmenter.builder()
                .allowEmptyContext(true)
                .build();

        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(retriver)
                .queryAugmenter(cqa)
                .build();
    }

    //配置 QuestionAnswerAdvisor
    @Bean
    public QuestionAnswerAdvisor questionAnswerAdvisor(){
        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder().similarityThreshold(0.5d).topK(6).build())
                .build();
        return questionAnswerAdvisor;
    }

    //初始化向量数据库
    //PostConstruct 会在Spring容器完成依赖注入后，自动调用一次，常用于执行初始化的逻辑
    @PostConstruct
    public void initVectorData(){
        System.out.println("初始化向量数据，写入到Milvus 中...");

        //获取 Milvus 客户端
        MilvusServiceClient client = (MilvusServiceClient) vectorStore.getNativeClient().get();

        //先获取 collection 数据条数，如果大于0 ，就不再写入，否则写入
        R<GetCollectionStatisticsResponse> resp = client.getCollectionStatistics(
                GetCollectionStatisticsParam.newBuilder()
                        .withCollectionName(collectionName)
                        .build());

        long rowCount = new GetCollStatResponseWrapper(resp.getData()).getRowCount();

        System.out.println("milvus vector store 中的数量："+rowCount);

        if(rowCount==0){
            System.out.println("milvus 中没有数据，写入...");
            List<Document> documents = List.of(
                    new Document("Spring AI 是一个开源的 AI 集成项目"),
                    new Document("Milvus是一款高性能的向量数据库"),
                    new Document("DeepSeek是一个开源大语言模型")
            );


            // vectorStore.add 调用时，Spring AI 的 VectorStore会使用注入的Embedding Model将Document 向量化并写入到Milvus
            vectorStore.add(documents);

            client.flush(FlushParam.newBuilder()
                            .withCollectionNames(List.of(collectionName))
                    .build());

        }


    }





}
