package com.wzut.ems.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzut.ems.entity.WorkOrderLog;
import com.wzut.ems.vo.WorkOrderLogVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 工单流转日志数据访问层。
 */
public interface WorkOrderLogMapper extends BaseMapper<WorkOrderLog> {

    /** 查询某张工单的全部流转记录（含操作人昵称） */
    @Select("SELECT l.id, l.work_order_id, l.from_status, l.to_status, l.action, "
            + "l.operator_id, u.nickname AS operator_name, l.remark, l.created_at "
            + "FROM work_order_log l LEFT JOIN sys_user u ON u.id = l.operator_id "
            + "WHERE l.work_order_id = #{workOrderId} ORDER BY l.id ASC")
    List<WorkOrderLogVO> selectLogsByWorkOrderId(@Param("workOrderId") Long workOrderId);
}
