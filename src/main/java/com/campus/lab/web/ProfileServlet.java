package com.campus.lab.web;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.dao.UserDao;
import com.campus.lab.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 个人中心：修改资料与密码。 */
@WebServlet("/profile")
public class ProfileServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        render(req, resp, "profile", "profile");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long uid = Web.meId(req);
        String back = req.getContextPath() + "/profile";
        String action = Web.p(req, "action");

        if ("password".equals(action)) {
            act(req, resp, "密码已修改，请重新登录", req.getContextPath() + "/logout", back, () -> {
                AuthService.changePassword(uid, req.getParameter("oldPassword"),
                        req.getParameter("newPassword"), req.getParameter("confirm"));
            });
            return;
        }

        act(req, resp, "资料已保存", back, () -> {
            String realName = Web.p(req, "realName");
            if (realName.isEmpty()) {
                throw new BizException("姓名不能为空");
            }
            UserDao.updateProfile(uid, realName, Web.p(req, "phone"), Web.p(req, "email"));
            Row fresh = UserDao.findById(uid);
            if (fresh != null) {
                fresh.remove("password");
                req.getSession().setAttribute(Web.SESSION_USER, fresh);
            }
        });
    }
}
