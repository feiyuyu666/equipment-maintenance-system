package com.wzut.ems.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzut.ems.entity.WorkOrder;
import com.wzut.ems.vo.WorkOrderVO;
import org.apache.ibatis.annotations.Param;

/**
 * 工单数据访问层：分页列表通过多表 JOIN 一次查出设备名称、报修人、维修人。
 */
public interface WorkOrderMapper extends BaseMapper<WorkOrder> {

    /** 工单分页查询（支持状态、优先级、设备、关键字筛选） */
    IPage<WorkOrderVO> selectWorkOrderPage(Page<WorkOrderVO> page,
                                           @Param("keyword") String keyword,
                                           @Param("status") String status,
                                           @Param("priority") String priority,
                                           @Param("deviceId") Long deviceId,
                                           @Param("createdBy") Long createdBy,
                                           @Param("assignedTo") Long assignedTo);

    /** 工单详情（含设备名称、报修人、维修人昵称） */
    WorkOrderVO selectWorkOrderById(@Param("id") Long id);
}
