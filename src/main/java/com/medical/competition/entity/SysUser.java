package com.medical.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体
 */
@ApiModel(description = "系统用户")
@Data
@TableName("sys_user")
public class SysUser {

    @ApiModelProperty(value = "用户ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "手机号", example = "13800138001")
    private String phone;

    @ApiModelProperty(value = "密码", hidden = true)
    private String password;

    @ApiModelProperty(value = "姓名", example = "张医生")
    private String name;

    @ApiModelProperty(value = "职称", example = "主治医师")
    private String title;

    @ApiModelProperty(value = "所属机构", example = "浙江大学医学院附属第二医院")
    private String organization;

    @ApiModelProperty(value = "角色", example = "PARTICIPANT")
    private String role;

    @ApiModelProperty(value = "状态 0-禁用 1-启用", example = "1")
    private Integer status;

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