package com.wzut.ems.service;

import com.wzut.ems.common.PageResult;
import com.wzut.ems.dto.DeviceQuery;
import com.wzut.ems.dto.DeviceSaveRequest;
import com.wzut.ems.vo.DeviceVO;

/**
 * 设备台账业务接口。
 */
public interface DeviceService {

    /** 分页查询设备 */
    PageResult<DeviceVO> page(DeviceQuery query);

    /** 查询设备详情 */
    DeviceVO getById(Long id);

    /** 新增设备 */
    DeviceVO create(DeviceSaveRequest request);

    /** 修改设备 */
    DeviceVO update(Long id, DeviceSaveRequest request);

    /** 删除设备（存在关联工单时不允许删除） */
    void delete(Long id);
}
