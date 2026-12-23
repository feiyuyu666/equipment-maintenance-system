package com.wzut.ems.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzut.ems.common.BusinessException;
import com.wzut.ems.common.PageResult;
import com.wzut.ems.dto.WorkOrderCreateRequest;
import com.wzut.ems.dto.WorkOrderQuery;
import com.wzut.ems.dto.WorkOrderUpdateRequest;
import com.wzut.ems.entity.Device;
import com.wzut.ems.entity.SysUser;
import com.wzut.ems.entity.WorkOrder;
import com.wzut.ems.entity.WorkOrderLog;
import com.wzut.ems.enums.WorkOrderAction;
import com.wzut.ems.enums.WorkOrderStatus;
import com.wzut.ems.mapper.DeviceMapper;
import com.wzut.ems.mapper.SysRoleMapper;
import com.wzut.ems.mapper.SysUserMapper;
import com.wzut.ems.mapper.WorkOrderLogMapper;
import com.wzut.ems.mapper.WorkOrderMapper;
import com.wzut.ems.security.SecurityUtils;
import com.wzut.ems.service.WorkOrderService;
import com.wzut.ems.vo.WorkOrderLogVO;
import com.wzut.ems.vo.WorkOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/**
 * 维修工单业务实现。
 *
 * <p>核心设计：</p>
 * 1）状态机：所有状态变更都必须经过 {@link #doTransition} 统一校验，非法跳转直接拒绝；
 * 2）权限：每个动作要求对应权限编码，由 Controller 的 @PreAuthorize 和本类的二次校验共同保证；
 * 3）数据归属：修改/删除/提交只能操作自己创建的工单，完成维修只能操作指派给自己的工单。</p>
 */
@Service
@RequiredArgsConstructor
public class WorkOrderServiceImpl implements WorkOrderService {

    /** 设备状态：维保中 */
    private static final String DEVICE_MAINTENANCE = "MAINTENANCE";
    /** 设备状态：运行中 */
    private static final String DEVICE_RUNNING = "RUNNING";
    /** 维修工程师角色编码 */
    private static final String ROLE_TECHNICIAN = "TECHNICIAN";

    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Random RANDOM = new Random();

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderLogMapper workOrderLogMapper;
    private final DeviceMapper deviceMapper;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;

    @Override
    public PageResult<WorkOrderVO> page(WorkOrderQuery query) {
        Page<WorkOrderVO> page = new Page<>(query.getPage(), query.getSize());
        IPage<WorkOrderVO> result = workOrderMapper.selectWorkOrderPage(page, query.getKeyword(),
                query.getStatus(), query.getPriority(), query.getDeviceId(),
                query.getCreatedBy(), query.getAssignedTo());
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    @Override
    public WorkOrderVO getById(Long id) {
        WorkOrderVO vo = workOrderMapper.selectWorkOrderById(id);
        if (vo == null) {
            throw new BusinessException(404, "工单不存在");
        }
        return vo;
    }

    @Override
    public List<WorkOrderLogVO> listLogs(Long id) {
        requireOrder(id);
        return workOrderLogMapper.selectLogsByWorkOrderId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderVO create(WorkOrderCreateRequest request) {
        Device device = deviceMapper.selectById(request.getDeviceId());
        if (device == null) {
            throw new BusinessException(404, "设备不存在");
        }
        WorkOrder order = new WorkOrder();
        order.setOrderNo(generateOrderNo());
        order.setDeviceId(request.getDeviceId());
        order.setTitle(request.getTitle());
        order.setDescription(request.getDescription());
        order.setPriority(request.getPriority());
        order.setStatus(WorkOrderStatus.DRAFT.name());
        order.setCreatedBy(SecurityUtils.getUserId());
        workOrderMapper.insert(order);
        // 记录创建日志，工单详情页可看到完整轨迹
        saveLog(order.getId(), null, WorkOrderStatus.DRAFT.name(), "CREATE", "创建工单");
        return getById(order.getId());
    }

    @Override
    public WorkOrderVO update(Long id, WorkOrderUpdateRequest request) {
        WorkOrder order = requireOrder(id);
        // 数据归属校验：普通用户只能修改自己创建的工单
        checkCreator(order);
        WorkOrderStatus status = WorkOrderStatus.of(order.getStatus());
        if (status != WorkOrderStatus.DRAFT && status != WorkOrderStatus.REJECTED) {
            throw new BusinessException(400, "只有草稿或已驳回的工单可以修改");
        }
        if (request.getDeviceId() != null && !request.getDeviceId().equals(order.getDeviceId())) {
            if (deviceMapper.selectById(request.getDeviceId()) == null) {
                throw new BusinessException(404, "设备不存在");
            }
            order.setDeviceId(request.getDeviceId());
        }
        if (StringUtils.hasText(request.getTitle())) {
            order.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            order.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getPriority())) {
            order.setPriority(request.getPriority());
        }
        order.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(order);
        return getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WorkOrder order = requireOrder(id);
        checkCreator(order);
        WorkOrderStatus status = WorkOrderStatus.of(order.getStatus());
        if (status != WorkOrderStatus.DRAFT && status != WorkOrderStatus.REJECTED) {
            throw new BusinessException(400, "只有草稿或已驳回的工单可以删除");
        }
        workOrderLogMapper.delete(new LambdaQueryWrapper<WorkOrderLog>()
                .eq(WorkOrderLog::getWorkOrderId, id));
        workOrderMapper.deleteById(id);
    }

    @Override
    public WorkOrderVO submit(Long id, String remark) {
        WorkOrder order = requireOrder(id);
        checkCreator(order);
        doTransition(order, WorkOrderAction.SUBMIT, remark);
        return getById(id);
    }

    @Override
    public WorkOrderVO resubmit(Long id, String remark) {
        WorkOrder order = requireOrder(id);
        checkCreator(order);
        doTransition(order, WorkOrderAction.RESUBMIT, remark);
        return getById(id);
    }

    @Override
    public WorkOrderVO approve(Long id, String remark) {
        WorkOrder order = requireOrder(id);
        doTransition(order, WorkOrderAction.APPROVE, remark);
        // 审批通过后设备进入维保状态
        updateDeviceStatus(order.getDeviceId(), DEVICE_MAINTENANCE);
        return getById(id);
    }

    @Override
    public WorkOrderVO reject(Long id, String remark) {
        WorkOrder order = requireOrder(id);
        doTransition(order, WorkOrderAction.REJECT, remark);
        return getById(id);
    }

    @Override
    public WorkOrderVO assign(Long id, Long technicianId, String remark) {
        WorkOrder order = requireOrder(id);
        if (!WorkOrderStatus.APPROVED.name().equals(order.getStatus())) {
            throw new BusinessException(400, "只有审批通过、待维修的工单可以指派工程师");
        }
        SysUser technician = userMapper.selectById(technicianId);
        if (technician == null) {
            throw new BusinessException(404, "维修工程师不存在");
        }
        if (technician.getStatus() == null || technician.getStatus() != 1) {
            throw new BusinessException(400, "该用户已被禁用，无法指派");
        }
        // 校验被指派用户确实拥有维修工程师角色
        if (!roleMapper.selectRoleCodesByUserId(technicianId).contains(ROLE_TECHNICIAN)) {
            throw new BusinessException(400, "该用户不是维修工程师");
        }
        order.setAssignedTo(technicianId);
        order.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(order);
        String logRemark = "指派给 " + technician.getNickname()
                + (StringUtils.hasText(remark) ? "：" + remark : "");
        saveLog(order.getId(), WorkOrderStatus.APPROVED.name(), WorkOrderStatus.APPROVED.name(),
                "ASSIGN", logRemark);
        return getById(id);
    }

    @Override
    public WorkOrderVO start(Long id, String remark) {
        WorkOrder order = requireOrder(id);
        Long currentUserId = SecurityUtils.getUserId();
        if (order.getAssignedTo() == null) {
            // 未被指派时，工程师可以直接接单
            order.setAssignedTo(currentUserId);
        } else if (!order.getAssignedTo().equals(currentUserId) && !SecurityUtils.isSuperAdmin()) {
            // 数据归属校验：只能处理指派给自己的工单
            throw new BusinessException(403, "只能处理指派给自己的工单");
        }
        doTransition(order, WorkOrderAction.START, remark);
        return getById(id);
    }

    @Override
    public WorkOrderVO complete(Long id, String result) {
        WorkOrder order = requireOrder(id);
        // 数据归属校验：只有被指派的工程师（或超级管理员）能完成维修
        if (!SecurityUtils.isSuperAdmin()
                && (order.getAssignedTo() == null || !order.getAssignedTo().equals(SecurityUtils.getUserId()))) {
            throw new BusinessException(403, "只能完成指派给自己的工单");
        }
        if (!StringUtils.hasText(result)) {
            throw new BusinessException(400, "维修结果不能为空");
        }
        order.setResult(result);
        doTransition(order, WorkOrderAction.COMPLETE, "维修完成：" + result);
        // 维修完成后设备恢复运行
        updateDeviceStatus(order.getDeviceId(), DEVICE_RUNNING);
        return getById(id);
    }

    @Override
    public WorkOrderVO close(Long id, String remark) {
        WorkOrder order = requireOrder(id);
        doTransition(order, WorkOrderAction.CLOSE, remark);
        updateDeviceStatus(order.getDeviceId(), DEVICE_RUNNING);
        return getById(id);
    }

    /**
     * 统一的状态流转方法：校验权限、校验起止状态、写库并记录日志。
     * 任何非法的状态跳转都会在此被拒绝（例如草稿直接完成维修）。
     */
    private void doTransition(WorkOrder order, WorkOrderAction action, String remark) {
        // 二次权限校验（Controller 上的 @PreAuthorize 是第一道防线）
        if (!SecurityUtils.getLoginUser().getPermissions().contains(action.getPermission())) {
            throw new BusinessException(403, "无权限执行操作：" + action.getLabel());
        }
        WorkOrderStatus current = WorkOrderStatus.of(order.getStatus());
        if (current != action.getFrom()) {
            throw new BusinessException(400,
                    String.format("工单当前状态为[%s]，不允许执行[%s]操作", current.getLabel(), action.getLabel()));
        }
        order.setStatus(action.getTo().name());
        order.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(order);
        saveLog(order.getId(), current.name(), action.getTo().name(), action.name(), remark);
    }

    /** 写入流转日志 */
    private void saveLog(Long workOrderId, String fromStatus, String toStatus,
                         String action, String remark) {
        WorkOrderLog log = new WorkOrderLog();
        log.setWorkOrderId(workOrderId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setAction(action);
        log.setOperatorId(SecurityUtils.getUserId());
        log.setRemark(remark);
        workOrderLogMapper.insert(log);
    }

    /** 同步设备状态（设备可能已被删除，因此允许为空） */
    private void updateDeviceStatus(Long deviceId, String status) {
        Device device = deviceMapper.selectById(deviceId);
        if (device != null) {
            device.setStatus(status);
            device.setUpdatedAt(LocalDateTime.now());
            deviceMapper.updateById(device);
        }
    }

    /** 查询工单，不存在时返回 404 */
    private WorkOrder requireOrder(Long id) {
        WorkOrder order = workOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(404, "工单不存在");
        }
        return order;
    }

    /** 数据归属校验：非本人创建且非超级管理员时拒绝操作 */
    private void checkCreator(WorkOrder order) {
        if (!SecurityUtils.isSuperAdmin() && !order.getCreatedBy().equals(SecurityUtils.getUserId())) {
            throw new BusinessException(403, "只能操作自己创建的工单");
        }
    }

    /** 生成工单号：WO + 时间戳 + 3 位随机数，配合唯一索引保证不重复 */
    private String generateOrderNo() {
        return "WO" + LocalDateTime.now().format(ORDER_NO_FORMATTER)
                + String.format("%03d", RANDOM.nextInt(1000));
    }
}
