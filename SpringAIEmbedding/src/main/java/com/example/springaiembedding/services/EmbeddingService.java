package com.example.springaiembedding.services;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {

    private EmbeddingModel embeddingModel;

    private final List<float[]> docVertors;

     //准备知识库文本内容
     private final List<String> docs = List.of(
             "美食非常美味，服务员也很友好",
             "这部电影既刺激又令人兴奋",
             "阅读书籍是扩展知识的好方法"
    );

     public EmbeddingService(EmbeddingModel embeddingModel){
         this.embeddingModel = embeddingModel;
         //对 知识库 文本进行向量化
         this.docVertors = this.embeddingModel.embed(docs);
     }


    public String queryBastMatch(String query) {

         //1.对用户传入的 query 进行向量化
        float[] queryVec = embeddingModel.embed(query);

        double bastSim = -1;//记录目前最大的相似度
        int bastIdx = -1;//记录与当前输入文本最相似文本的下标

        //2.遍历 docVertors 来与用户传入的文本向量进行计算相似度，找出最相似一个返回
        for(int i=0;i<docVertors.size();i++){
            //计算余弦相似度
            double sim = cosineSimilarity(queryVec, docVertors.get(i));

            if(sim>bastSim){
                bastSim = sim;
                bastIdx = i;
            }

        }

        return docs.get(bastIdx);

    }

    //两个向量余弦相似度计算
    private double cosineSimilarity(float[] a, float[] b) {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

}
