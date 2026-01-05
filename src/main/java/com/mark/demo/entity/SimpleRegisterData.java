package com.mark.demo.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author mk
 * @data 2026/1/4 21:51
 * @description
 */
@Data
@NoArgsConstructor
public class SimpleRegisterData {
    /**
     * 服务名
     */
    private String serviceName;

    /**
     * 接口路径
     */
    private String apiPath;

    /**
     * http方法
     */
    private String httpMethod;

    /**
     * 上下文路径
     */
    private String contextPath;

    /**
     * 参数列表
     */
    private List<String> paramNames;
}
