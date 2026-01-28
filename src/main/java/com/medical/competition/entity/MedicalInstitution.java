package com.medical.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 医疗机构实体
 */
@ApiModel(description = "医疗机构")
@Data
@TableName("medical_institution")
public class MedicalInstitution {

    @ApiModelProperty(value = "机构ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "机构名称", example = "浙江大学医学院附属第二医院")
    private String name;

    @ApiModelProperty(value = "机构代码", example = "ZJDX-02")
    private String code;

    @ApiModelProperty(value = "机构类型", example = "综合医院")
    private String type;

    @ApiModelProperty(value = "机构等级", example = "三级甲等")
    private String level;

    @ApiModelProperty(value = "机构地址", example = "浙江省杭州市解放路88号")
    private String address;

    @ApiModelProperty(value = "联系人", example = "张主任")
    private String contactPerson;

    @ApiModelProperty(value = "联系电话", example = "0571-87783777")
    private String contactPhone;

    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @ApiModelProperty(value = "删除标记", hidden = true)
    @TableLogic
    private Integer deleted;
}