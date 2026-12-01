package com.campus.lab.service;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Row;
import com.campus.lab.common.Str;
import com.campus.lab.dao.BorrowDao;
import com.campus.lab.dao.EquipmentDao;

/** 设备维护（管理端）。 */
public final class EquipmentService {

    private EquipmentService() {
    }

    public static long save(Long id, String code, String name, long categoryId, String model, String brand,
                            String location, int totalQty, String unit, String status, String description) {
        if (Str.blank(code)) {
            throw new BizException("设备编号不能为空");
        }
        if (Str.blank(name)) {
            throw new BizException("设备名称不能为空");
        }
        if (totalQty <= 0) {
            throw new BizException("库存总量必须大于 0");
        }
        String st = Str.blank(status) ? "AVAILABLE" : status;
        String u = Str.blank(unit) ? "台" : unit.trim();

        if (id == null || id <= 0) {
            if (EquipmentDao.findByCode(code.trim()) != null) {
                throw new BizException("设备编号已存在");
            }
            return EquipmentDao.insert(code.trim(), name.trim(), categoryId, Str.trim(model), Str.trim(brand),
                    Str.trim(location), totalQty, u, st, description);
        }

        Row old = EquipmentDao.findById(id);
        if (old == null) {
            throw new BizException("设备不存在");
        }
        Row same = EquipmentDao.findByCode(code.trim());
        if (same != null && same.lng("id") != id) {
            throw new BizException("设备编号已被其他设备占用");
        }
        int borrowed = old.num("total_qty") - old.num("available_qty");
        if (totalQty < borrowed) {
            throw new BizException("库存总量不能小于当前在借数量（" + borrowed + "）");
        }
        EquipmentDao.update(id, name.trim(), categoryId, Str.trim(model), Str.trim(brand), Str.trim(location),
                totalQty, u, st, description);
        return id;
    }

    public static void delete(long id) {
        Row eq = EquipmentDao.findById(id);
        if (eq == null) {
            throw new BizException("设备不存在");
        }
        long active = BorrowDao.countActiveByEquipment(id);
        if (active > 0) {
            throw new BizException("该设备还有 " + active + " 笔进行中的借用，不能删除");
        }
        EquipmentDao.delete(id);
    }

    public static void saveCategory(Long id, String name, String code, int sortNo) {
        if (Str.blank(name)) {
            throw new BizException("分类名称不能为空");
        }
        if (id == null || id <= 0) {
            EquipmentDao.insertCategory(name.trim(), Str.trim(code), sortNo);
        } else {
            EquipmentDao.updateCategory(id, name.trim(), Str.trim(code), sortNo);
        }
    }

    public static void deleteCategory(long id) {
        if (EquipmentDao.countByCategory(id) > 0) {
            throw new BizException("该分类下还有设备，不能删除");
        }
        EquipmentDao.deleteCategory(id);
    }
}
