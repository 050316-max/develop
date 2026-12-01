package com.campus.lab.config;

import com.campus.lab.common.Dates;
import com.campus.lab.common.Hash;
import com.campus.lab.dao.UserDao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 演示数据。只在「用户表为空」时执行一次，保证首次启动就有完整可点的数据：
 * 三种角色账号、6 类 20 台设备、8 篇知识库文章、9 条借用单（含逾期/待审批/已归还）、
 * 若干通知与问答记录。
 *
 * <p>演示账号密码统一为 123456。</p>
 */
public final class SeedData {

    private SeedData() {
    }

    public static void ensure() {
        if (UserDao.countAll() > 0) {
            return;
        }
        LocalDateTime now = Dates.now();

        // ---------------- 用户 ----------------
        long admin = UserDao.insert("admin", Hash.hash("123456"), "系统管理员", "A0001",
                "13800000001", "admin@campus.edu.cn", "ADMIN");
        long teacher = UserDao.insert("teacher1", Hash.hash("123456"), "王建国", "T1001",
                "13800000002", "wangjg@campus.edu.cn", "TEACHER");
        long s1 = UserDao.insert("student1", Hash.hash("123456"), "李明", "2023010101",
                "13800000003", "liming@campus.edu.cn", "STUDENT");
        long s2 = UserDao.insert("student2", Hash.hash("123456"), "张悦", "2023010102",
                "13800000004", "zhangyue@campus.edu.cn", "STUDENT");
        long s3 = UserDao.insert("student3", Hash.hash("123456"), "陈浩", "2023010103",
                "13800000005", "chenhao@campus.edu.cn", "STUDENT");

        // ---------------- 设备分类 ----------------
        long cElec = Db.insert("INSERT INTO categories(name, code, sort_no) VALUES(?,?,?)", "电子仪器", "ELEC", 1);
        long cComp = Db.insert("INSERT INTO categories(name, code, sort_no) VALUES(?,?,?)", "计算机与网络", "COMP", 2);
        long cBio = Db.insert("INSERT INTO categories(name, code, sort_no) VALUES(?,?,?)", "生物仪器", "BIO", 3);
        long cChem = Db.insert("INSERT INTO categories(name, code, sort_no) VALUES(?,?,?)", "化学仪器", "CHEM", 4);
        long cMake = Db.insert("INSERT INTO categories(name, code, sort_no) VALUES(?,?,?)", "创客与加工", "MAKE", 5);
        long cPub = Db.insert("INSERT INTO categories(name, code, sort_no) VALUES(?,?,?)", "公共与演示设备", "PUB", 6);

        // ---------------- 设备 ----------------
        long eqScope = equipment("EQ-1001", "数字示波器", cElec, "DS1102Z-E", "RIGOL", "电子实验室 A-301", 12, "台",
                "AVAILABLE", "100MHz 带宽、2 通道，实验中心统一配置，需自备探头转接头。");
        long eqGen = equipment("EQ-1002", "函数信号发生器", cElec, "DG1022Z", "RIGOL", "电子实验室 A-301", 10, "台",
                "AVAILABLE", "双通道任意波形发生器，支持正弦/方波/三角波。");
        long eqPower = equipment("EQ-1003", "直流稳压电源", cElec, "DP832", "RIGOL", "电子实验室 A-301", 8, "台",
                "AVAILABLE", "三路输出，最大 30V/3A。");
        long eqMeter = equipment("EQ-1004", "数字万用表", cElec, "34461A", "Keysight", "电子实验室 A-302", 20, "台",
                "AVAILABLE", "6.5 位台式万用表，含测试线一套。");
        equipment("EQ-2001", "嵌入式开发板", cComp, "STM32F407ZGT6", "正点原子", "计算机实验室 B-201", 30, "块",
                "AVAILABLE", "含下载器与杜邦线，实验课后需清空个人代码。");
        long eqPi = equipment("EQ-2002", "树莓派 4B", cComp, "4B 8GB", "Raspberry Pi", "计算机实验室 B-201", 15, "台",
                "AVAILABLE", "随板附带 32G TF 卡与电源，SD 卡丢失需照价赔偿。");
        equipment("EQ-2003", "三层交换机", cComp, "S5700-28C", "华为", "网络实验室 B-205", 6, "台",
                "AVAILABLE", "组网实验用，需教师在场指导。");
        equipment("EQ-2004", "企业路由器", cComp, "AR2220", "华为", "网络实验室 B-205", 4, "台",
                "AVAILABLE", "支持静态路由与 OSPF 实验。");
        long eqScopeMicro = equipment("EQ-3001", "光学显微镜", cBio, "CX23", "OLYMPUS", "生物实验室 C-101", 10, "台",
                "AVAILABLE", "配 4×/10×/40× 物镜，使用后须用擦镜纸清洁。");
        long eqCentrifuge = equipment("EQ-3002", "高速离心机", cBio, "TG16-WS", "湘仪", "生物实验室 C-103", 5, "台",
                "AVAILABLE", "最高 16000rpm，必须配平后启动。");
        equipment("EQ-4001", "电子天平", cChem, "FA2004", "舜宇恒平", "化学实验室 C-201", 8, "台",
                "AVAILABLE", "精度 0.1mg，称量腐蚀性样品需使用称量纸。");
        equipment("EQ-4002", "恒温水浴锅", cChem, "HH-6", "国华", "化学实验室 C-201", 6, "台",
                "AVAILABLE", "六孔，最高 100℃。");
        long eqSpectro = equipment("EQ-4003", "分光光度计", cChem, "721", "上海菁华", "化学实验室 C-202", 4, "台",
                "AVAILABLE", "可见光波段，需自带比色皿。");
        long eqPrinter = equipment("EQ-5001", "3D 打印机", cMake, "Ender-3 V2", "Creality", "创客空间 D-101", 3, "台",
                "AVAILABLE", "仅提供 PLA 耗材，打印前需提交切片文件。");
        equipment("EQ-5002", "激光切割机", cMake, "K40", "通用", "创客空间 D-101", 1, "台",
                "MAINTENANCE", "激光管更换中，预计下周恢复。");
        long eqProjector = equipment("EQ-6001", "投影仪", cPub, "CB-X06", "EPSON", "公共设备库", 5, "台",
                "AVAILABLE", "含 HDMI 线与遥控器，借用需登记用途。");
        long eqDrone = equipment("EQ-6002", "航拍无人机", cPub, "Mavic 3", "DJI", "无人机实训室 D-201", 4, "台",
                "AVAILABLE", "需持有无人机操作培训合格证方可借用。");
        equipment("EQ-6003", "机架式服务器", cPub, "PowerEdge R740", "DELL", "机房 E-101", 3, "台",
                "AVAILABLE", "仅限课程设计项目组借用，需指导教师在申请单签字。");
        equipment("EQ-6004", "台式计算机", cPub, "OptiPlex 7050", "DELL", "机房 E-102", 20, "台",
                "SCRAPPED", "已到报废年限，仅供拆装实验使用。");
        equipment("EQ-6005", "VR 一体机", cPub, "Pico 4", "PICO", "虚拟仿真室 D-202", 6, "台",
                "AVAILABLE", "含手柄两副，镜片不可用手直接触碰。");

        // ---------------- 知识库 ----------------
        article("实验设备借用流程说明", "规章制度", "借用,流程,申请,审批",
                "从提交申请到领取设备的完整步骤，含审批时限与领取地点。",
                """
                        一、适用范围
                        本流程适用于全校师生借用实验中心在册的教学科研设备。单价 10 万元以上的大型仪器须另行提交《大型仪器使用申请表》。

                        二、借用流程
                        1. 登录平台，在「设备借用」页按分类或关键词找到目标设备，确认可借数量。
                        2. 点击「申请借用」，填写借用数量、用途、开始时间与预计归还时间，提交后借用单状态为「待审批」。
                        3. 管理员或指导教师一般在 1 个工作日内完成审批。审批通过后状态变为「待领取」。
                        4. 借用人凭学生证或工牌到设备所在实验室领取，管理员核对后确认领取，状态变为「借用中」。
                        5. 使用完毕后在平台提交归还，管理员检查设备完好后确认入库，状态变为「已归还」。

                        三、审批时限
                        普通设备 1 个工作日内审批；大型仪器需 3 个工作日。超过时限未处理的申请，可在「我的借用」中撤销后重新提交。

                        四、领取地点
                        设备详情页会标注存放实验室，例如电子实验室 A-301。领取时间为实验室开放时段。

                        五、注意事项
                        代领需出示借用人的书面委托与双方证件。未在开始时间后 3 天内领取的，管理员有权取消该借用单。
                        """,
                teacher);
        article("归还与逾期处理规则", "规章制度", "归还,逾期,罚金,提醒,续借",
                "归还时限、逾期罚金计算方式、提醒机制与逾期升级处理。",
                """
                        一、归还时间
                        借用人应在借用单约定的应还时间前归还设备。应还时间以平台记录的「预计归还时间」为准。

                        二、逾期认定
                        超过应还时间仍未归还的，系统自动将借用单标记为「已逾期」，并按天累计逾期天数。逾期天数按自然日计算，不足一天按一天计。

                        三、逾期罚金
                        罚金标准为每台设备每天 1.00 元，计算公式为：逾期天数 × 借用数量 × 1.00 元。归还时系统自动计算并在归还确认页显示。
                        罚金需在归还后 7 日内到实验中心缴纳，逾期未缴将暂停借用权限。

                        四、提醒机制
                        系统在应还时间前 24 小时发送「即将到期」站内通知；逾期后每 12 小时提醒一次，并在逾期当天通知指导教师。

                        五、续借
                        每笔借用可续借一次，续借需在到期前 24 小时内提交申请，且该设备没有其他人在排队。续借最长延长 7 天，续借后总借用期限不得超过 21 天。

                        六、逾期升级
                        逾期超过 7 天的，暂停全部借用权限；逾期超过 30 天的，移交学院按设备原价追偿，并记入实验诚信记录。
                        """,
                admin);
        article("设备损坏与赔偿标准", "规章制度", "损坏,赔偿,维修,责任",
                "设备损坏的责任认定、赔偿比例与报修流程。",
                """
                        一、报修流程
                        发现设备异常应立即停止使用，在平台「设备借用」页提交故障说明，并将设备送回实验室。不得自行拆解或送外维修。

                        二、责任认定
                        实验中心会同指导教师鉴定损坏原因，分为自然损耗、操作不当、丢失三类。自然损耗不承担责任；操作不当与丢失由借用人承担赔偿。

                        三、赔偿标准
                        1. 轻微损坏且可修复：承担实际维修费用的 100%，最低 20 元。
                        2. 主要部件损坏：按设备原价的 30% 至 50% 赔偿。
                        3. 设备报废或丢失：按设备原价（折旧后净值）的 80% 至 100% 赔偿。
                        4. 随机附件（探头、电源、SD 卡、镜头盖等）丢失：按附件单价全额赔偿。

                        四、处理时限
                        赔偿方案在鉴定完成后 5 个工作日内出具，借用人可在 3 个工作日内提出申诉。赔偿未结清前，暂停借用权限。

                        五、保险与免责
                        因实验室供电、漏水等设施原因造成的损坏，经认定后由实验中心承担，不追究借用人责任。
                        """,
                admin);
        article("借用期限与数量限制", "规章制度", "期限,数量,上限,续借,押金",
                "单次借多久、能同时借几笔、不同身份的差异。",
                """
                        一、借用期限
                        单次借用最长 14 天。假期（寒暑假）期间的借用期限另行通知，一般不超过 30 天。

                        二、数量限制
                        每名学生同时进行中的借用单不超过 3 笔，每笔借用数量不超过该设备可借数量的 50%。教师因教学需要可申请提高上限，需经实验中心主任审批。

                        三、身份差异
                        学生：最多 3 笔进行中，单次 14 天。
                        教师：最多 6 笔进行中，单次 30 天，可代学生统一借用。
                        管理员：用于设备调配，不受上述限制。

                        四、续借规则
                        每笔借用可续借 1 次，最长延长 7 天；续借后总时长不超过 21 天。有其他人排队时不可续借。

                        五、押金
                        单价 1 万元以上的设备需缴纳押金，标准为设备原价的 10%，归还验收无损后 3 个工作日内退还。
                        """,
                teacher);
        article("账号注册与权限说明", "操作指南", "账号,注册,权限,角色,登录,密码",
                "三类角色分别能做什么，注册、登录与找回密码的方法。",
                """
                        一、角色与权限
                        学生：浏览设备与知识库、提交借用申请、归还设备、查看自己的借用与通知、使用智能问答。
                        教师：在学生权限基础上，可审批学生借用、维护知识库文章、查看统计报表。
                        管理员：全部权限，包括设备与分类维护、用户管理、审批、知识库维护、统计看板。

                        二、注册
                        点击登录页的「注册账号」，填写用户名（3 至 20 位字母数字下划线）、真实姓名、学号、手机号与邮箱。注册后默认为学生角色。
                        教师与管理员账号由管理员在「用户管理」中创建，不开放自助注册。

                        三、登录与密码
                        使用用户名与密码登录，连续 5 次密码错误将锁定 10 分钟。忘记密码请联系实验中心管理员重置，重置后请立即修改。
                        修改密码在「个人中心」进行，新密码至少 6 位。

                        四、账号安全
                        请勿将账号借给他人使用，借用人身份以账号为准。因转借账号造成的设备损坏，由账号持有人承担责任。
                        """,
                admin);
        article("实验室开放时间与预约", "操作指南", "开放时间,预约,实验室,值班",
                "各实验室开放时段、预约方式与值班联系方式。",
                """
                        一、开放时间
                        周一至周五：8:00 至 21:30。
                        周六、周日：9:00 至 17:00。
                        法定节假日：按学校通知执行，通常仅开放 A 座电子实验室。

                        二、预约方式
                        设备借用本身即为预约，无需额外预约工位。若需使用实验室场地或大型仪器，请在提交借用申请时在「用途」中注明使用时段，由管理员统一排期。

                        三、闭馆前提醒
                        闭馆前 30 分钟广播提醒。请提前 15 分钟完成设备清点与归还，避免影响值班教师下班。

                        四、值班与联系
                        实验中心办公室：行政楼 305，电话 0571-8888 1234。
                        电子实验室 A-301 值班室：0571-8888 1240。
                        紧急情况（漏电、起火、设备冒烟）请立即切断总电源并联系值班教师。

                        五、假期借用
                        寒暑假借用需提前 3 个工作日提交申请，并经指导教师与实验中心主任双重审批。
                        """,
                teacher);
        article("常见问题 FAQ：借用与归还", "常见问题", "FAQ,常见问题,借用,归还,审批,押金",
                "汇总师生最常问的 10 个问题，快速定位答案。",
                """
                        问：申请提交后多久能批？
                        答：普通设备 1 个工作日内，大型仪器 3 个工作日。可在「我的借用」查看状态。

                        问：可以代别人借吗？
                        答：可以，但需出示借用人的书面委托与双方证件，且借用单必须由借用人本人账号提交。

                        问：设备可以续借吗？
                        答：每笔可续借 1 次，最长延长 7 天，需在到期前 24 小时内提交，且无人排队。

                        问：逾期会怎样？
                        答：每台每天 1.00 元罚金，逾期超过 7 天暂停借用权限，超过 30 天移交学院处理。

                        问：设备坏了要赔吗？
                        答：自然损耗不赔；操作不当按维修费或原价 30% 至 100% 赔偿，具体见《设备损坏与赔偿标准》。

                        问：为什么我的库存显示不足？
                        答：可借数量 = 库存总量 − 已审批未归还数量。刚被他人审批通过时库存会实时减少。

                        问：审批不通过怎么办？
                        答：通知里会写明驳回原因，修改用途或时间后重新提交即可。

                        问：可以取消申请吗？
                        答：待审批状态下可以自行取消；已审批的需联系管理员处理。

                        问：押金什么时候退？
                        答：归还验收无损后 3 个工作日内原路退还。

                        问：智能问答答不上来怎么办？
                        答：换一种说法再问，或直接到「知识库」按关键词检索；仍未解决可联系实验中心。
                        """,
                admin);
        article("大型仪器使用规范与安全须知", "安全须知", "安全,规范,大型仪器,培训,用电",
                "大型仪器操作前置条件、用电安全与应急处置。",
                """
                        一、前置条件
                        使用单价 10 万元以上的大型仪器，须完成对应培训并取得操作资格，且首次使用必须有指导教师在场。

                        二、操作规范
                        1. 开机前检查电源、接地与冷却水路，填写《大型仪器使用记录》。
                        2. 严格按操作规程执行，不得擅自更改参数或拆卸部件。
                        3. 使用完毕按顺序关机、清洁台面、填写使用记录并通知值班教师。

                        三、用电安全
                        实验台总功率不得超过 3kW，禁止私接插排串接。发现焦糊味、异常声响或冒烟，立即断电并报告。

                        四、应急处置
                        触电：先切断电源，再用绝缘物分离，禁止直接用手拉拽，同时拨打校医院 120 与值班电话。
                        起火：使用二氧化碳灭火器，禁止用水扑救电气火灾。
                        化学品泄漏：按实验室应急预案疏散并报告。

                        五、违规处理
                        未培训擅自使用大型仪器的，暂停借用权限 1 个月；造成事故的按学校实验室安全管理办法处理。
                        """,
                teacher);

        // ---------------- 借用单 ----------------
        // 已归还，无逾期
        borrow(s1, eqScope, 1, "JY20260928001", "RETURNED", now.minusDays(18), now.minusDays(17),
                now.minusDays(10), now.minusDays(12), 0, BigDecimal.ZERO, "模电课程实验", admin);
        // 借用中，正常
        borrow(s1, eqPi, 2, "JY20261018001", "BORROWED", now.minusDays(4), now.minusDays(4),
                now.plusDays(3), null, 0, BigDecimal.ZERO, "物联网课程设计", admin);
        // 已逾期 5 天
        long overdueId = borrow(s1, eqPrinter, 1, "JY20261001001", "OVERDUE", now.minusDays(20),
                now.minusDays(20), now.minusDays(5), null, 5, BigDecimal.ZERO, "毕业设计模型打印", teacher);
        // 借用中，明天到期
        borrow(s2, eqMeter, 1, "JY20261020001", "BORROWED", now.minusDays(6), now.minusDays(6),
                now.plusDays(1), null, 0, BigDecimal.ZERO, "电子工艺实习", admin);
        // 待审批
        borrow(s2, eqGen, 1, "JY20261022001", "PENDING", now.minusHours(6), now,
                now.plusDays(7), null, 0, BigDecimal.ZERO, "信号与系统实验", null);
        // 待领取
        borrow(s3, eqDrone, 1, "JY20261020002", "APPROVED", now.minusDays(2), now.plusDays(1),
                now.plusDays(5), null, 0, BigDecimal.ZERO, "校园航拍素材采集", teacher);
        // 已驳回
        borrow(s3, eqSpectro, 1, "JY20261015001", "REJECTED", now.minusDays(7), now.minusDays(6),
                now.minusDays(1), null, 0, BigDecimal.ZERO, "水质检测", teacher);
        // 已归还但有罚金（逾期 2 天）
        borrow(s3, eqCentrifuge, 1, "JY20260925001", "RETURNED", now.minusDays(26), now.minusDays(26),
                now.minusDays(14), now.minusDays(12), 2, new BigDecimal("2.00"), "细胞分离实验", admin);
        // 已取消
        borrow(s1, eqProjector, 1, "JY20261012001", "CANCELLED", now.minusDays(9), now.minusDays(8),
                now.minusDays(4), null, 0, BigDecimal.ZERO, "班会使用", null);

        // 按进行中的借用回算可借数量，保证数据自洽
        Db.update("UPDATE equipment e SET available_qty = e.total_qty - "
                + "(SELECT COALESCE(SUM(b.quantity),0) FROM borrows b WHERE b.equipment_id = e.id "
                + "AND b.status IN ('APPROVED','BORROWED','OVERDUE'))");

        // ---------------- 通知 ----------------
        notify(s1, "OVERDUE", "设备已逾期",
                "《3D 打印机》应于 " + Dates.fmt(now.minusDays(5)) + " 归还，已逾期 5 天，请尽快归还。", "/borrow/my", 0);
        notify(s2, "DUE_SOON", "设备即将到期",
                "《数字万用表》将于 " + Dates.fmt(now.plusDays(1)) + " 到期，请按时归还。", "/borrow/my", 0);
        notify(s3, "APPROVE", "借用申请已通过",
                "《航拍无人机》借用申请已通过，请在开始时间后到 无人机实训室 D-201 领取。", "/borrow/my", 0);
        notify(s3, "APPROVE", "借用申请被驳回",
                "《分光光度计》的申请未通过，原因：需教师陪同使用。", "/borrow/my", 1);
        notify(admin, "BORROW", "新的借用申请",
                "借用单 JY20261022001：函数信号发生器 × 1，请及时审批。", "/admin/borrow", 0);
        notify(teacher, "BORROW", "新的借用申请",
                "借用单 JY20261022001：函数信号发生器 × 1，请及时审批。", "/admin/borrow", 0);

        // ---------------- 问答日志 ----------------
        qa(s1, "怎么借用设备", 1, "实验设备借用流程说明");
        qa(s2, "设备逾期了怎么处理", 2, "归还与逾期处理规则");
        qa(s3, "借用期限最长多久", 4, "借用期限与数量限制");
        qa(s1, "设备损坏要赔多少钱", 3, "设备损坏与赔偿标准");
        qa(s2, "实验室几点开门", 6, "实验室开放时间与预约");
        qa(s1, "怎么借用设备", 1, "实验设备借用流程说明");
        qa(s3, "可以续借吗", 2, "归还与逾期处理规则");
    }

    // ------------------------------------------------------------------ 辅助方法

    private static long equipment(String code, String name, long categoryId, String model, String brand,
                                  String location, int qty, String unit, String status, String desc) {
        return Db.insert("INSERT INTO equipment(code,name,category_id,model,brand,location,total_qty,"
                        + "available_qty,unit,status,description) VALUES(?,?,?,?,?,?,?,?,?,?,?)",
                code, name, categoryId, model, brand, location, qty, qty, unit, status, desc);
    }

    private static long article(String title, String category, String tags, String summary, String content,
                                long authorId) {
        return Db.insert("INSERT INTO articles(title, category, tags, summary, content, author_id, status, views) "
                        + "VALUES(?,?,?,?,?,?,'PUBLISHED',?)",
                title, category, tags, summary, content, authorId, 20 + (int) (Math.random() * 180));
    }

    private static long borrow(long userId, long eqId, int qty, String no, String status,
                               LocalDateTime apply, LocalDateTime start, LocalDateTime due,
                               LocalDateTime ret, int overdueDays, BigDecimal fine,
                               String purpose, Long approver) {
        Long approveBy = approver;
        LocalDateTime approveTime = "PENDING".equals(status) ? null : apply.plusHours(3);
        return Db.insert("INSERT INTO borrows(borrow_no,user_id,equipment_id,quantity,purpose,apply_time,"
                        + "approve_time,approve_by,start_time,due_time,return_time,status,"
                        + "reject_reason,overdue_days,fine) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                no, userId, eqId, qty, purpose, apply, approveTime, approveBy, start, due, ret, status,
                "REJECTED".equals(status) ? "需教师陪同使用" : null, overdueDays, fine);
    }

    private static void notify(long userId, String type, String title, String content, String link, int read) {
        Db.insert("INSERT INTO notifications(user_id, type, title, content, link, read_flag) VALUES(?,?,?,?,?,?)",
                userId, type, title, content, link, read);
    }

    private static void qa(long userId, String question, long articleId, String title) {
        Db.insert("INSERT INTO qa_logs(user_id, question, answer, article_id, score, source) "
                        + "VALUES(?,?,?,?,?,?)",
                userId, question, "（演示数据）关于“" + question + "”的答案来自《" + title + "》。",
                articleId, 3.5, "LOCAL");
    }
}
