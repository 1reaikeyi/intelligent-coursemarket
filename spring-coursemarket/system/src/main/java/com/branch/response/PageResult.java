package com.branch.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {
    private Integer code; //编码：1成功，0和其它数字为失败
    private String msg; //错误信息
    private T data; //数据
    // 数据列表
    private List<T> items;

    //总记录数
    private long counts;

    //当前页码
    private long page;

    //每页记录数
    private long pageSize;

    public static <T> PageResult<T> success() {
        PageResult<T> result = new PageResult<T>();
        result.code = 1;
        return result;
    }

    public static <T> PageResult<T> success(T object) {
        PageResult<T> result = new PageResult<T>();
        result.data = object;
        result.code = 1;
        return result;
    }
    public static <T> PageResult<T> success(List<T> list, long counts, long page, long pageSize) {
        PageResult<T> result = new PageResult<T>();
        result.items = list;
        result.counts = counts;
        result.page = page;
        result.pageSize = pageSize;
        result.code = 1;
        return result;
    }

    public static <T> PageResult<T> error(String msg) {
        PageResult<T> result = new PageResult<T>();
        result.msg = msg;
        result.code = 0;
        return result;
    }

   

}
