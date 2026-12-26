package com.branch.service.circulate.edge;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.branch.constant.Constant;
import org.springframework.stereotype.Component;



@Component
public class CirculateEdge implements EdgeAction {
    int max = 3;

    @Override
    public String apply(OverAllState state) {
        String judge = state.value(Constant.JUDGENODE, "");
        int retryCount = state.value(Constant.RouteCount, 0);
        if ("PASS".equals(judge)) {
            return Constant.RoutePass;
        }
        if (retryCount >= 3) {
            return Constant.RoutePass;
        }
        return Constant.RouteRetry;
    }
}
