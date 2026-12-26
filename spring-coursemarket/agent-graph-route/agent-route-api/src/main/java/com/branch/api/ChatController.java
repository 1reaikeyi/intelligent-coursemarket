package com.branch.api;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.branch.constant.Constant;

import com.branch.service.route.node.NodeGraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/agent")
public class ChatController {

    @Autowired
    private NodeGraph nodeGraph;

    @PostMapping
    public Object flow(@RequestParam("question") String question,String sessionId) {
        // 获取编译后的状态图
        CompiledGraph compiledGraph = nodeGraph.route();
        // 执行状态图，invoke() 方法接受 Map<String, Object> 类型参数
        // 返回 Optional<OverAllState>，通过 map 提取结果
        return compiledGraph.invoke(
                    Map.of(
                            Constant.QUESTION, question,
                            Constant.SESSIONID,sessionId))
                .map(state -> "question==>" + state.value(Constant.QUESTION, "")
                        + "route==>" + state.value(Constant.RESULT, "")
                        + "result==>" + state.value(Constant.TWO_RESULT, "")
                    )
                .toString();
    }
}
