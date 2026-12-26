package com.branch.api;


import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.branch.constant.Constant;
import com.branch.service.circulate.node.NodeGraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/Enlish")
public class CirculateController {

    @Autowired
    private NodeGraph nodeGraph;

    @PostMapping
    public Object flow(@RequestParam("question") String question) {
        // 获取编译后的状态图
        CompiledGraph compiledGraph = nodeGraph.circulate();
        // 执行状态图，invoke() 方法接受 Map<String, Object> 类型参数
        // 返回 Optional<OverAllState>，通过 map 提取结果
        return compiledGraph.invoke(Map.of(Constant.question, question))
                .map(state -> "question==>" + state.value(Constant.question, "")
                        + "story==>" + state.value(Constant.STORYNODE, "")
                        + "judge==>" + state.value(Constant.JUDGENODE, "")
                        + "retryCount==>" + state.value(Constant.RouteCount, 0))
                .orElse("执行失败");
    }
}
