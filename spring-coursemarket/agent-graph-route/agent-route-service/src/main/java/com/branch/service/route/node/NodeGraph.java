package com.branch.service.route.node;

import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.branch.service.route.node.edge.RouteEdge;
import com.branch.constant.Constant;
import com.branch.enums.AgentTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NodeGraph {
    @Autowired
    private RouteNode routeNode;
    @Autowired
    private IDNode idNode;
    @Autowired
    private PriceNode priceNode;
    @Autowired
    private ContextNode contextNode;
    @Autowired
    private ComprehensiveNode comprehensiveNode;
    @Autowired
    private RouteEdge routeEdge;

    @Bean("route-agebt")
    public CompiledGraph route() {
        KeyStrategyFactory strategyFactory = new KeyStrategyFactory() {
            @Override
            public Map<String, KeyStrategy> apply() {
                return Map.of(
                        AgentTypeEnum.ROUTE.getAgentName(), new ReplaceStrategy(),
                        AgentTypeEnum.ID.getAgentName(), new ReplaceStrategy(),
                        AgentTypeEnum.PRICE.getAgentName(), new ReplaceStrategy(),
                        AgentTypeEnum.CONTEXT.getAgentName(), new ReplaceStrategy(),
                        AgentTypeEnum.COMPREHENSIVE.getAgentName(), new ReplaceStrategy(),
                        Constant.QUESTION, new ReplaceStrategy(),
                        Constant.RESULT,new ReplaceStrategy(),
                        Constant.TWO_RESULT,new ReplaceStrategy()
                );
            }
        };
        StateGraph graph = new StateGraph("route",strategyFactory);
        //节点
        try {
            graph.addNode("route", AsyncNodeAction.node_async(routeNode));
            graph.addNode("node1", AsyncNodeAction.node_async(idNode));
            graph.addNode("node2", AsyncNodeAction.node_async(priceNode));
            graph.addNode("node3", AsyncNodeAction.node_async(contextNode));
            graph.addNode("node4", AsyncNodeAction.node_async(comprehensiveNode));
        } catch (GraphStateException e) {
            throw new RuntimeException(e);
        }
        //边
        try {
            // 起点 -> 路由节点
            graph.addEdge(StateGraph.START, "route");
    
            graph.addConditionalEdges(
                "route",
                AsyncEdgeAction.edge_async(routeEdge), 
                Map.of(
                    AgentTypeEnum.ID.getAgentName(), "node1",
                    AgentTypeEnum.PRICE.getAgentName(), "node2",
                    AgentTypeEnum.CONTEXT.getAgentName(), "node3",
                    AgentTypeEnum.COMPREHENSIVE.getAgentName(), "node4")
                    );
            // 业务智能体执行完即结束
            graph.addEdge("node1", StateGraph.END);
            graph.addEdge("node2", StateGraph.END);
            graph.addEdge("node3", StateGraph.END);
            graph.addEdge("node4", StateGraph.END);
        } catch (GraphStateException e) {
            throw new RuntimeException(e);
        }

        CompiledGraph compiledGraph = null;
        try {
            compiledGraph = graph.compile();
        } catch (GraphStateException e) {
            throw new RuntimeException(e);
        }

        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.PLANTUML, "xxxxxxx");
        // 打印 UML 图内容到控制台
        System.out.println("===UML Diagram start===");
        System.out.println(representation.content());
        System.out.println("===UML Diagram end====");

        return compiledGraph;
    }
}
