package graph.service.route.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import graph.constant.Constant;
import graph.service.route.RouteAgent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
@Component
public class RouteNode implements NodeAction {
    @Autowired
    private RouteAgent routeAgent;
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String question = state.value(Constant.QUESTION).toString();
        String result = routeAgent.route(question);
        return Map.of(Constant.RESULT,result);
    }
}
