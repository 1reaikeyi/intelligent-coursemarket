package com.branch.exception;

public interface ErrorCode {
    Integer VALID_ERROR = 400;
    Integer UNKOWN_ERROR = 10000;
    Integer COMMON_ERROR = 20001;
    Integer PARAMS_ERROR = 10001;
    Integer QUERY_NULL = 10002;
}