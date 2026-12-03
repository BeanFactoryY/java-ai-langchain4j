package com.atguigu.java.ai.langchain4j;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.WanxImageModel;
import dev.langchain4j.data.image.Image;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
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

    /**
     * ollama本地大模型
     */
    @Autowired
    private OllamaChatModel ollamaChatModel;

    /**
     * 通义千问大模型
     */
    @Autowired
    private QwenChatModel qwenChatModel;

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

    /**
     * 百炼平台调用通义千问qwen4-max
     * 注意：qwen4系列、deepseek等模型只在OpenAI兼容模式端点提供服务，
     * QwenChatModel走原生接口调不了（报url error），所以用OpenAiChatModel对接compatible-mode
     */
    @Test
    public void testDashScopeQwen() {
        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .apiKey(System.getenv("DASH_SCOPE_API_KEY"))
                .modelName("qwen4-max")
                .build();
        //向模型提问
        String answer = model.chat("你好");
        //输出结果
        System.out.println(answer);
    }

    /**
     * 百炼平台调用DeepSeek（第三方模型同样只支持兼容模式）
     */
    @Test
    public void testDashScopeDeepSeek() {
        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .apiKey(System.getenv("DASH_SCOPE_API_KEY"))
                .modelName("deepseek-v4.1-flash")
                .build();
        //向模型提问
        String answer = model.chat("你好");
        //输出结果
        System.out.println(answer);
    }

    /**
     * 用原生SDK的QwenChatModel调通义千问
     * 注意：原生接口只支持经典qwen系列（qwen-plus/qwen-max等），
     * 且当前账号经典模型免费额度已用尽，需在百炼控制台充值或关闭"仅使用免费额度"后才能跑通
     */
    @Test
    public void testDashScopeQwenNative() {
        //向模型提问
        String answer = qwenChatModel.chat("你好");
        //输出结果
        System.out.println(answer);
    }

    @Test
    public void testDashScopeWanx() {
        WanxImageModel wanxImageModel = WanxImageModel.builder()
                .modelName("wanx2.1-t2i-plus")
                .apiKey(System.getenv("DASH_SCOPE_API_KEY"))
                .build();
        Response<Image> response = wanxImageModel.generate("奇幻森林精灵：在一片弥漫着轻柔薄雾的古老森林深处，阳光透过茂密枝叶洒下金色光斑。一位身材娇小、长着透明薄翼的精灵少女站在一朵硕大的蘑菇上。她有着海藻般的绿色长发，发间点缀着蓝色的小花，皮肤泛着珍珠般的微光。身上穿着由翠绿树叶和白色藤蔓编织而成的连衣裙，手中捧着一颗散发着柔和光芒的水晶球，周围环绕着五彩斑斓的蝴蝶，脚下是铺满苔藓的地面，蘑菇和蕨类植 物丛生，营造出神秘而梦幻的氛围。");
                System.out.println(response.content().url());
    }
}
