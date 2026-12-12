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
    %% ==================== 样式定义 ====================
    classDef fe fill:#e1bee7,stroke:#6a1b9a,stroke-width:2px;
    classDef ctrl fill:#bbdefb,stroke:#1565c0,stroke-width:2px;
    classDef svc fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px;
    classDef ag fill:#ffecb3,stroke:#f57f17,stroke-width:2px;
    classDef rd fill:#ffccbc,stroke:#bf360c,stroke-width:2px;
    classDef llm fill:#b2ebf2,stroke:#006064,stroke-width:2px;

    %% ==================== 1. 完整对话请求链路 ====================
    subgraph MAIN ["【完整对话请求链路】"]
        direction TB
        Start(("前端传参<br/>question + sessionId")):::fe
        
        C1["AgentController.chat()"]:::ctrl
        C2["AgentServiceImpl.chat()"]:::svc
        
        S1["1. 调用独立RouteAgent意图识别(无记忆专用routeChatClient)<br/>2. 清洗路由返回文本<br/>解析AgentTypeEnum智能体标识<br/>3. SpringUtil动态扫描所有Agent实现类<br/>匹配对应业务智能体"]:::svc
        subgraph MATCH ["智能体路由匹配"]
            direction TB
            M1["KNOWLEDGE → KnowledgeAgent<br/>（纯RAG知识库问答）"]:::ag
            M2["RECOMMEND → RecommendAgent<br/>（Tool课程工具调用）"]:::ag
            M3["ROUTE / 无匹配 → chat处理"]:::ag
        end
        
        S4["执行目标Agent.processStream()<br/>返回Flux流式事件流"]:::svc
        
        subgraph FLUX ["Flux 流式事件处理细节"]
            direction TB
            F1["4.1 Redis Hash写入<br/>GENERATE_STATUS_KEY（标记生成中）"]:::rd
            F2["4.2 Reactor流式逐块<br/>返回文本DATA事件"]:::llm
            F3["4.3 前端stop → 删除Redis标识<br/>takeWhile终止流"]:::rd
            F4["4.4 流结束读取ToolResultHolder<br/>封装PARAM结构化事件返回前端"]:::ag
            F5["4.5 会话取消/完成 → 自动清理Redis标记<br/>保存中断对话历史"]:::rd
        end
        
        %% 主链路连线
        Start --> C1 --> C2 --> S1
        S1 --> M1
        S1 --> M2
        S1 --> M3
        M1 --> S4
        M2 --> S4
        M3 --> S4
        S4 --> F1 --> F2
        F2 -->|流正常结束| F4 --> F5
        
        %% 流内中断连线
        F2 -.->|前端stop触发| F3
        F3 -.->|takeWhile终止| F2
    end

    %% ==================== 2. 停止生成流程 ====================
    subgraph STOP_FLOW ["【停止生成流程】"]
        direction LR
        SS(("前端调用stop(sessionId)<br/>RouteAgent.stop()")):::fe
        SD["删除Redis会话生成状态HashKey"]:::rd
        ST["takeWhile判断key不存在<br/>直接终止LLM调用，释放资源"]:::llm
        
        SS --> SD --> ST
    end

    %% ==================== 3. 单智能体内部执行模板 ====================
    subgraph ABSTRACT ["【单智能体内部执行模板 (AbstractAgent抽象封装)】"]
        direction TB
        A1["1. 生成全局唯一requestId，绑定单次请求<br/>2. 构建ChatRequest,注入：系统提示词 / 工具列表 / RAG检索Advisor / 工具上下文<br/>3. 流式调用LLM,逐块封装ChatEventVO事件<br/>4. 完成后读取本次请求全部工具调用结果,追加结构化参数事件<br/>5. 统一处理会话记忆读写、中断兜底记录"]:::ag
    end

    %% ==================== 跨模块关联 ====================
    %% 业务智能体基于抽象模板执行
    M1 -.-o|执行业务| A1
    
    %% 停止流程与主链路的交互
    F3 -.->|调用| SD
    ST -.->|中断信号| F2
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
