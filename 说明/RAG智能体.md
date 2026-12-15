# RAG智能体

**第一：首先确认用户需求**

用户需要创建独立的 AI 会话，通过自然语言提问，获得基于知识库内容的流式回答，并能够查看历史会话、历史消息、修改会话标题和删除会话。

开发者需要将文本知识写入向量库，支持文本向量化、相似文档检索和向量数据删除，为 RAG 问答提供可维护的知识来源。

用户还需要在回答生成过程中主动停止输出，系统应保存中断前已经生成的内容，避免重复消耗模型资源。

**第二：确认关键问题**

1）知识如何入库：文本需要转换为 Document，通过 EmbeddingModel 和 VectorStore 完成向量化及保存；较长文本可以按段落切分，并记录来源类型等元数据。

2）如何控制检索质量：根据用户问题执行相似度检索，当前问答流程使用相似度阈值 0.6、TopK 2，将召回文本拼接为模型上下文。

3）无知识命中时如何处理：没有召回文档时不继续调用模型，直接返回知识库未找到相关信息的提示和停止事件。

4）如何保留多轮上下文：根据 sessionId 生成 conversationId，通过 ChatMemory 加载和保存对应会话的历史消息，并使用会话表和消息表持久化。

5）如何控制流式输出：以 DATA 事件逐块返回文本，以 STOP 事件标记结束；通过 Redis Hash 中的会话生成标记控制 Reactor 流的继续或终止。

6）中断和异常如何处理：停止生成时删除 Redis 标记，takeWhile 检测后终止流并保存已输出内容；流结束或异常时清理标记，避免残留状态影响后续请求。

**第三：梳理业务流程**

知识入库流程：开发者提交文本 → 系统构建 Document，必要时先按段落切分 → EmbeddingModel 生成向量 → VectorStore 保存文本、向量和元数据 → 返回入库数量。维护知识时，可以按照文档 ID 删除向量数据，也可以通过检索接口验证召回结果。

RAG 问答流程：用户创建或选择会话 → 提交 question 和 sessionId → 系统异步更新会话标题 → 根据 sessionId 获取 conversationId → VectorStore 按相似度阈值和 TopK 检索知识 → 未命中则直接返回提示 → 命中后拼接系统提示、参考上下文和用户问题 → ChatClient 携带会话记忆调用模型 → 逐块返回 DATA 事件 → 最终返回 STOP 事件。

停止生成流程：前端提交 sessionId → 系统删除 OUTPUT_STATUS 中对应的 Hash field → takeWhile 检测到标记不存在 → 将 outputBuilder 中已生成内容保存到 ChatMemory → 终止模型流并释放资源。

历史会话流程：系统按更新时间查询最近会话，并按当天、最近 30 天、最近 1 年和 1 年以上分组；查询会话详情时过滤并返回用户与助手消息；删除会话时同步删除会话记录、聊天记录和对应缓存。

完整智能体请求链路及停止生成设计如下：

```mermaid
flowchart TD
    classDef fe fill:#e1bee7,stroke:#6a1b9a,stroke-width:2px;
    classDef ctrl fill:#bbdefb,stroke:#1565c0,stroke-width:2px;
    classDef svc fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px;
    classDef store fill:#fff9c4,stroke:#f9a825,stroke-width:2px;
    classDef rd fill:#ffccbc,stroke:#bf360c,stroke-width:2px;
    classDef llm fill:#b2ebf2,stroke:#006064,stroke-width:2px;
    subgraph CHAT ["RAG 问答主链路"]
        direction TB
        S1(("前端传参 question + sessionId")):::fe
        C1["EmbeddingController.chat() SSE 流式返回"]:::ctrl
        C2["RagServiceImpl.chat(question, sessionId)"]:::svc
        C3["异步更新会话标题，加载历史消息"]:::svc
        C4{"VectorStore 相似度检索 阈值0.6 TopK 2"}:::svc
        C5["未命中：返回提示，不调用模型"]:::svc
        C6["命中：拼接提示词、上下文、用户问题"]:::svc
        C7["写入 Redis 标记会话生成中"]:::rd
        C8["流式调用 LLM"]:::llm
        C9["逐块推送 DATA 事件"]:::svc
        C10{"监听 Redis 状态标记"}:::rd
        C11["流结束：STOP 事件，清理标记，保存会话"]:::svc
        S1 --> C1 --> C2 --> C3 --> C4
        C4 -- 未召回文档 --> C5
        C4 -- 召回文档 --> C6 --> C7 --> C8 --> C9 --> C10
        C10 -- 标记存在继续输出 --> C9
        C10 -- 流结束 --> C11
    end
    subgraph MEM ["会话记忆与历史会话"]
        direction TB
        H1["ChatMemory 读写历史"]:::svc
        H2["Mysql 持久化 chat_session / chat_record"]:::store
        H3["历史会话按时间分组"]:::svc
        H4["删除会话同步清理记录与缓存"]:::svc
        H1 --> H2
        H2 --> H3
        H2 --> H4
    end

    C3 -. 加载历史 .-> H1
    C11 -. 保存本次消息 .-> H2
```



**第四：数据建模**

| 数据表或结构 | 用途 | 主要字段或结构 |
| ------------ | ---- | -------------- |
| chat_session | 保存 RAG 会话基础信息 | id、sessionId、userId、title、createTime、updateTime |
| chat_record | 保存会话对应的消息数据 | id、sessionId、data、createTime、updateTime |
| VectorStore Document | 保存知识文本、向量及元数据 | 文档 ID、text、metadata、embedding；检索时返回相似度 score |
| ChatDTO | 接收一次问答请求 | question、sessionId |
| ChatEventVO | 向前端返回流式事件 | eventData、eventType |
| Redis OUTPUT_STATUS | 控制各会话是否继续生成 | Hash field 为 sessionId，生成期间写入状态值，停止或结束时删除 |

chat_session 与 chat_record 通过 sessionId 关联，一个会话对应多条消息。会话记忆使用由 sessionId 生成的 conversationId，向量文档通过文档 ID 进行维护和删除。

事件类型约定：1001 表示 DATA 数据事件，1002 表示 STOP 停止事件，1003 表示 PARAM 参数事件；RAG 基础问答主要返回 DATA 和 STOP。

**第五：编写需求规格说明书**

RAG 知识库问答需求用例如下：

| 项目         | RAG 知识库问答                                               |
| ------------ | ------------------------------------------------------------ |
| 功能名称     | 知识入库、相似检索及流式问答                                 |
| 功能描述     | 开发者维护向量知识库，用户在独立会话中提问，系统检索相关知识并调用模型流式生成有依据的回答 |
| 参与者       | 用户、开发者、EmbeddingModel、VectorStore、ChatModel、ChatMemory、Redis |
| 前置条件     | 向量库和模型配置可用；知识文本已完成入库；用户已创建有效会话；提问内容不为空 |
| 基本事件流程 | 1、开发者提交知识文本并完成向量化入库 2、用户创建或选择会话 3、用户提交问题和 sessionId 4、系统检索相似知识并拼接提示词 5、ChatClient 加载会话记忆并调用模型 6、系统逐块返回 DATA 事件 7、输出完成后返回 STOP 事件 8、系统保存会话及消息记录 |
| 可选事件流程 | 知识未命中：返回无法回答提示和 STOP；用户停止生成：删除 Redis 标记、保存已输出内容并终止流；模型输出为空块：跳过无效分块；模型调用异常：返回生成失败提示并清理状态；删除会话：同步删除数据库记录和缓存；删除知识：按文档 ID 删除向量数据 |
| 数据描述     | 会话 ID、用户 ID、会话标题、问题、知识文本、文档 ID、向量、元数据、相似度、历史消息、输出事件及生成状态 |
| 后置条件     | 返回基于知识库的流式回答并保存会话记忆；停止、完成或异常后均清理生成标记；知识和历史会话可按需维护 |
| 补充说明     | 当前问答检索参数为相似度阈值 0.6、TopK 2；提示词要求上下文没有答案时明确返回“不知道”，避免无依据生成 |
