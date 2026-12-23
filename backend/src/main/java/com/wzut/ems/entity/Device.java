package com.wzut.ems.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备台账实体（对应表 device）：记录工业设备的基础信息与运行状态。
 */
@Data
@TableName("device")
public class Device {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设备编号，唯一 */
    private String deviceCode;

    /** 设备名称 */
    private String deviceName;

    /** 设备类型，如 数控机床、AGV 小车、PLC 控制柜 */
    private String deviceType;

    /** 安装位置 */
    private String location;

    /** 设备状态：RUNNING 运行中 / STOPPED 已停机 / FAULT 故障 / MAINTENANCE 维保中 */
    private String status;

    /** 备注 */
    private String remark;

    /** 创建人用户 ID */
    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
