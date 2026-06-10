package com.sk.redsteel.module.home.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 首页统计项返回对象
 *
 * @author zzy
 */
@Schema(description = "首页统计项返回对象")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HomeStatisticItemVO {

    @Schema(description = "标签", example = "周一/一月")
    private String label;

    @Schema(description = "序号：周统计为 1-7，月统计为 1-12", example = "1")
    private Integer index;

    @Schema(description = "缺陷数量", example = "10")
    private Integer count;
}
