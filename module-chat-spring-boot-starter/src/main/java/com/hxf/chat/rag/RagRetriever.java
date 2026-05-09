package com.hxf.chat.rag;

/**
 * RAG 检索器抽象接口。
 * <p>
 * 业务模块应实现此接口以提供具体的检索逻辑。
 * 当 {@code chat.rag.enabled=true} 时，ChatService 会自动使用注册的 RagRetriever。
 */
public interface RagRetriever {

    /**
     * 根据用户输入检索相关上下文。
     *
     * @param query 用户查询文本
     * @param topK  期望返回的相关记录数量
     * @return 检索结果，包含上下文文本和引用列表
     */
    RagResult retrieve(String query, int topK);

    /**
     * RAG 检索结果。
     *
     * @param context    检索到的上下文文本，可直接注入到 Prompt
     * @param references 引用来源列表（如 数据源/Schema/表名）
     */
    record RagResult(String context, java.util.List<String> references) {
    }
}
