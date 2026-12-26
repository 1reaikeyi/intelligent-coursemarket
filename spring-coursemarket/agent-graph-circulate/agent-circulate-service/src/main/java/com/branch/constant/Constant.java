package com.branch.constant;

public interface Constant {

    String STORYNODE = "story";
    String JUDGENODE = "judge";
    String READNODE = "read";

    String question = "question";
    String RouteCount = "count";
    /** 条件边：审核通过 */
    String RoutePass = "pass";
    /** 条件边：审核不通过，回到 StoryNode 重写 */
    String RouteRetry = "retry";

}
