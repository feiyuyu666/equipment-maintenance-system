package com.wzut.ems.service;

import com.wzut.ems.common.PageResult;
import com.wzut.ems.dto.WorkOrderCreateRequest;
import com.wzut.ems.dto.WorkOrderQuery;
import com.wzut.ems.dto.WorkOrderUpdateRequest;
import com.wzut.ems.vo.WorkOrderLogVO;
import com.wzut.ems.vo.WorkOrderVO;

import java.util.List;

/**
 * 维修工单业务接口：包含增删改查与状态流转。
 * 状态流转：DRAFT -> PENDING -> APPROVED -> IN_PROGRESS -> COMPLETED -> CLOSED，
 * 审批可驳回为 REJECTED，驳回后可重新提交。
 */
public interface WorkOrderService {

    PageResult<WorkOrderVO> page(WorkOrderQuery query);

    WorkOrderVO getById(Long id);

    /** 查询工单流转日志 */
    List<WorkOrderLogVO> listLogs(Long id);

    WorkOrderVO create(WorkOrderCreateRequest request);

    WorkOrderVO update(Long id, WorkOrderUpdateRequest request);

    void delete(Long id);

    /** 提交工单（报修人） */
    WorkOrderVO submit(Long id, String remark);

    /** 重新提交（报修人，仅被驳回的工单） */
    WorkOrderVO resubmit(Long id, String remark);

    /** 审批通过（运维主管） */
    WorkOrderVO approve(Long id, String remark);

    /** 审批驳回（运维主管） */
    WorkOrderVO reject(Long id, String remark);

    /** 指派维修工程师（运维主管） */
    WorkOrderVO assign(Long id, Long technicianId, String remark);

    /** 开始维修/接单（维修工程师） */
    WorkOrderVO start(Long id, String remark);

    /** 完成维修（维修工程师） */
    WorkOrderVO complete(Long id, String result);

    /** 验收关闭（运维主管） */
    WorkOrderVO close(Long id, String remark);
}
