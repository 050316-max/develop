package com.campus.lab.web;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Hash;
import com.campus.lab.common.Row;
import com.campus.lab.common.Str;
import com.campus.lab.common.Web;
import com.campus.lab.dao.UserDao;
import com.campus.lab.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 管理端：用户管理。 */
@WebServlet("/admin/user/*")
public class AdminUserServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String kw = Web.p(req, "kw");
        String role = Web.p(req, "role");
        req.setAttribute("page", UserDao.page(kw, role, Web.pageNo(req), DEFAULT_PAGE_SIZE));
        req.setAttribute("kw", kw);
        req.setAttribute("role", role);
        req.setAttribute("staffCount", UserDao.countByRole("ADMIN") + UserDao.countByRole("TEACHER"));
        render(req, resp, "admin/user", "adminUser");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String back = req.getContextPath() + "/admin/user";
        long id = id(req);
        switch (sub(req)) {
            case "/save" -> act(req, resp, id > 0 ? "用户信息已更新" : "用户已创建", back, () -> save(id, req));
            case "/reset" -> {
                String pwd = Web.p(req, "newPassword", "123456");
                act(req, resp, "密码已重置为：" + pwd, back,
                        () -> AuthService.resetPassword(id, pwd));
            }
            case "/toggle" -> act(req, resp, "账号状态已切换", back, () -> toggle(id, req));
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void save(long id, HttpServletRequest req) {
        String realName = Web.p(req, "realName");
        String studentNo = Web.p(req, "studentNo");
        String phone = Web.p(req, "phone");
        String email = Web.p(req, "email");
        String role = Web.p(req, "role", "STUDENT");
        if (!"ADMIN".equals(role) && !"TEACHER".equals(role)) {
            role = "STUDENT";
        }
        if (id > 0) {
            Row old = UserDao.findById(id);
            if (old == null) {
                throw new BizException("用户不存在");
            }
            if (old.lng("id") == Web.meId(req) && !"ADMIN".equals(role)) {
                throw new BizException("不能取消自己的管理员角色");
            }
            UserDao.update(id, Str.trim(realName), Str.trim(studentNo), Str.trim(phone),
                    Str.trim(email), role, Web.i(req, "status", 1));
            return;
        }
        String username = Web.p(req, "username");
        String password = Web.p(req, "password", "123456");
        if (!username.matches("^[a-zA-Z0-9_]{3,20}$")) {
            throw new BizException("用户名需为 3~20 位字母、数字或下划线");
        }
        if (password.length() < 6) {
            throw new BizException("初始密码至少 6 位");
        }
        if (UserDao.findByUsername(username) != null) {
            throw new BizException("用户名已存在");
        }
        if (Str.blank(realName)) {
            throw new BizException("请填写真实姓名");
        }
        UserDao.insert(username, Hash.hash(password), realName.trim(), Str.trim(studentNo),
                Str.trim(phone), Str.trim(email), role);
    }

    private void toggle(long id, HttpServletRequest req) {
        Row u = UserDao.findById(id);
        if (u == null) {
            throw new BizException("用户不存在");
        }
        if (u.lng("id") == Web.meId(req)) {
            throw new BizException("不能停用自己的账号");
        }
        int target = u.num("status") == 1 ? 0 : 1;
        UserDao.update(id, u.str("real_name"), u.str("student_no"), u.str("phone"),
                u.str("email"), u.str("role"), target);
    }
}
