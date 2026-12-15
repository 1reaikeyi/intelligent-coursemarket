package graph.service.route.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import graph.service.route.ComprehensiveToolServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
@Component
public class ComprehensiveNode implements NodeAction {
    @Autowired
    private ComprehensiveToolServiceImpl comprehensiveToolServiceImpl;
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        return Map.of();
    }
}
