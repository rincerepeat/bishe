package com.org.airagagent.rag;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;

/**
 * RAG 检索的上下文增强：当没有检索到相关文档时，不强制拒绝回答，
 * 而是允许模型基于自身能力正常回复（仍保持恋爱咨询角色）。
 */
public class LoveAppContextualQueryAugmenterFactory {
    public static ContextualQueryAugmenter createInstance() {
        // 空上下文时：不强制输出固定话术，允许模型正常回答
        PromptTemplate emptyContextPromptTemplate = new PromptTemplate("""
                当前未从知识库检索到与用户问题直接相关的内容，请仍以恋爱心理专家的身份，
                基于你的知识礼貌、专业地回答用户。若问题确实与恋爱/情感相关，请正常给出建议。
                """);
        return ContextualQueryAugmenter.builder()
                .allowEmptyContext(true)   // 允许空上下文时继续生成，不强制拒绝
                .emptyContextPromptTemplate(emptyContextPromptTemplate)
                .build();
    }
}
