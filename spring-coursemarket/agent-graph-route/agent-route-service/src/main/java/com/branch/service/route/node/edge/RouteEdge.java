package com.branch.service.route.node.edge;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.branch.constant.Constant;
import com.branch.enums.AgentTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class RouteEdge implements EdgeAction {

    @Override
    public String apply(OverAllState state) {
        String result = state.value(Constant.RESULT).toString();
        if(result.equals(AgentTypeEnum.ID.getAgentName())){
            return AgentTypeEnum.ID.getAgentName();
        }
        if(result.equals(AgentTypeEnum.PRICE.getAgentName())){
            return AgentTypeEnum.PRICE.getAgentName();
        }
        if(result.equals(AgentTypeEnum.CONTEXT.getAgentName())){
            return AgentTypeEnum.CONTEXT.getAgentName();
        }
        if(result.equals(AgentTypeEnum.COMPREHENSIVE.getAgentName())){
            return AgentTypeEnum.COMPREHENSIVE.getAgentName();
        }
        return result;
        
    }
    
}
