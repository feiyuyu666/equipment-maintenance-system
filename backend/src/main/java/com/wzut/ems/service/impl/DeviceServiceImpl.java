package com.wzut.ems.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzut.ems.common.BusinessException;
import com.wzut.ems.common.PageResult;
import com.wzut.ems.dto.DeviceQuery;
import com.wzut.ems.dto.DeviceSaveRequest;
import com.wzut.ems.entity.Device;
import com.wzut.ems.entity.WorkOrder;
import com.wzut.ems.mapper.DeviceMapper;
import com.wzut.ems.mapper.WorkOrderMapper;
import com.wzut.ems.security.SecurityUtils;
import com.wzut.ems.service.DeviceService;
import com.wzut.ems.vo.DeviceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 设备台账业务实现：分页 + 关键字/状态筛选，设备编号唯一校验。
 */
@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final DeviceMapper deviceMapper;
    private final WorkOrderMapper workOrderMapper;

    @Override
    public PageResult<DeviceVO> page(DeviceQuery query) {
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        // 关键字同时匹配设备编号与设备名称
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(Device::getDeviceCode, query.getKeyword())
                    .or()
                    .like(Device::getDeviceName, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(Device::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(Device::getId);

        IPage<Device> page = deviceMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        List<DeviceVO> records = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public DeviceVO getById(Long id) {
        return toVO(requireDevice(id));
    }

    @Override
    public DeviceVO create(DeviceSaveRequest request) {
        Long exists = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceCode, request.getDeviceCode()));
        if (exists != null && exists > 0) {
            throw new BusinessException(409, "设备编号已存在");
        }
        Device device = new Device();
        device.setDeviceCode(request.getDeviceCode());
        device.setDeviceName(request.getDeviceName());
        device.setDeviceType(request.getDeviceType());
        device.setLocation(request.getLocation());
        device.setStatus(request.getStatus());
        device.setRemark(request.getRemark());
        device.setCreatedBy(SecurityUtils.getUserId());
        deviceMapper.insert(device);
        return toVO(device);
    }

    @Override
    public DeviceVO update(Long id, DeviceSaveRequest request) {
        Device device = requireDevice(id);
        // 设备编号唯一性校验（排除自身）
        Long exists = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceCode, request.getDeviceCode())
                .ne(Device::getId, id));
        if (exists != null && exists > 0) {
            throw new BusinessException(409, "设备编号已存在");
        }
        device.setDeviceCode(request.getDeviceCode());
        device.setDeviceName(request.getDeviceName());
        device.setDeviceType(request.getDeviceType());
        device.setLocation(request.getLocation());
        device.setStatus(request.getStatus());
        device.setRemark(request.getRemark());
        deviceMapper.updateById(device);
        return toVO(device);
    }

    @Override
    public void delete(Long id) {
        requireDevice(id);
        // 设备存在关联工单时禁止删除，保证数据完整性（外键之外的第二道校验）
        Long orderCount = workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getDeviceId, id));
        if (orderCount != null && orderCount > 0) {
            throw new BusinessException(400, "该设备下存在维修工单，无法删除");
        }
        deviceMapper.deleteById(id);
    }

    private Device requireDevice(Long id) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(404, "设备不存在");
        }
        return device;
    }

    /** 设备实体转 VO */
    private DeviceVO toVO(Device device) {
        DeviceVO vo = new DeviceVO();
        vo.setId(device.getId());
        vo.setDeviceCode(device.getDeviceCode());
        vo.setDeviceName(device.getDeviceName());
        vo.setDeviceType(device.getDeviceType());
        vo.setLocation(device.getLocation());
        vo.setStatus(device.getStatus());
        vo.setRemark(device.getRemark());
        vo.setCreatedBy(device.getCreatedBy());
        vo.setCreatedAt(device.getCreatedAt());
        vo.setUpdatedAt(device.getUpdatedAt());
        return vo;
    }
}
