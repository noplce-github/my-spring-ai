package com.example.springaiembedding.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RagService2 {

    private EmbeddingModel em; //嵌入模型

    private ChatClient chatClient;//聊天客户端

    private List<String> docs = new ArrayList<>();//存储本地文档切分内容

    private List<float[]> vectors = new ArrayList<>();//存储本地文档对应的向量


    public RagService2(ZhiPuAiEmbeddingModel embedding, ChatClient.Builder chatBuilder) throws IOException {
        this.em = embedding;
        this.chatClient = chatBuilder.build();

        //1.加载本地文档
        ClassPathResource res = new ClassPathResource("古代诗歌常用意象.txt");

        //创建TextReader 读取文档内容
        TextReader textReader = new TextReader(res);
        List<Document> read = textReader.read();

        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(800) //拆分chunk 每个最多 800 token
                .withMinChunkSizeChars(400) //每个chunk 最小允许的字符
                .withKeepSeparator(true)//保留分隔符，提高上下文连贯性
                .build();

        //2.按照设置的参数切分的chunk
        List<Document> chunks = splitter.apply(read);

        //3.将chunk向量化并存储
        for (Document chunk : chunks) {
            String text = chunk.getText().strip();

            docs.add(text); //存储chunk对应的内容
            vectors.add(em.embed(text));//存储chunk对应的向量
        }

    }



    class IndexSim {
        int index;//文档索引
        double sim;//相似度

        public IndexSim(int index, double sim) {
            this.index = index;
            this.sim = sim;
        }
    }
    //对用户输入的问题进行回答
    public String answer(String question) {
        //对用户提问内容向量化
        float[] qv = em.embed(question);

        //定义topK 和阈值
        int K=5;
        double threshold = 0.05;//相似度阈值

        //创建
        List<IndexSim> sims = new ArrayList<>();

        for(int i=0;i<vectors.size();i++) {
            //两个向量相似度计算
            double sim = cosineSimilarity(qv, vectors.get(i));

            if(sim>=threshold){
                sims.add(new IndexSim(i,sim));
            }
        }

        //按照相似度由大到小排序
        sims.sort((o1, o2) -> Double.compare(o2.sim,o1.sim));

        //获取topK chunks
        List<IndexSim> topKs = sims.stream().limit(K).collect(Collectors.toList());

        //获取topKs 每个片段前后邻近的chunk
        TreeSet<Integer> idxSet = new TreeSet<>();
        for (IndexSim one : topKs) {
            idxSet.add(one.index);
            if(one.index-1>=0) idxSet.add(one.index-1);//加chunk 前的chunk
            if(one.index+1 < docs.size()) idxSet.add(one.index+1);//加chunk 后的chunk
        }

        //将片段获取并拼接做为上下文传递给LLM
        String context = idxSet.stream()
                .map(integer -> docs.get(integer)).collect(Collectors.joining("\n---\n"));

        String prompt = "以下是知识库内容：\n"+context+"\n 请基于上述知识库内容回答用户问题："+question;

        //将获取到的top2 文档作为提示词交给 chat大模型 回复
        ChatClient.CallResponseSpec resp = chatClient.prompt()
                .system("你是知识助手，结合上下文回答用户问题")
                .user(prompt)
                .call();


        //获取模型返回的内容
        return resp.content();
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
