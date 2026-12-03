package com.atguigu.java.ai.langchain4j;

import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @Description:
 * @Usage:
 * @Author: zhangleixin
 * @Date: 2026/12/2-23:52
 */
@SpringBootTest
public class LLMTest {

    /**
     * 整合SpringBoot
     */
    @Autowired
    private OpenAiChatModel openAiChatModel;

    @Autowired
    private OllamaChatModel ollamaChatModel;

    /**
     * gpt-4o-mini语言模型接入测试
     */
    @Test
    public void testGPTDemo() {
        //初始化模型
        OpenAiChatModel model = OpenAiChatModel.builder()
                //LangChain4j提供的代理服务器，该代理服务器会将演示密钥替换成真实密钥， 再将请求转发给OpenAI API
                //设置模型api地址（如果apiKey = "demo"，则可省略baseUrl的配置）
                //这个免费 demo 中转站的共享密钥过期了（这种公共 demo 本来就不稳定，随时可能挂）
//                .baseUrl("http://langchain4j.dev/demo/openai/v1")
                //用自己的 OpenAI API key
                .baseUrl("https://token-plan-cn.xiaomimimo.com/v1")
                .apiKey(System.getenv("MIMO_API_KEY")) //设置模型apiKey
//                .modelName("gpt-4o-mini") //设置模型名称
                .modelName("mimo-v2.6-pro")
                .build();
        //向模型提问
        String answer = model.chat("你好");
        //输出结果
        System.out.println(answer);
    }

    @Test
    public void testSpringBoot() {
        //向模型提问
        String answer = openAiChatModel.chat("你好");
        //输出结果
        System.out.println(answer);
    }

    @Test
    public void testOllama() {
        //向模型提问
        String answer = ollamaChatModel.chat("你是谁？");
        //输出结果
        System.out.println(answer);
    }
}
