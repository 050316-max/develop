package com.campus.lab.service;

import com.campus.lab.common.Dates;
import com.campus.lab.common.Dict;
import com.campus.lab.common.Row;
import com.campus.lab.dao.ArticleDao;
import com.campus.lab.dao.BorrowDao;
import com.campus.lab.dao.EquipmentDao;
import com.campus.lab.dao.QaDao;
import com.campus.lab.dao.UserDao;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 统计看板数据。 */
public final class StatsService {

    private static final List<String> BORROW_STATUS_ORDER =
            List.of("PENDING", "APPROVED", "BORROWED", "OVERDUE", "RETURNED", "REJECTED", "CANCELLED");

    private StatsService() {
    }

    public static Row overview() {
        LocalDateTime now = Dates.now();
        Row r = new Row();
        r.put("equipmentTotal", EquipmentDao.countAll());
        r.put("qtyTotal", EquipmentDao.sumQty());
        r.put("qtyAvailable", EquipmentDao.sumAvailable());
        r.put("qtyBorrowed", Math.max(0, EquipmentDao.sumQty() - EquipmentDao.sumAvailable()));
        r.put("borrowActive", BorrowDao.countByStatus("BORROWED") + BorrowDao.countByStatus("OVERDUE"));
        r.put("pending", BorrowDao.countByStatus("PENDING"));
        r.put("overdue", BorrowDao.countOverdueNow(now));
        r.put("returned", BorrowDao.countByStatus("RETURNED"));
        r.put("userTotal", UserDao.countAll());
        r.put("articleTotal", ArticleDao.countByStatus("PUBLISHED"));
        r.put("qaTotal", QaDao.countAll());
        r.put("fineTotal", BorrowDao.sumFine());
        r.put("viewsTotal", ArticleDao.sumViews());
        return r;
    }

    /** 近 N 个月借用趋势。 */
    public static List<Row> trend(int months) {
        LocalDateTime now = LocalDateTime.now();
        Map<String, Integer> buckets = new LinkedHashMap<>();
        for (int i = months - 1; i >= 0; i--) {
            buckets.put(YearMonth.from(now).minusMonths(i).toString(), 0);
        }
        LocalDateTime from = YearMonth.from(now).minusMonths(months - 1L).atDay(1).atStartOfDay();
        for (Row r : BorrowDao.applyTimesSince(from)) {
            LocalDateTime t = r.time("apply_time");
            if (t == null) {
                continue;
            }
            String key = YearMonth.from(t).toString();
            if (buckets.containsKey(key)) {
                buckets.merge(key, 1, Integer::sum);
            }
        }
        List<Row> out = new ArrayList<>();
        for (Map.Entry<String, Integer> e : buckets.entrySet()) {
            String label = YearMonth.parse(e.getKey()).format(DateTimeFormatter.ofPattern("M月"));
            out.add(new Row().with("label", label).with("key", e.getKey()).with("value", e.getValue()));
        }
        return out;
    }

    public static List<Row> categoryDist() {
        return EquipmentDao.categoryDist();
    }

    public static List<Row> topEquipment(int limit) {
        return BorrowDao.topEquipment(limit);
    }

    public static List<Row> borrowStatusDist() {
        List<Row> out = new ArrayList<>();
        for (String s : BORROW_STATUS_ORDER) {
            long c = BorrowDao.countByStatus(s);
            out.add(new Row().with("status", s).with("label", Dict.of(Dict.BORROW, s)).with("value", c));
        }
        return out;
    }

    public static long qtyTotal() {
        return EquipmentDao.sumQty();
    }

    public static long sumFine() {
        return 0;
    }
}
