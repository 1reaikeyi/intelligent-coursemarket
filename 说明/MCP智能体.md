# MCP智能体

**第一：首先确认用户需求**

需要把"工具能力"与"对话应用"彻底解耦：工具提供方（mcp-serve）只负责暴露工具，工具消费方（mcp-client）只负责在对话中调用工具。客户端启动时自动拉取服务端的工具清单并注册到 ChatClient，模型即可在对话中按需调用远程工具，无需在客户端硬编码任何工具实现。

用户在客户端提问（如"查询城市 101010100 的天气"），模型识别需要调用工具后，经 MCP 协议下发到服务端执行，工具返回结构化结果回填上下文，模型基于结果生成最终回答。

**第二：确认关键问题**

1）工具如何与对话应用解耦：采用 MCP（Model Context Protocol），mcp-serve 通过 `@Tool` + `@ToolParam` 声明工具，以 Streamable HTTP 在 `/mcp` 端点对外提供服务；mcp-client 只消费工具，不包含任何工具实现代码。

2）客户端如何自动发现工具：`spring-ai-starter-mcp-client-webflux` 依据 `spring.ai.mcp.client.streamable-http.connections` 配置连接服务端，启动时自动执行 `tools/list` 拉取工具清单，自动装配 `ToolCallbackProvider` 并注入 `ChatClient`。

3）模型如何触发远程工具调用：ChatClient 携带工具定义发送给模型，模型决定调用某工具时返回 `tool_call`（工具名 + 参数），客户端经 MCP 协议下发 `tools/call`，服务端执行对应 `@Tool` 方法并返回结果，结果回填对话上下文后由模型生成最终回答。

4）结构化结果如何被模型稳定理解：服务端工具返回 WeatherDTO 等结构化对象，字段通过 `@JsonPropertyDescription` 描述语义，保证模型能准确理解字段含义，而非依赖自然语言猜测。

5）跨进程通信如何配置：客户端通过同步（type: SYNC）Streamable HTTP 连接服务端，配置 request-timeout 控制超时，连接名与 URL/端点在 ai.yaml 中声明。

**第三：梳理业务流程**

启动期（服务端）：mcp-serve 启动 → McpConfig 通过 `mcpTools(Tool1, Tool2)` 把两个工具类的 `@Tool` 方法注册为 `List<ToolCallback>` → 以 stateless 模式在 `/mcp` 端点提供 Streamable HTTP 服务。

启动期（客户端）：mcp-client 启动 → 依据 ai.yaml 中 `weather-server` 连接配置（url http://localhost:8081、endpoint /mcp）连接服务端 → 自动装配 `ToolCallbackProvider` 并完成 `tools/list` 拉取 → ChatClientConfig 将 `ToolCallbackProvider` 注入 ChatClient 的 `defaultToolCallbacks`。

对话期：用户提交 question → ChatClient 携带工具定义调用模型 → 模型返回 `tool_call`（如 getWeather + cityId）→ 客户端经 MCP 下发 `tools/call` → 服务端执行 Tool1.getWeather，调用天气 API 解析为 WeatherDTO 返回 → 结果回填上下文 → 模型生成最终回答返回客户端。

MCP 调用链路设计如下：

```mermaid
flowchart TD
    %% ==================== 样式定义 ====================
    classDef fe fill:#e1bee7,stroke:#6a1b9a,stroke-width:2px;
    classDef client fill:#bbdefb,stroke:#1565c0,stroke-width:2px;
    classDef serve fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px;
    classDef llm fill:#b2ebf2,stroke:#006064,stroke-width:2px;
    classDef cfg fill:#fff9c4,stroke:#f9a825,stroke-width:2px;

    %% ==================== 1. 启动期：服务端注册工具 ====================
    subgraph BOOT_S ["【启动期：mcp-serve 注册工具】"]
        direction TB
        B1["McpConfig.mcpTools(Tool1, Tool2)<br/>ToolCallbacks.from 注册为 ToolCallback 列表"]:::serve
        B2["spring-ai-starter-mcp-server-webflux<br/>stateless 模式<br/>Streamable HTTP /mcp 端点"]:::serve
        B3["Tool1.getWeather(cityId) → WeatherDTO<br/>Tool2.getWeatherForecast(cityId, days) → String"]:::serve
        B1 --> B2 --> B3
    end

    %% ==================== 2. 启动期：客户端拉取工具 ====================
    subgraph BOOT_C ["【启动期：mcp-client 拉取并注入工具】"]
        direction TB
        C1["ai.yaml 配置连接 weather-server<br/>url: http://localhost:8081<br/>endpoint: /mcp"]:::cfg
        C2["starter 自动连接服务端<br/>执行 tools/list 拉取工具清单"]:::client
        C3["自动装配 ToolCallbackProvider<br/>ChatClientConfig 注入 defaultToolCallbacks"]:::client
        C1 --> C2 --> C3
    end

    %% ==================== 3. 对话期：工具调用链路 ====================
    subgraph TALK ["【对话期：工具调用链路】"]
        direction TB
        U(("用户提交 question")):::fe
        T1["ChatClient 携带工具定义调用模型"]:::client
        T2{"模型返回 tool_call？<br/>工具名 + 参数"}:::llm
        T3["客户端经 MCP 下发 tools/call"]:::client
        T4["服务端执行对应 @Tool 方法<br/>Tool1/Tool2 调用天气 API"]:::serve
        T5["返回 WeatherDTO / 预报字符串<br/>字段带 @JsonPropertyDescription"]:::serve
        T6["结果回填对话上下文"]:::client
        T7["模型生成最终回答返回前端"]:::llm
        T8["无需工具：模型直接回答"]:::llm

        U --> T1 --> T2
        T2 -->|是| T3 --> T4 --> T5 --> T6 --> T7
        T2 -->|否| T8
    end

    %% 跨阶段关联
    C3 -.->|注入工具定义| T1
    B3 -.->|被远程调用| T4
```

**第四：数据建模**

| 数据表或结构 | 用途 | 主要字段或结构 |
| ------------ | ---- | -------------- |
| WeatherDTO | Tool1 返回的结构化天气结果 | cityId、city、temperature、lowTemperature、highTemperature、date、quality、pm25（各字段均标注 @JsonPropertyDescription） |
| Tool1.getWeather | MCP 服务端暴露的工具 | 入参 cityId（城市 id），出参 WeatherDTO，调用天气 API 解析 JSON |
| Tool2.getWeatherForecast | MCP 服务端暴露的工具 | 入参 cityId、days（可选，默认 3、最多 15），出参格式化天气预报字符串 |
| ToolCallbackProvider | 客户端自动装配的工具提供者 | 由 mcp-client starter 根据连接配置拉取 tools/list 后生成，注入 ChatClient |
| ai.yaml（client） | 客户端模型与 MCP 连接配置 | openai base-url / api-key / model(qwen3.8-flash)；mcp.client enabled / type SYNC / request-timeout 30s；connections.weather-server url + endpoint |
| application.yml（serve） | 服务端配置 | 端口 8081、应用名 mcp、import ai.yaml |

本智能体不依赖数据库表，工具数据来自第三方天气 API（`http://t.weather.itboy.net/api/weather/city/{cityId}`）。mcp-serve 端口 8081，mcp-client 端口 8080，客户端需在服务端启动后启动以完成工具拉取。

**第五：编写需求规格说明书**

MCP 智能体需求用例如下：

| 项目         | MCP 智能体                                                     |
| ------------ | ------------------------------------------------------------ |
| 功能名称     | 工具能力与对话应用解耦的远程工具调用                           |
| 功能描述     | mcp-serve 暴露天气查询工具，mcp-client 在对话中由模型按需调用远程工具，结果回填后生成最终回答，客户端无需硬编码工具实现 |
| 参与者       | 用户、mcp-client（ChatClient + ToolCallbackProvider）、mcp-serve（Tool1/Tool2）、对话模型、第三方天气 API |
| 前置条件     | mcp-serve 已启动并在 /mcp 暴露工具；mcp-client 已配置连接并完成 tools/list 拉取；模型配置可用；用户提问内容不为空 |
| 基本事件流程 | 1、服务端启动注册 Tool1/Tool2 2、客户端启动连接服务端拉取工具清单并注入 ChatClient 3、用户提交 question 4、ChatClient 携带工具定义调用模型 5、模型返回 tool_call 6、客户端下发 tools/call 7、服务端执行工具调用天气 API 返回 WeatherDTO 8、结果回填上下文 9、模型生成最终回答 |
| 可选事件流程 | 模型判定无需工具：直接生成回答；工具调用无数据：返回提示文本；连接超时（30s）：客户端请求失败；城市 id 非法：天气 API 返回空，工具做空值兜底 |
| 数据描述     | question、工具名与参数（cityId / days）、WeatherDTO 字段、预报字符串、模型最终回答 |
| 后置条件     | 返回基于工具结果的回答；工具调用结果仅参与本次对话上下文，不持久化；客户端与服务端无状态（stateless）耦合 |
| 补充说明     | ToolCallbackProvider 由 starter 自动装配，客户端零工具代码；WeatherDTO 字段用 @JsonPropertyDescription 描述语义，保证模型稳定理解；type SYNC 为同步调用，request-timeout 30s 控制超时 |
