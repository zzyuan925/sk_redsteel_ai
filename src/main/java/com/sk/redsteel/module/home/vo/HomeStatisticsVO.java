package com.sk.redsteel.module.home.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 首页统计返回对象
 *
 * @author zzy
 */
@Schema(description = "首页统计返回对象")
@Data
public class HomeStatisticsVO {

    @Schema(description = "周统计，周一到周日")
    private List<HomeStatisticItemVO> week;

    @Schema(description = "月统计，一月到十二月")
    private List<HomeStatisticItemVO> month;
}
